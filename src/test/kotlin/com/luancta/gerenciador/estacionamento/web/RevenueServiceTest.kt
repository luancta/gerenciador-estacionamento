package com.luancta.gerenciador.estacionamento.web.service

import com.luancta.gerenciador.estacionamento.domain.entity.ParkingStay
import com.luancta.gerenciador.estacionamento.domain.entity.Sector
import com.luancta.gerenciador.estacionamento.domain.repository.ParkingStayRepository
import com.luancta.gerenciador.estacionamento.domain.repository.SectorRepository
import com.luancta.gerenciador.estacionamento.web.dto.request.RevenueRequest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@SpringBootTest
@Transactional
class RevenueServiceTest {
    @Autowired
    private lateinit var revenueService: RevenueService

    @Autowired
    private lateinit var sectorRepository: SectorRepository

    @Autowired
    private lateinit var parkingStayRepository: ParkingStayRepository

    @Test
    fun `deve somar o revenue finalizado por dia e setor`() {
        val alpha = sectorRepository.save(
            Sector(
                name = "ALPHA",
                basePrice = BigDecimal("10.00"),
                maxCapacity = 100,
            ),
        )
        val beta = sectorRepository.save(
            Sector(
                name = "BETA",
                basePrice = BigDecimal("12.00"),
                maxCapacity = 80,
            ),
        )
        val targetDate = LocalDate.of(2026, 3, 28)
        parkingStayRepository.save(
            ParkingStay(
                plate = "AAA0001",
                entryAt = LocalDateTime.of(2026, 3, 28, 8, 0),
                exitAt = LocalDateTime.of(2026, 3, 28, 10, 0),
                sector = alpha,
                hourlyRateAtEntry = BigDecimal("10.00"),
                finalAmount = BigDecimal("15.50"),
            ),
        )
        parkingStayRepository.save(
            ParkingStay(
                plate = "AAA0002",
                entryAt = LocalDateTime.of(2026, 3, 28, 12, 0),
                exitAt = LocalDateTime.of(2026, 3, 28, 13, 0),
                sector = alpha,
                hourlyRateAtEntry = BigDecimal("10.00"),
                finalAmount = BigDecimal("20.00"),
            ),
        )
        parkingStayRepository.save(
            ParkingStay(
                plate = "AAA0003",
                entryAt = LocalDateTime.of(2026, 3, 27, 22, 0),
                exitAt = LocalDateTime.of(2026, 3, 27, 23, 0),
                sector = alpha,
                hourlyRateAtEntry = BigDecimal("10.00"),
                finalAmount = BigDecimal("50.00"),
            ),
        )
        parkingStayRepository.save(
            ParkingStay(
                plate = "BBB0001",
                entryAt = LocalDateTime.of(2026, 3, 28, 9, 0),
                exitAt = LocalDateTime.of(2026, 3, 28, 11, 0),
                sector = beta,
                hourlyRateAtEntry = BigDecimal("12.00"),
                finalAmount = BigDecimal("30.00"),
            ),
        )
        parkingStayRepository.save(
            ParkingStay(
                plate = "AAA0004",
                entryAt = LocalDateTime.of(2026, 3, 28, 15, 0),
                sector = alpha,
                hourlyRateAtEntry = BigDecimal("10.00"),
            ),
        )
        val response = revenueService.calculateRevenue(
            RevenueRequest(
                date = targetDate,
                sector = "ALPHA",
            ),
        )
        assertEquals(35.5, response.amount)
        assertEquals("BRL", response.currency)
    }
}
