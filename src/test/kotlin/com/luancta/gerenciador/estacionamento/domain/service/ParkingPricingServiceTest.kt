package com.luancta.gerenciador.estacionamento.domain.service

import com.luancta.gerenciador.estacionamento.domain.entity.ParkingStay
import com.luancta.gerenciador.estacionamento.domain.entity.Sector
import com.luancta.gerenciador.estacionamento.domain.exception.GarageClosedException
import com.luancta.gerenciador.estacionamento.domain.exception.SectorClosedException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.LocalTime

class ParkingPricingServiceTest {

    private val service = ParkingPricingService()

    @Test
    fun `calculateAppliedRate deve aplicar desconto de 10 por cento quando a ocupacao for menor que 25 por cento`() {
        val sector = Sector(name = "A", basePrice = BigDecimal("10.00"), maxCapacity = 100)

        val rate = service.calculateAppliedRate(sector, currentOccupancy = 24)

        assertEquals(BigDecimal("9.00"), rate)
    }

    @Test
    fun `calculateAppliedRate deve manter o preco base quando a ocupacao for ate 50 por cento`() {
        val sector = Sector(name = "A", basePrice = BigDecimal("10.00"), maxCapacity = 100)

        val rate = service.calculateAppliedRate(sector, currentOccupancy = 50)

        assertEquals(BigDecimal("10.00"), rate)
    }

    @Test
    fun `calculateAppliedRate deve aplicar acrescimo de 10 por cento quando a ocupacao for ate 75 por cento`() {
        val sector = Sector(name = "A", basePrice = BigDecimal("10.00"), maxCapacity = 100)

        val rate = service.calculateAppliedRate(sector, currentOccupancy = 75)

        assertEquals(BigDecimal("11.00"), rate)
    }

    @Test
    fun `calculateAppliedRate deve aplicar acrescimo de 25 por cento quando a ocupacao for menor que 100 por cento`() {
        val sector = Sector(name = "A", basePrice = BigDecimal("10.00"), maxCapacity = 100)

        val rate = service.calculateAppliedRate(sector, currentOccupancy = 99)

        assertEquals(BigDecimal("12.50"), rate)
    }

    @Test
    fun `calculateAppliedRate deve lancar excecao quando a ocupacao for 100 por cento`() {
        val sector = Sector(name = "A", basePrice = BigDecimal("10.00"), maxCapacity = 100)

        assertThrows(SectorClosedException::class.java) {
            service.calculateAppliedRate(sector, currentOccupancy = 100)
        }
    }

    @Test
    fun `calculateAppliedRate deve retornar 18 para ocupacao de 10 por cento com preco base 20`() {
        val sector = Sector(name = "B", basePrice = BigDecimal("20.00"), maxCapacity = 100)

        val rate = service.calculateAppliedRate(sector, currentOccupancy = 10)

        assertEquals(BigDecimal("18.00"), rate)
    }

    @Test
    fun `calculateAppliedRate deve retornar 20 para ocupacao de 40 por cento com preco base 20`() {
        val sector = Sector(name = "B", basePrice = BigDecimal("20.00"), maxCapacity = 100)

        val rate = service.calculateAppliedRate(sector, currentOccupancy = 40)

        assertEquals(BigDecimal("20.00"), rate)
    }

    @Test
    fun `calculateAppliedRate deve retornar 22 para ocupacao de 60 por cento com preco base 20`() {
        val sector = Sector(name = "B", basePrice = BigDecimal("20.00"), maxCapacity = 100)

        val rate = service.calculateAppliedRate(sector, currentOccupancy = 60)

        assertEquals(BigDecimal("22.00"), rate)
    }

    @Test
    fun `calculateAppliedRate deve retornar 25 para ocupacao de 90 por cento com preco base 20`() {
        val sector = Sector(name = "B", basePrice = BigDecimal("20.00"), maxCapacity = 100)

        val rate = service.calculateAppliedRate(sector, currentOccupancy = 90)

        assertEquals(BigDecimal("25.00"), rate)
    }

    @Test
    fun `calculateAppliedRate deve lancar excecao para ocupacao de 100 por cento com preco base 20`() {
        val sector = Sector(name = "B", basePrice = BigDecimal("20.00"), maxCapacity = 100)

        assertThrows(SectorClosedException::class.java) {
            service.calculateAppliedRate(sector, currentOccupancy = 100)
        }
    }

    @Test
    fun `calculateFinalAmount deve retornar zero para estadias de ate 30 minutos`() {
        val entryTime = LocalDateTime.of(2026, 3, 28, 10, 0)
        val stay = ParkingStay(
            plate = "ABC1234",
            entryAt = entryTime,
            sector = Sector(name = "A", basePrice = BigDecimal("10.00"), maxCapacity = 100),
            hourlyRateAtEntry = BigDecimal("10.00"),
        )

        val amount = service.calculateFinalAmount(stay, entryTime.plusMinutes(30))

        assertEquals(BigDecimal("0.00"), amount)
    }

