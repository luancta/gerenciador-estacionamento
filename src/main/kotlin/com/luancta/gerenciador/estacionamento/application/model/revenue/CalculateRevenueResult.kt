package com.luancta.gerenciador.estacionamento.application.model.revenue

import java.time.Instant

data class CalculateRevenueResult(
    val amount: Double,
    val currency: String,
    val timestamp: Instant,
)
