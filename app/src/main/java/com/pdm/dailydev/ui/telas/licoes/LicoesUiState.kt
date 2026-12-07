package com.pdm.dailydev.ui.telas.licoes

import com.pdm.dailydev.filtro.FiltroLicoes
import com.pdm.dailydev.filtro.aplicarFiltro
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.Tentativa

/** Um bloco da lista: o nome do assunto e as lições dele que passaram no filtro. */
data class SecaoAssunto(
    val assunto: String,
    val licoes: List<Licao>
)

/**
 * Tudo o que a tela Lições precisa para se desenhar, já filtrado e agrupado.
 * A tela não chama aplicarFiltro: só lê estes campos.
 */
data class LicoesUiState(
    val filtro: FiltroLicoes = FiltroLicoes(),
    val secoes: List<SecaoAssunto> = emptyList()
) {
    /** "Limpar filtros" só fica ativo quando algum filtro está marcado. */
    val podeLimparFiltros: Boolean
        get() = filtro != FiltroLicoes()

    val nenhumResultado: Boolean
        get() = secoes.isEmpty()
}

/** Aplica o filtro e agrupa por assunto, mantendo a ordem escolhida. Função pura: fácil de testar. */
fun montarLicoesUiState(
    catalogo: List<Licao>,
    historico: List<Tentativa>,
    filtro: FiltroLicoes
): LicoesUiState =
    LicoesUiState(
        filtro = filtro,
        secoes = aplicarFiltro(catalogo, historico, filtro)
            .groupBy { it.assunto }
            .map { (assunto, licoes) -> SecaoAssunto(assunto = assunto.nome, licoes = licoes) }
    )
