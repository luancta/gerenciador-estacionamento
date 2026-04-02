package com.luancta.gerenciador.estacionamento.application.port.out.parking

import com.luancta.gerenciador.estacionamento.domain.entity.Spot
import java.math.BigDecimal

interface SpotGateway {
    fun findAllByLatAndLng(lat: BigDecimal, lng: BigDecimal): List<Spot>

    fun findBySectorNameAndLatAndLng(sectorName: String, lat: BigDecimal, lng: BigDecimal): Spot?

    fun save(spot: Spot): Spot

    fun saveAndFlush(spot: Spot): Spot
}
