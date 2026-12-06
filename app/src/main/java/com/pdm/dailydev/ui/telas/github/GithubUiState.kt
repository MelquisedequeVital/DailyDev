package com.pdm.dailydev.ui.telas.github

import com.pdm.dailydev.model.GithubRepo

/** Tudo o que a tela de materiais do GitHub pode mostrar. */
sealed interface GithubUiState {
    data object Carregando : GithubUiState
    data class Erro(val mensagem: String) : GithubUiState
    data object Vazio : GithubUiState
    data class Sucesso(val repositorios: List<GithubRepo>) : GithubUiState
}
