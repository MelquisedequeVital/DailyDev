package com.pdm.dailydev.ui.telas.licoes

import com.pdm.dailydev.fake.DadosTeste
import com.pdm.dailydev.fake.MainDispatcherRule
import com.pdm.dailydev.fake.criarSessao
import com.pdm.dailydev.fake.observar
import com.pdm.dailydev.filtro.FiltroLicoes
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LicoesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `sem filtro mostra todas as licoes agrupadas por assunto`() = runTest {
        val viewModel = LicoesViewModel(criarSessao())
        observar(viewModel.uiState)

        val estado = viewModel.uiState.value
        assertEquals(setOf(DadosTeste.kotlin, DadosTeste.git), estado.licoesPorAssunto.keys)
        assertFalse(estado.temFiltroAtivo)
    }

    @Test
    fun `atualizar filtro filtra a lista`() = runTest {
        val viewModel = LicoesViewModel(criarSessao())
        observar(viewModel.uiState)

        viewModel.atualizarFiltro(FiltroLicoes(assunto = "git"))

        val estado = viewModel.uiState.value
        assertEquals(listOf(DadosTeste.licaoGit), estado.licoesPorAssunto.values.flatten())
        assertTrue(estado.temFiltroAtivo)
    }

    @Test
    fun `filtro continua quando a tela e recriada (troca de aba)`() = runTest {
        val sessao = criarSessao()
        LicoesViewModel(sessao).atualizarFiltro(FiltroLicoes(assunto = "git"))

        // Trocar de aba destrói o ViewModel; o novo lê o filtro guardado na sessão
        val novoViewModel = LicoesViewModel(sessao)
        observar(novoViewModel.uiState)

        assertEquals("git", novoViewModel.uiState.value.filtro.assunto)
    }
}
