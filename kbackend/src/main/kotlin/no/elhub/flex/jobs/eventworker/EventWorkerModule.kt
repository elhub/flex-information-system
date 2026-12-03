package no.elhub.flex.jobs.eventworker

import com.zaxxer.hikari.HikariDataSource
import no.elhub.flex.jobs.dataSourceFromEnv
import no.elhub.flex.jobs.eventworker.notification.NotificationConsumer
import no.elhub.flex.jobs.eventworker.spgparejectedmail.SpgpaRejectedMailConsumer
import no.elhub.flex.jobs.sendnoticemail.MailConfig
import no.elhub.flex.jobs.sendnoticemail.email.LoggingMailClient
import no.elhub.flex.jobs.sendnoticemail.email.MailClient
import no.elhub.flex.jobs.sendnoticemail.email.SmtpMailClient
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.KoinApplication
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

/**
 * The event worker only talks to the database, so it does not include
 * [no.elhub.flex.jobs.JobInfrastructureModule].
 * It connects with the provided database credentials and switches to the
 * `flex_internal_event_notification` role in every transaction.
 */
@Module
@ComponentScan("no.elhub.flex.jobs.eventworker")
class EventWorkerModule {

    @Single(createdAtStart = true)
    fun dataSource(): HikariDataSource = dataSourceFromEnv()

    @Single(createdAtStart = true)
    fun config(): EventWorkerConfig = EventWorkerConfig.fromEnv()

    /** Read from the `MAIL_*` variables. Mail is only logged unless `MAIL_DRY_RUN=false`. */
    @Single(createdAtStart = true)
    fun mailConfig(): MailConfig = MailConfig.fromEnv()

    @Single(createdAtStart = true)
    fun mailClient(config: MailConfig): MailClient =
        if (config.dryRun) LoggingMailClient() else SmtpMailClient(config)

    @Single(createdAtStart = true)
    fun consumers(notification: NotificationConsumer, spgpaRejectedMail: SpgpaRejectedMailConsumer): EventConsumers =
        EventConsumers(listOf(notification, spgpaRejectedMail))
}

@KoinApplication(modules = [EventWorkerModule::class])
class EventWorkerApp
