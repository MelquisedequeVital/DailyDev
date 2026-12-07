package com.pdm.dailydev.ui.principal

import com.pdm.dailydev.model.Assunto
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.Questao
import com.pdm.dailydev.model.Usuario
import com.pdm.dailydev.ui.telas.principal.montarPrincipalUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrincipalUiStateTest {

    private fun licao(titulo: String) = Licao(
        titulo = titulo,
        textoExplicacao = "Explicação",
        assunto = Assunto(nome = "Kotlin"),
        dificuldade = 1,
        questoes = listOf(Questao("Q1", listOf("a", "b"), indiceCorreto = 1))
    )

    private val primeira = licao("Primeira")
    private val segunda = licao("Segunda")
    private val catalogo = listOf(primeira, segunda)
    private val aluno = Usuario(nome = "Ana", email = "ana@dailydev.com", senhaHash = "")

    @Test
    fun `historico vem do mais recente para o mais antigo com o titulo da licao`() {
        val usuario = aluno
            .registrarTentativa(primeira, listOf(1))
            .registrarTentativa(segunda, listOf(0))

        val estado = montarPrincipalUiState(usuario, catalogo, null, carregando = false, erro = null)

        assertEquals(listOf("Segunda", "Primeira"), estado.historicoRecente.map { it.titulo })
        assertEquals(1, estado.licoesDominadas)
        assertEquals(2, estado.totalLicoes)
        assertEquals("Ana", estado.nomeAluno)
    }

    @Test
    fun `botao muda conforme carregando, erro e licao disponivel`() {
        val carregando = montarPrincipalUiState(aluno, catalogo, primeira, carregando = true, erro = null)
        assertEquals("Carregando lições...", carregando.textoBotao)
        assertFalse(carregando.botaoAtivo)

        val comErro = montarPrincipalUiState(aluno, catalogo, null, carregando = false, erro = "Falhou")
        assertEquals("Tentar novamente", comErro.textoBotao)
        assertTrue(comErro.botaoAtivo)
        assertTrue(comErro.mostrarTentarNovamente)

        val pronto = montarPrincipalUiState(aluno, catalogo, primeira, carregando = false, erro = null)
        assertEquals("Iniciar Lição Recomendada", pronto.textoBotao)
        assertTrue(pronto.botaoAtivo)

        val acabou = montarPrincipalUiState(aluno, catalogo, null, carregando = false, erro = null)
        assertEquals("Todas as lições concluídas", acabou.textoBotao)
        assertFalse(acabou.botaoAtivo)
    }
}
