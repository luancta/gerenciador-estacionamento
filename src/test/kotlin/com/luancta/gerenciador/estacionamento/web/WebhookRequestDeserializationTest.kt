package com.luancta.gerenciador.estacionamento.web.service

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.luancta.gerenciador.estacionamento.web.dto.request.WebhookRequest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class WebhookRequestDeserializationTest {
    private val objectMapper = jacksonObjectMapper().findAndRegisterModules()

    @Test
    fun `deve desserializar entry_time com sufixo de timezone`() {
        val json =
            """
            {
              "event_type": "ENTRY",
              "license_plate": "ABC1234",
              "entry_time": "2026-04-01T23:36:35Z"
            }
            """.trimIndent()

        val payload: WebhookRequest = objectMapper.readValue(json)

        assertEquals(LocalDateTime.of(2026, 4, 1, 23, 36, 35), payload.entryTime)
    }

    @Test
    fun `deve desserializar entry_time sem timezone`() {
        val json =
            """
            {
              "event_type": "ENTRY",
              "license_plate": "ABC1234",
              "entry_time": "2026-04-01T23:36:35"
            }
            """.trimIndent()

        val payload: WebhookRequest = objectMapper.readValue(json)

        assertEquals(LocalDateTime.of(2026, 4, 1, 23, 36, 35), payload.entryTime)
    }
}
