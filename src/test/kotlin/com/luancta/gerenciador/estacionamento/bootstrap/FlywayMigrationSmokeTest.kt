package com.luancta.gerenciador.estacionamento.bootstrap

import org.flywaydb.core.Flyway
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException

@Tag("flyway")
class FlywayMigrationSmokeTest {

    @Test
    fun `deve aplicar migrations do Flyway e criar o schema inicial`() {
        val jdbcUrl = "jdbc:h2:mem:flyway_migration_test;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"

        val flyway = Flyway.configure()
            .dataSource(jdbcUrl, "sa", "")
            .locations("classpath:db/migration")
            .load()

        val result = flyway.migrate()

        assertEquals(2, result.migrationsExecuted)

        DriverManager.getConnection(jdbcUrl, "sa", "").use { connection ->
            assertTrue(tabelaExiste(connection, "SECTORS"))
            assertTrue(tabelaExiste(connection, "SPOTS"))
            assertTrue(tabelaExiste(connection, "PARKING_STAYS"))
            assertTrue(indiceExiste(connection, "IDX_PARKING_STAY_SECTOR_EXIT"))
            assertTrue(indiceExiste(connection, "IDX_PARKING_STAY_SPOT_EXIT"))

            connection.createStatement().use { statement ->
                statement.executeUpdate(
                    """
                    INSERT INTO sectors (name, base_price, max_capacity, open_hour, close_hour, duration_limit_minutes)
                    VALUES ('A', 10.00, 100, TIME '08:00:00', TIME '22:00:00', 1440)
                    """.trimIndent(),
                )
            }

            assertViolacaoDeConstraint {
                connection.createStatement().use { statement ->
                    statement.executeUpdate(
                        """
                        INSERT INTO sectors (name, base_price, max_capacity, open_hour, close_hour, duration_limit_minutes)
                        VALUES ('INVALID', 10.00, 0, TIME '08:00:00', TIME '22:00:00', 1440)
                        """.trimIndent(),
                    )
                }
            }

            assertViolacaoDeConstraint {
                connection.createStatement().use { statement ->
                    statement.executeUpdate(
                        """
                        INSERT INTO parking_stays (plate, entry_at, exit_at, hourly_rate_at_entry)
                        VALUES ('AAA0001', TIMESTAMP '2026-04-02 10:00:00', TIMESTAMP '2026-04-02 09:59:00', 10.00)
                        """.trimIndent(),
                    )
                }
            }
        }
    }

    private fun tabelaExiste(connection: Connection, tableName: String): Boolean {
        connection.prepareStatement(
            """
            SELECT COUNT(*)
            FROM INFORMATION_SCHEMA.TABLES
            WHERE TABLE_SCHEMA = 'PUBLIC'
              AND TABLE_NAME = ?
            """.trimIndent(),
        ).use { statement ->
            statement.setString(1, tableName)
            statement.executeQuery().use { resultSet ->
                resultSet.next()
                return resultSet.getInt(1) == 1
            }
        }
    }

    private fun indiceExiste(connection: Connection, indexName: String): Boolean {
        connection.prepareStatement(
            """
            SELECT COUNT(*)
            FROM INFORMATION_SCHEMA.INDEXES
            WHERE INDEX_SCHEMA = 'PUBLIC'
              AND INDEX_NAME = ?
            """.trimIndent(),
        ).use { statement ->
            statement.setString(1, indexName)
            statement.executeQuery().use { resultSet ->
                resultSet.next()
                return resultSet.getInt(1) >= 1
            }
        }
    }

    private fun assertViolacaoDeConstraint(block: () -> Unit) {
        runCatching(block).onSuccess {
            throw AssertionError("Era esperada uma violacao de constraint no banco")
        }.onFailure { exception ->
            assertTrue(exception is SQLException, "Esperava SQLException, mas recebeu ${exception::class.java.simpleName}")
        }
    }
}
