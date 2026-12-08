package no.elhub.flex

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import liquibase.Liquibase
import liquibase.database.DatabaseFactory
import liquibase.database.jvm.JdbcConnection
import liquibase.resource.DirectoryResourceAccessor
import no.elhub.flex.shared.db.FlexTransaction
import org.jetbrains.exposed.v1.jdbc.Database
import org.testcontainers.containers.Network
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName
import org.testcontainers.utility.MountableFile
import java.io.File
import java.sql.Connection
import java.sql.DriverManager

/**
 * Shared Testcontainers Postgres instance for repository integration tests.
 *
 * Liquibase migrations from `db/changelog.yml` are applied on first access;
 * no test data is loaded — each test is responsible for seeding its own data.
 *
 * The Exposed [database] instance is initialised and [no.elhub.flex.shared.db.FlexTransaction]
 * is wired up.
 */
object PostgresTestContainer {

    /** Network the container is attached to, so that other containers (e.g. PostgREST) can reach it as [NETWORK_ALIAS]. */
    val network: Network = Network.newNetwork()

    const val NETWORK_ALIAS = "db"

    private val container: PostgreSQLContainer =
        PostgreSQLContainer(
            DockerImageName
                .parse("docker.jfrog.elhub.cloud/frzq0sxltynr/elhub/base/postgres-17:0.0.6")
                .asCompatibleSubstituteFor("postgres")
        )
            .withDatabaseName("flex")
            .withUsername("postgres")
            .withPassword("postgres")
            // pg_cron requires shared_preload_libraries and cron.database_name to be set
            // before the extension can be created.
            .withCommand(
                "-c",
                "shared_preload_libraries=pg_cron",
                "-c",
                "cron.database_name=flex",
                "-c",
                "cron.timezone=Europe/Oslo",
            )
            // creates extensions, the flex role, and all party roles.
            .withCopyFileToContainer(
                MountableFile.forHostPath(findInitSql().absolutePath),
                "/docker-entrypoint-initdb.d/init.sql",
            )
            .withNetwork(network)
            .withNetworkAliases(NETWORK_ALIAS)
            .withReuse(false)

    private val jdbcUrl: String
        get() = container.jdbcUrl

    private val flexUsername = "flex"
    private val flexPassword = "flex_password"

    const val AUTHENTICATOR_USERNAME = "flex_authenticator"
    const val AUTHENTICATOR_PASSWORD = "authenticator_password"

    /** Exposed [Database] connected to the test container. */
    val database: Database

    init {
        container.start()
        applyMigrations()
        unscheduleCronJobs()
        database = Database.connect(
            url = jdbcUrl,
            driver = "org.postgresql.Driver",
            user = AUTHENTICATOR_USERNAME,
            password = AUTHENTICATOR_PASSWORD,
        )
        FlexTransaction.init(database)
    }

    /**
     * Opens a plain JDBC [Connection] as the `flex` application user and passes it to [block].
     * The connection is closed after [block] returns.
     * Useful for seeding test data before a test.
     */
    fun <T> withConnection(block: (Connection) -> T): T =
        DriverManager.getConnection(jdbcUrl, flexUsername, flexPassword).use(block)

    /**
     * Exposed [Database] connected as the `flex_staging_structure_data` login role, which is how
     * the jobs connect in production.
     */
    val stagingDatabase: Database by lazy {
        // same pool settings as createDataSource() in job mode
        Database.connect(
            HikariDataSource(
                HikariConfig().apply {
                    jdbcUrl = this@PostgresTestContainer.jdbcUrl
                    driverClassName = "org.postgresql.Driver"
                    username = "flex_staging_structure_data"
                    password = "staging_structure_data_password"
                    transactionIsolation = "TRANSACTION_READ_COMMITTED"
                },
            ),
        )
    }

    /**
     * A new connection pool for the `flex` application user, for tests that need a [HikariDataSource]. The caller closes it.
     */
    fun dataSource(maximumPoolSize: Int = 4): HikariDataSource =
        HikariDataSource(
            HikariConfig().apply {
                jdbcUrl = this@PostgresTestContainer.jdbcUrl
                driverClassName = "org.postgresql.Driver"
                username = flexUsername
                password = flexPassword
                this.maximumPoolSize = maximumPoolSize
                transactionIsolation = "TRANSACTION_READ_COMMITTED"
            },
        )

    private fun applyMigrations() {
        val changelogFile = "changelog.yml"
        val dbDir = findDbDirectory()

        DriverManager.getConnection(jdbcUrl, flexUsername, flexPassword).use { conn ->
            val database =
                DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(JdbcConnection(conn))
            database.defaultSchemaName = "flex"
            database.liquibaseSchemaName = "flex"

            val resourceAccessor = DirectoryResourceAccessor(dbDir)
            Liquibase(changelogFile, resourceAccessor, database).use { liquibase ->
                liquibase.update("")
            }
        }
    }

    /**
     * The migrations schedule pg_cron jobs that sync data in the background. They take locks that
     * can deadlock with the `TRUNCATE` statements of the tests, so none of them may run.
     */
    private fun unscheduleCronJobs() {
        DriverManager.getConnection(jdbcUrl, "postgres", "postgres").use { conn ->
            conn.createStatement().use {
                it.execute("SELECT cron.unschedule(jobid) FROM cron.job")
            }
        }
    }

    private fun findDbDirectory(): File {
        var dir = File(System.getProperty("user.dir"))
        repeat(4) {
            val candidate = File(dir, "db")
            if (candidate.isDirectory && File(candidate, "changelog.yml").exists()) return candidate
            dir = dir.parentFile ?: return@repeat
        }
        error("Could not find db/changelog.yml relative to ${System.getProperty("user.dir")}")
    }

    private fun findInitSql(): File {
        var dir = File(System.getProperty("user.dir"))
        repeat(4) {
            val candidate = File(dir, "local/postgres/init.sql")
            if (candidate.exists()) return candidate
            dir = dir.parentFile ?: return@repeat
        }
        error("Could not find local/postgres/init.sql relative to ${System.getProperty("user.dir")}")
    }
}
