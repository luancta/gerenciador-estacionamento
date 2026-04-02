package com.luancta.gerenciador.estacionamento.web.service

import com.luancta.gerenciador.estacionamento.application.model.garage.GarageSectorModel
import com.luancta.gerenciador.estacionamento.application.model.garage.GarageSnapshotModel
import com.luancta.gerenciador.estacionamento.application.model.garage.GarageSpotModel
import com.luancta.gerenciador.estacionamento.application.port.out.garage.FetchGarageSnapshotPort
import com.luancta.gerenciador.estacionamento.domain.entity.ParkingStay
import com.luancta.gerenciador.estacionamento.domain.entity.Sector
import com.luancta.gerenciador.estacionamento.domain.entity.Spot
import com.luancta.gerenciador.estacionamento.domain.exception.GarageClosedException
import com.luancta.gerenciador.estacionamento.domain.exception.SpotAlreadyOccupiedException
import com.luancta.gerenciador.estacionamento.domain.repository.ParkingStayRepository
import com.luancta.gerenciador.estacionamento.domain.repository.SectorRepository
import com.luancta.gerenciador.estacionamento.domain.repository.SpotRepository
import com.luancta.gerenciador.estacionamento.web.dto.request.WebhookRequest
import com.luancta.gerenciador.estacionamento.web.enum.WebhookEventType
import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.LocalTime

@SpringBootTest
@Transactional
@Import(WebhookControllerTest.TestConfig::class)
class WebhookControllerTest {
    @Autowired
    private lateinit var webhookApplicationService: WebhookApplicationService

    @Autowired
    private lateinit var sectorRepository: SectorRepository

    @Autowired
    private lateinit var spotRepository: SpotRepository

    @Autowired
    private lateinit var parkingStayRepository: ParkingStayRepository

    @Autowired
    private lateinit var fetchGarageSnapshotPortStub: StubFetchGarageSnapshotPort

    @PersistenceContext
    private lateinit var entityManager: EntityManager

    private lateinit var sector: Sector

    @BeforeEach
    fun prepararCenario() {
        parkingStayRepository.deleteAll()
        spotRepository.deleteAll()
        sectorRepository.deleteAll()
        sector = sectorRepository.save(
            Sector(
                name = "A",
                basePrice = BigDecimal("10.00"),
                maxCapacity = 100,
                openHour = LocalTime.of(8, 0),
                closeHour = LocalTime.of(22, 0),
                durationLimitMinutes = 1440,
            ),
        )
        spotRepository.save(
            Spot(
                sector = sector,
                lat = BigDecimal("-23.561000"),
                lng = BigDecimal("-46.655000"),
            ),
        )
        fetchGarageSnapshotPortStub.snapshot = GarageSnapshotModel(sectors = emptyList())
    }

    @Test
    fun `deve processar o fluxo ENTRY PARKED e EXIT`() {
        val entryAt = LocalDateTime.of(2026, 3, 28, 10, 0)
        val exitAt = LocalDateTime.of(2026, 3, 28, 11, 31)
        val entryResponse = webhookApplicationService.processWebhook(
            WebhookRequest(
                eventType = WebhookEventType.ENTRY,
                licensePlate = "abc1234",
                sectorId = sector.id,
                entryTime = entryAt,
            ),
        )
        assertEquals(WebhookEventType.ENTRY, entryResponse.event)
        assertNull(entryResponse.appliedRate)

        val parkedResponse = webhookApplicationService.processWebhook(
            WebhookRequest(
                eventType = WebhookEventType.PARKED,
                licensePlate = "ABC1234",
                lat = BigDecimal("-23.561000"),
                lng = BigDecimal("-46.655000"),
            ),
        )
        assertEquals(WebhookEventType.PARKED, parkedResponse.event)
        assertEquals(BigDecimal("9.00"), parkedResponse.appliedRate)
        val exitResponse = webhookApplicationService.processWebhook(
            WebhookRequest(
                eventType = WebhookEventType.EXIT,
                licensePlate = "ABC1234",
                exitTime = exitAt,
            ),
        )
        assertEquals(WebhookEventType.EXIT, exitResponse.event)
        assertEquals(BigDecimal("18.00"), exitResponse.finalAmount)

        entityManager.flush()
        entityManager.clear()

        val persistedStay = parkingStayRepository.findById(requireNotNull(exitResponse.stayId)).orElseThrow()
        val persistedSpot = spotRepository.findById(requireNotNull(persistedStay.spot?.id)).orElseThrow()

        assertEquals(BigDecimal("18.00"), persistedStay.finalAmount)
        assertEquals(exitAt, persistedStay.exitAt)
        assertFalse(persistedSpot.occupied)
    }

