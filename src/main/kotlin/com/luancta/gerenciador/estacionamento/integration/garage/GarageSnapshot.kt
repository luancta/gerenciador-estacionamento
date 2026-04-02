package com.luancta.gerenciador.estacionamento.integration.garage

import java.math.BigDecimal

data class GarageSnapshot(
    val sectors: List<GarageSectorSnapshot>,
)

data class GarageSectorSnapshot(
    val name: String,
    val basePrice: BigDecimal,
    val maxCapacity: Int,
    val spots: List<GarageSpotSnapshot>,
)

data class GarageSpotSnapshot(
    val lat: BigDecimal,
    val lng: BigDecimal,
)
