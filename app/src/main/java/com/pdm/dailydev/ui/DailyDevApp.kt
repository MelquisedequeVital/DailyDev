package com.pdm.dailydev.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pdm.dailydev.ui.navegacao.Rotas
import com.pdm.dailydev.ui.telas.LicaoScreen
import com.pdm.dailydev.ui.telas.TelaLicoes
import com.pdm.dailydev.ui.telas.TelaMenu
import com.pdm.dailydev.ui.telas.TelaPrincipal
import com.pdm.dailydev.ui.theme.DailyDevColors
import java.util.UUID
import com.pdm.dailydev.ui.telas.GithubScreen

private data class Aba(val rota: String, val titulo: String, val icone: ImageVector)

private val abas = listOf(
    Aba(Rotas.PRINCIPAL, "Início", Icons.Filled.Home),
    Aba(Rotas.LICOES, "Lições", Icons.AutoMirrored.Filled.MenuBook),
    Aba(Rotas.MENU, "Menu", Icons.Filled.Person)
)

@Composable
fun DailyDevApp(
    appViewModel: AppViewModel = viewModel(factory = AppViewModel.Factory)
) {
    val navController = rememberNavController()

    val catalogoLicoes by appViewModel.catalogoLicoes.collectAsState()
    val usuario by appViewModel.usuario.collectAsState()

    // Rota no topo da pilha: marca a aba selecionada e esconde a barra durante a lição
    val rotaAtual = navController.currentBackStackEntryAsState().value?.destination?.route
    val mostrarBarra = abas.any { it.rota == rotaAtual }

    Scaffold(
        containerColor = DailyDevColors.Background,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (mostrarBarra) {
                NavigationBar(containerColor = DailyDevColors.SurfaceCard) {
                    abas.forEach { aba ->
                        NavigationBarItem(
                            selected = rotaAtual == aba.rota,
                            onClick = {
                                navController.navigate(aba.rota) {
                                    popUpTo(Rotas.PRINCIPAL) // pilha não cresce a cada troca de aba
                                    launchSingleTop = true   // não empilha a mesma aba duas vezes
                                }
                            },
                            icon = { Icon(aba.icone, contentDescription = aba.titulo) },
                            label = { Text(aba.titulo) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Rotas.PRINCIPAL,
            // consumeWindowInsets: telas internas não somam de novo a altura da barra do sistema
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(Rotas.PRINCIPAL) {
                TelaPrincipal(
                    onAbrirLicao = { licaoId -> navController.navigate(Rotas.licao(licaoId)) }
                )
            }

            composable(
                route = Rotas.LICAO,
                arguments = listOf(navArgument(Rotas.ARG_LICAO_ID) { type = NavType.StringType })
            ) { backStackEntry ->
                val licaoId = backStackEntry.arguments
                    ?.getString(Rotas.ARG_LICAO_ID)
                    ?.let(UUID::fromString)

                if (licaoId == null) {
                    // Rota sem ID: volta para a principal
                    LaunchedEffect(Unit) { navController.popBackStack(Rotas.PRINCIPAL, inclusive = false) }
                    return@composable
                }

                LicaoScreen(
                    licaoId = licaoId,
                    onVoltar = { navController.popBackStack() },
                    onIrParaInicio = { navController.popBackStack(Rotas.PRINCIPAL, inclusive = false) },
                    onAbrirLicao = { proximaId ->
                        navController.navigate(Rotas.licao(proximaId)) {
                            popUpTo(Rotas.PRINCIPAL)
                        }
                    }
                )
            }

            composable(Rotas.LICOES) {
                TelaLicoes(
                    onAbrirLicao = { licaoId -> navController.navigate(Rotas.licao(licaoId)) }
                )
            }

            composable(Rotas.MENU) {
                TelaMenu(
                    onGithubClick = {
                        navController.navigate(Rotas.GITHUB)
                    },
                    onContaExcluida = {
                        // Volta para o Início, recriado do zero com o aluno zerado
                        navController.navigate(Rotas.PRINCIPAL) {
                            popUpTo(Rotas.PRINCIPAL) { inclusive = true }
                        }
                    }
                )
            }

            composable(route = Rotas.GITHUB) {
                GithubScreen(
                    onVoltarClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
