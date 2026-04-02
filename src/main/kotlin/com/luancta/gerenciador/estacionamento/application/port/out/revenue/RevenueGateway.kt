package com.luancta.gerenciador.estacionamento.application.port.out.revenue

import java.math.BigDecimal
import java.time.LocalDateTime

interface RevenueGateway {
    fun sumRevenueBySectorAndDateRange(sector: String, startAt: LocalDateTime, endAt: LocalDateTime): BigDecimal
}
