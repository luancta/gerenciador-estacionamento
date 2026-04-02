package com.luancta.gerenciador.estacionamento.web.dto.request

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate
@Schema(description = "Query para consulta de faturamento do dia por setor")
data class RevenueRequest(
    @field:NotNull
    @Schema(description = "Data do faturamento no formato YYYY-MM-DD", example = "2026-03-28")
    val date: LocalDate,
    @field:NotBlank
    @Schema(description = "Nome do setor", example = "A")
    val sector: String,
)
