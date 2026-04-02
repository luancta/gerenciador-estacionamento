package com.luancta.gerenciador.estacionamento.domain.repository

import com.luancta.gerenciador.estacionamento.domain.entity.Sector
import org.springframework.data.jpa.repository.JpaRepository

interface SectorRepository : JpaRepository<Sector, Long> {
    fun findByName(name: String): Sector?
}
