package com.pdm.dailydev.ui.telas.licao

import androidx.lifecycle.ViewModel
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.ui.telas.licao.etapas.EtapaExplicacao
import com.pdm.dailydev.ui.telas.licao.etapas.EtapaLicao
import com.pdm.dailydev.ui.telas.licao.etapas.Transicao
import com.pdm.dailydev.ui.telas.licao.etapas.respostasOrdenadas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Guarda a etapa atual e as respostas da lição.
 * As etapas dizem o que vem a seguir (Transicao); este ViewModel aplica.
 */
class LicaoViewModel(private val licao: Licao) : ViewModel() {

    private var etapaAtual: EtapaLicao = EtapaExplicacao()
    private val respostas = mutableMapOf<Int, Int>()

    private val _uiState = MutableStateFlow(etapaAtual.toUiState(licao, respostas))
    val uiState: StateFlow<LicaoUiState> = _uiState.asStateFlow()

    fun selecionarAlternativa(indiceAlternativa: Int) {
        val atual = _uiState.value as? LicaoUiState.QuestaoAtual ?: return
        respostas[atual.indice] = indiceAlternativa
        atualizarUiState()
    }

    fun avancar(onConcluirLicao: (List<Int>) -> Unit) {
        aplicar(etapaAtual.avancar(licao), onConcluir = onConcluirLicao, onSair = {})
    }

    fun voltar(onSairDaLicao: () -> Unit) {
        aplicar(etapaAtual.voltar(), onConcluir = {}, onSair = onSairDaLicao)
    }

    private fun aplicar(
        transicao: Transicao,
        onConcluir: (List<Int>) -> Unit,
        onSair: () -> Unit
    ) {
        when (transicao) {
            is Transicao.Ir -> {
                etapaAtual = transicao.etapa
                atualizarUiState()
            }
            Transicao.Concluir -> onConcluir(licao.respostasOrdenadas(respostas))
            Transicao.Sair -> onSair()
        }
    }

    private fun atualizarUiState() {
        _uiState.value = etapaAtual.toUiState(licao, respostas)
    }
}