    @Test
    fun `deve rejeitar ENTRY fora do horario de funcionamento`() {
        assertThrows(GarageClosedException::class.java) {
            webhookApplicationService.processWebhook(
                WebhookRequest(
                    eventType = WebhookEventType.ENTRY,
                    licensePlate = "NIGHT01",
                    sector = sector.name,
                    entryTime = LocalDateTime.of(2026, 3, 28, 22, 0),
                ),
            )
        }
    }

    @Test
    fun `deve cobrar taxa de pernoite e faturar apenas horas operacionais entre dias`() {
        val entryAt = LocalDateTime.of(2026, 3, 28, 21, 0)
        val exitAt = LocalDateTime.of(2026, 3, 29, 9, 1)

        val entryResponse = webhookApplicationService.processWebhook(
            WebhookRequest(
                eventType = WebhookEventType.ENTRY,
                licensePlate = "OVR0001",
                entryTime = entryAt,
            ),
        )
        assertEquals(WebhookEventType.ENTRY, entryResponse.event)

        val parkedResponse = webhookApplicationService.processWebhook(
            WebhookRequest(
                eventType = WebhookEventType.PARKED,
                licensePlate = "OVR0001",
                lat = BigDecimal("-23.561000"),
                lng = BigDecimal("-46.655000"),
            ),
        )
        assertEquals(BigDecimal("9.00"), parkedResponse.appliedRate)

        val exitResponse = webhookApplicationService.processWebhook(
            WebhookRequest(
                eventType = WebhookEventType.EXIT,
                licensePlate = "OVR0001",
                exitTime = exitAt,
            ),
        )

        assertEquals(WebhookEventType.EXIT, exitResponse.event)
        assertEquals(BigDecimal("107.00"), exitResponse.finalAmount)
    }

    @Test
    fun `deve cobrar multa de excedencia mais total de horas quando o limite de duracao for ultrapassado`() {
        sector.durationLimitMinutes = 60
        sectorRepository.saveAndFlush(sector)

        val entryAt = LocalDateTime.of(2026, 3, 28, 10, 0)
        val exitAt = LocalDateTime.of(2026, 3, 28, 11, 1)

        webhookApplicationService.processWebhook(
            WebhookRequest(
                eventType = WebhookEventType.ENTRY,
                licensePlate = "LIMIT001",
                sectorId = sector.id,
                entryTime = entryAt,
            ),
        )

        webhookApplicationService.processWebhook(
            WebhookRequest(
                eventType = WebhookEventType.PARKED,
                licensePlate = "LIMIT001",
                lat = BigDecimal("-23.561000"),
                lng = BigDecimal("-46.655000"),
            ),
        )

        val exitResponse = webhookApplicationService.processWebhook(
            WebhookRequest(
                eventType = WebhookEventType.EXIT,
                licensePlate = "LIMIT001",
                exitTime = exitAt,
            ),
        )

        assertEquals(WebhookEventType.EXIT, exitResponse.event)
        assertEquals(BigDecimal("116.00"), exitResponse.finalAmount)
    }

