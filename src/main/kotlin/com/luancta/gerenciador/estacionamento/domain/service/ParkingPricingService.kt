package com.luancta.gerenciador.estacionamento.domain.service

import com.luancta.gerenciador.estacionamento.domain.entity.ParkingStay
import com.luancta.gerenciador.estacionamento.domain.entity.Sector
import com.luancta.gerenciador.estacionamento.domain.exception.GarageClosedException
import com.luancta.gerenciador.estacionamento.domain.exception.SectorClosedException
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Duration
import java.time.LocalDateTime

@Service
class ParkingPricingService {

    fun calculateAppliedRate(sector: Sector, currentOccupancy: Int): BigDecimal {
        require(currentOccupancy >= 0) { "currentOccupancy must be greater than or equal to zero" }
        require(sector.maxCapacity > 0) { "sector.maxCapacity must be greater than zero" }

        if (currentOccupancy >= sector.maxCapacity) {
            throw SectorClosedException("Sector ${sector.name} is closed because occupancy reached 100%")
        }

        val occupancyRatio = currentOccupancy.toBigDecimal()
            .divide(sector.maxCapacity.toBigDecimal(), 4, RoundingMode.HALF_UP)

        val multiplier = when {
            occupancyRatio < BigDecimal("0.25") -> BigDecimal("0.90")
            occupancyRatio <= BigDecimal("0.50") -> BigDecimal("1.00")
            occupancyRatio <= BigDecimal("0.75") -> BigDecimal("1.10")
            else -> BigDecimal("1.25")
        }

        return sector.basePrice
            .multiply(multiplier)
            .setScale(2, RoundingMode.HALF_UP)
    }

    fun calculateFinalAmount(stay: ParkingStay, exitTime: LocalDateTime): BigDecimal {
        require(!exitTime.isBefore(stay.entryAt)) { "exitTime must be greater than or equal to entryAt" }

        val sector = stay.sector ?: stay.spot?.sector ?: return calculateLegacyFinalAmount(stay, exitTime)

        val totalDurationMinutes = Duration.between(stay.entryAt, exitTime).toMinutes()
        val operatingMinutes = calculateOperatingMinutes(stay.entryAt, exitTime, sector)
        val hourlyAmount = calculateHourlyAmount(stay.hourlyRateAtEntry, operatingMinutes)
        val overnightCount = calculateOvernightCount(stay.entryAt, exitTime, sector)
        val overnightAmount = OVERNIGHT_FLAT_FEE
            .multiply(overnightCount.toBigDecimal())
            .setScale(2, RoundingMode.HALF_UP)
        val durationLimitAmount = calculateDurationLimitAmount(
            hourlyRate = stay.hourlyRateAtEntry,
            totalDurationMinutes = totalDurationMinutes,
            durationLimitMinutes = sector.durationLimitMinutes,
        )

        return hourlyAmount
            .add(overnightAmount)
            .add(durationLimitAmount)
            .setScale(2, RoundingMode.HALF_UP)
    }

    fun ensureEntryAllowed(entryTime: LocalDateTime, sector: Sector) {
        if (!isWithinOperatingHours(entryTime, sector)) {
            throw GarageClosedException(
                "Garage is closed for sector ${sector.name} at ${entryTime.toLocalTime()}. Operating hours are ${sector.openHour} to ${sector.closeHour} UTC",
            )
        }
    }

    private fun calculateHourlyAmount(hourlyRate: BigDecimal, operatingMinutes: Long): BigDecimal {
        if (operatingMinutes <= 30) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
        }

        val billedHours = roundUpHours(operatingMinutes)
        return hourlyRate
            .multiply(billedHours)
            .setScale(2, RoundingMode.HALF_UP)
    }

    private fun calculateDurationLimitAmount(
        hourlyRate: BigDecimal,
        totalDurationMinutes: Long,
        durationLimitMinutes: Int,
    ): BigDecimal {
        if (totalDurationMinutes <= durationLimitMinutes) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
        }

        val totalStayAmount = hourlyRate
            .multiply(roundUpHours(totalDurationMinutes))
            .setScale(2, RoundingMode.HALF_UP)

        return OVERSTAY_FLAT_FEE
            .add(totalStayAmount)
            .setScale(2, RoundingMode.HALF_UP)
    }

    private fun calculateOperatingMinutes(entryTime: LocalDateTime, exitTime: LocalDateTime, sector: Sector): Long {
        var currentDate = entryTime.toLocalDate()
        val lastDate = exitTime.toLocalDate()
        var totalMinutes = 0L

        while (!currentDate.isAfter(lastDate)) {
            val operatingStart = currentDate.atTime(sector.openHour)
            val operatingEnd = currentDate.atTime(sector.closeHour)
            val segmentStart = maxOf(entryTime, operatingStart)
            val segmentEnd = minOf(exitTime, operatingEnd)

            if (segmentEnd.isAfter(segmentStart)) {
                totalMinutes += Duration.between(segmentStart, segmentEnd).toMinutes()
            }

            currentDate = currentDate.plusDays(1)
        }

        return totalMinutes
    }

    private fun calculateOvernightCount(entryTime: LocalDateTime, exitTime: LocalDateTime, sector: Sector): Long {
        var currentDate = entryTime.toLocalDate()
        val lastDate = exitTime.toLocalDate()
        var overnightCount = 0L

        while (!currentDate.isAfter(lastDate)) {
            val closedStart = currentDate.atTime(sector.closeHour)
            val closedEnd = currentDate.plusDays(1).atTime(sector.openHour)

            if (entryTime.isBefore(closedEnd) && exitTime.isAfter(closedStart)) {
                overnightCount++
            }

            currentDate = currentDate.plusDays(1)
        }

        return overnightCount
    }

    private fun isWithinOperatingHours(entryTime: LocalDateTime, sector: Sector): Boolean {
        val localTime = entryTime.toLocalTime()
        return !localTime.isBefore(sector.openHour) && localTime.isBefore(sector.closeHour)
    }

    private fun calculateLegacyFinalAmount(stay: ParkingStay, exitTime: LocalDateTime): BigDecimal {
        val durationMinutes = Duration.between(stay.entryAt, exitTime).toMinutes()
        if (durationMinutes <= 30) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
        }

        val billedHours = roundUpHours(durationMinutes)
        return stay.hourlyRateAtEntry
            .multiply(billedHours)
            .setScale(2, RoundingMode.HALF_UP)
    }

    private fun roundUpHours(durationMinutes: Long): BigDecimal {
        require(durationMinutes >= 0) { "durationMinutes must be greater than or equal to zero" }
        return ((durationMinutes + 59) / 60).toBigDecimal()
    }

    companion object {
        private val OVERNIGHT_FLAT_FEE = BigDecimal("80.00")
        private val OVERSTAY_FLAT_FEE = BigDecimal("80.00")
    }
}
