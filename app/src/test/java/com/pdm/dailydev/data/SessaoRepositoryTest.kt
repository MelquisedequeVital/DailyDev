package com.pdm.dailydev.data

import com.pdm.dailydev.fake.DadosTeste
import com.pdm.dailydev.fake.FakeLicaoRepository
import com.pdm.dailydev.fake.FakeProgressoRepository
import com.pdm.dailydev.fake.criarSessao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessaoRepositoryTest {

    @Test
    fun `carregar traz catalogo historico e apelido e recomenda a proxima`() = runTest {
        val progresso = FakeProgressoRepository(
            historico = listOf(DadosTeste.tentativa(DadosTeste.licaoKotlin, acertos = 2)),
            apelido = "Ana"
        )

        val sessao = criarSessao(progresso = progresso)

        assertEquals(DadosTeste.catalogo, sessao.catalogo.value)
        assertEquals("Ana", sessao.usuario.value.nome)
        assertEquals(1, sessao.usuario.value.historico.size)
        assertEquals(DadosTeste.licaoGit, sessao.proximaLicao.value)
        assertFalse(sessao.carregando.value)
        assertNull(sessao.erro.value)
    }

    @Test
    fun `catalogo vazio mostra mensagem de erro`() = runTest {
        val sessao = criarSessao(licoes = FakeLicaoRepository(licoes = emptyList()))

        assertNotNull(sessao.erro.value)
        assertNull(sessao.proximaLicao.value)
    }

    @Test
    fun `falha do banco mostra erro e para de carregar`() = runTest {
        val sessao = criarSessao(licoes = FakeLicaoRepository(erro = IllegalStateException("sem permissão")))

        assertEquals("Erro ao carregar as lições. Verifique sua conexão.", sessao.erro.value)
        assertFalse(sessao.carregando.value)
    }

    @Test
    fun `concluir licao registra a tentativa salva no banco e recalcula a proxima`() = runTest {
        val progresso = FakeProgressoRepository()
        val sessao = criarSessao(progresso = progresso)

        sessao.concluirLicao(DadosTeste.licaoKotlin, listOf(1, 0))
        advanceUntilIdle()

        assertEquals(2, sessao.usuario.value.historico.single().acertos)
        assertEquals(1, progresso.tentativasSalvas.size)
        assertEquals(DadosTeste.licaoGit, sessao.proximaLicao.value)
    }

    @Test
    fun `apelido e cortado e apelido vazio e ignorado`() = runTest {
        val progresso = FakeProgressoRepository()
        val sessao = criarSessao(progresso = progresso)

        sessao.atualizarApelido("   ")
        assertEquals("Dev", sessao.usuario.value.nome)

        sessao.atualizarApelido("  Programadora  ")
        advanceUntilIdle()
        assertEquals("Programadora", sessao.usuario.value.nome)
        assertEquals("Programadora", progresso.apelido)
    }

    @Test
    fun `excluir conta zera o aluno e devolve true`() = runTest {
        val progresso = FakeProgressoRepository(
            historico = listOf(DadosTeste.tentativa(DadosTeste.licaoKotlin, acertos = 2)),
            apelido = "Ana"
        )
        val sessao = criarSessao(progresso = progresso)

        assertTrue(sessao.excluirConta())
        assertTrue(progresso.contaExcluida)
        assertEquals("Dev", sessao.usuario.value.nome)
        assertTrue(sessao.usuario.value.historico.isEmpty())
        assertEquals(DadosTeste.licaoKotlin, sessao.proximaLicao.value)
    }

    @Test
    fun `excluir conta com falha devolve false e mantem o aluno`() = runTest {
        val progresso = FakeProgressoRepository(apelido = "Ana", falharExclusao = true)
        val sessao = criarSessao(progresso = progresso)

        assertFalse(sessao.excluirConta())
        assertEquals("Ana", sessao.usuario.value.nome)
    }
}
