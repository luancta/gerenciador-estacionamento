package com.luancta.gerenciador.estacionamento.integration.garage

import com.luancta.gerenciador.estacionamento.application.model.garage.GarageSectorModel
import com.luancta.gerenciador.estacionamento.application.model.garage.GarageSnapshotModel
import com.luancta.gerenciador.estacionamento.application.model.garage.GarageSpotModel
import com.luancta.gerenciador.estacionamento.application.port.out.garage.FetchGarageSnapshotPort
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestTemplate
import java.math.BigDecimal
import java.time.LocalTime

@Component
class GarageSimulatorClient(
    @Value("\${garage.bootstrap.url:http://localhost:3003/garage}") private val garageUrl: String,
) : FetchGarageSnapshotPort {

    private val restTemplate = RestTemplate()

    override fun fetchSnapshot(): GarageSnapshotModel {
        val payload = restTemplate.getForObject(garageUrl, Any::class.java)
            ?: throw IllegalStateException("Empty response from simulator at $garageUrl")

        val sectorsRaw: List<*> = when (payload) {
            is List<*> -> payload
            is Map<*, *> -> (payload["garage"] ?: payload["sectors"]) as? List<*> ?: emptyList<Any>()
            else -> emptyList<Any>()
        }

        val topLevelSpotsBySector: Map<String, List<Map<*, *>>> = when (payload) {
            is Map<*, *> -> {
                val topLevelSpots = (payload["spots"] as? List<*>) ?: emptyList<Any>()
                topLevelSpots
                    .mapNotNull { it as? Map<*, *> }
                    .groupBy { firstString(it, "sector", "sectorName", "name")?.trim().orEmpty() }
                    .filterKeys { it.isNotBlank() }
            }
            else -> emptyMap()
        }

        val sectors = sectorsRaw.mapNotNull { toSectorSnapshot(it as? Map<*, *>, topLevelSpotsBySector) }
        return GarageSnapshotModel(sectors = sectors)
    }

    private fun toSectorSnapshot(
        node: Map<*, *>?,
        topLevelSpotsBySector: Map<String, List<Map<*, *>>>,
    ): GarageSectorModel? {
        if (node == null) return null

        val name = firstString(node, "name", "sector", "sectorName")?.trim().orEmpty()
        if (name.isEmpty()) {
            logger.warn("Skipping sector without name in simulator payload")
            return null
        }

        val basePrice = firstDecimal(node, "basePrice", "price", "base_price") ?: BigDecimal.ZERO
        val spotsRaw = firstList(node, listOf("spots", "vacancies", "parkingSpots"))
            .ifEmpty { topLevelSpotsBySector[name] ?: emptyList<Map<*, *>>() }
        val spots = spotsRaw.mapNotNull { toSpotSnapshot(it) }

        val maxCapacity = firstInt(node, "maxCapacity", "capacity", "max_capacity")
            ?: if (spots.isNotEmpty()) spots.size else 1
        val openHour = firstLocalTime(node, "openHour", "open_hour") ?: LocalTime.MIDNIGHT
        val closeHour = firstLocalTime(node, "closeHour", "close_hour") ?: LocalTime.of(23, 59)
        val durationLimitMinutes = firstInt(node, "durationLimitMinutes", "duration_limit_minutes") ?: (24 * 60)

        return GarageSectorModel(
            name = name,
            basePrice = basePrice,
            maxCapacity = maxCapacity,
            openHour = openHour,
            closeHour = closeHour,
            durationLimitMinutes = durationLimitMinutes,
            spots = spots,
        )
    }

    private fun toSpotSnapshot(node: Map<*, *>?): GarageSpotModel? {
        if (node == null) return null

        val lat = firstDecimal(node, "lat", "latitude")
        val lng = firstDecimal(node, "lng", "lon", "longitude")
        if (lat == null || lng == null) {
            logger.warn("Skipping spot without valid coordinates in simulator payload")
            return null
        }

        val occupied = firstBoolean(node, listOf("occupied", "isOccupied", "busy", "isBusy", "vacant"))
        return GarageSpotModel(lat = lat, lng = lng, occupied = occupied)
    }

    private fun firstBoolean(node: Map<*, *>, keys: List<String>): Boolean? {
        return keys.firstNotNullOfOrNull { key ->
            val value = node[key]
            when (value) {
                is Boolean -> {
                    if (key.equals("vacant", ignoreCase = true)) !value else value
                }
                is Number -> {
                    val asBoolean = value.toInt() != 0
                    if (key.equals("vacant", ignoreCase = true)) !asBoolean else asBoolean
                }
                is String -> parseBooleanString(value, invert = key.equals("vacant", ignoreCase = true))
                else -> null
            }
        }
    }

    private fun parseBooleanString(value: String, invert: Boolean = false): Boolean? {
        val normalized = value.trim().lowercase()
        val parsed = when (normalized) {
            "true", "1", "yes", "y", "occupied", "busy", "taken" -> true
            "false", "0", "no", "n", "free", "available", "vacant", "empty" -> false
            else -> null
        }
        return parsed?.let { if (invert) !it else it }
    }

    private fun firstString(node: Map<*, *>, vararg keys: String): String? {
        return keys.firstNotNullOfOrNull { key ->
            (node[key] as? String)?.takeIf { it.isNotBlank() }
        }
    }

    private fun firstList(node: Map<*, *>, keys: List<String>): List<Map<*, *>> {
        return keys.firstNotNullOfOrNull { key ->
            (node[key] as? List<*>)?.mapNotNull { it as? Map<*, *> }
        } ?: emptyList<Map<*, *>>()
    }

    private fun firstInt(node: Map<*, *>, vararg keys: String): Int? {
        return keys.firstNotNullOfOrNull { key ->
            when (val value = node[key]) {
                is Number -> value.toInt()
                is String -> value.toIntOrNull()
                else -> null
            }
        }
    }

    private fun firstLocalTime(node: Map<*, *>, vararg keys: String): LocalTime? {
        return keys.firstNotNullOfOrNull { key ->
            when (val value = node[key]) {
                is LocalTime -> value
                is String -> runCatching { LocalTime.parse(value.trim()) }.getOrNull()
                else -> null
            }
        }
    }

    private fun firstDecimal(node: Map<*, *>, vararg keys: String): BigDecimal? {
        return keys.firstNotNullOfOrNull { key ->
            when (val value = node[key]) {
                is BigDecimal -> value
                is Number -> BigDecimal.valueOf(value.toDouble())
                is String -> value.toBigDecimalOrNull()
                else -> null
            }
        }
    }

    companion object {
        private val logger = LoggerFactory.getLogger(GarageSimulatorClient::class.java)
    }
}
