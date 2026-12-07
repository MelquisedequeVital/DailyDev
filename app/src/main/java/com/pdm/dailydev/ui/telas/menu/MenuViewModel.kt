package com.pdm.dailydev.ui.telas.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pdm.dailydev.DailyDevApplication
import com.pdm.dailydev.data.SessaoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Perfil do aluno: troca de apelido e exclusão da conta. */
class MenuViewModel(
    private val sessao: SessaoRepository
) : ViewModel() {

    // Só desta tela: resultado da exclusão esperando a tela mostrar o aviso
    private val _resultadoExclusao = MutableStateFlow<ResultadoExclusao?>(null)

    val uiState: StateFlow<MenuUiState> = combine(
        sessao.usuario,
        _resultadoExclusao
    ) { usuario, resultadoExclusao ->
        MenuUiState(usuario, resultadoExclusao)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MenuUiState(
            usuario = sessao.usuario.value,
            resultadoExclusao = _resultadoExclusao.value
        )
    )

    fun salvarApelido(novo: String) = sessao.atualizarApelido(novo)

    /** Pede a exclusão; quando termina, o resultado aparece no uiState (a tela reage a ele). */
    fun excluirConta() {
        viewModelScope.launch {
            val sucesso = sessao.excluirConta()
            _resultadoExclusao.update {
                if (sucesso) ResultadoExclusao.SUCESSO else ResultadoExclusao.FALHA
            }
        }
    }

    /** A tela já mostrou o aviso: limpa para ele não aparecer de novo (ex.: ao girar a tela). */
    fun avisoExclusaoMostrado() {
        _resultadoExclusao.update { null }
    }

    companion object {
        /** Monta o MenuViewModel com a sessão do AppContainer. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as DailyDevApplication).container
                MenuViewModel(container.sessaoRepository)
            }
        }
    }
}
