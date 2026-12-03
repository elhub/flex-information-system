package no.elhub.flex.jobs.eventworker

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Settings of the event worker, shared by all event consumers.
 *
 * @property pollInterval how long to wait before polling again when there was nothing to handle
 * @property batchSize the maximum number of events read in one query
 * @property initialBackoff how long to wait before retrying an event that could not be handled
 * @property maxBackoff the longest wait between retries
 * @property lockRetryInterval how long to wait before trying again when another instance runs the consumer
 */
data class EventWorkerConfig(
    val pollInterval: Duration = DEFAULT_POLL_INTERVAL,
    val batchSize: Int = DEFAULT_BATCH_SIZE,
    val initialBackoff: Duration = DEFAULT_INITIAL_BACKOFF,
    val maxBackoff: Duration = DEFAULT_MAX_BACKOFF,
    val lockRetryInterval: Duration = DEFAULT_LOCK_RETRY_INTERVAL,
) {
    init {
        require(pollInterval.isPositive()) { "The poll interval must be positive" }
        require(batchSize > 0) { "The batch size must be positive" }
        require(initialBackoff.isPositive()) { "The initial backoff must be positive" }
        require(maxBackoff >= initialBackoff) { "The max backoff must not be shorter than the initial backoff" }
        require(lockRetryInterval.isPositive()) { "The lock retry interval must be positive" }
    }

    companion object {
        val DEFAULT_POLL_INTERVAL: Duration = 10.seconds
        const val DEFAULT_BATCH_SIZE = 42
        val DEFAULT_INITIAL_BACKOFF: Duration = 1.seconds
        val DEFAULT_MAX_BACKOFF: Duration = 60.seconds
        val DEFAULT_LOCK_RETRY_INTERVAL: Duration = 5.seconds

        /** Reads the config from environment variables. */
        fun fromEnv(): EventWorkerConfig = EventWorkerConfig(
            pollInterval = System.getenv("EVENT_WORKER_POLL_INTERVAL")?.let { Duration.parse(it) } ?: DEFAULT_POLL_INTERVAL,
            batchSize = System.getenv("EVENT_WORKER_BATCH_SIZE")?.toInt() ?: DEFAULT_BATCH_SIZE,
        )
    }
}
