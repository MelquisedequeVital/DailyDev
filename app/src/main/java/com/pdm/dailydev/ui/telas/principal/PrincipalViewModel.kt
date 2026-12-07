package com.pdm.dailydev.ui.telas.principal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pdm.dailydev.DailyDevApplication
import com.pdm.dailydev.data.SessaoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Junta os dados da sessão em um único PrincipalUiState para a tela Início. */
class PrincipalViewModel(
    private val sessao: SessaoRepository
) : ViewModel() {

    // Sempre que um dos flows da sessão muda, um PrincipalUiState novo é montado
    val uiState: StateFlow<PrincipalUiState> = combine(
        sessao.usuario,
        sessao.catalogo,
        sessao.proximaLicao,
        sessao.carregando,
        sessao.erro
    ) { usuario, catalogo, proximaLicao, carregando, erro ->
        PrincipalUiState(usuario, catalogo, proximaLicao, carregando, erro)
    }.stateIn(
        scope = viewModelScope,
        // Para de observar 5 s depois que a tela sai (rotação dura menos que isso)
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PrincipalUiState(
            usuario = sessao.usuario.value,
            catalogoLicoes = sessao.catalogo.value,
            proximaLicao = sessao.proximaLicao.value,
            carregando = sessao.carregando.value,
            erro = sessao.erro.value
        )
    )

    fun tentarNovamente() = sessao.carregarLicoes()

    companion object {
        /** Monta o PrincipalViewModel com a sessão do AppContainer. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as DailyDevApplication).container
                PrincipalViewModel(container.sessaoRepository)
            }
        }
    }
}
