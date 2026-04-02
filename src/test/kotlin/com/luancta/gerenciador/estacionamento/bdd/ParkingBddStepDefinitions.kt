package com.luancta.gerenciador.estacionamento.bdd

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.luancta.gerenciador.estacionamento.domain.entity.ParkingStay
import com.luancta.gerenciador.estacionamento.domain.entity.Sector
import com.luancta.gerenciador.estacionamento.domain.entity.Spot
import com.luancta.gerenciador.estacionamento.domain.repository.ParkingStayRepository
import com.luancta.gerenciador.estacionamento.domain.repository.SectorRepository
import com.luancta.gerenciador.estacionamento.domain.repository.SpotRepository
import io.cucumber.java.Before
import io.cucumber.java.pt.Dado
import io.cucumber.java.pt.Entao
import io.cucumber.java.pt.Quando
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@SpringBootTest
class ParkingBddStepDefinitions {

    private val objectMapper = jacksonObjectMapper()

    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var webApplicationContext: WebApplicationContext

    @Autowired
    private lateinit var sectorRepository: SectorRepository

    @Autowired
    private lateinit var spotRepository: SpotRepository

    @Autowired
    private lateinit var parkingStayRepository: ParkingStayRepository

    private var lastStatus: Int = 0

    private var lastJson: JsonNode? = null

