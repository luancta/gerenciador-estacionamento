package com.luancta.gerenciador.estacionamento.application.usecase.garage

import com.luancta.gerenciador.estacionamento.application.model.garage.GarageSectorModel
import com.luancta.gerenciador.estacionamento.application.model.garage.GarageSnapshotModel
import com.luancta.gerenciador.estacionamento.application.model.garage.GarageSpotModel
import com.luancta.gerenciador.estacionamento.application.port.out.garage.FetchGarageSnapshotPort
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import java.math.BigDecimal
import java.time.LocalTime

class BootstrapGarageOnStartupUseCaseTest {

    @Test
    fun `deve buscar snapshot e delegar importacao`() {
        val fetchPort = mock(FetchGarageSnapshotPort::class.java)
        val importUseCase = mock(ImportGarageSnapshotUseCase::class.java)
        val snapshot = GarageSnapshotModel(
            sectors = listOf(
                GarageSectorModel(
                    name = "A",
                    basePrice = BigDecimal("10.00"),
                    maxCapacity = 100,
                    openHour = LocalTime.of(0, 0),
                    closeHour = LocalTime.of(23, 59),
                    durationLimitMinutes = 1440,
                    spots = listOf(
                        GarageSpotModel(lat = BigDecimal("-23.561684"), lng = BigDecimal("-46.655981")),
                    ),
                ),
            ),
        )
        val expected = ImportGarageSnapshotResult(createdSectors = 1, createdSpots = 1)
        `when`(fetchPort.fetchSnapshot()).thenReturn(snapshot)
        `when`(importUseCase.execute(snapshot)).thenReturn(expected)
        val useCase = BootstrapGarageOnStartupUseCase(fetchPort, importUseCase)
        val result = useCase.execute()
        verify(fetchPort).fetchSnapshot()
        verify(importUseCase).execute(snapshot)
        assertEquals(1, result.createdSectors)
        assertEquals(1, result.createdSpots)
    }
}
