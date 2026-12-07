package com.pdm.dailydev.ui.telas.licao

import java.util.UUID

/** Para onde a tela da lição deve ir. Quem decide é o LicaoViewModel; quem navega é a tela. */
sealed interface SaidaLicao {
    /** Volta para a tela anterior (saiu antes de terminar). */
    data object Voltar : SaidaLicao

    /** Volta para o Início. */
    data object Inicio : SaidaLicao

    /** Abre a próxima lição recomendada. */
    data class AbrirLicao(val licaoId: UUID) : SaidaLicao
}
