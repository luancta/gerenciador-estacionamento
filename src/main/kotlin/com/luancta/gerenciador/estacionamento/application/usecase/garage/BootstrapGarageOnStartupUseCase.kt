package com.luancta.gerenciador.estacionamento.application.usecase.garage

import com.luancta.gerenciador.estacionamento.application.port.`in`.garage.BootstrapGaragePort
import com.luancta.gerenciador.estacionamento.application.port.out.garage.FetchGarageSnapshotPort
import org.springframework.stereotype.Service

@Service
class BootstrapGarageOnStartupUseCase(
    private val fetchGarageSnapshotPort: FetchGarageSnapshotPort,
    private val importGarageSnapshotUseCase: ImportGarageSnapshotUseCase,
) : BootstrapGaragePort {

    override fun execute(): ImportGarageSnapshotResult {
        val snapshot = fetchGarageSnapshotPort.fetchSnapshot()
        return importGarageSnapshotUseCase.execute(snapshot)
    }
}
