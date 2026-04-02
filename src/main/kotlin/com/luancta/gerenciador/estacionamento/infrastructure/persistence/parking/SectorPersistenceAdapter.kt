package com.luancta.gerenciador.estacionamento.infrastructure.persistence.parking

import com.luancta.gerenciador.estacionamento.application.port.out.parking.SectorGateway
import com.luancta.gerenciador.estacionamento.domain.entity.Sector
import com.luancta.gerenciador.estacionamento.domain.repository.SectorRepository
import org.springframework.stereotype.Component

@Component
class SectorPersistenceAdapter(
    private val sectorRepository: SectorRepository,
) : SectorGateway {

    override fun findAny(): Sector? = sectorRepository.findAll().firstOrNull()

    override fun findById(id: Long): Sector? = sectorRepository.findById(id).orElse(null)

    override fun findByName(name: String): Sector? = sectorRepository.findByName(name)
}
