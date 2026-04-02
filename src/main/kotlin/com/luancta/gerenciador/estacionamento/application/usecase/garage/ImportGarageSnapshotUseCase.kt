package com.luancta.gerenciador.estacionamento.application.usecase.garage

import com.luancta.gerenciador.estacionamento.application.model.garage.GarageSnapshotModel
import com.luancta.gerenciador.estacionamento.application.port.out.garage.GarageCatalogGateway
import com.luancta.gerenciador.estacionamento.domain.entity.Sector
import com.luancta.gerenciador.estacionamento.domain.entity.Spot
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ImportGarageSnapshotUseCase(
    private val garageCatalogGateway: GarageCatalogGateway,
) {

    @Transactional
    fun execute(snapshot: GarageSnapshotModel): ImportGarageSnapshotResult {
        var createdSectors = 0
        var createdSpots = 0

        snapshot.sectors.forEach { sectorModel ->
            val sector = garageCatalogGateway.findSectorByName(sectorModel.name)
                ?.apply {
                    basePrice = sectorModel.basePrice
                    maxCapacity = sectorModel.maxCapacity
                    openHour = sectorModel.openHour
                    closeHour = sectorModel.closeHour
                    durationLimitMinutes = sectorModel.durationLimitMinutes
                }
                ?: Sector(
                    name = sectorModel.name,
                    basePrice = sectorModel.basePrice,
                    maxCapacity = sectorModel.maxCapacity,
                    openHour = sectorModel.openHour,
                    closeHour = sectorModel.closeHour,
                    durationLimitMinutes = sectorModel.durationLimitMinutes,
                ).also {
                    createdSectors++
                }

            val persistedSector = garageCatalogGateway.saveSector(sector)

            sectorModel.spots.forEach { spotModel ->
                val existingSpot = garageCatalogGateway.findSpotBySectorAndCoordinates(
                    sectorId = requireNotNull(persistedSector.id),
                    lat = spotModel.lat,
                    lng = spotModel.lng,
                )
                if (existingSpot == null) {
                    createdSpots++
                    garageCatalogGateway.saveSpot(
                        Spot(
                            sector = persistedSector,
                            lat = spotModel.lat,
                            lng = spotModel.lng,
                        ),
                    )
                }
            }
        }

        return ImportGarageSnapshotResult(createdSectors, createdSpots)
    }
}

data class ImportGarageSnapshotResult(
    val createdSectors: Int,
    val createdSpots: Int,
)
