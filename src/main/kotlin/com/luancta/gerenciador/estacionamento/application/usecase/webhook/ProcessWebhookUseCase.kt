package com.luancta.gerenciador.estacionamento.application.usecase.webhook

import com.luancta.gerenciador.estacionamento.application.model.webhook.ProcessWebhookCommand
import com.luancta.gerenciador.estacionamento.application.model.webhook.ProcessWebhookResult
import com.luancta.gerenciador.estacionamento.application.model.webhook.WebhookEvent
import com.luancta.gerenciador.estacionamento.application.port.`in`.webhook.ProcessWebhookPort
import com.luancta.gerenciador.estacionamento.application.port.out.parking.ParkingStayGateway
import com.luancta.gerenciador.estacionamento.application.port.out.parking.SectorGateway
import com.luancta.gerenciador.estacionamento.application.port.out.parking.SpotGateway
import com.luancta.gerenciador.estacionamento.domain.entity.ParkingStay
import com.luancta.gerenciador.estacionamento.domain.exception.ResourceNotFoundException
import com.luancta.gerenciador.estacionamento.domain.exception.SpotAlreadyOccupiedException
import com.luancta.gerenciador.estacionamento.domain.exception.SpotOccupationConflictException
import com.luancta.gerenciador.estacionamento.domain.service.ParkingPricingService
import jakarta.persistence.OptimisticLockException
import org.springframework.dao.OptimisticLockingFailureException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.ZoneOffset

@Service
class ProcessWebhookUseCase(
    private val spotGateway: SpotGateway,
    private val sectorGateway: SectorGateway,
    private val parkingStayGateway: ParkingStayGateway,
    private val pricingService: ParkingPricingService,
) : ProcessWebhookPort {

    @Transactional
    override fun execute(command: ProcessWebhookCommand): ProcessWebhookResult {
        val normalizedPlate = normalizePlate(command.licensePlate)

        return when (command.event) {
            WebhookEvent.ENTRY -> handleEntry(command, normalizedPlate)
            WebhookEvent.PARKED -> handleParked(command, normalizedPlate)
            WebhookEvent.EXIT -> handleExit(command, normalizedPlate)
        }
    }

    private fun handleEntry(command: ProcessWebhookCommand, plate: String): ProcessWebhookResult {
        val entryTime = toUtcLocalDateTime(command.entryTime ?: LocalDateTime.now())
        resolveRequestedSector(command)?.let { pricingService.ensureEntryAllowed(entryTime, it) }

        val stay = parkingStayGateway.save(
            ParkingStay(
                plate = plate,
                entryAt = entryTime,
                hourlyRateAtEntry = BigDecimal.ZERO,
            ),
        )

        return ProcessWebhookResult(
            event = WebhookEvent.ENTRY,
            stayId = requireNotNull(stay.id),
            message = "Stay started",
        )
    }

    private fun handleParked(command: ProcessWebhookCommand, plate: String): ProcessWebhookResult {
        val lat = requireNotNull(command.lat) { "lat is required for PARKED event" }
        val lng = requireNotNull(command.lng) { "lng is required for PARKED event" }

        val stay = findActiveStayByPlate(plate)
        val matchingSpots = spotGateway.findAllByLatAndLng(lat, lng)
        if (matchingSpots.isEmpty()) {
            throw ResourceNotFoundException("Spot not found for lat=$lat, lng=$lng")
        }
        if (matchingSpots.size > 1) {
            throw IllegalArgumentException("Ambiguous spot coordinates for lat=$lat, lng=$lng")
        }
        val spot = matchingSpots.first()
        pricingService.ensureEntryAllowed(stay.entryAt, spot.sector)

        val sectorId = requireNotNull(spot.sector.id)
        val currentOccupancy = parkingStayGateway.countActiveBySectorId(sectorId)
        val appliedRate = pricingService.calculateAppliedRate(spot.sector, currentOccupancy)

        if (spot.occupied && stay.spot?.id != spot.id) {
            throw SpotAlreadyOccupiedException("Spot ${spot.id} is already occupied")
        }

        try {
            val previousSpot = stay.spot
            if (previousSpot != null && previousSpot.id != spot.id) {
                previousSpot.occupied = false
                spotGateway.save(previousSpot)
            }

            spot.occupied = true
            spotGateway.saveAndFlush(spot)

            stay.spot = spot
            stay.sector = spot.sector
            stay.hourlyRateAtEntry = appliedRate
            val savedStay = parkingStayGateway.save(stay)

            return ProcessWebhookResult(
                event = WebhookEvent.PARKED,
                stayId = requireNotNull(savedStay.id),
                appliedRate = appliedRate,
                message = "Spot associated to active stay",
            )
        } catch (ex: OptimisticLockingFailureException) {
            throw SpotOccupationConflictException("Spot occupation conflict. Retry operation", ex)
        } catch (ex: OptimisticLockException) {
            throw SpotOccupationConflictException("Spot occupation conflict. Retry operation", ex)
        }
    }

    private fun handleExit(command: ProcessWebhookCommand, plate: String): ProcessWebhookResult {
        val stay = parkingStayGateway.findActiveByPlate(plate)
            ?: return ProcessWebhookResult(
                event = WebhookEvent.EXIT,
                message = "No active stay found for plate $plate. EXIT event ignored",
            )

        val exitTime = toUtcLocalDateTime(command.exitTime ?: LocalDateTime.now())
        val finalAmount = pricingService.calculateFinalAmount(stay, exitTime)

        stay.checkout(exitTime)
        stay.finalAmount = finalAmount

        val spot = stay.spot
        if (spot != null) {
            try {
                spot.occupied = false
                spotGateway.saveAndFlush(spot)
            } catch (ex: OptimisticLockingFailureException) {
                throw SpotOccupationConflictException("Spot release conflict. Retry operation", ex)
            } catch (ex: OptimisticLockException) {
                throw SpotOccupationConflictException("Spot release conflict. Retry operation", ex)
            }
        }

        val savedStay = parkingStayGateway.saveAndFlush(stay)

        return ProcessWebhookResult(
            event = WebhookEvent.EXIT,
            stayId = requireNotNull(savedStay.id),
            finalAmount = finalAmount,
            message = "Stay finished and billing stored",
        )
    }

    private fun findActiveStayByPlate(plate: String): ParkingStay {
        return parkingStayGateway.findActiveByPlate(plate)
            ?: throw ResourceNotFoundException("Active stay not found for plate $plate")
    }

    private fun resolveRequestedSector(command: ProcessWebhookCommand) = when {
        command.sectorId != null -> sectorGateway.findById(command.sectorId)
            ?: throw ResourceNotFoundException("Sector not found for id ${command.sectorId}")

        !command.sectorName.isNullOrBlank() -> sectorGateway.findByName(command.sectorName.trim())
            ?: throw ResourceNotFoundException("Sector not found for name ${command.sectorName.trim()}")

        else -> null
    }

    private fun toUtcLocalDateTime(value: LocalDateTime): LocalDateTime =
        LocalDateTime.ofInstant(value.toInstant(ZoneOffset.UTC), ZoneOffset.UTC)

    private fun normalizePlate(plate: String): String = plate.trim().uppercase()
}
