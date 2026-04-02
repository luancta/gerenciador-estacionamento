package com.luancta.gerenciador.estacionamento.domain.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import jakarta.persistence.Version
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal

@Entity
@Table(
    name = "spots",
    uniqueConstraints = [
        UniqueConstraint(name = "uk_spot_sector_coordinates", columnNames = ["sector_id", "lat", "lng"]),
    ],
)
class Spot(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @field:NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sector_id", nullable = false)
    var sector: Sector,

    @field:DecimalMin("-90.000000")
    @field:DecimalMax("90.000000")
    @Column(nullable = false, precision = 9, scale = 6)
    var lat: BigDecimal,

    @field:DecimalMin("-180.000000")
    @field:DecimalMax("180.000000")
    @Column(nullable = false, precision = 9, scale = 6)
    var lng: BigDecimal,

    @Column(nullable = false)
    var occupied: Boolean = false,

    @property:Suppress("unused")
    @Version
    var version: Long? = null,
) {
    constructor() : this(sector = Sector(), lat = BigDecimal.ZERO, lng = BigDecimal.ZERO)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Spot) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = id?.hashCode() ?: System.identityHashCode(this)
}
