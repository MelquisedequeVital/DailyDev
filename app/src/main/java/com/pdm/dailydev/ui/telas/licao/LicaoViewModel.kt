package com.pdm.dailydev.ui.telas.licao

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pdm.dailydev.DailyDevApplication
import com.pdm.dailydev.data.SessaoRepository
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.ui.telas.licao.etapas.EtapaExplicacao
import com.pdm.dailydev.ui.telas.licao.etapas.EtapaLicao
import com.pdm.dailydev.ui.telas.licao.etapas.Transicao
import com.pdm.dailydev.ui.telas.licao.etapas.respostasOrdenadas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * Guarda a etapa atual e as respostas da lição.
 * As etapas dizem o que vem a seguir (Transicao); este ViewModel aplica.
 * Ao concluir, registra na sessão e publica em [saida] para onde a tela deve ir.
 */
class LicaoViewModel(
    licaoId: UUID,
    private val sessao: SessaoRepository
) : ViewModel() {

    /** A lição desta tela (não muda); null se o id não existe no catálogo. */
    val licao: Licao? = sessao.buscarLicao(licaoId)

    private var etapaAtual: EtapaLicao = EtapaExplicacao()
    private val respostas = mutableMapOf<Int, Int>()

    private val _uiState = MutableStateFlow(estadoDaEtapa())
    val uiState: StateFlow<LicaoUiState> = _uiState.asStateFlow()

    // Para onde ir (null = continuar na lição). Lição inexistente: volta direto ao início.
    private val _saida = MutableStateFlow<SaidaLicao?>(if (licao == null) SaidaLicao.Inicio else null)
    val saida: StateFlow<SaidaLicao?> = _saida.asStateFlow()

    fun selecionarAlternativa(indiceAlternativa: Int) {
        val atual = _uiState.value as? LicaoUiState.QuestaoAtual ?: return
        respostas[atual.indice] = indiceAlternativa
        atualizarUiState()
    }

    /** Botão principal: avança a etapa; no resultado, conclui e abre a próxima lição recomendada. */
    fun avancar() {
        val licao = licao ?: return
        aplicar(etapaAtual.avancar(licao), irParaProxima = true)
    }

    /** "Voltar ao início" no resultado: conclui e volta para o Início. */
    fun concluirEVoltar() {
        val licao = licao ?: return
        if (_uiState.value !is LicaoUiState.Resultado) return
        aplicar(etapaAtual.avancar(licao), irParaProxima = false)
    }

    /** Seta ou gesto de voltar: no resultado conclui; nas outras etapas volta uma. */
    fun voltar() {
        if (_uiState.value is LicaoUiState.Resultado) {
            concluirEVoltar()
        } else {
            aplicar(etapaAtual.voltar(), irParaProxima = false)
        }
    }

    private fun aplicar(transicao: Transicao, irParaProxima: Boolean) {
        // Já está saindo (ex.: toque duplo durante a animação): ignora para não registrar duas vezes
        if (_saida.value != null) return

        when (transicao) {
            is Transicao.Ir -> {
                etapaAtual = transicao.etapa
                atualizarUiState()
            }
            Transicao.Concluir -> concluir(irParaProxima)
            Transicao.Sair -> _saida.update { SaidaLicao.Voltar }
        }
    }

    private fun concluir(irParaProxima: Boolean) {
        val licao = licao ?: return
        sessao.concluirLicao(licao, licao.respostasOrdenadas(respostas))

        // A sessão já recalculou a próxima lição: abre ela ou volta ao início
        val proxima = sessao.proximaLicao.value
        _saida.update {
            if (irParaProxima && proxima != null) SaidaLicao.AbrirLicao(proxima.id) else SaidaLicao.Inicio
        }
    }

    private fun atualizarUiState() {
        _uiState.update { estadoDaEtapa() }
    }

    private fun estadoDaEtapa(): LicaoUiState =
        licao?.let { etapaAtual.toUiState(it, respostas) } ?: LicaoUiState.NaoEncontrada

    companion object {
        /** Monta o LicaoViewModel da lição [licaoId] com a sessão do AppContainer. */
        fun factory(licaoId: UUID): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as DailyDevApplication).container
                LicaoViewModel(licaoId, container.sessaoRepository)
            }
        }
    }
}
