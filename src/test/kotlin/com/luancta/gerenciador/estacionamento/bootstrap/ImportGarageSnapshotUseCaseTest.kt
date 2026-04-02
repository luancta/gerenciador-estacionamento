package com.luancta.gerenciador.estacionamento.bootstrap

import com.luancta.gerenciador.estacionamento.application.model.garage.GarageSectorModel
import com.luancta.gerenciador.estacionamento.application.model.garage.GarageSnapshotModel
import com.luancta.gerenciador.estacionamento.application.model.garage.GarageSpotModel
import com.luancta.gerenciador.estacionamento.application.usecase.garage.ImportGarageSnapshotUseCase
import com.luancta.gerenciador.estacionamento.domain.repository.ParkingStayRepository
import com.luancta.gerenciador.estacionamento.domain.repository.SectorRepository
import com.luancta.gerenciador.estacionamento.domain.repository.SpotRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalTime

@SpringBootTest
@Transactional
class ImportGarageSnapshotUseCaseTest {

    @Autowired
    private lateinit var importGarageSnapshotUseCase: ImportGarageSnapshotUseCase

    @Autowired
    private lateinit var sectorRepository: SectorRepository

    @Autowired
    private lateinit var spotRepository: SpotRepository

    @Autowired
    private lateinit var parkingStayRepository: ParkingStayRepository

    @BeforeEach
    fun prepararCenario() {
        parkingStayRepository.deleteAll()
        spotRepository.deleteAll()
        sectorRepository.deleteAll()
    }

    @Test
    fun `deve criar setores e vagas apenas quando ausentes`() {
        val snapshot = GarageSnapshotModel(
            sectors = listOf(
                GarageSectorModel(
                    name = "A",
                    basePrice = BigDecimal("12.50"),
                    maxCapacity = 120,
                    openHour = LocalTime.of(6, 0),
                    closeHour = LocalTime.of(22, 0),
                    durationLimitMinutes = 1440,
                    spots = listOf(
                        GarageSpotModel(lat = BigDecimal("-23.561000"), lng = BigDecimal("-46.655000")),
                        GarageSpotModel(lat = BigDecimal("-23.562000"), lng = BigDecimal("-46.656000")),
                    ),
                ),
            ),
        )
        val firstImport = importGarageSnapshotUseCase.execute(snapshot)
        val secondImport = importGarageSnapshotUseCase.execute(snapshot)
        assertEquals(1, firstImport.createdSectors)
        assertEquals(2, firstImport.createdSpots)
        assertEquals(0, secondImport.createdSectors)
        assertEquals(0, secondImport.createdSpots)
        assertEquals(1, sectorRepository.count())
        assertEquals(2, spotRepository.count())
        val sector = requireNotNull(sectorRepository.findByName("A"))
        assertEquals(LocalTime.of(6, 0), sector.openHour)
        assertEquals(LocalTime.of(22, 0), sector.closeHour)
        assertEquals(1440, sector.durationLimitMinutes)
    }

    @Test
    fun `deve tratar multiplos setores de forma independente`() {
        val snapshot = GarageSnapshotModel(
            sectors = listOf(
                GarageSectorModel(
                    name = "A",
                    basePrice = BigDecimal("10.00"),
                    maxCapacity = 50,
                    openHour = LocalTime.of(8, 0),
                    closeHour = LocalTime.of(20, 0),
                    durationLimitMinutes = 720,
                    spots = listOf(
                        GarageSpotModel(lat = BigDecimal("-23.561000"), lng = BigDecimal("-46.655000")),
                    ),
                ),
                GarageSectorModel(
                    name = "B",
                    basePrice = BigDecimal("15.00"),
                    maxCapacity = 80,
                    openHour = LocalTime.of(0, 0),
                    closeHour = LocalTime.of(23, 59),
                    durationLimitMinutes = 1440,
                    spots = listOf(
                        GarageSpotModel(lat = BigDecimal("-23.571000"), lng = BigDecimal("-46.665000")),
                        GarageSpotModel(lat = BigDecimal("-23.572000"), lng = BigDecimal("-46.666000")),
                    ),
                ),
            ),
        )
        val result = importGarageSnapshotUseCase.execute(snapshot)
        assertEquals(2, result.createdSectors)
        assertEquals(3, result.createdSpots)
        assertEquals(2, sectorRepository.count())
        assertEquals(3, spotRepository.count())
    }
}
