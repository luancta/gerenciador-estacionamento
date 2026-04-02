package com.luancta.gerenciador.estacionamento.application.config

import org.flywaydb.core.Flyway
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.jpa.autoconfigure.EntityManagerFactoryDependsOnPostProcessor
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import javax.sql.DataSource

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "spring.flyway", name = ["enabled"], havingValue = "true")
class FlywayMigrationConfig {

    @Bean
    fun flyway(
        dataSource: DataSource,
        @Value("\${spring.flyway.locations:classpath:db/migration}") locations: String,
        @Value("\${spring.flyway.baseline-on-migrate:false}") baselineOnMigrate: Boolean,
    ): Flyway =
        Flyway.configure()
            .dataSource(dataSource)
            .locations(*locations.split(',').map(String::trim).filter(String::isNotEmpty).toTypedArray())
            .baselineOnMigrate(baselineOnMigrate)
            .load()

    @Bean("flywayMigrationInitializer")
    fun flywayMigrationInitializer(flyway: Flyway): InitializingBean = InitializingBean {
        flyway.migrate()
    }

    @Bean
    fun flywayJpaDependsOnPostProcessor(): EntityManagerFactoryDependsOnPostProcessor =
        object : EntityManagerFactoryDependsOnPostProcessor("flywayMigrationInitializer") {}
}
