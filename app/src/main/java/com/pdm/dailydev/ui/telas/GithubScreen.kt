
package com.pdm.dailydev.ui.telas

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pdm.dailydev.ui.components.GithubRepositoriesSection
import com.pdm.dailydev.ui.telas.github.GithubViewModel
import com.pdm.dailydev.ui.theme.DailyDevColors

@Composable
fun GithubScreen(
    onVoltarClick: () -> Unit,
    viewModel: GithubViewModel = viewModel(factory = GithubViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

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
            onTentarNovamente = viewModel::tentarNovamente
        )
    }
}
