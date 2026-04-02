package com.luancta.gerenciador.estacionamento.web.controller

import com.luancta.gerenciador.estacionamento.web.dto.request.RevenueRequest
import com.luancta.gerenciador.estacionamento.web.dto.response.ApiErrorResponse
import com.luancta.gerenciador.estacionamento.web.dto.response.RevenueResponse
import com.luancta.gerenciador.estacionamento.web.service.RevenueService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
@RestController
class RevenueController(
    private val revenueService: RevenueService,
) {
    @GetMapping("/revenue")
    @Operation(
        summary = "Calcula faturamento do dia por setor",
        description = "Retorna o valor total de faturamento (soma de finalAmount) para um setor em uma data específica. " +
            "Considera apenas estadias finalizadas (EXIT) no período do dia em UTC.",
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Faturamento calculado com sucesso",
                content = [Content(schema = Schema(implementation = RevenueResponse::class))],
            ),
            ApiResponse(
                responseCode = "400",
                description = "Payload inválido (data ou setor vazio/nulo)",
                content = [Content(schema = Schema(implementation = ApiErrorResponse::class))],
            ),
        ],
    )
    fun getRevenue(@Valid @RequestBody request: RevenueRequest): RevenueResponse {
        return revenueService.calculateRevenue(request)
    }
}
