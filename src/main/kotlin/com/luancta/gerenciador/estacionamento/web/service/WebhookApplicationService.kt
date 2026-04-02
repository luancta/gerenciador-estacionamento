package com.luancta.gerenciador.estacionamento.web.service

import com.luancta.gerenciador.estacionamento.application.model.webhook.ProcessWebhookCommand
import com.luancta.gerenciador.estacionamento.application.model.webhook.WebhookEvent
import com.luancta.gerenciador.estacionamento.application.port.`in`.webhook.ProcessWebhookPort
import com.luancta.gerenciador.estacionamento.web.dto.request.WebhookRequest
import com.luancta.gerenciador.estacionamento.web.dto.response.WebhookResponse
import com.luancta.gerenciador.estacionamento.web.enum.WebhookEventType
import org.springframework.stereotype.Service
@Service
class WebhookApplicationService(
    private val processWebhookPort: ProcessWebhookPort,
) {
    fun processWebhook(request: WebhookRequest): WebhookResponse {
        val result = processWebhookPort.execute(
            ProcessWebhookCommand(
                event = request.eventType.toApplicationEvent(),
                licensePlate = request.licensePlate,
                sectorId = request.sectorId,
                sectorName = request.sector,
                entryTime = request.entryTime,
                exitTime = request.exitTime,
                lat = request.lat,
                lng = request.lng,
            ),
        )
        return WebhookResponse(
            event = result.event.toWebEventType(),
            stayId = result.stayId,
            appliedRate = result.appliedRate,
            finalAmount = result.finalAmount,
            message = result.message,
        )
    }
    private fun WebhookEventType.toApplicationEvent(): WebhookEvent = when (this) {
        WebhookEventType.ENTRY -> WebhookEvent.ENTRY
        WebhookEventType.PARKED -> WebhookEvent.PARKED
        WebhookEventType.EXIT -> WebhookEvent.EXIT
    }
    private fun WebhookEvent.toWebEventType(): WebhookEventType = when (this) {
        WebhookEvent.ENTRY -> WebhookEventType.ENTRY
        WebhookEvent.PARKED -> WebhookEventType.PARKED
        WebhookEvent.EXIT -> WebhookEventType.EXIT
    }
}
