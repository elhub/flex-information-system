package no.elhub.flex.jobs.eventworker

import arrow.core.Either
import arrow.core.raise.either
import arrow.core.raise.ensure
import com.zaxxer.hikari.HikariDataSource
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import no.elhub.flex.jobs.JobError
import no.elhub.flex.jobs.ScheduledJob
import no.elhub.flex.jobs.eventworker.consumer.Event
import no.elhub.flex.jobs.eventworker.consumer.EventConsumer
import no.elhub.flex.jobs.eventworker.consumer.EventConsumerRepository
import no.elhub.flex.jobs.eventworker.consumer.EventConsumerRunner
import no.elhub.flex.jobs.eventworker.consumer.StartFrom
import no.elhub.flex.jobs.eventworker.event.EventRepository
import no.elhub.flex.shared.auth.FlexPrincipal
import org.koin.core.annotation.Single
import java.util.concurrent.Executors

private val logger = KotlinLogging.logger {}

/** All the event consumers there are. Add new consumers in [EventWorkerModule]. */
class EventConsumers(val all: List<EventConsumer>)

/**
 * Runs the event consumers for as long as it runs.
 *
 * This is a long-running job, it runs continuously until the process is stopped. Every consumer
 * runs in its own thread and has its own position in the event log, see [EventConsumerRunner].
 * A consumer that cannot handle an event waits for it, without affecting the other consumers.
 */
@Single(createdAtStart = true)
class EventWorkerJob(
    eventConsumers: EventConsumers,
    private val events: EventRepository,
    private val eventConsumerRepository: EventConsumerRepository,
    private val config: EventWorkerConfig,
    private val dataSource: HikariDataSource,
) : ScheduledJob {

    private val consumers = eventConsumers.all

    override suspend fun run(): Either<JobError, Unit> =
        either {
            val names = consumers.map { it.name }
            ensure(names.distinct().size == names.size) { JobError.ConfigError("Event consumer names must be unique: $names") }
            // every consumer holds a connection for its lock, and uses another one to work
            ensure(consumers.size * CONNECTIONS_PER_CONSUMER <= dataSource.maximumPoolSize) {
                JobError.ConfigError(
                    "The connection pool (${dataSource.maximumPoolSize}) is too small for ${consumers.size} consumer(s)",
                )
            }
            with(FlexPrincipal.internalEventNotification) {
                consumers.forEach { consumer ->
                    val startPosition = when (consumer.startFrom) {
                        StartFrom.EARLIEST -> 0L
                        StartFrom.LATEST -> events.getLatestPosition().mapLeft { JobError.DatabaseError(it.message) }.bind()
                    }
                    eventConsumerRepository.register(consumer.name, startPosition)
                        .mapLeft { JobError.DatabaseError(it.message) }
                        .bind()
                }
            }
            logger.info { "Event worker started with consumer(s) $names" }
            runAll()
        }

    private suspend fun runAll() {
        val runner = EventConsumerRunner(events, eventConsumerRepository, config)
        val executors = consumers.associateWith { consumer ->
            Executors.newSingleThreadExecutor { Thread(it, "event-consumer-${consumer.name}") }
        }
        try {
            supervisorScope {
                executors.forEach { (consumer, executor) ->
                    launch(executor.asCoroutineDispatcher()) { runner.run(consumer) }
                }
            }
        } finally {
            executors.values.forEach { it.shutdownNow() }
        }
    }

    private companion object {
        const val CONNECTIONS_PER_CONSUMER = 2
    }
}
