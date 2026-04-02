package com.luancta.gerenciador.estacionamento.domain.repository

import com.luancta.gerenciador.estacionamento.domain.entity.ParkingStay
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.math.BigDecimal
import java.time.LocalDateTime

interface ParkingStayRepository : JpaRepository<ParkingStay, Long> {
    fun countBySectorIdAndExitAtIsNull(sectorId: Long): Long

    fun findFirstByPlateAndExitAtIsNullOrderByEntryAtDesc(plate: String): ParkingStay?


    @Query(
        """
        select coalesce(sum(ps.finalAmount), 0)
        from ParkingStay ps
        join ps.sector s
        where s.name = :sector
          and ps.exitAt is not null
          and ps.exitAt >= :startAt
          and ps.exitAt < :endAt
        """,
    )
    fun sumRevenueBySectorAndDateRange(
        @Param("sector") sector: String,
        @Param("startAt") startAt: LocalDateTime,
        @Param("endAt") endAt: LocalDateTime,
    ): BigDecimal
}
