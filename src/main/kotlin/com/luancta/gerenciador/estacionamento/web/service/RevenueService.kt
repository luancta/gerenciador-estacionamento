package com.luancta.gerenciador.estacionamento.web.service

import com.luancta.gerenciador.estacionamento.application.model.revenue.CalculateRevenueQuery
import com.luancta.gerenciador.estacionamento.application.port.`in`.revenue.CalculateRevenuePort
import com.luancta.gerenciador.estacionamento.web.dto.request.RevenueRequest
import com.luancta.gerenciador.estacionamento.web.dto.response.RevenueResponse
import org.springframework.stereotype.Service
@Service
class RevenueService(
    private val calculateRevenuePort: CalculateRevenuePort,
) {
    fun calculateRevenue(request: RevenueRequest): RevenueResponse {
        val result = calculateRevenuePort.execute(
            CalculateRevenueQuery(
                date = request.date,
                sector = request.sector,
            ),
        )
        return RevenueResponse(
            amount = result.amount,
            currency = result.currency,
            timestamp = result.timestamp,
        )
    }
}
