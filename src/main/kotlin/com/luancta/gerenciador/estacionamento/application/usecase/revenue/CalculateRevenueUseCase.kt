package com.luancta.gerenciador.estacionamento.application.usecase.revenue

import com.luancta.gerenciador.estacionamento.application.model.revenue.CalculateRevenueQuery
import com.luancta.gerenciador.estacionamento.application.model.revenue.CalculateRevenueResult
import com.luancta.gerenciador.estacionamento.application.port.`in`.revenue.CalculateRevenuePort
import com.luancta.gerenciador.estacionamento.application.port.out.revenue.RevenueGateway
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class CalculateRevenueUseCase(
    private val revenueGateway: RevenueGateway,
) : CalculateRevenuePort {

    @Transactional(readOnly = true)
    override fun execute(query: CalculateRevenueQuery): CalculateRevenueResult {
        val startAt = query.date.atStartOfDay()
        val endAt = query.date.plusDays(1).atStartOfDay()
        val amount = revenueGateway.sumRevenueBySectorAndDateRange(
            sector = query.sector.trim(),
            startAt = startAt,
            endAt = endAt,
        )

        return CalculateRevenueResult(
            amount = amount.toDouble(),
            currency = "BRL",
            timestamp = Instant.now(),
        )
    }
}
