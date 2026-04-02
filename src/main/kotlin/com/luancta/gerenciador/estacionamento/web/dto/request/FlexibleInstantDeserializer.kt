package com.luancta.gerenciador.estacionamento.web.dto.request

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset

/**
 * Accepts ISO date-time values with timezone (Instant/OffsetDateTime)
 * and local date-time values without timezone, interpreted as UTC.
 */
class FlexibleInstantDeserializer : JsonDeserializer<Instant>() {
    override fun deserialize(parser: JsonParser, context: DeserializationContext): Instant {
        val raw = parser.valueAsString?.trim()
        if (raw.isNullOrEmpty()) {
            return context.handleWeirdStringValue(Instant::class.java, raw, "Timestamp must not be empty") as Instant
        }

        return tryParse(raw)
            ?: context.handleWeirdStringValue(
                Instant::class.java,
                raw,
                "Invalid timestamp format. Expected ISO-8601 date-time.",
            ) as Instant
    }

    private fun tryParse(value: String): Instant? {
        return runCatching { Instant.parse(value) }.getOrNull()
            ?: runCatching { OffsetDateTime.parse(value).toInstant() }.getOrNull()
            ?: runCatching { LocalDateTime.parse(value).toInstant(ZoneOffset.UTC) }.getOrNull()
    }
}
