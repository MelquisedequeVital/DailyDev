package com.pdm.dailydev.ui.menu

import com.pdm.dailydev.model.Assunto
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.NivelUsuario
import com.pdm.dailydev.model.Questao
import com.pdm.dailydev.model.Usuario
import com.pdm.dailydev.ui.telas.menu.montarMenuUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuUiStateTest {

    private val licao = Licao(
        titulo = "Teste",
        textoExplicacao = "",
        assunto = Assunto(nome = "Kotlin"),
        dificuldade = 1,
        questoes = listOf(
            Questao("Q1", listOf("a", "b"), indiceCorreto = 1),
            Questao("Q2", listOf("a", "b"), indiceCorreto = 0)
        )
    )

    @Test
    fun `resume o perfil e o progresso do aluno`() {
        val usuario = Usuario(nome = "bia", email = "bia@dailydev.com", senhaHash = "")
            .copy(nivel = NivelUsuario.INTERMEDIARIO)
            .registrarTentativa(licao, listOf(0, 0)) // 1 de 2: feita, não dominada
            .registrarTentativa(licao, listOf(1, 0)) // 2 de 2: agora dominada

        val estado = montarMenuUiState(usuario)

        assertEquals("bia", estado.apelido)
        assertEquals("B", estado.inicial)
        assertEquals("bia@dailydev.com", estado.email)
        assertEquals("Intermediário", estado.nivelTitulo)
        assertEquals(1, estado.licoesFeitas)
        assertEquals(1, estado.licoesDominadas)
        assertFalse(estado.excluindo)
    }

    @Test
    fun `marca quando a exclusao esta em andamento`() {
        val usuario = Usuario(nome = "Dev", email = "", senhaHash = "")
        assertTrue(montarMenuUiState(usuario, excluindo = true).excluindo)
    }
}
