package com.pdm.dailydev.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pdm.dailydev.DailyDevApplication
import com.pdm.dailydev.data.SessaoRepository
import com.pdm.dailydev.filtro.FiltroLicoes
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.Usuario
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Temporário: repassa o estado da SessaoRepository até cada tela ter o próprio ViewModel. */
class AppViewModel(
    private val sessao: SessaoRepository
) : ViewModel() {

    companion object {
        /** Monta o AppViewModel com as dependências do AppContainer. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as DailyDevApplication).container
                AppViewModel(container.sessaoRepository)
            }
        }
    }

    val usuario: StateFlow<Usuario> = sessao.usuario
    val catalogoLicoes: StateFlow<List<Licao>> = sessao.catalogo
    val proximaLicao: StateFlow<Licao?> = sessao.proximaLicao
    val carregando: StateFlow<Boolean> = sessao.carregando
    val erro: StateFlow<String?> = sessao.erro
    val filtro: StateFlow<FiltroLicoes> = sessao.filtroLicoes

    fun carregarLicoes() = sessao.carregarLicoes()

    /** Registra a tentativa e retorna a próxima lição recomendada (ou null se acabaram). */
    fun concluirLicao(licaoConcluida: Licao, respostasEscolhidas: List<Int>): Licao? {
        sessao.concluirLicao(licaoConcluida, respostasEscolhidas)
        return sessao.proximaLicao.value
    }

    fun atualizarApelido(novo: String) = sessao.atualizarApelido(novo)

    fun excluirConta(aoTerminar: (sucesso: Boolean) -> Unit) {
        viewModelScope.launch { aoTerminar(sessao.excluirConta()) }
    }

    fun atualizarFiltro(novo: FiltroLicoes) = sessao.atualizarFiltro(novo)
}
