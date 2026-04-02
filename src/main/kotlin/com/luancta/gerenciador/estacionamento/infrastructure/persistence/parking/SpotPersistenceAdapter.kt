package com.luancta.gerenciador.estacionamento.infrastructure.persistence.parking

import com.luancta.gerenciador.estacionamento.application.port.out.parking.SpotGateway
import com.luancta.gerenciador.estacionamento.domain.entity.Spot
import com.luancta.gerenciador.estacionamento.domain.repository.SpotRepository
import org.springframework.stereotype.Component
import java.math.BigDecimal

@Component
class SpotPersistenceAdapter(
    private val spotRepository: SpotRepository,
) : SpotGateway {

    override fun findAllByLatAndLng(lat: BigDecimal, lng: BigDecimal): List<Spot> =
        spotRepository.findAllByLatAndLng(lat, lng)

    override fun findBySectorNameAndLatAndLng(sectorName: String, lat: BigDecimal, lng: BigDecimal): Spot? =
        spotRepository.findBySectorNameAndLatAndLng(sectorName, lat, lng)

    override fun save(spot: Spot): Spot = spotRepository.save(spot)

    override fun saveAndFlush(spot: Spot): Spot = spotRepository.saveAndFlush(spot)
}
