package com.luancta.gerenciador.estacionamento.web.service

import com.luancta.gerenciador.estacionamento.application.model.revenue.CalculateRevenueQuery
import com.luancta.gerenciador.estacionamento.application.model.revenue.CalculateRevenueResult
import com.luancta.gerenciador.estacionamento.application.port.`in`.revenue.CalculateRevenuePort
import com.luancta.gerenciador.estacionamento.web.dto.request.RevenueRequest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import java.time.Instant
import java.time.LocalDate

class RevenueServiceMappingTest {
    private lateinit var calculateRevenuePort: CalculateRevenuePort

    private lateinit var service: RevenueService

    @BeforeEach
    fun prepararCenario() {
        calculateRevenuePort = mock(CalculateRevenuePort::class.java)
        service = RevenueService(calculateRevenuePort)
    }

    @Test
    fun `deve mapear RevenueRequest com data e setor para CalculateRevenueQuery`() {
        val date = LocalDate.of(2025, 1, 1)
        val fixedInstant = Instant.parse("2025-01-01T12:00:00Z")
        val expectedQuery = CalculateRevenueQuery(date = date, sector = "ALPHA")
        `when`(calculateRevenuePort.execute(expectedQuery)).thenReturn(
            CalculateRevenueResult(amount = 35.5, currency = "BRL", timestamp = fixedInstant),
        )
        service.calculateRevenue(RevenueRequest(date = date, sector = "ALPHA"))
        verify(calculateRevenuePort).execute(expectedQuery)
    }

    @Test
    fun `deve mapear CalculateRevenueResult com amount currency e timestamp para RevenueResponse`() {
        val fixedInstant = Instant.parse("2026-03-28T22:10:00Z")
        val query = CalculateRevenueQuery(date = LocalDate.of(2026, 3, 28), sector = "ALPHA")
        `when`(calculateRevenuePort.execute(query)).thenReturn(
            CalculateRevenueResult(amount = 35.5, currency = "BRL", timestamp = fixedInstant),
        )
        val response = service.calculateRevenue(
            RevenueRequest(date = LocalDate.of(2026, 3, 28), sector = "ALPHA"),
        )
        assertEquals(35.5, response.amount)
        assertEquals("BRL", response.currency)
        assertEquals(fixedInstant, response.timestamp)
    }

    @Test
    fun `deve mapear resultado de revenue zerado para a resposta`() {
        val date = LocalDate.of(2025, 1, 2)
        val query = CalculateRevenueQuery(date = date, sector = "A")
        `when`(calculateRevenuePort.execute(query)).thenReturn(
            CalculateRevenueResult(amount = 0.0, currency = "BRL", timestamp = Instant.now()),
        )
        val response = service.calculateRevenue(RevenueRequest(date = date, sector = "A"))
        assertEquals(0.0, response.amount)
        assertEquals("BRL", response.currency)
    }
}
