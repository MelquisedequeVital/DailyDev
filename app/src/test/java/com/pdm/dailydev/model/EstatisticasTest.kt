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
}
