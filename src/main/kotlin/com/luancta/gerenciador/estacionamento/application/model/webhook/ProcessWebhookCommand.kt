package com.luancta.gerenciador.estacionamento.application.model.webhook

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDateTime

enum class WebhookEvent {
    ENTRY,
    PARKED,
    EXIT,
}

data class ProcessWebhookCommand(
    val event: WebhookEvent,
    val licensePlate: String,
    val sectorId: Long? = null,
    val sectorName: String? = null,
    val entryTime: LocalDateTime? = null,
    val exitTime: LocalDateTime? = null,
    val lat: BigDecimal? = null,
    val lng: BigDecimal? = null,
)
