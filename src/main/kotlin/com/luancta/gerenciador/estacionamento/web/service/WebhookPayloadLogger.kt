package com.luancta.gerenciador.estacionamento.web.service

import com.luancta.gerenciador.estacionamento.web.dto.request.WebhookRequest
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component

interface WebhookPayloadLogger {
    fun log(request: WebhookRequest)
}

@Component
@Profile("dev")
class DevWebhookPayloadLogger : WebhookPayloadLogger {
    private val logger = LoggerFactory.getLogger(DevWebhookPayloadLogger::class.java)

    override fun log(request: WebhookRequest) {
        logger.info(
            "webhook_payload eventType={} licensePlate={} sectorId={} sector={} entryTime={} exitTime={} lat={} lng={}",
            request.eventType,
            request.licensePlate,
            request.sectorId,
            request.sector,
            request.entryTime,
            request.exitTime,
            request.lat,
            request.lng,
        )
    }
}

@Component
@Profile("!dev")
class NoOpWebhookPayloadLogger : WebhookPayloadLogger {
    override fun log(request: WebhookRequest) = Unit
}
