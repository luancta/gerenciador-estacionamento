package com.luancta.gerenciador.estacionamento.domain.repository

import com.luancta.gerenciador.estacionamento.domain.entity.Spot
import org.springframework.data.jpa.repository.JpaRepository
import java.math.BigDecimal

interface SpotRepository : JpaRepository<Spot, Long> {
    fun findBySectorIdAndLatAndLng(sectorId: Long, lat: BigDecimal, lng: BigDecimal): Spot?

    fun findBySectorNameAndLatAndLng(sectorName: String, lat: BigDecimal, lng: BigDecimal): Spot?

    fun findAllByLatAndLng(lat: BigDecimal, lng: BigDecimal): List<Spot>
}
