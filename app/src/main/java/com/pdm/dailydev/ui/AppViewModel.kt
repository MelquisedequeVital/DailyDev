package com.pdm.dailydev.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pdm.dailydev.DailyDevApplication
import com.pdm.dailydev.data.LicaoRepository
import com.pdm.dailydev.data.ProgressoRepository
import com.pdm.dailydev.filtro.FiltroLicoes
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.Usuario
import com.pdm.dailydev.recomendacao.MotorRecomendacao
import com.pdm.dailydev.ui.telas.licoes.LicoesUiState
import com.pdm.dailydev.ui.telas.licoes.montarLicoesUiState
import com.pdm.dailydev.ui.telas.menu.MenuEvento
import com.pdm.dailydev.ui.telas.menu.MenuUiState
import com.pdm.dailydev.ui.telas.menu.montarMenuUiState
import com.pdm.dailydev.ui.telas.principal.PrincipalUiState
import com.pdm.dailydev.ui.telas.principal.montarPrincipalUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppViewModel(
    private val repository: LicaoRepository,
    private val progressoRepository: ProgressoRepository,
    private val motor: MotorRecomendacao
) : ViewModel() {

    companion object {
        /** Nome mostrado enquanto o aluno não escolhe um apelido. */
        private const val NOME_PADRAO = "Dev"

        /** Monta o AppViewModel com as dependências do AppContainer. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as DailyDevApplication).container
                AppViewModel(
                    repository = container.licaoRepository,
                    progressoRepository = container.progressoRepository,
                    motor = container.motorRecomendacao
                )
            }
        }
    }

    // Aluno atual: imutável; cada mudança publica uma cópia nova e as telas se redesenham
    private val _usuario = MutableStateFlow(
        Usuario(
            nome = NOME_PADRAO,
            email = "aluno@dailydev.com",
            senhaHash = "123"
        )
    )
    val usuario: StateFlow<Usuario> = _usuario.asStateFlow()

    private val _catalogoLicoes = MutableStateFlow<List<Licao>>(emptyList())
    val catalogoLicoes: StateFlow<List<Licao>> = _catalogoLicoes.asStateFlow()

    private val _proximaLicao = MutableStateFlow<Licao?>(null)
    val proximaLicao: StateFlow<Licao?> = _proximaLicao.asStateFlow()

    // true enquanto busca as lições no banco
    private val _carregando = MutableStateFlow(false)
    val carregando: StateFlow<Boolean> = _carregando.asStateFlow()

    // mensagem para o usuário quando não foi possível carregar (null = tudo certo)
    private val _erro = MutableStateFlow<String?>(null)
    val erro: StateFlow<String?> = _erro.asStateFlow()

    // Fica aqui (e não na tela) para não se perder ao trocar de aba
    private val _filtro = MutableStateFlow(FiltroLicoes())
    val filtro: StateFlow<FiltroLicoes> = _filtro.asStateFlow()

    // Estado pronto da tela Início: recalculado sempre que um dos dados de origem muda
    val principalUiState: StateFlow<PrincipalUiState> = combine(
        _usuario, _catalogoLicoes, _proximaLicao, _carregando, _erro
    ) { usuario, catalogo, proxima, carregando, erro ->
        montarPrincipalUiState(usuario, catalogo, proxima, carregando, erro)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = montarPrincipalUiState(
            _usuario.value, _catalogoLicoes.value, _proximaLicao.value, _carregando.value, _erro.value
        )
    )

    // Estado pronto da tela Lições: refiltra quando muda o catálogo, o histórico ou o filtro
    val licoesUiState: StateFlow<LicoesUiState> = combine(
        _catalogoLicoes, _usuario, _filtro
    ) { catalogo, usuario, filtro ->
        montarLicoesUiState(catalogo, usuario.historico, filtro)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = montarLicoesUiState(_catalogoLicoes.value, _usuario.value.historico, _filtro.value)
    )

    // true enquanto a conta está sendo apagada (o botão fica desativado para não excluir duas vezes)
    private val _excluindo = MutableStateFlow(false)

    // Estado pronto da tela Menu
    val menuUiState: StateFlow<MenuUiState> = combine(_usuario, _excluindo) { usuario, excluindo ->
        montarMenuUiState(usuario, excluindo)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = montarMenuUiState(_usuario.value, _excluindo.value)
    )

    // Avisos de uma vez só para o Menu (Toast, navegar). Channel: cada aviso é entregue uma única vez
    private val _menuEventos = Channel<MenuEvento>(Channel.BUFFERED)
    val menuEventos: Flow<MenuEvento> = _menuEventos.receiveAsFlow()

    init {
        carregarLicoes()
    }

    fun carregarLicoes() {
        viewModelScope.launch {
            _carregando.value = true
            _erro.value = null
            try {
                val licoes = repository.obterTodasLicoes()
                // Histórico antes de recomendar: a recomendação depende do que o aluno já fez
                val historico = progressoRepository.carregarHistorico(_usuario.value.id)
                _usuario.update { it.copy(historico = historico) }
                // Se o aluno nunca escolheu um apelido, continua "Dev"
                progressoRepository.carregarApelido()?.let { apelido ->
                    _usuario.update { it.copy(nome = apelido) }
                }
                _catalogoLicoes.value = licoes
                _proximaLicao.value = motor.recomendarProxima(_usuario.value, licoes)
                if (licoes.isEmpty()) {
                    _erro.value = "Não foi possível carregar as lições. Verifique sua conexão."
                }
            } catch (e: Exception) {
                // sem o try/catch, um erro do banco (ex.: sem permissão) fecharia o app
                Log.w("AppViewModel", "Erro ao carregar lições/progresso", e)
                _erro.value = "Erro ao carregar as lições. Verifique sua conexão."
            } finally {
                _carregando.value = false
            }
        }
    }

    /** Registra a tentativa e retorna a próxima lição recomendada (ou null se acabaram). */
    fun concluirLicao(
        licaoConcluida: Licao,
        respostasEscolhidas: List<Int>
    ): Licao? {
        val tentativa = _usuario.value.criarTentativa(licaoConcluida, respostasEscolhidas)
        _usuario.update { it.comTentativa(tentativa) }

        // Salva no banco em segundo plano; a tela não precisa esperar
        viewModelScope.launch {
            try {
                progressoRepository.salvarTentativa(tentativa)
            } catch (e: Exception) {
                Log.w("AppViewModel", "Não foi possível salvar a tentativa", e)
            }
        }

        val recomendada = motor.recomendarProxima(_usuario.value, _catalogoLicoes.value)
        _proximaLicao.value = recomendada
        return recomendada
    }

    /** Troca o apelido na tela na hora e salva no banco em segundo plano. */
    fun atualizarApelido(novo: String) {
        val apelido = novo.trim().take(20)
        if (apelido.isEmpty()) return

        _usuario.update { it.copy(nome = apelido) }

        viewModelScope.launch {
            try {
                progressoRepository.salvarApelido(apelido)
            } catch (e: Exception) {
                Log.w("AppViewModel", "Não foi possível salvar o apelido", e)
            }
        }
    }

    /**
     * Apaga a conta no banco e zera o aluno na tela.
     * O resultado chega em [menuEventos]: ContaExcluida ou FalhaAoExcluirConta.
     */
    fun excluirConta() {
        if (_excluindo.value) return
        viewModelScope.launch {
            _excluindo.value = true
            try {
                progressoRepository.excluirConta()
                _usuario.update { it.copy(historico = emptyList(), nome = NOME_PADRAO) }
                _proximaLicao.value = motor.recomendarProxima(_usuario.value, _catalogoLicoes.value)
                _menuEventos.send(MenuEvento.ContaExcluida)
            } catch (e: Exception) {
                Log.w("AppViewModel", "Não foi possível excluir a conta", e)
                _menuEventos.send(MenuEvento.FalhaAoExcluirConta)
            } finally {
                _excluindo.value = false
            }
        }
    }

    fun atualizarFiltro(novo: FiltroLicoes) {
        _filtro.value = novo
    }
}