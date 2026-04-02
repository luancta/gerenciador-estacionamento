package com.luancta.gerenciador.estacionamento.web

import com.fasterxml.jackson.databind.Module
import com.fasterxml.jackson.databind.module.SimpleModule
import com.luancta.gerenciador.estacionamento.web.dto.request.FlexibleInstantDeserializer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Instant

@Configuration
class JacksonConfig {
    @Bean
    fun flexibleInstantModule(): Module =
        SimpleModule("FlexibleInstantModule")
            .addDeserializer(Instant::class.java, FlexibleInstantDeserializer())
}
