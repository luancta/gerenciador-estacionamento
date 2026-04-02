package com.luancta.gerenciador.estacionamento.domain.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(
    name = "parking_stays",
    indexes = [
        Index(name = "idx_parking_stay_plate", columnList = "plate"),
        Index(name = "idx_parking_stay_entry_time", columnList = "entry_at"),
    ],
)
class ParkingStay(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @field:NotBlank
    @Column(nullable = false, length = 10)
    var plate: String,

    @field:NotNull
    @Column(name = "entry_at", nullable = false)
    var entryAt: LocalDateTime,

    @Column(name = "exit_at")
    var exitAt: LocalDateTime? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sector_id")
    var sector: Sector? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "spot_id")
    var spot: Spot? = null,

    // Snapshot of the hourly rate at check-in; later sector price updates do not affect this stay.
    @field:DecimalMin("0.00")
    @Column(name = "hourly_rate_at_entry", nullable = false, precision = 10, scale = 2)
    var hourlyRateAtEntry: BigDecimal,

    @Column(name = "final_amount", precision = 10, scale = 2)
    var finalAmount: BigDecimal? = null,
) {
    constructor() : this(
        plate = "",
        entryAt = LocalDateTime.MIN,
        hourlyRateAtEntry = BigDecimal.ZERO,
    )

    fun checkout(exitAt: LocalDateTime) {
        require(!exitAt.isBefore(entryAt)) { "exitAt must be greater than or equal to entryAt" }
        this.exitAt = exitAt
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ParkingStay) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = id?.hashCode() ?: System.identityHashCode(this)
}
