package com.pdm.dailydev.ui.telas.licao.etapas

import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.ui.telas.licao.LicaoUiState

class EtapaQuestao(private val indice: Int) : EtapaLicao {
    override fun toUiState(licao: Licao, respostas: Map<Int, Int>): LicaoUiState {
        return LicaoUiState.QuestaoAtual(
            indice = indice,
            questao = licao.questoes[indice],
            alternativaSelecionada = respostas[indice],
            totalEtapas = licao.totalEtapas(),
            isUltimaQuestao = indice == licao.questoes.lastIndex
        )
    }

    override fun avancar(licao: Licao): Transicao {
        val proximoIndice = indice + 1
        return if (proximoIndice < licao.questoes.size) {
            Transicao.Ir(EtapaQuestao(proximoIndice))
        } else {
            Transicao.Ir(EtapaResultado())
        }
    }

    override fun voltar(): Transicao {
        return if (indice == 0) {
            Transicao.Ir(EtapaExplicacao())
        } else {
            Transicao.Ir(EtapaQuestao(indice - 1))
        }
    }
}
