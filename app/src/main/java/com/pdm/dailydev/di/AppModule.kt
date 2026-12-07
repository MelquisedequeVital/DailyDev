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
import com.pdm.dailydev.ui.telas.github.GithubViewModel
import com.pdm.dailydev.ui.telas.licao.LicaoViewModel
import com.pdm.dailydev.ui.telas.licoes.LicoesViewModel
import com.pdm.dailydev.ui.telas.menu.MenuViewModel
import com.pdm.dailydev.ui.telas.principal.PrincipalViewModel
import kotlinx.coroutines.MainScope
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import androidx.room.Room
import com.pdm.dailydev.data.local.DailyDevDatabase
import com.pdm.dailydev.data.local.CatalogoLocalDataSource

private const val GITHUB_BASE_URL = "https://api.github.com/"

/**
 * Único lugar que diz como criar as dependências do app.
 * single = uma instância só para o app inteiro; viewModel = uma por tela (o Koin cuida do ciclo de vida).
 * As classes recebem o que precisam pelo construtor; o Koin resolve cada parâmetro com get().
 */
val appModule = module {

    // Firebase
    single { FirebaseFirestore.getInstance() }
    single { FirebaseAuth.getInstance() }

    // Banco de dados local (Room)
    single {
        Room.databaseBuilder(
            get(),
            DailyDevDatabase::class.java,
            "dailydev_database"
        ).build()
    }

    // DAOs
    single { get<DailyDevDatabase>().assuntoDao() }
    single { get<DailyDevDatabase>().licaoDao() }
    single { get<DailyDevDatabase>().questaoDao() }

    // Acesso ao catálogo local
    single {
        CatalogoLocalDataSource(
            database = get(),
            assuntoDao = get(),
            licaoDao = get(),
            questaoDao = get()
        )
    }

    // Rede (API do GitHub)
    single {
        Retrofit.Builder()
            .baseUrl(GITHUB_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    single { get<Retrofit>().create(GithubApi::class.java) }

    // Repositórios: o bind faz quem pedir a interface receber a implementação do Firestore
    singleOf(::LicaoRepositoryFirestore) { bind<LicaoRepository>() }
    singleOf(::ProgressoRepositoryFirestore) { bind<ProgressoRepository>() }
    singleOf(::GithubRepository)

    // Regra de recomendação: trocar a implementação aqui troca no app inteiro
    single<MotorRecomendacao> { RecomendadorAdaptativo() }

    // Estado compartilhado entre as telas (aluno, catálogo, próxima lição).
    // MainScope vive enquanto o app existir: salvar e excluir terminam mesmo se a tela fechar no meio.
    single {
        SessaoRepository(
            licaoRepository = get(),
            progressoRepository = get(),
            motor = get(),
            escopo = MainScope()
        )
    }

    // ViewModels de cada tela
    viewModelOf(::PrincipalViewModel)
    viewModelOf(::LicoesViewModel)
    viewModelOf(::MenuViewModel)
    viewModelOf(::GithubViewModel)

    // A lição só é conhecida na tela: o id chega como parâmetro (parametersOf(licaoId))
    viewModel { params -> LicaoViewModel(licaoId = params.get(), sessao = get()) }
}
