package com.luancta.gerenciador.estacionamento.web.controller

import com.luancta.gerenciador.estacionamento.application.port.out.revenue.RevenueGateway
import com.luancta.gerenciador.estacionamento.application.usecase.revenue.CalculateRevenueUseCase
import com.luancta.gerenciador.estacionamento.web.advice.ApiExceptionHandler
import com.luancta.gerenciador.estacionamento.web.service.RevenueService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import java.math.BigDecimal
import java.time.LocalDate

class RevenueControllerMockMvcTest {
    private lateinit var mockMvc: MockMvc

    private lateinit var revenueGateway: RevenueGateway

    @BeforeEach
    fun prepararCenario() {
        revenueGateway = mock(RevenueGateway::class.java)
        val calculateRevenueUseCase = CalculateRevenueUseCase(revenueGateway)
        val revenueService = RevenueService(calculateRevenueUseCase)
        val revenueController = RevenueController(revenueService)
        mockMvc = MockMvcBuilders
            .standaloneSetup(revenueController)
            .setControllerAdvice(ApiExceptionHandler())
            .build()
    }

    @Test
    fun `deve retornar amount 30_00 e BRL para o setor A em 2025-01-01`() {
        val date = LocalDate.of(2025, 1, 1)
        val startAt = date.atStartOfDay()
        val endAt = date.plusDays(1).atStartOfDay()
        `when`(
            revenueGateway.sumRevenueBySectorAndDateRange(
                sector = "A",
                startAt = startAt,
                endAt = endAt,
            ),
        ).thenReturn(BigDecimal("30.00"))
        mockMvc.perform(
            get("/revenue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "date": "2025-01-01",
                      "sector": "A"
                    }
                    """.trimIndent(),
                ),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.amount").value(30.0))
            .andExpect(jsonPath("$.currency").value("BRL"))
    }

    @Test
    fun `deve retornar amount 0_00 quando nao houver registros para a data`() {
        val date = LocalDate.of(2025, 1, 2)
        val startAt = date.atStartOfDay()
        val endAt = date.plusDays(1).atStartOfDay()
        `when`(
            revenueGateway.sumRevenueBySectorAndDateRange(
                sector = "A",
                startAt = startAt,
                endAt = endAt,
            ),
        ).thenReturn(BigDecimal("0.00"))
        mockMvc.perform(
            get("/revenue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "date": "2025-01-02",
                      "sector": "A"
                    }
                    """.trimIndent(),
                ),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.amount").value(0.0))
            .andExpect(jsonPath("$.currency").value("BRL"))
    }
}
