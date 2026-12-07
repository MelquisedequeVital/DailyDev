package com.pdm.dailydev.ui.licoes

import com.pdm.dailydev.filtro.FaixaDificuldade
import com.pdm.dailydev.filtro.FiltroLicoes
import com.pdm.dailydev.filtro.OrdemLicoes
import com.pdm.dailydev.model.Assunto
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.Questao
import com.pdm.dailydev.ui.telas.licoes.montarLicoesUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LicoesUiStateTest {

    private val kotlin = Assunto(nome = "Kotlin")
    private val git = Assunto(nome = "Git")
    private val questao = Questao(enunciado = "?", alternativas = listOf("A", "B"), indiceCorreto = 0)

    private fun licao(titulo: String, assunto: Assunto, dificuldade: Int) =
        Licao(titulo = titulo, textoExplicacao = "", questoes = listOf(questao), assunto = assunto, dificuldade = dificuldade)

    private val facilKotlin = licao("B fácil", kotlin, 2)
    private val medioGit = licao("C médio", git, 5)
    private val dificilKotlin = licao("A difícil", kotlin, 8)
    private val catalogo = listOf(facilKotlin, medioGit, dificilKotlin)

    @Test
    fun `agrupa por assunto mantendo a ordem do filtro`() {
        val estado = montarLicoesUiState(catalogo, emptyList(), FiltroLicoes(ordem = OrdemLicoes.ALFABETICA))

        assertEquals(listOf("Kotlin", "Git"), estado.secoes.map { it.assunto })
        assertEquals(listOf(dificilKotlin, facilKotlin), estado.secoes.first().licoes)
        assertFalse(estado.nenhumResultado)
    }

    @Test
    fun `sem filtro nao deixa limpar e filtro sem resultado avisa`() {
        assertFalse(montarLicoesUiState(catalogo, emptyList(), FiltroLicoes()).podeLimparFiltros)

        val semResultado = montarLicoesUiState(
            catalogo, emptyList(), FiltroLicoes(assunto = "git", faixa = FaixaDificuldade.FACIL)
        )
        assertTrue(semResultado.podeLimparFiltros)
        assertTrue(semResultado.nenhumResultado)
    }
}
