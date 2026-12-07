package com.pdm.dailydev.ui.telas.menu

import com.pdm.dailydev.model.Usuario
import com.pdm.dailydev.model.licoesDominadas
import com.pdm.dailydev.model.licoesFeitas

/**
 * Tudo o que a tela Menu precisa para se desenhar, já calculado.
 * Os diálogos (editar apelido, confirmar exclusão) não ficam aqui: são estado só da tela.
 */
data class MenuUiState(
    val apelido: String = "",
    val email: String = "",
    val nivelTitulo: String = "",
    val licoesFeitas: Int = 0,
    val licoesDominadas: Int = 0,
    /** true enquanto a exclusão da conta está em andamento no banco. */
    val excluindo: Boolean = false
) {
    /** Letra mostrada no avatar. */
    val inicial: String
        get() = apelido.take(1).uppercase()
}

/**
 * Avisos que acontecem uma vez só (mostrar um Toast, navegar).
 * Não fazem parte do MenuUiState: se fizessem, apareceriam de novo ao girar a tela.
 */
sealed interface MenuEvento {
    data object ContaExcluida : MenuEvento
    data object FalhaAoExcluirConta : MenuEvento
}

/** Monta o estado do Menu a partir do aluno. Função pura: fácil de testar. */
fun montarMenuUiState(usuario: Usuario, excluindo: Boolean = false): MenuUiState =
    MenuUiState(
        apelido = usuario.nome,
        email = usuario.email,
        nivelTitulo = usuario.nivel.titulo,
        licoesFeitas = usuario.historico.licoesFeitas(),
        licoesDominadas = usuario.historico.licoesDominadas(),
        excluindo = excluindo
    )
