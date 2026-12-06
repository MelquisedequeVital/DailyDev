package com.pdm.dailydev.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.pdm.dailydev.model.GithubRepo
import com.pdm.dailydev.ui.telas.github.GithubUiState
import com.pdm.dailydev.ui.theme.DailyDevColors

/** Só desenha: o que mostrar vem pronto do GithubViewModel. */
@Composable
fun GithubRepositoriesSection(
    uiState: GithubUiState,
    onTentarNovamente: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(DailyDevColors.Background)
            .padding(horizontal = 16.dp)
    ) {

        Text(
            text = "Repositórios Java",
            style = MaterialTheme.typography.headlineSmall,
            color = DailyDevColors.TextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (uiState) {
            GithubUiState.Carregando -> {
                CircularProgressIndicator(
                    color = DailyDevColors.PrimaryBlue
                )
            }

            is GithubUiState.Erro -> {
                Text(
                    text = uiState.mensagem,
                    color = DailyDevColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onTentarNovamente,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DailyDevColors.PrimaryBlue
                    )
                ) {
                    Text("Tentar novamente")
                }
            }

            GithubUiState.Vazio -> {
                Text(
                    text = "Nenhum repositório encontrado.",
                    color = DailyDevColors.TextSecondary
                )
            }

            is GithubUiState.Sucesso -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(
                        items = uiState.repositorios,
                        key = { it.fullName }
                    ) { repo ->
                        RepositorioCard(repo)
                    }
                }
            }
        }
    }
}

@Composable
private fun RepositorioCard(repo: GithubRepo) {
    val uriHandler = LocalUriHandler.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                uriHandler.openUri(repo.htmlUrl)
            },
        color = DailyDevColors.SurfaceCard,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            DailyDevColors.BorderDefault
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = repo.fullName,
                style = MaterialTheme.typography.titleMedium,
                color = DailyDevColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = repo.description ?: "Sem descrição",
                style = MaterialTheme.typography.bodyMedium,
                color = DailyDevColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "⭐ ${repo.stars} estrelas",
                color = DailyDevColors.AccentGold,
                style = MaterialTheme.typography.labelLarge
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Linguagem: ${repo.language ?: "Não informada"}",
                color = DailyDevColors.TextSecondary,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