    @Test
    fun `calculateFinalAmount deve cobrar uma hora cheia apos 30 minutos`() {
        val entryTime = LocalDateTime.of(2026, 3, 28, 10, 0)
        val stay = ParkingStay(
            plate = "ABC1234",
            entryAt = entryTime,
            sector = Sector(name = "A", basePrice = BigDecimal("10.00"), maxCapacity = 100),
            hourlyRateAtEntry = BigDecimal("10.00"),
        )

        val amount = service.calculateFinalAmount(stay, entryTime.plusMinutes(31))

        assertEquals(BigDecimal("10.00"), amount)
    }

    @Test
    fun `calculateFinalAmount deve cobrar uma hora para exatamente 60 minutos`() {
        val entryTime = LocalDateTime.of(2026, 3, 28, 10, 0)
        val stay = ParkingStay(
            plate = "ABC1234",
            entryAt = entryTime,
            sector = Sector(name = "A", basePrice = BigDecimal("10.00"), maxCapacity = 100),
            hourlyRateAtEntry = BigDecimal("10.00"),
        )

        val amount = service.calculateFinalAmount(stay, entryTime.plusMinutes(60))

        assertEquals(BigDecimal("10.00"), amount)
    }

    @Test
    fun `calculateFinalAmount deve cobrar duas horas para 61 minutos por arredondamento para cima`() {
        val entryTime = LocalDateTime.of(2026, 3, 28, 10, 0)
        val stay = ParkingStay(
            plate = "ABC1234",
            entryAt = entryTime,
            sector = Sector(name = "A", basePrice = BigDecimal("10.00"), maxCapacity = 100),
            hourlyRateAtEntry = BigDecimal("10.00"),
        )

        val amount = service.calculateFinalAmount(stay, entryTime.plusMinutes(61))

        assertEquals(BigDecimal("20.00"), amount)
    }

    @Test
    fun `calculateFinalAmount deve arredondar para cima horas iniciadas`() {
        val entryTime = LocalDateTime.of(2026, 3, 28, 10, 0)
        val stay = ParkingStay(
            plate = "ABC1234",
            entryAt = entryTime,
            sector = Sector(name = "A", basePrice = BigDecimal("10.00"), maxCapacity = 100),
            hourlyRateAtEntry = BigDecimal("10.00"),
        )

        val amount = service.calculateFinalAmount(stay, entryTime.plusMinutes(121))

        assertEquals(BigDecimal("30.00"), amount)
    }

    @Test
    fun `ensureEntryAllowed deve rejeitar entradas fora do horario de funcionamento`() {
        val entryTime = LocalDateTime.of(2026, 3, 28, 22, 0)
        val sector = setorEmOperacao()

        val exception = assertThrows(GarageClosedException::class.java) {
            service.ensureEntryAllowed(entryTime, sector)
        }

        assertEquals(
            "Garage is closed for sector A at 22:00. Operating hours are 08:00 to 22:00 UTC",
            exception.message,
        )
    }

    @Test
    fun `calculateFinalAmount deve adicionar taxa de pernoite e cobrar apenas minutos operacionais entre dias`() {
        val entryTime = LocalDateTime.of(2026, 3, 28, 21, 0)
        val stay = ParkingStay(
            plate = "ABC1234",
            entryAt = entryTime,
            sector = setorEmOperacao(),
            hourlyRateAtEntry = BigDecimal("10.00"),
        )

        val amount = service.calculateFinalAmount(stay, LocalDateTime.of(2026, 3, 29, 9, 1))

        assertEquals(BigDecimal("110.00"), amount)
    }

    @Test
    fun `calculateFinalAmount deve cobrar apenas taxa de pernoite quando os minutos operacionais ficarem dentro da janela gratis`() {
        val entryTime = LocalDateTime.of(2026, 3, 28, 21, 45)
        val stay = ParkingStay(
            plate = "ABC1234",
            entryAt = entryTime,
            sector = setorEmOperacao(),
            hourlyRateAtEntry = BigDecimal("10.00"),
        )

        val amount = service.calculateFinalAmount(stay, LocalDateTime.of(2026, 3, 29, 8, 15))

        assertEquals(BigDecimal("80.00"), amount)
    }

    @Test
    fun `calculateFinalAmount deve acumular uma taxa de pernoite por fechamento atravessado`() {
        val entryTime = LocalDateTime.of(2026, 3, 28, 21, 0)
        val stay = ParkingStay(
            plate = "ABC1234",
            entryAt = entryTime,
            sector = setorEmOperacao(),
            hourlyRateAtEntry = BigDecimal("10.00"),
        )

        val amount = service.calculateFinalAmount(stay, LocalDateTime.of(2026, 3, 30, 9, 1))

        assertEquals(BigDecimal("780.00"), amount)
    }

    private fun setorEmOperacao(): Sector = Sector(
        name = "A",
        basePrice = BigDecimal("10.00"),
        maxCapacity = 100,
        openHour = LocalTime.of(8, 0),
        closeHour = LocalTime.of(22, 0),
        durationLimitMinutes = 1440,
    )
}
