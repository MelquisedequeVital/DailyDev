package com.pdm.dailydev.ui.telas.principal

import com.pdm.dailydev.fake.DadosTeste
import com.pdm.dailydev.fake.FakeLicaoRepository
import com.pdm.dailydev.fake.MainDispatcherRule
import com.pdm.dailydev.fake.criarSessao
import com.pdm.dailydev.fake.observar
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PrincipalViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `uiState mostra a licao recomendada com o botao ativo`() = runTest {
        val viewModel = PrincipalViewModel(criarSessao())
        observar(viewModel.uiState)

        val estado = viewModel.uiState.value
        assertEquals(DadosTeste.licaoKotlin, estado.proximaLicao)
        assertEquals(DadosTeste.catalogo, estado.catalogoLicoes)
        assertEquals("Iniciar Lição Recomendada", estado.textoBotao)
        assertEquals("0 dias", estado.textoSequencia) // aluno novo
        assertEquals("Faltam 100 XP para Júnior", estado.textoXpProximo)
        assertTrue(estado.botaoAtivo)
    }

    @Test
    fun `uiState acompanha a sessao quando uma licao e concluida`() = runTest {
        val sessao = criarSessao()
        val viewModel = PrincipalViewModel(sessao)
        observar(viewModel.uiState)

        sessao.concluirLicao(DadosTeste.licaoKotlin, listOf(1, 0))

        val estado = viewModel.uiState.value
        assertEquals(1, estado.usuario.historico.size)
        assertEquals(1, estado.licoesDominadas)
        assertEquals("1 dia", estado.textoSequencia) // estudou hoje
        assertEquals(DadosTeste.licaoGit, estado.proximaLicao)
    }

    @Test
    fun `erro vira tentar novamente e tentar de novo recarrega`() = runTest {
        val licoes = FakeLicaoRepository(erro = IllegalStateException("sem conexão"))
        val viewModel = PrincipalViewModel(criarSessao(licoes = licoes))
        observar(viewModel.uiState)

        assertEquals("Tentar novamente", viewModel.uiState.value.textoBotao)
        assertTrue(viewModel.uiState.value.botaoAtivo)

        licoes.erro = null
        viewModel.tentarNovamente()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.erro)
        assertEquals(DadosTeste.licaoKotlin, viewModel.uiState.value.proximaLicao)
    }

    @Test
    fun `sem licoes para recomendar o botao fica desativado`() = runTest {
        val sessao = criarSessao()
        val viewModel = PrincipalViewModel(sessao)
        observar(viewModel.uiState)

        sessao.concluirLicao(DadosTeste.licaoKotlin, listOf(1, 0))
        sessao.concluirLicao(DadosTeste.licaoGit, listOf(1, 0))

        assertEquals("Todas as lições concluídas", viewModel.uiState.value.textoBotao)
        assertFalse(viewModel.uiState.value.botaoAtivo)
    }
}
