package com.pdm.dailydev.ui.telas.licoes

import com.pdm.dailydev.filtro.FiltroLicoes
import com.pdm.dailydev.filtro.aplicarFiltro
import com.pdm.dailydev.model.Assunto
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.Tentativa

/** Tudo o que a tela Lições mostra. Os campos de baixo são calculados a partir dos de cima. */
data class LicoesUiState(
    val catalogoLicoes: List<Licao> = emptyList(),
    val historico: List<Tentativa> = emptyList(),
    val filtro: FiltroLicoes = FiltroLicoes()
) {
    // Aplica o filtro e agrupa o resultado pelo assunto: Map<Assunto, List<Licao>>
    val licoesPorAssunto: Map<Assunto, List<Licao>> =
        aplicarFiltro(catalogoLicoes, historico, filtro).groupBy { it.assunto }

    // "Limpar filtros" só fica ativo quando algum filtro foi mudado
    val temFiltroAtivo: Boolean = filtro != FiltroLicoes()
}
