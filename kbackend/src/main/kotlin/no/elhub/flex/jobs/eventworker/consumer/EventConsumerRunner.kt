package no.elhub.flex.jobs.eventworker.consumer

import arrow.core.Either
import arrow.core.getOrElse
import arrow.core.left
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import no.elhub.flex.jobs.eventworker.EventWorkerConfig
import no.elhub.flex.jobs.eventworker.event.EventRepository
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.RepositoryError
import no.elhub.flex.shared.tracing.TraceInfo
import no.elhub.flex.shared.tracing.withTrace
import kotlin.time.Duration

private val logger = KotlinLogging.logger {}

/**
 * Runs one [EventConsumer]: reads the events after its position, gives them to the consumer one at
 * a time, and moves the position when the consumer has handled an event. The position is kept in
 * the database, so the consumer continues where it was after a restart.
 */
class EventConsumerRunner(
    private val events: EventRepository,
    private val eventConsumerRepository: EventConsumerRepository,
    private val config: EventWorkerConfig,
) {

    /**
     * Runs the consumer until the coroutine is cancelled. Only one instance of a consumer runs at
     * a time, even with several workers. Unexpected errors, and the loss of the lock, are logged
     * and the consumer is restarted with a backoff.
     */
    suspend fun run(consumer: EventConsumer) {
        val backoff = Backoff(config.initialBackoff, config.maxBackoff)
        while (currentCoroutineContext().isActive) {
            try {
                val ran = eventConsumerRepository.withLock(consumer.name) { lock -> consume(consumer, backoff, lock) }
                if (ran == null) {
                    logger.debug { "Consumer ${consumer.name} is running in another instance" }
                    delay(config.lockRetryInterval)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val wait = backoff.next()
                logger.error(e) { "Consumer ${consumer.name} failed, restarting in $wait" }
                delay(wait)
            }
        }
    }

    private suspend fun consume(consumer: EventConsumer, backoff: Backoff, lock: ConsumerLock) {
        logger.info { "Consumer ${consumer.name} started (poll interval ${config.pollInterval}, batch size ${config.batchSize})" }
        with(FlexPrincipal.internalEventNotification) {
            var position = eventConsumerRepository.getPosition(consumer.name).orThrow()
            while (currentCoroutineContext().isActive) {
                // another instance could have taken over if the lock was lost, so stop and start again
                lock.ensureHeld()
                val newPosition = poll(consumer, position)
                backoff.reset()
                // when there were events there may be more, so there is no reason to wait
                if (newPosition == position) delay(config.pollInterval) else position = newPosition
            }
        }
    }

    /**
     * Reads the next batch after [position] and gives it to the [consumer]. Retries an event that
     * fails until it succeeds.
     *
     * @return the new position, which is [position] if there were no events
     */
    context(principal: FlexPrincipal)
    internal suspend fun poll(consumer: EventConsumer, position: Long): Long {
        val batch = events.getEvents(position, config.batchSize).orThrow()
        var advancedTo = position
        for (event in batch) {
            if (consumer.handles(event)) {
                handleUntilSuccess(consumer, event)
                eventConsumerRepository.advance(consumer.name, event.id).orThrow()
                advancedTo = event.id
            }
        }
        val last = batch.lastOrNull()?.id ?: return position
        // events that the consumer does not handle also count, but are not worth a write each
        if (last > advancedTo) eventConsumerRepository.advance(consumer.name, last).orThrow()
        return last
    }

    context(principal: FlexPrincipal)
    private suspend fun handleUntilSuccess(consumer: EventConsumer, event: Event) {
        val backoff = Backoff(config.initialBackoff, config.maxBackoff)
        while (true) {
            val result = withTrace(TraceInfo.fresh()) { handleOnce(consumer, event) }
            val error = result.leftOrNull() ?: return
            val wait = backoff.next()
            logger.error {
                "Consumer ${consumer.name} could not handle event ${event.id} of type ${event.type}: " +
                    "${error.message}. Retrying in $wait"
            }
            delay(wait)
        }
    }

    context(principal: FlexPrincipal)
    private suspend fun handleOnce(consumer: EventConsumer, event: Event): Either<ConsumerError, Unit> =
        try {
            consumer.handle(event)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.error(e) { "Consumer ${consumer.name} threw while handling event ${event.id}" }
            ConsumerError(e.message ?: e::class.simpleName ?: "Unknown error").left()
        }

    private fun <T> Either<RepositoryError, T>.orThrow(): T = getOrElse { error(it.message) }
}

/** A wait that doubles every time it is used, up to [max]. */
private class Backoff(private val initial: Duration, private val max: Duration) {
    private var current = initial

    fun next(): Duration = current.also { current = (current * 2).coerceAtMost(max) }

    fun reset() {
        current = initial
    }
}
