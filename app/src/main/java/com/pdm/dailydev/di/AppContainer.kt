package com.pdm.dailydev.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.pdm.dailydev.data.LicaoRepository
import com.pdm.dailydev.data.LicaoRepositoryFirestore
import com.pdm.dailydev.data.ProgressoRepository
import com.pdm.dailydev.data.ProgressoRepositoryFirestore
import com.pdm.dailydev.data.SessaoRepository
import com.pdm.dailydev.data.remote.GithubApi
import com.pdm.dailydev.data.repository.GithubRepository
import com.pdm.dailydev.recomendacao.MotorRecomendacao
import com.pdm.dailydev.recomendacao.RecomendadorAdaptativo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Único lugar que cria as dependências do app (injeção manual).
 * As classes recebem o que precisam pelo construtor em vez de criar sozinhas.
 * Quando o Koin entrar, este arquivo vira os módulos do Koin.
 */
class AppContainer {

    // Firebase
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    // Rede (API do GitHub)
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(GITHUB_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    private val githubApi: GithubApi by lazy { retrofit.create(GithubApi::class.java) }

    // Repositórios (um só para o app inteiro)
    val licaoRepository: LicaoRepository by lazy { LicaoRepositoryFirestore(firestore) }
    val progressoRepository: ProgressoRepository by lazy { ProgressoRepositoryFirestore(firestore, auth) }
    val githubRepository: GithubRepository by lazy { GithubRepository(githubApi) }

    // Regra de recomendação: trocar a implementação aqui troca no app inteiro
    val motorRecomendacao: MotorRecomendacao by lazy { RecomendadorAdaptativo() }

    // Escopo do app inteiro: o que roda aqui não é cancelado quando uma tela fecha
    private val escopoApp: CoroutineScope = MainScope()

    // Estado compartilhado entre as telas (aluno, catálogo, próxima lição)
    val sessaoRepository: SessaoRepository by lazy {
        SessaoRepository(
            licaoRepository = licaoRepository,
            progressoRepository = progressoRepository,
            motor = motorRecomendacao,
            escopo = escopoApp
        )
    }

    private companion object {
        const val GITHUB_BASE_URL = "https://api.github.com/"
    }
}
