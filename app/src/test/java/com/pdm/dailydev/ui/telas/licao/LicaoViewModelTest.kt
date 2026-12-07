package com.pdm.dailydev.ui.telas.licao

import com.pdm.dailydev.fake.DadosTeste
import com.pdm.dailydev.fake.criarSessao
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class LicaoViewModelTest {

    private val licao = DadosTeste.licaoKotlin

    /** Explicação -> Q1 (resposta 1) -> Q2 (resposta 0) -> Resultado. */
    private fun LicaoViewModel.irAteResultado() {
        avancar()
        selecionarAlternativa(1)
        avancar()
        selecionarAlternativa(0)
        avancar()
    }

    @Test
    fun `licao inexistente volta direto ao inicio`() = runTest {
        val viewModel = LicaoViewModel(UUID.randomUUID(), criarSessao())

        assertNull(viewModel.licao)
        assertEquals(LicaoUiState.NaoEncontrada, viewModel.uiState.value)
        assertEquals(SaidaLicao.Inicio, viewModel.saida.value)
    }

    @Test
    fun `avancar percorre as etapas sem sair da licao`() = runTest {
        val viewModel = LicaoViewModel(licao.id, criarSessao())

        viewModel.irAteResultado()

        val resultado = viewModel.uiState.value as LicaoUiState.Resultado
        assertEquals(2, resultado.acertos)
        assertNull(viewModel.saida.value)
    }

    @Test
    fun `concluir registra uma vez e abre a proxima recomendada`() = runTest {
        val sessao = criarSessao()
        val viewModel = LicaoViewModel(licao.id, sessao)
        viewModel.irAteResultado()

        viewModel.avancar()
        viewModel.avancar() // toque duplo: deve ser ignorado

        assertEquals(1, sessao.usuario.value.historico.size)
        assertEquals(SaidaLicao.AbrirLicao(DadosTeste.licaoGit.id), viewModel.saida.value)
    }

    @Test
    fun `voltar no resultado conclui e vai para o inicio`() = runTest {
        val sessao = criarSessao()
        val viewModel = LicaoViewModel(licao.id, sessao)
        viewModel.irAteResultado()

        viewModel.voltar()

        assertEquals(1, sessao.usuario.value.historico.size)
        assertEquals(SaidaLicao.Inicio, viewModel.saida.value)
    }

    @Test
    fun `voltar na explicacao sai sem registrar nada`() = runTest {
        val sessao = criarSessao()
        val viewModel = LicaoViewModel(licao.id, sessao)

        viewModel.voltar()

        assertTrue(sessao.usuario.value.historico.isEmpty())
        assertEquals(SaidaLicao.Voltar, viewModel.saida.value)
    }

    @Test
    fun `concluir e voltar fora do resultado nao faz nada`() = runTest {
        val sessao = criarSessao()
        val viewModel = LicaoViewModel(licao.id, sessao)

        viewModel.concluirEVoltar()

        assertTrue(viewModel.uiState.value is LicaoUiState.Explicacao)
        assertNull(viewModel.saida.value)
    }
}
