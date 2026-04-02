package com.luancta.gerenciador.estacionamento.application.model.revenue

import java.time.LocalDate

data class CalculateRevenueQuery(
    val date: LocalDate,
    val sector: String,
)
