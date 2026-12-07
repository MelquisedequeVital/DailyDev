package com.pdm.dailydev.ui.telas.menu

import com.pdm.dailydev.fake.DadosTeste
import com.pdm.dailydev.fake.FakeProgressoRepository
import com.pdm.dailydev.fake.MainDispatcherRule
import com.pdm.dailydev.fake.criarSessao
import com.pdm.dailydev.fake.observar
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MenuViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `uiState mostra o resumo do progresso`() = runTest {
        val progresso = FakeProgressoRepository(
            historico = listOf(
                DadosTeste.tentativa(DadosTeste.licaoKotlin, acertos = 2),
                DadosTeste.tentativa(DadosTeste.licaoGit, acertos = 0)
            )
        )
        val viewModel = MenuViewModel(criarSessao(progresso = progresso))
        observar(viewModel.uiState)

        assertEquals(2, viewModel.uiState.value.licoesFeitas)
        assertEquals(1, viewModel.uiState.value.licoesDominadas)
        // RF07: 2 acertos = 20 XP, ainda Estagiário
        assertEquals("Estagiário", viewModel.uiState.value.nomeNivel)
        assertEquals(20, viewModel.uiState.value.xp)
        // RF05: Kotlin acertou 2 de 2 (100), Git 0 de 2 (0)
        val pontuacoes = viewModel.uiState.value.pontuacoes.associate { it.assunto.nome to it.pontuacao }
        assertEquals(mapOf("Kotlin" to 100, "Git" to 0), pontuacoes)
    }

    @Test
    fun `salvar apelido muda o nome no uiState`() = runTest {
        val viewModel = MenuViewModel(criarSessao())
        observar(viewModel.uiState)

        viewModel.salvarApelido("Ana")

        assertEquals("Ana", viewModel.uiState.value.usuario.nome)
    }

    @Test
    fun `excluir conta com sucesso publica o aviso e depois limpa`() = runTest {
        val progresso = FakeProgressoRepository(apelido = "Ana")
        val viewModel = MenuViewModel(criarSessao(progresso = progresso))
        observar(viewModel.uiState)

        viewModel.excluirConta()
        advanceUntilIdle()

        assertEquals(ResultadoExclusao.SUCESSO, viewModel.uiState.value.resultadoExclusao)
        assertEquals("Dev", viewModel.uiState.value.usuario.nome)
        assertTrue(progresso.contaExcluida)

        viewModel.avisoExclusaoMostrado()
        assertNull(viewModel.uiState.value.resultadoExclusao)
    }

    @Test
    fun `excluir conta com falha publica o aviso de falha`() = runTest {
        val progresso = FakeProgressoRepository(falharExclusao = true)
        val viewModel = MenuViewModel(criarSessao(progresso = progresso))
        observar(viewModel.uiState)

        viewModel.excluirConta()
        advanceUntilIdle()

        assertEquals(ResultadoExclusao.FALHA, viewModel.uiState.value.resultadoExclusao)
    }
}
