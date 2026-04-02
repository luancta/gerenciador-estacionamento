package com.luancta.gerenciador.estacionamento.web.service

import com.luancta.gerenciador.estacionamento.application.model.webhook.ProcessWebhookCommand
import com.luancta.gerenciador.estacionamento.application.model.webhook.ProcessWebhookResult
import com.luancta.gerenciador.estacionamento.application.model.webhook.WebhookEvent
import com.luancta.gerenciador.estacionamento.application.port.`in`.webhook.ProcessWebhookPort
import com.luancta.gerenciador.estacionamento.web.dto.request.WebhookRequest
import com.luancta.gerenciador.estacionamento.web.enum.WebhookEventType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import java.math.BigDecimal
import java.time.LocalDateTime

class WebhookApplicationServiceMappingTest {
    private lateinit var processWebhookPort: ProcessWebhookPort

    private lateinit var service: WebhookApplicationService

    @BeforeEach
    fun prepararCenario() {
        processWebhookPort = mock(ProcessWebhookPort::class.java)
        service = WebhookApplicationService(processWebhookPort)
    }

    @Test
    fun `deve mapear requisicao ENTRY para command com campos corretos`() {
        val entryTime = LocalDateTime.of(2025, 1, 1, 12, 0, 0)
        val request = WebhookRequest(
            eventType = WebhookEventType.ENTRY,
            licensePlate = "ABC1234",
            sector = "A",
            entryTime = entryTime,
        )
        val expectedCommand = ProcessWebhookCommand(
            event = WebhookEvent.ENTRY,
            licensePlate = "ABC1234",
            sectorName = "A",
            entryTime = entryTime,
        )
        `when`(processWebhookPort.execute(expectedCommand)).thenReturn(
            ProcessWebhookResult(event = WebhookEvent.ENTRY, stayId = 1L, message = "Stay started"),
        )
        val response = service.processWebhook(request)
        verify(processWebhookPort).execute(expectedCommand)
        assertEquals(WebhookEventType.ENTRY, response.event)
        assertEquals(1L, response.stayId)
        assertNull(response.appliedRate)
        assertNull(response.finalAmount)
    }

    @Test
    fun `deve mapear requisicao PARKED para command com lat e lng`() {
        val lat = BigDecimal("-23.561684")
        val lng = BigDecimal("-46.655981")
        val request = WebhookRequest(
            eventType = WebhookEventType.PARKED,
            licensePlate = "ABC1234",
            lat = lat,
            lng = lng,
        )
        val expectedCommand = ProcessWebhookCommand(
            event = WebhookEvent.PARKED,
            licensePlate = "ABC1234",
            lat = lat,
            lng = lng,
        )
        `when`(processWebhookPort.execute(expectedCommand)).thenReturn(
            ProcessWebhookResult(
                event = WebhookEvent.PARKED,
                stayId = 2L,
                appliedRate = BigDecimal("9.00"),
                message = "Spot associated to active stay",
            ),
        )
        val response = service.processWebhook(request)
        verify(processWebhookPort).execute(expectedCommand)
        assertEquals(WebhookEventType.PARKED, response.event)
        assertEquals(BigDecimal("9.00"), response.appliedRate)
        assertNull(response.finalAmount)
    }

    @Test
    fun `deve mapear requisicao EXIT para command com horario de saida`() {
        val exitTime = LocalDateTime.of(2025, 1, 1, 14, 0, 0)
        val request = WebhookRequest(
            eventType = WebhookEventType.EXIT,
            licensePlate = "ABC1234",
            exitTime = exitTime,
        )
        val expectedCommand = ProcessWebhookCommand(
            event = WebhookEvent.EXIT,
            licensePlate = "ABC1234",
            exitTime = exitTime,
        )
        `when`(processWebhookPort.execute(expectedCommand)).thenReturn(
            ProcessWebhookResult(
                event = WebhookEvent.EXIT,
                stayId = 3L,
                finalAmount = BigDecimal("20.00"),
                message = "Stay finished",
            ),
        )
        val response = service.processWebhook(request)
        verify(processWebhookPort).execute(expectedCommand)
        assertEquals(WebhookEventType.EXIT, response.event)
        assertEquals(BigDecimal("20.00"), response.finalAmount)
        assertNull(response.appliedRate)
    }

    @Test
    fun `deve mapear os tres tipos de evento de forma bidirecional`() {
        val pairs = listOf(
            Triple(WebhookEventType.ENTRY, WebhookEvent.ENTRY, WebhookEventType.ENTRY),
            Triple(WebhookEventType.PARKED, WebhookEvent.PARKED, WebhookEventType.PARKED),
            Triple(WebhookEventType.EXIT, WebhookEvent.EXIT, WebhookEventType.EXIT),
        )
        pairs.forEach { (webEvent, appEvent, expectedWebEvent) ->
            val command = ProcessWebhookCommand(event = appEvent, licensePlate = "X")
            `when`(processWebhookPort.execute(command)).thenReturn(
                ProcessWebhookResult(event = appEvent, stayId = 1L, message = "ok"),
            )
            val response = service.processWebhook(
                WebhookRequest(eventType = webEvent, licensePlate = "X"),
            )
            assertEquals(expectedWebEvent, response.event)
        }
    }

    @Test
    fun `deve repassar a placa bruta para o command sem normalizar no nivel da facade`() {
        val rawPlate = "  abc1234  "
        val command = ProcessWebhookCommand(event = WebhookEvent.EXIT, licensePlate = rawPlate)
        `when`(processWebhookPort.execute(command)).thenReturn(
            ProcessWebhookResult(event = WebhookEvent.EXIT, message = "ok"),
        )
        service.processWebhook(WebhookRequest(eventType = WebhookEventType.EXIT, licensePlate = rawPlate))
        verify(processWebhookPort).execute(command)
    }

    @Test
    fun `deve mapear identificadores opcionais de setor para ENTRY`() {
        val request = WebhookRequest(
            eventType = WebhookEventType.ENTRY,
            licensePlate = "ABC1234",
            sectorId = 7L,
            sector = "A",
        )
        val command = ProcessWebhookCommand(
            event = WebhookEvent.ENTRY,
            licensePlate = "ABC1234",
            sectorId = 7L,
            sectorName = "A",
        )
        `when`(processWebhookPort.execute(command)).thenReturn(
            ProcessWebhookResult(event = WebhookEvent.ENTRY, message = "ok"),
        )

        service.processWebhook(request)

        verify(processWebhookPort).execute(command)
    }
}
