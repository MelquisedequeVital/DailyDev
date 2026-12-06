package com.pdm.dailydev.licao

import com.pdm.dailydev.model.Assunto
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.Questao
import com.pdm.dailydev.ui.telas.licao.LicaoUiState
import com.pdm.dailydev.ui.telas.licao.etapas.EtapaExplicacao
import com.pdm.dailydev.ui.telas.licao.etapas.EtapaQuestao
import com.pdm.dailydev.ui.telas.licao.etapas.EtapaResultado
import com.pdm.dailydev.ui.telas.licao.etapas.Transicao
import com.pdm.dailydev.ui.telas.licao.etapas.respostasOrdenadas
import com.pdm.dailydev.ui.telas.licao.etapas.totalEtapas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EtapasLicaoTest {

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

    @Test
    fun `explicacao avanca para a primeira questao e voltar sai da licao`() {
        val avancar = EtapaExplicacao().avancar(licao) as Transicao.Ir
        val estado = avancar.etapa.toUiState(licao, emptyMap()) as LicaoUiState.QuestaoAtual

        assertEquals(0, estado.indice)
        assertEquals(Transicao.Sair, EtapaExplicacao().voltar())
    }

    @Test
    fun `ultima questao avanca para o resultado`() {
        val transicao = EtapaQuestao(indice = 1).avancar(licao) as Transicao.Ir
        assertTrue(transicao.etapa is EtapaResultado)
    }

    @Test
    fun `primeira questao volta para a explicacao`() {
        val transicao = EtapaQuestao(indice = 0).voltar() as Transicao.Ir
        assertTrue(transicao.etapa is EtapaExplicacao)
    }

    @Test
    fun `resultado conta os acertos e avancar conclui a licao`() {
        val estado = EtapaResultado().toUiState(licao, mapOf(0 to 1, 1 to 1)) as LicaoUiState.Resultado

        assertEquals(1, estado.acertos)
        assertEquals(4, estado.totalEtapas)
        assertEquals(Transicao.Concluir, EtapaResultado().avancar(licao))
    }

    @Test
    fun `questao sem resposta vira -1`() {
        assertEquals(4, licao.totalEtapas())
        assertEquals(listOf(1, -1), licao.respostasOrdenadas(mapOf(0 to 1)))
    }
}
