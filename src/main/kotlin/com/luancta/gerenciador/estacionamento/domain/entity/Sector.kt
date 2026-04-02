package com.luancta.gerenciador.estacionamento.domain.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import java.math.BigDecimal
import java.time.LocalTime

@Entity
@Table(name = "sectors")
class Sector(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @field:NotBlank
    @Column(nullable = false, length = 80, unique = true)
    var name: String,

    @field:DecimalMin("0.00")
    @Column(nullable = false, precision = 10, scale = 2)
    var basePrice: BigDecimal,

    @field:Min(1)
    @Column(nullable = false)
    var maxCapacity: Int,

    @Column(name = "open_hour", nullable = false)
    var openHour: LocalTime = LocalTime.MIDNIGHT,

    @Column(name = "close_hour", nullable = false)
    var closeHour: LocalTime = LocalTime.of(23, 59),

    @field:Min(1)
    @Column(name = "duration_limit_minutes", nullable = false)
    var durationLimitMinutes: Int = 24 * 60,
) {
    constructor() : this(name = "", basePrice = BigDecimal.ZERO, maxCapacity = 1)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Sector) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = id?.hashCode() ?: System.identityHashCode(this)
}
