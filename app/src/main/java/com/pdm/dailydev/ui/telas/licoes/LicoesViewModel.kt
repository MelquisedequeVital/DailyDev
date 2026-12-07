package com.pdm.dailydev.ui.telas.licoes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pdm.dailydev.DailyDevApplication
import com.pdm.dailydev.data.SessaoRepository
import com.pdm.dailydev.filtro.FiltroLicoes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Junta catálogo, histórico e filtro em um único LicoesUiState para a tela Lições. */
class LicoesViewModel(
    private val sessao: SessaoRepository
) : ViewModel() {

    val uiState: StateFlow<LicoesUiState> = combine(
        sessao.catalogo,
        sessao.usuario,
        sessao.filtroLicoes
    ) { catalogo, usuario, filtro ->
        LicoesUiState(catalogo, usuario.historico, filtro)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LicoesUiState(
            catalogoLicoes = sessao.catalogo.value,
            historico = sessao.usuario.value.historico,
            filtro = sessao.filtroLicoes.value
        )
    )

    // O filtro é guardado na sessão para não se perder ao trocar de aba
    fun atualizarFiltro(novo: FiltroLicoes) = sessao.atualizarFiltro(novo)

    companion object {
        /** Monta o LicoesViewModel com a sessão do AppContainer. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as DailyDevApplication).container
                LicoesViewModel(container.sessaoRepository)
            }
        }
    }
}
