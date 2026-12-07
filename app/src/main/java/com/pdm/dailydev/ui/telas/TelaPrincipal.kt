package com.pdm.dailydev.ui.telas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pdm.dailydev.model.NivelDev
import com.pdm.dailydev.ui.components.DailyDevTopBar
import com.pdm.dailydev.ui.components.HistoricoLicaoCard
import com.pdm.dailydev.ui.components.NivelItemRow
import com.pdm.dailydev.ui.telas.principal.PrincipalUiState
import com.pdm.dailydev.ui.telas.principal.PrincipalViewModel
import com.pdm.dailydev.ui.theme.DailyDevColors
import java.util.UUID
import org.koin.compose.viewmodel.koinViewModel

/** Versão usada no app: pega o PrincipalViewModel e repassa o estado para a tela. */
@Composable
fun TelaPrincipal(
    onAbrirLicao: (UUID) -> Unit,
    viewModel: PrincipalViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TelaPrincipalConteudo(
        uiState = uiState,
        onIniciarClick = { uiState.proximaLicao?.let { onAbrirLicao(it.id) } },
        onTentarNovamenteClick = { viewModel.tentarNovamente() }
    )
}

/** Só desenha: recebe o estado pronto e avisa os cliques (usada também nos Previews). */
@Composable
fun TelaPrincipalConteudo(
    uiState: PrincipalUiState,
    onIniciarClick: () -> Unit,
    onTentarNovamenteClick: () -> Unit = {}
) {
    val usuario = uiState.usuario
    val catalogoLicoes = uiState.catalogoLicoes
    val erro = uiState.erro
    val textoBotao = uiState.textoBotao
    val botaoAtivo = uiState.botaoAtivo
    val licoesDominadas = uiState.licoesDominadas

    val licoesPorId = remember(catalogoLicoes) { catalogoLicoes.associateBy { it.id } }
    val historicoRecente = usuario.historico.asReversed()

    Scaffold(
        containerColor = DailyDevColors.Background,
        topBar = { DailyDevTopBar(usuario = usuario) },
        bottomBar = {
            Button(
                onClick = if (erro != null) onTentarNovamenteClick else onIniciarClick,
                enabled = botaoAtivo,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DailyDevColors.PrimaryBlue,
                    disabledContainerColor = DailyDevColors.SurfaceCard
                )
            ) {
                Text(
                    text = textoBotao,
                    color = if (botaoAtivo) DailyDevColors.TextPrimary else DailyDevColors.TextSecondary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Aviso de erro ao carregar as lições
            if (erro != null) {
                Text(
                    text = erro,
                    color = DailyDevColors.AccentOrange,
                    fontSize = 14.sp
                )
            }

            // Saudação + Ofensiva
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Olá, ${usuario.nome}!",
                    color = DailyDevColors.TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = DailyDevColors.SurfaceCard,
                    border = BorderStroke(1.5.dp, DailyDevColors.AccentOrange)
                ) {
                    Text(
                        text = uiState.textoSequencia,
                        color = DailyDevColors.AccentOrange,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            // Seção: Seu nível
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Seu nível",
                    color = DailyDevColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = DailyDevColors.SurfaceCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, DailyDevColors.BorderDefault)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val progresso = uiState.progressoNivel

                        // RF07: XP atual e barra até o próximo nível
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = progresso.nivel.titulo,
                                color = DailyDevColors.TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${progresso.xp} XP",
                                color = DailyDevColors.PrimaryBlue,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progresso.fracaoNoNivel },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = DailyDevColors.PrimaryBlue,
                            trackColor = DailyDevColors.BorderDefault,
                            drawStopIndicator = {}
                        )
                        Text(
                            text = uiState.textoXpProximo,
                            color = DailyDevColors.TextSecondary,
                            fontSize = 13.sp
                        )

                        HorizontalDivider(color = DailyDevColors.BorderDefault)

                        // Trilha: níveis já alcançados ficam liberados, o atual ganha o ✓
                        NivelDev.values().forEach { nivel ->
                            NivelItemRow(
                                nome = nivel.titulo,
                                desbloqueado = nivel.ordinal <= progresso.nivel.ordinal,
                                atual = nivel == progresso.nivel
                            )
                        }
                    }
                }
            }

            // Seção: Histórico de Lições Resolvidas
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lições resolvidas",
                        color = DailyDevColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$licoesDominadas/${catalogoLicoes.size} dominadas",
                        color = DailyDevColors.PrimaryBlue,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (historicoRecente.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = DailyDevColors.SurfaceCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, DailyDevColors.BorderDefault)
                    ) {
                        Text(
                            text = "Nenhuma lição resolvida ainda. Toque no botão abaixo para começar.",
                            color = DailyDevColors.TextSecondary,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                } else {
                    historicoRecente.forEach { tentativa ->
                        val licaoResolvida = licoesPorId[tentativa.licaoId]
                        HistoricoLicaoCard(
                            tentativa = tentativa,
                            titulo = licaoResolvida?.titulo ?: "Lição concluída",
                            assunto = licaoResolvida?.assunto?.nome ?: ""
                        )
                    }
                }
            }
        }
    }
}