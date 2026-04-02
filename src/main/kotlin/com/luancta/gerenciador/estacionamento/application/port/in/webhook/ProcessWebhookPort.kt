package com.luancta.gerenciador.estacionamento.application.port.`in`.webhook

import com.luancta.gerenciador.estacionamento.application.model.webhook.ProcessWebhookCommand
import com.luancta.gerenciador.estacionamento.application.model.webhook.ProcessWebhookResult

interface ProcessWebhookPort {
    fun execute(command: ProcessWebhookCommand): ProcessWebhookResult
}
