package com.luancta.gerenciador.estacionamento.application.port.out.garage

import com.luancta.gerenciador.estacionamento.domain.entity.Sector
import com.luancta.gerenciador.estacionamento.domain.entity.Spot
import java.math.BigDecimal

interface GarageCatalogGateway {
    fun findSectorByName(name: String): Sector?

    fun saveSector(sector: Sector): Sector

    fun findSpotBySectorAndCoordinates(sectorId: Long, lat: BigDecimal, lng: BigDecimal): Spot?

    fun saveSpot(spot: Spot): Spot
}
