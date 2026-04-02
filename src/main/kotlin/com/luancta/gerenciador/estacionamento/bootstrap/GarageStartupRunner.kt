package com.luancta.gerenciador.estacionamento.bootstrap

import com.luancta.gerenciador.estacionamento.application.port.`in`.garage.BootstrapGaragePort
import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component

@Component
@ConditionalOnProperty(prefix = "garage.bootstrap", name = ["enabled"], havingValue = "true", matchIfMissing = true)
class GarageStartupRunner(
    private val bootstrapGaragePort: BootstrapGaragePort,
) : CommandLineRunner {

    override fun run(vararg args: String) {
        try {
            val result = bootstrapGaragePort.execute()
            logger.info(
                "Garage bootstrap completed: sectorsCreated={}, spotsCreated={}",
                result.createdSectors,
                result.createdSpots,
            )
        } catch (ex: Exception) {
            logger.warn("Garage bootstrap failed. Application startup will continue. reason={}", ex.message)
        }
    }

    companion object {
        private val logger = LoggerFactory.getLogger(GarageStartupRunner::class.java)
    }
}
