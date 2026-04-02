package com.luancta.gerenciador.estacionamento.web.dto.response

import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
@Schema(description = "Resposta com o faturamento do dia para um setor")
data class RevenueResponse(
    @Schema(description = "Valor total de faturamento em reais", example = "150.50")
    val amount: Double,
    @Schema(description = "Moeda ISO 4217", example = "BRL")
    val currency: String,
    @Schema(description = "Data/hora da consulta em UTC", example = "2026-03-28T22:10:00Z")
    val timestamp: Instant,
)
