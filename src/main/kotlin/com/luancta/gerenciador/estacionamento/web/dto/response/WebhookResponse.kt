package com.luancta.gerenciador.estacionamento.web.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import com.luancta.gerenciador.estacionamento.web.enum.WebhookEventType
import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Resposta do webhook com resultado do evento processado")
data class WebhookResponse(
    @Schema(description = "Tipo de evento processado", example = "PARKED")
    val event: WebhookEventType,
    @Schema(description = "ID da estadia criada/modificada", example = "123")
    val stayId: Long? = null,
    @Schema(description = "Tarifa horária aplicada no momento do PARKED", example = "9.00")
    val appliedRate: BigDecimal? = null,
    @Schema(description = "Valor final cobrado no EXIT", example = "18.00")
    val finalAmount: BigDecimal? = null,
    @Schema(description = "Mensagem descritiva do resultado", example = "Spot associated to active stay")
    val message: String,
)
