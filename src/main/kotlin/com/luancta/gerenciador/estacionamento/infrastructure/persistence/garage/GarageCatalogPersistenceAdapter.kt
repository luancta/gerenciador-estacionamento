package com.luancta.gerenciador.estacionamento.infrastructure.persistence.garage

import com.luancta.gerenciador.estacionamento.application.port.out.garage.GarageCatalogGateway
import com.luancta.gerenciador.estacionamento.domain.entity.Sector
import com.luancta.gerenciador.estacionamento.domain.entity.Spot
import com.luancta.gerenciador.estacionamento.domain.repository.SectorRepository
import com.luancta.gerenciador.estacionamento.domain.repository.SpotRepository
import org.springframework.stereotype.Component
import java.math.BigDecimal

@Component
class GarageCatalogPersistenceAdapter(
    private val sectorRepository: SectorRepository,
    private val spotRepository: SpotRepository,
) : GarageCatalogGateway {

    override fun findSectorByName(name: String): Sector? = sectorRepository.findByName(name)

    override fun saveSector(sector: Sector): Sector = sectorRepository.save(sector)

    override fun findSpotBySectorAndCoordinates(sectorId: Long, lat: BigDecimal, lng: BigDecimal): Spot? =
        spotRepository.findBySectorIdAndLatAndLng(sectorId, lat, lng)

    override fun saveSpot(spot: Spot): Spot = spotRepository.save(spot)
}
