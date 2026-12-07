package com.pdm.dailydev.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID

class EstatisticasTest {

    private val aluno = UUID.randomUUID()
    private val licaoA = UUID.randomUUID()
    private val licaoB = UUID.randomUUID()

    private fun tentativa(licao: UUID, acertos: Int, total: Int = 10) =
        Tentativa(usuarioId = aluno, licaoId = licao, acertos = acertos, totalQuestoes = total)

    @Test
    fun `historico vazio nao tem licoes feitas nem dominadas`() {
        assertEquals(0, emptyList<Tentativa>().licoesFeitas())
        assertEquals(0, emptyList<Tentativa>().licoesDominadas())
    }

    @Test
    fun `licoes feitas conta cada licao uma vez`() {
        val historico = listOf(tentativa(licaoA, 3), tentativa(licaoA, 5), tentativa(licaoB, 1))
        assertEquals(2, historico.licoesFeitas())
    }

    @Test
    fun `licao dominada usa a melhor tentativa e o limiar de 70 por cento`() {
        val historico = listOf(
            tentativa(licaoA, 3), tentativa(licaoA, 7), // melhor = 70%: dominada
            tentativa(licaoB, 6)                        // 60%: não dominada
        )
        assertEquals(1, historico.licoesDominadas())
    }

    // RF05: pontuação 0 a 100 por conteúdo
    private val kotlin = Assunto(nome = "Kotlin")
    private val git = Assunto(nome = "Git")
    private val questoes = listOf(
        Questao("Q1", listOf("a", "b"), indiceCorreto = 0),
        Questao("Q2", listOf("a", "b"), indiceCorreto = 0)
    )
    private fun licao(assunto: Assunto) =
        Licao(titulo = "L", textoExplicacao = "E", questoes = questoes, assunto = assunto, dificuldade = 1)

    @Test
    fun `conteudo sem tentativas tem pontuacao zero`() {
        val catalogo = listOf(licao(kotlin), licao(git))

        val pontuacoes = emptyList<Tentativa>().pontuacaoPorConteudo(catalogo)

        assertEquals(listOf(PontuacaoConteudo(kotlin, 0), PontuacaoConteudo(git, 0)), pontuacoes)
    }

    @Test
    fun `pontuacao usa a melhor tentativa de cada licao`() {
        val l = licao(kotlin)
        val historico = listOf(tentativa(l.id, 1, total = 2), tentativa(l.id, 2, total = 2))

        assertEquals(100, historico.pontuacaoPorConteudo(listOf(l)).single().pontuacao)
    }

    @Test
    fun `licao nao feita conta zero na media do conteudo`() {
        val feita = licao(kotlin)
        val naoFeita = licao(kotlin)
        val historico = listOf(tentativa(feita.id, 1, total = 2)) // 50%

        // (50 + 0) / 2 = 25
        assertEquals(25, historico.pontuacaoPorConteudo(listOf(feita, naoFeita)).single().pontuacao)
    }

    @Test
    fun `tentativas de outro conteudo nao mudam a pontuacao`() {
        val lKotlin = licao(kotlin)
        val lGit = licao(git)
        val historico = listOf(tentativa(lGit.id, 2, total = 2))

        val pontuacoes = historico.pontuacaoPorConteudo(listOf(lKotlin, lGit))

        assertEquals(0, pontuacoes.first { it.assunto == kotlin }.pontuacao)
        assertEquals(100, pontuacoes.first { it.assunto == git }.pontuacao)
    }
}
