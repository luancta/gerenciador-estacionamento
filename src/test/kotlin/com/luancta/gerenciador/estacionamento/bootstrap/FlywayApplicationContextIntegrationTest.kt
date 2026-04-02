package com.luancta.gerenciador.estacionamento.bootstrap

import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles

@SpringBootTest
@ActiveProfiles("flyway")
@Tag("flyway")
class FlywayApplicationContextIntegrationTest {

    @Test
    fun `deve carregar o contexto com Flyway habilitado e schema validado`() {
    }
}
