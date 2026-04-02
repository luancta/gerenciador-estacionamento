package com.luancta.gerenciador.estacionamento.web.dto.request

import com.fasterxml.jackson.annotation.JsonProperty
import com.luancta.gerenciador.estacionamento.web.enum.WebhookEventType
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import java.time.LocalDateTime

@Schema(description = "Payload para webhook de eventos de estacionamento (ENTRY, PARKED, EXIT)")
data class WebhookRequest(
    @field:NotNull
    @JsonProperty("event_type")
    @Schema(description = "Tipo de evento: ENTRY, PARKED ou EXIT", example = "PARKED")
    val eventType: WebhookEventType,
    @field:NotBlank
    @JsonProperty("license_plate")
    @Schema(description = "Placa do veículo (normalizada para maiúsculas)", example = "ABC1234")
    val licensePlate: String,
    @Schema(description = "ID do setor retornado pelo simulador. Opcional no ENTRY; quando enviado, permite validar o horario de funcionamento do setor já no check-in", example = "1")
    val sectorId: Long? = null,
    @Schema(description = "Nome do setor retornado pelo simulador. Opcional no ENTRY; alternativa ao sectorId para validar o horario do setor", example = "A")
    val sector: String? = null,
    @Schema(description = "Data/hora de entrada no formato ISO 8601 UTC. Quando o setor é informado, o ENTRY é validado contra open_hour/close_hour daquele setor", example = "2025-01-01T12:00:00Z")
    @JsonProperty("entry_time")
    val entryTime: LocalDateTime? = null,
    @Schema(description = "Data/hora de saída no formato ISO 8601 UTC. EXIT cobra apenas horas operacionais do setor associado, adiciona taxa de pernoite quando houver fechamento atravessado e, se duration_limit_minutes for ultrapassado, soma multa fixa e o valor do total de horas de permanência", example = "2025-01-01T13:00:00Z")
    @JsonProperty("exit_time")
    val exitTime: LocalDateTime? = null,
    @Schema(description = "Latitude da vaga (obrigatório para PARKED)", example = "-23.561684")
    val lat: BigDecimal? = null,
    @Schema(description = "Longitude da vaga (obrigatório para PARKED)", example = "-46.655981")
    val lng: BigDecimal? = null,
)
