
package com.pdm.dailydev.ui.telas

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pdm.dailydev.ui.components.GithubRepositoriesSection
import com.pdm.dailydev.ui.telas.github.GithubUiState
import com.pdm.dailydev.ui.telas.github.GithubViewModel
import com.pdm.dailydev.ui.theme.DailyDevColors

/** Versão usada no app: pega o GithubViewModel e repassa o estado para a tela. */
@Composable
fun GithubScreen(
    onVoltarClick: () -> Unit,
    viewModel: GithubViewModel = viewModel(factory = GithubViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    GithubScreenConteudo(
        uiState = uiState,
        onVoltarClick = onVoltarClick,
        onTentarNovamente = { viewModel.tentarNovamente() }
    )
}

/** Só desenha: recebe o estado pronto e avisa os cliques. */
@Composable
fun GithubScreenConteudo(
    uiState: GithubUiState,
    onVoltarClick: () -> Unit,
    onTentarNovamente: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVoltarClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar",
                    tint = DailyDevColors.TextPrimary // claro, para aparecer no fundo escuro
                )
            }

            Text(
                text = "Materiais complementares",
                color = DailyDevColors.TextPrimary,
                style = MaterialTheme.typography.titleLarge
            )
        }

        GithubRepositoriesSection(
            uiState = uiState,
            onTentarNovamente = onTentarNovamente
        )
    }
}
