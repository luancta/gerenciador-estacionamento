package com.luancta.gerenciador.estacionamento.application.port.out.garage

import com.luancta.gerenciador.estacionamento.application.model.garage.GarageSnapshotModel

interface FetchGarageSnapshotPort {
    fun fetchSnapshot(): GarageSnapshotModel
}