    @Before
    fun limparBanco() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build()
        parkingStayRepository.deleteAll()
        spotRepository.deleteAll()
        sectorRepository.deleteAll()
        lastStatus = 0
        lastJson = null
    }

    @Dado("que existe o setor {string} com preco base {string} e capacidade {int}")
    fun dadoSetor(name: String, basePrice: String, maxCapacity: Int) {
        if (sectorRepository.findByName(name) == null) {
            sectorRepository.save(
                Sector(
                    name = name,
                    basePrice = converterDecimal(basePrice, scale = 2),
                    maxCapacity = maxCapacity,
                    openHour = LocalTime.of(8, 0),
                    closeHour = LocalTime.of(22, 0),
                    durationLimitMinutes = 1440,
                ),
            )
        }
    }

    @Dado("que existe uma vaga no setor {string} com lat {string} e lng {string}")
    fun dadoVaga(sectorName: String, lat: String, lng: String) {
        val sector = sectorRepository.findByName(sectorName)
            ?: throw IllegalStateException("Setor $sectorName nao encontrado")

        val latDecimal = converterDecimal(lat, scale = 6)
        val lngDecimal = converterDecimal(lng, scale = 6)

        val existing = spotRepository.findBySectorIdAndLatAndLng(sector.id!!, latDecimal, lngDecimal)
        if (existing == null) {
            spotRepository.save(
                Spot(
                    sector = sector,
                    lat = latDecimal,
                    lng = lngDecimal,
                ),
            )
        }
    }

    @Quando("envio evento webhook ENTRY para placa {string} em {string}")
    fun quandoEnvioENTRY(plate: String, entryTime: String) {
        val payload =
            """
            {
              "license_plate": "$plate",
              "entry_time": "$entryTime",
              "event_type": "ENTRY"
            }
            """.trimIndent()

        executarWebhook(payload)
    }

    @Quando("envio evento webhook ENTRY para placa {string} em {string} no setor {string}")
    fun quandoEnvioENTRYComSetor(plate: String, entryTime: String, sector: String) {
        val payload =
            """
            {
              "license_plate": "$plate",
              "entry_time": "$entryTime",
              "sector": "$sector",
              "event_type": "ENTRY"
            }
            """.trimIndent()

        executarWebhook(payload)
    }

    @Quando("envio evento webhook PARKED para placa {string} com lat {string} e lng {string}")
    fun quandoEnvioPARKED(plate: String, lat: String, lng: String) {
        val payload =
            """
            {
              "license_plate": "$plate",
              "lat": $lat,
              "lng": $lng,
              "event_type": "PARKED"
            }
            """.trimIndent()

        executarWebhook(payload)
    }

    @Quando("envio evento webhook EXIT para placa {string} em {string}")
    fun quandoEnvioEXIT(plate: String, exitTime: String) {
        val payload =
            """
            {
              "license_plate": "$plate",
              "exit_time": "$exitTime",
              "event_type": "EXIT"
            }
            """.trimIndent()

        executarWebhook(payload)
    }

    @Quando("envio evento webhook PARKED sem coordenadas para placa {string}")
    fun quandoEnvioPARKEDSemCoordenadas(plate: String) {
        val payload =
            """
            {
              "license_plate": "$plate",
              "event_type": "PARKED"
            }
            """.trimIndent()

        executarWebhook(payload)
    }

    @Dado("que existem estadias finalizadas no setor {string} na data {string} com valores {string}")
    fun dadoEstadiasFinalizadas(sectorName: String, date: String, valuesCsv: String) {
        val sector = sectorRepository.findByName(sectorName)
            ?: throw IllegalStateException("Setor $sectorName nao encontrado")

        val targetDate = LocalDate.parse(date)
        val startAt = targetDate.atStartOfDay()

        valuesCsv
            .split(',')
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .forEachIndexed { index, amount ->
                val entryAt = startAt.plusHours((index + 1).toLong())
                val exitAt = entryAt.plusMinutes(61)

                parkingStayRepository.save(
                    ParkingStay(
                        plate = "BDD$index",
                        entryAt = entryAt,
                        exitAt = exitAt,
                        sector = sector,
                        hourlyRateAtEntry = BigDecimal("10.00"),
                        finalAmount = BigDecimal(amount).setScale(2),
                    ),
                )
            }
    }

    @Dado("que existem {int} estadias ativas no setor {string}")
    fun dadoEstadiasAtivas(count: Int, sectorName: String) {
        val sector = sectorRepository.findByName(sectorName)
            ?: throw IllegalStateException("Setor $sectorName nao encontrado")

        repeat(count) { index ->
            parkingStayRepository.save(
                ParkingStay(
                    plate = "ACTIVE$index",
                    entryAt = LocalDateTime.now().minusMinutes((index + 1).toLong()),
                    sector = sector,
                    hourlyRateAtEntry = BigDecimal("10.00"),
                ),
            )
        }
    }

    @Quando("consulto revenue para data {string} e setor {string}")
    fun quandoConsultoRevenue(date: String, sector: String) {
        val payload =
            """
            {
              "date": "$date",
              "sector": "$sector"
            }
            """.trimIndent()

        val response = mockMvc.perform(
            get("/revenue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload),
        ).andReturn().response

        lastStatus = response.status
        lastJson = objectMapper.readTree(response.contentAsString)
    }

    @Entao("o status HTTP deve ser {int}")
    fun entaoStatusHTTP(expectedStatus: Int) {
        assertEquals(expectedStatus, lastStatus)
    }

    @Entao("o evento da resposta webhook deve ser {string}")
    fun entaoEventoWebhook(expectedEvent: String) {
        assertEquals(expectedEvent, lastJson?.get("event")?.asText())
    }

    @Entao("o valor final da resposta webhook deve ser {string}")
    fun entaoValorFinalWebhook(expectedFinalAmount: String) {
        val expected = converterDecimal(expectedFinalAmount, scale = 2)
        val actual = converterDecimal(lastJson?.get("finalAmount")?.asText().orEmpty(), scale = 2)
        assertEquals(expected, actual)
    }

    @Entao("a mensagem da resposta webhook deve conter {string}")
    fun entaoMensagemWebhookDeveConter(expectedContent: String) {
        val message = lastJson?.get("message")?.asText().orEmpty()
        assertTrue(message.contains(expectedContent), "Mensagem atual: $message")
    }

    @Entao("o amount da resposta revenue deve ser {string}")
    fun entaoAmountRevenue(expectedAmount: String) {
        val expected = converterDecimal(expectedAmount, scale = 2)
        val actual = converterDecimal(lastJson?.get("amount")?.asText().orEmpty(), scale = 2)
        assertEquals(expected, actual)
    }

    @Entao("a moeda da resposta revenue deve ser {string}")
    fun entaoMoedaRevenue(expectedCurrency: String) {
        assertEquals(expectedCurrency, lastJson?.get("currency")?.asText())
    }

    private fun executarWebhook(payload: String) {
        val response = mockMvc.perform(
            post("/webhook")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload),
        ).andReturn().response

        lastStatus = response.status
        lastJson = objectMapper.readTree(response.contentAsString)
    }

    private fun converterDecimal(value: String, scale: Int): BigDecimal {
        return value.replace(',', '.').toBigDecimal().setScale(scale)
    }
}
