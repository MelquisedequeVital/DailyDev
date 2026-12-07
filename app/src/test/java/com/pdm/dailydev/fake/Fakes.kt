package com.pdm.dailydev.fake

import com.pdm.dailydev.data.LicaoRepository
import com.pdm.dailydev.data.ProgressoRepository
import com.pdm.dailydev.data.SessaoRepository
import com.pdm.dailydev.model.Assunto
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.Questao
import com.pdm.dailydev.model.Tentativa
import com.pdm.dailydev.recomendacao.MotorRecomendacao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import java.util.UUID

/** Dados usados nos testes: duas lições de duas questões cada (resposta certa = 1, 0). */
object DadosTeste {
    val kotlin = Assunto(nome = "Kotlin")
    val git = Assunto(nome = "Git")

    private val questoes = listOf(
        Questao("Q1", listOf("a", "b"), indiceCorreto = 1),
        Questao("Q2", listOf("a", "b"), indiceCorreto = 0)
    )

    val licaoKotlin = Licao(titulo = "Kotlin", textoExplicacao = "Explicação", questoes = questoes, assunto = kotlin, dificuldade = 1)
    val licaoGit = Licao(titulo = "Git", textoExplicacao = "Explicação", questoes = questoes, assunto = git, dificuldade = 5)

    val catalogo = listOf(licaoKotlin, licaoGit)

    /** Recomenda a primeira lição do catálogo que o aluno ainda não tentou. */
    val motor = MotorRecomendacao { usuario, licoes ->
        licoes.firstOrNull { licao -> usuario.historico.none { it.licaoId == licao.id } }
    }

    fun tentativa(licao: Licao, acertos: Int) =
        Tentativa(usuarioId = UUID.randomUUID(), licaoId = licao.id, acertos = acertos, totalQuestoes = licao.questoes.size)
}

/** Catálogo em memória; [erro] != null faz a busca falhar. */
class FakeLicaoRepository(
    var licoes: List<Licao> = DadosTeste.catalogo,
    var erro: Exception? = null
) : LicaoRepository {
    override suspend fun obterTodasLicoes(): List<Licao> {
        erro?.let { throw it }
        return licoes
    }

    override suspend fun obterTodosAssuntos(): List<Assunto> = licoes.map { it.assunto }.distinct()
    override suspend fun obterLicoesPorAssunto(assuntoId: UUID): List<Licao> = licoes.filter { it.assunto.id == assuntoId }
    override suspend fun obterLicaoPorId(id: UUID): Licao? = licoes.find { it.id == id }
}

/** Progresso em memória: guarda o que foi salvo para os testes conferirem. */
class FakeProgressoRepository(
    var historico: List<Tentativa> = emptyList(),
    var apelido: String? = null,
    var falharExclusao: Boolean = false
) : ProgressoRepository {
    val tentativasSalvas = mutableListOf<Tentativa>()
    var contaExcluida = false

    override suspend fun carregarHistorico(usuarioId: UUID): List<Tentativa> = historico

    override suspend fun salvarTentativa(tentativa: Tentativa) {
        tentativasSalvas += tentativa
    }

    override suspend fun carregarApelido(): String? = apelido

    override suspend fun salvarApelido(apelido: String) {
        this.apelido = apelido
    }

    override suspend fun excluirConta() {
        if (falharExclusao) throw IllegalStateException("sem conexão")
        contaExcluida = true
    }
}

/** Cria a sessão usando o escopo do teste e espera o carregamento inicial terminar. */
@OptIn(ExperimentalCoroutinesApi::class)
fun TestScope.criarSessao(
    licoes: FakeLicaoRepository = FakeLicaoRepository(),
    progresso: FakeProgressoRepository = FakeProgressoRepository()
): SessaoRepository {
    val sessao = SessaoRepository(licoes, progresso, DadosTeste.motor, escopo = this)
    advanceUntilIdle()
    return sessao
}

/** stateIn(WhileSubscribed) só calcula com alguém observando: simula a tela coletando o flow. */
@OptIn(ExperimentalCoroutinesApi::class)
fun TestScope.observar(flow: Flow<*>) {
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { flow.collect {} }
}
