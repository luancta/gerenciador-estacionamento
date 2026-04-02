package com.luancta.gerenciador.estacionamento.application.model.webhook

import java.math.BigDecimal

data class ProcessWebhookResult(
    val event: WebhookEvent,
    val stayId: Long? = null,
    val appliedRate: BigDecimal? = null,
    val finalAmount: BigDecimal? = null,
    val message: String,
)