    @Test
    fun `deve rejeitar ocupar uma vaga ja ocupada`() {
        webhookApplicationService.processWebhook(
            WebhookRequest(
                eventType = WebhookEventType.ENTRY,
                licensePlate = "AAA0001",
                sectorId = sector.id,
                entryTime = LocalDateTime.of(2026, 3, 28, 10, 0),
            ),
        )
        webhookApplicationService.processWebhook(
            WebhookRequest(
                eventType = WebhookEventType.ENTRY,
                licensePlate = "BBB0002",
                sectorId = sector.id,
                entryTime = LocalDateTime.of(2026, 3, 28, 10, 5),
            ),
        )
        webhookApplicationService.processWebhook(
            WebhookRequest(
                eventType = WebhookEventType.PARKED,
                licensePlate = "AAA0001",
                lat = BigDecimal("-23.561000"),
                lng = BigDecimal("-46.655000"),
            ),
        )
        assertThrows(SpotAlreadyOccupiedException::class.java) {
            webhookApplicationService.processWebhook(
                WebhookRequest(
                    eventType = WebhookEventType.PARKED,
                    licensePlate = "BBB0002",
                    lat = BigDecimal("-23.561000"),
                    lng = BigDecimal("-46.655000"),
                ),
            )
        }
    }

    @Test
    fun `deve ignorar EXIT quando a placa nao tiver estadia ativa`() {
        val response = webhookApplicationService.processWebhook(
            WebhookRequest(
                eventType = WebhookEventType.EXIT,
                licensePlate = "TEST001",
                exitTime = LocalDateTime.of(2025, 1, 1, 10, 25),
            ),
        )
        assertEquals(WebhookEventType.EXIT, response.event)
        assertNull(response.stayId)
        assertNull(response.finalAmount)
    }

    @Test
    fun `deve manter a vaga ocupada localmente quando o simulador informar que ela esta livre`() {
        val occupiedSpot = spotRepository.findAllByLatAndLng(
            BigDecimal("-23.561000"),
            BigDecimal("-46.655000"),
        ).first()
        parkingStayRepository.save(
            ParkingStay(
                plate = "KEEP0001",
                entryAt = LocalDateTime.now().minusMinutes(20),
                sector = sector,
                spot = occupiedSpot,
                hourlyRateAtEntry = BigDecimal("10.00"),
            ),
        )
        occupiedSpot.occupied = true
        spotRepository.saveAndFlush(occupiedSpot)
        fetchGarageSnapshotPortStub.snapshot = GarageSnapshotModel(
            sectors = listOf(
                GarageSectorModel(
                    name = sector.name,
                    basePrice = sector.basePrice,
                    maxCapacity = sector.maxCapacity,
                    openHour = sector.openHour,
                    closeHour = sector.closeHour,
                    durationLimitMinutes = sector.durationLimitMinutes,
                    spots = listOf(
                        GarageSpotModel(
                            lat = BigDecimal("-23.561000"),
                            lng = BigDecimal("-46.655000"),
                            occupied = false,
                        ),
                    ),
                ),
            ),
        )
        webhookApplicationService.processWebhook(
            WebhookRequest(
                eventType = WebhookEventType.ENTRY,
                licensePlate = "TRY0002",
                sectorId = sector.id,
                entryTime = LocalDateTime.of(2026, 3, 28, 10, 0),
            ),
        )
        assertThrows(SpotAlreadyOccupiedException::class.java) {
            webhookApplicationService.processWebhook(
                WebhookRequest(
                    eventType = WebhookEventType.PARKED,
                    licensePlate = "TRY0002",
                    lat = BigDecimal("-23.561000"),
                    lng = BigDecimal("-46.655000"),
                ),
            )
        }
    }

    class StubFetchGarageSnapshotPort : FetchGarageSnapshotPort {
        @Volatile
        var snapshot: GarageSnapshotModel = GarageSnapshotModel(sectors = emptyList())

        override fun fetchSnapshot(): GarageSnapshotModel = snapshot
    }

    @TestConfiguration
    class TestConfig {
        @Bean
        @Primary
        fun fetchGarageSnapshotPort(): StubFetchGarageSnapshotPort = StubFetchGarageSnapshotPort()
    }
}
