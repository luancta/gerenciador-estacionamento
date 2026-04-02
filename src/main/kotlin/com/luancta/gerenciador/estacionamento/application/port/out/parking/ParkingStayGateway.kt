package com.luancta.gerenciador.estacionamento.application.port.out.parking

import com.luancta.gerenciador.estacionamento.domain.entity.ParkingStay

interface ParkingStayGateway {
    fun save(stay: ParkingStay): ParkingStay

    fun saveAndFlush(stay: ParkingStay): ParkingStay

    fun countActiveBySectorId(sectorId: Long): Int

    fun findActiveByPlate(plate: String): ParkingStay?
}
