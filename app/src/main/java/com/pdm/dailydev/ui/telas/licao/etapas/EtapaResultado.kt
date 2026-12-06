package com.pdm.dailydev.ui.telas.licao.etapas

import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.ui.telas.licao.LicaoUiState

class EtapaResultado : EtapaLicao {
    override fun toUiState(licao: Licao, respostas: Map<Int, Int>): LicaoUiState {
        return LicaoUiState.Resultado(
            acertos = licao.calcularAcertos(licao.respostasOrdenadas(respostas)),
            totalQuestoes = licao.questoes.size,
            totalEtapas = licao.totalEtapas()
        )
    }

    override fun avancar(licao: Licao): Transicao = Transicao.Concluir

    override fun voltar(): Transicao = Transicao.Sair
}
