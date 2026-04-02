package com.luancta.gerenciador.estacionamento.web.controller

import com.luancta.gerenciador.estacionamento.web.dto.request.WebhookRequest
import com.luancta.gerenciador.estacionamento.web.dto.response.ApiErrorResponse
import com.luancta.gerenciador.estacionamento.web.dto.response.WebhookResponse
import com.luancta.gerenciador.estacionamento.web.service.WebhookApplicationService
import com.luancta.gerenciador.estacionamento.web.service.WebhookPayloadLogger
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class WebhookController(
    private val webhookApplicationService: WebhookApplicationService,
    private val webhookPayloadLogger: WebhookPayloadLogger,
) {

    @PostMapping("/webhook")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
        summary = "Processa webhook de evento de estacionamento",
        description = "Processa eventos de entrada (ENTRY), estacionamento (PARKED) ou saída (EXIT) do veículo. " +
            "Quando o setor é informado no ENTRY, o horário é validado com base em open_hour/close_hour importados do simulador. " +
            "No PARKED, sincroniza ocupação com o simulador antes de associar a vaga, mantendo a base local como fonte de verdade " +
            "quando existe estadia ativa com vaga associada. " +
            "No EXIT, a cobrança considera apenas as horas dentro do horário de funcionamento do setor, adiciona taxa fixa de pernoite quando a estadia atravessa o fechamento e, ao ultrapassar duration_limit_minutes, soma multa fixa e o valor do total de horas de permanência.",
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Evento processado com sucesso",
                content = [Content(schema = Schema(implementation = WebhookResponse::class))],
            ),
            ApiResponse(
                responseCode = "400",
                description = "Payload inválido (coordenadas faltando para PARKED, placa vazia, etc.)",
                content = [Content(schema = Schema(implementation = ApiErrorResponse::class))],
            ),
            ApiResponse(
                responseCode = "404",
                description = "Recurso não encontrado (estadia ativa não encontrada, vaga não encontrada)",
                content = [Content(schema = Schema(implementation = ApiErrorResponse::class))],
            ),
            ApiResponse(
                responseCode = "409",
                description = "Conflito (ENTRY/PARKED fora do horário do setor, vaga já ocupada, setor fechado, conflito de lock otimista)",
                content = [Content(schema = Schema(implementation = ApiErrorResponse::class))],
            ),
        ],
    )
    fun webhook(@Valid @RequestBody request: WebhookRequest): WebhookResponse {
        webhookPayloadLogger.log(request)
        return webhookApplicationService.processWebhook(request)
    }
}
