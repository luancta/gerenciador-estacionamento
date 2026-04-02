package com.luancta.gerenciador.estacionamento.web.dto.response

import io.swagger.v3.oas.annotations.media.Schema
import java.time.OffsetDateTime
@Schema(description = "Resposta de erro padrão da API")
data class ApiErrorResponse(
    @Schema(description = "Código HTTP do erro", example = "400")
    val status: Int,
    @Schema(description = "Mensagem descritiva do erro", example = "Invalid request body")
    val message: String,
    @Schema(description = "Data/hora do erro em UTC", example = "2026-03-28T22:10:00+00:00")
    val timestamp: OffsetDateTime,
)
