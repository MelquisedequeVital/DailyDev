package com.pdm.dailydev.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UsuarioTest {

    private val licao = Licao(
        titulo = "Teste",
        textoExplicacao = "Explicação",
        assunto = Assunto(nome = "Kotlin"),
        dificuldade = 1,
        questoes = listOf(
            Questao("Q1", listOf("a", "b"), indiceCorreto = 1),
            Questao("Q2", listOf("a", "b"), indiceCorreto = 0)
        )
    )

    private val usuario = Usuario(nome = "Dev", email = "teste@dailydev.com", senhaHash = "")

    @Test
    fun `criar tentativa corrige as respostas sem mudar o aluno`() {
        val tentativa = usuario.criarTentativa(licao, listOf(1, 1))

        assertEquals(1, tentativa.acertos)
        assertEquals(2, tentativa.totalQuestoes)
        assertEquals(usuario.id, tentativa.usuarioId)
        assertTrue(usuario.historico.isEmpty())
    }

    @Test
    fun `registrar tentativa devolve uma copia com o historico novo`() {
        val depois = usuario.registrarTentativa(licao, listOf(1, 0))

        assertTrue(usuario.historico.isEmpty())
        assertEquals(1, depois.historico.size)
        assertEquals(2, depois.historico.single().acertos)
        assertEquals(usuario.id, depois.id)
    }
}
