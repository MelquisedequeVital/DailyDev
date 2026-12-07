package com.pdm.dailydev.data

import android.util.Log
import com.pdm.dailydev.filtro.FiltroLicoes
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.Usuario
import com.pdm.dailydev.recomendacao.MotorRecomendacao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlinx.coroutines.CancellationException

/**
 * Estado compartilhado entre as telas: aluno, catálogo de lições e próxima lição recomendada.
 * Existe uma só instância (single no appModule do Koin); os ViewModels observam os StateFlows daqui.
 * [escopo] vive enquanto o app existir: salvar e excluir terminam mesmo se a tela fechar no meio.
 */
class SessaoRepository(
    private val licaoRepository: LicaoRepository,
    private val progressoRepository: ProgressoRepository,
    private val motor: MotorRecomendacao,
    private val escopo: CoroutineScope
) {

    // Aluno atual: imutável; cada mudança publica uma cópia nova e as telas se redesenham
    private val _usuario = MutableStateFlow(
        Usuario(
            nome = NOME_PADRAO,
            email = "aluno@dailydev.com",
            senhaHash = "123"
        )
    )
    val usuario: StateFlow<Usuario> = _usuario.asStateFlow()

    private val _catalogo = MutableStateFlow<List<Licao>>(emptyList())
    val catalogo: StateFlow<List<Licao>> = _catalogo.asStateFlow()

    private val _proximaLicao = MutableStateFlow<Licao?>(null)
    val proximaLicao: StateFlow<Licao?> = _proximaLicao.asStateFlow()

    // true enquanto busca as lições no banco
    private val _carregando = MutableStateFlow(false)
    val carregando: StateFlow<Boolean> = _carregando.asStateFlow()

    // mensagem para o usuário quando não foi possível carregar (null = tudo certo)
    private val _erro = MutableStateFlow<String?>(null)
    val erro: StateFlow<String?> = _erro.asStateFlow()

    // Filtro da tela Lições: fica aqui para não se perder ao trocar de aba
    private val _filtroLicoes = MutableStateFlow(FiltroLicoes())
    val filtroLicoes: StateFlow<FiltroLicoes> = _filtroLicoes.asStateFlow()

    init {
        carregarLicoes()
    }

    fun carregarLicoes() {
        escopo.launch {
            _carregando.update { true }
            _erro.update { null }

            try {
                // 1. Carrega as lições do Firestore ou do Room.
                val licoes = licaoRepository.obterTodasLicoes()

                // 2. Atualiza imediatamente o catálogo da sessão.
                _catalogo.update { licoes }

                if (licoes.isEmpty()) {
                    _erro.update {
                        "Não foi possível carregar as lições. Verifique sua conexão."
                    }
                }

                // 3. Carrega o histórico separadamente.
                try {
                    val historico = progressoRepository.carregarHistorico(
                        _usuario.value.id
                    )

                    _usuario.update {
                        it.copy(historico = historico)
                    }

                    progressoRepository.carregarApelido()?.let { apelido ->
                        _usuario.update {
                            it.copy(nome = apelido)
                        }
                    }

                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Não foi possível carregar o histórico.", e)
                }

                // 4. Atualiza a recomendação.
                recomendarProxima()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Erro ao carregar catálogo de lições.", e)

                _erro.update {
                    "Erro ao carregar as lições. Verifique sua conexão."
                }

            } finally {
                _carregando.update { false }
            }
        }
    }

    /** Lição do catálogo com esse id, ou null se ela não existe (ou o catálogo ainda não carregou). */
    fun buscarLicao(id: UUID): Licao? = _catalogo.value.find { it.id == id }

    /** Registra a tentativa na hora e recalcula [proximaLicao]; salva no banco em segundo plano. */
    fun concluirLicao(licaoConcluida: Licao, respostasEscolhidas: List<Int>) {
        val tentativa = _usuario.value.criarTentativa(licaoConcluida, respostasEscolhidas)
        _usuario.update { it.comTentativa(tentativa) }

        escopo.launch {
            try {
                progressoRepository.salvarTentativa(tentativa)
            } catch (e: Exception) {
                Log.w(TAG, "Não foi possível salvar a tentativa", e)
            }
        }

        recomendarProxima()
    }

    /** Troca o apelido na hora e salva no banco em segundo plano. */
    fun atualizarApelido(novo: String) {
        val apelido = novo.trim().take(20)
        if (apelido.isEmpty()) return

        _usuario.update { it.copy(nome = apelido) }

        escopo.launch {
            try {
                progressoRepository.salvarApelido(apelido)
            } catch (e: Exception) {
                Log.w(TAG, "Não foi possível salvar o apelido", e)
            }
        }
    }

    /**
     * Apaga a conta no banco e zera o aluno. Devolve true se deu certo.
     * Roda no [escopo] do app: se a tela fechar no meio, a exclusão termina mesmo assim.
     */
    suspend fun excluirConta(): Boolean = escopo.async {
        try {
            progressoRepository.excluirConta()
            _usuario.update { it.copy(historico = emptyList(), nome = NOME_PADRAO) }
            recomendarProxima()
            true
        } catch (e: Exception) {
            Log.w(TAG, "Não foi possível excluir a conta", e)
            false
        }
    }.await()

    fun atualizarFiltro(novo: FiltroLicoes) {
        _filtroLicoes.update { novo }
    }

    private fun recomendarProxima() {
        _proximaLicao.update { motor.recomendarProxima(_usuario.value, _catalogo.value) }
    }

    private companion object {
        const val TAG = "SessaoRepository"

        /** Nome mostrado enquanto o aluno não escolhe um apelido. */
        const val NOME_PADRAO = "Dev"
    }
}
