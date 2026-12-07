package com.pdm.dailydev.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.UUID

class NivelDevTest {

    private fun tentativa(acertos: Int, total: Int = 10) = Tentativa(
        usuarioId = UUID.randomUUID(),
        licaoId = UUID.randomUUID(),
        acertos = acertos,
        totalQuestoes = total
    )

    @Test
    fun `xp soma 10 por acerto de todas as tentativas`() {
        assertEquals(0, emptyList<Tentativa>().xpTotal())
        assertEquals(120, listOf(tentativa(3), tentativa(9), tentativa(0)).xpTotal())
    }

    @Test
    fun `nivel muda exatamente no xp minimo`() {
        assertEquals(NivelDev.ESTAGIARIO, NivelDev.doXp(0))
        assertEquals(NivelDev.ESTAGIARIO, NivelDev.doXp(99))
        assertEquals(NivelDev.JUNIOR, NivelDev.doXp(100))
        assertEquals(NivelDev.PLENO, NivelDev.doXp(300))
        assertEquals(NivelDev.SENIOR, NivelDev.doXp(600))
        assertEquals(NivelDev.SENIOR, NivelDev.doXp(5_000))
    }

    @Test
    fun `aluno novo e estagiario e faltam 100 xp para junior`() {
        val progresso = emptyList<Tentativa>().progressoNivel()

        assertEquals(NivelDev.ESTAGIARIO, progresso.nivel)
        assertEquals(NivelDev.JUNIOR, progresso.proximoNivel)
        assertEquals(100, progresso.xpParaProximo)
        assertEquals(0f, progresso.fracaoNoNivel, 0.001f)
    }

    @Test
    fun `progresso no meio do nivel`() {
        // Júnior vai de 100 a 300: com 200 XP está na metade, faltando 100
        val progresso = ProgressoNivel(xp = 200)

        assertEquals(NivelDev.JUNIOR, progresso.nivel)
        assertEquals(NivelDev.PLENO, progresso.proximoNivel)
        assertEquals(100, progresso.xpParaProximo)
        assertEquals(0.5f, progresso.fracaoNoNivel, 0.001f)
    }

    @Test
    fun `senior e o ultimo nivel`() {
        val progresso = ProgressoNivel(xp = 750)

        assertEquals(NivelDev.SENIOR, progresso.nivel)
        assertNull(progresso.proximoNivel)
        assertEquals(0, progresso.xpParaProximo)
        assertEquals(1f, progresso.fracaoNoNivel, 0.001f)
    }
}
