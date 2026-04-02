package com.luancta.gerenciador.estacionamento.infrastructure.persistence.parking

import com.luancta.gerenciador.estacionamento.application.port.out.parking.ParkingStayGateway
import com.luancta.gerenciador.estacionamento.application.port.out.revenue.RevenueGateway
import com.luancta.gerenciador.estacionamento.domain.entity.ParkingStay
import com.luancta.gerenciador.estacionamento.domain.repository.ParkingStayRepository
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.LocalDateTime

@Component
class ParkingStayPersistenceAdapter(
    private val parkingStayRepository: ParkingStayRepository,
) : ParkingStayGateway, RevenueGateway {

    override fun save(stay: ParkingStay): ParkingStay = parkingStayRepository.save(stay)

    override fun saveAndFlush(stay: ParkingStay): ParkingStay = parkingStayRepository.saveAndFlush(stay)

    override fun countActiveBySectorId(sectorId: Long): Int =
        parkingStayRepository.countBySectorIdAndExitAtIsNull(sectorId).toInt()

    override fun findActiveByPlate(plate: String): ParkingStay? =
        parkingStayRepository.findFirstByPlateAndExitAtIsNullOrderByEntryAtDesc(plate)


    override fun sumRevenueBySectorAndDateRange(
        sector: String,
        startAt: LocalDateTime,
        endAt: LocalDateTime,
    ): BigDecimal = parkingStayRepository.sumRevenueBySectorAndDateRange(sector, startAt, endAt)
}
