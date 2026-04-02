package com.luancta.gerenciador.estacionamento.application.port.`in`.revenue

import com.luancta.gerenciador.estacionamento.application.model.revenue.CalculateRevenueQuery
import com.luancta.gerenciador.estacionamento.application.model.revenue.CalculateRevenueResult

interface CalculateRevenuePort {
    fun execute(query: CalculateRevenueQuery): CalculateRevenueResult
}
