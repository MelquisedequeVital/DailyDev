package com.pdm.dailydev.ui.telas.github

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pdm.dailydev.DailyDevApplication
import com.pdm.dailydev.data.repository.GithubRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/** Busca os repositórios do GitHub e traduz o resultado em um GithubUiState. */
class GithubViewModel(
    private val repository: GithubRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<GithubUiState>(GithubUiState.Carregando)
    val uiState: StateFlow<GithubUiState> = _uiState.asStateFlow()

    init {
        carregar()
    }

    fun tentarNovamente() = carregar()

    private fun carregar() {
        viewModelScope.launch {
            _uiState.value = GithubUiState.Carregando

            _uiState.value = try {
                repository.searchRepositories(CONSULTA).fold(
                    onSuccess = { repos ->
                        if (repos.isEmpty()) GithubUiState.Vazio else GithubUiState.Sucesso(repos)
                    },
                    onFailure = { erro -> GithubUiState.Erro(mensagemDoErro(erro)) }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                GithubUiState.Erro("Ocorreu um erro inesperado ao carregar os repositórios.")
            }
        }
    }

    private fun mensagemDoErro(erro: Throwable): String = when (erro) {
        is IOException -> "Verifique sua conexão com a internet."
        is HttpException -> "Erro HTTP: ${erro.code()}"
        else -> "Não foi possível carregar os repositórios."
    }

    companion object {
        private const val CONSULTA = "language:java"

        /** Monta o GithubViewModel com o repositório do AppContainer. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as DailyDevApplication).container
                GithubViewModel(container.githubRepository)
            }
        }
    }
}
