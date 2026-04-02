package com.luancta.gerenciador.estacionamento.application.port.`in`.garage

import com.luancta.gerenciador.estacionamento.application.usecase.garage.ImportGarageSnapshotResult

interface BootstrapGaragePort {
    fun execute(): ImportGarageSnapshotResult
}
