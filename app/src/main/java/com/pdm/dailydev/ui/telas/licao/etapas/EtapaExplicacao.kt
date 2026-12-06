package com.pdm.dailydev.ui.telas.licao.etapas

import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.ui.telas.licao.LicaoUiState

class EtapaExplicacao : EtapaLicao {
    override fun toUiState(licao: Licao, respostas: Map<Int, Int>): LicaoUiState {
        return LicaoUiState.Explicacao(
            texto = licao.textoExplicacao,
            totalEtapas = licao.totalEtapas()
        )
    }

    override fun avancar(licao: Licao): Transicao = Transicao.Ir(EtapaQuestao(indice = 0))

    override fun voltar(): Transicao = Transicao.Sair
}
