package com.pdm.dailydev.ui.telas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.ui.components.AlternativaCard
import com.pdm.dailydev.ui.components.ExplicacaoCard
import com.pdm.dailydev.ui.components.LicaoHeader
import com.pdm.dailydev.ui.components.TrechoCodigoCard
import com.pdm.dailydev.ui.telas.licao.LicaoUiState
import com.pdm.dailydev.ui.telas.licao.LicaoViewModel
import com.pdm.dailydev.ui.telas.licao.ResultadoCard
import com.pdm.dailydev.ui.telas.licao.SaidaLicao
import com.pdm.dailydev.ui.theme.DailyDevColors
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import java.util.UUID

/** Versão usada no app: pega o LicaoViewModel, repassa o estado e navega quando ele mandar. */
@Composable
fun LicaoScreen(
    licaoId: UUID,
    onVoltar: () -> Unit,
    onIrParaInicio: () -> Unit,
    onAbrirLicao: (UUID) -> Unit,
    // Dentro do NavHost, o ViewModel fica preso à entrada da pilha: cada navegação cria um novo.
    // O Koin cria o LicaoViewModel e passa o id da lição como parâmetro.
    viewModel: LicaoViewModel = koinViewModel(key = licaoId.toString()) { parametersOf(licaoId) }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val saida by viewModel.saida.collectAsStateWithLifecycle()

    // O ViewModel decide para onde ir; a tela só executa a navegação
    LaunchedEffect(saida) {
        when (val destino = saida) {
            SaidaLicao.Voltar -> onVoltar()
            SaidaLicao.Inicio -> onIrParaInicio()
            is SaidaLicao.AbrirLicao -> onAbrirLicao(destino.licaoId)
            null -> Unit
        }
    }

    // ID não existe no catálogo: nada para desenhar (a saída acima já volta ao início)
    val licao = viewModel.licao ?: return

    LicaoScreenConteudo(
        licao = licao,
        uiState = uiState,
        onSelecionarAlternativa = { viewModel.selecionarAlternativa(it) },
        onAvancar = { viewModel.avancar() },
        onConcluirEVoltar = { viewModel.concluirEVoltar() },
        onVoltar = { viewModel.voltar() }
    )
}

/** Só desenha: recebe o estado pronto e avisa os cliques (usada também nos Previews). */
@Composable
fun LicaoScreenConteudo(
    licao: Licao,
    uiState: LicaoUiState,
    onSelecionarAlternativa: (Int) -> Unit = {},
    onAvancar: () -> Unit = {},
    onConcluirEVoltar: () -> Unit = {},
    onVoltar: () -> Unit = {}
) {
    // Botão/gesto "voltar" do Android faz o mesmo que a seta do cabeçalho
    BackHandler(onBack = onVoltar)

    Scaffold(
        containerColor = DailyDevColors.Background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                LicaoHeader(
                    titulo = licao.titulo,
                    etapaAtual = uiState.etapaAtual,
                    totalEtapas = uiState.totalEtapas,
                    onVoltarClick = onVoltar
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = licao.assunto.nome,
                    color = DailyDevColors.TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 36.dp)
                )
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAvancar,
                    enabled = uiState.podeAvancar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DailyDevColors.PrimaryBlue,
                        disabledContainerColor = DailyDevColors.SurfaceCard
                    )
                ) {
                    Text(
                        text = uiState.textoBotao,
                        color = DailyDevColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (uiState is LicaoUiState.Resultado) {
                    OutlinedButton(
                        onClick = onConcluirEVoltar,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, DailyDevColors.BorderDefault),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = DailyDevColors.TextPrimary
                        )
                    ) {
                        Text(
                            text = "Voltar ao início",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (val s = uiState) {
                is LicaoUiState.Explicacao -> ExplicacaoCard(texto = s.texto)

                is LicaoUiState.QuestaoAtual -> {
                    Text(
                        text = s.questao.enunciado,
                        color = DailyDevColors.TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // RF06: código que a questão pede para analisar (nem toda questão tem)
                    s.questao.trechoCodigo?.let { codigo ->
                        TrechoCodigoCard(codigo = codigo)
                    }

                    s.questao.alternativas.forEachIndexed { indiceAlt, textoAlt ->
                        AlternativaCard(
                            indice = indiceAlt,
                            texto = textoAlt,
                            selecionada = s.alternativaSelecionada == indiceAlt,
                            onClick = { onSelecionarAlternativa(indiceAlt) }
                        )
                    }
                }

                is LicaoUiState.Resultado -> ResultadoCard(
                    acertos = s.acertos,
                    totalQuestoes = s.totalQuestoes,
                    onVoltarInicioClick = onConcluirEVoltar
                )

                LicaoUiState.NaoEncontrada -> Unit
            }
        }
    }
}