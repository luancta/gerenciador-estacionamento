package com.luancta.gerenciador.estacionamento.application.model.garage

import java.math.BigDecimal
import java.time.LocalTime

data class GarageSnapshotModel(
    val sectors: List<GarageSectorModel>,
)

data class GarageSectorModel(
    val name: String,
    val basePrice: BigDecimal,
    val maxCapacity: Int,
    val openHour: LocalTime,
    val closeHour: LocalTime,
    val durationLimitMinutes: Int,
    val spots: List<GarageSpotModel>,
)

data class GarageSpotModel(
    val lat: BigDecimal,
    val lng: BigDecimal,
    val occupied: Boolean? = null,
)
