package com.luancta.gerenciador.estacionamento.application.port.out.parking

import com.luancta.gerenciador.estacionamento.domain.entity.Sector

interface SectorGateway {
    fun findAny(): Sector?

    fun findById(id: Long): Sector?

    fun findByName(name: String): Sector?
}
