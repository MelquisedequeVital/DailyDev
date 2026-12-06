package com.pdm.dailydev.di

import com.google.firebase.firestore.FirebaseFirestore
import com.pdm.dailydev.data.LicaoRepository
import com.pdm.dailydev.data.LicaoRepositoryFirestore
import com.pdm.dailydev.recomendacao.MotorRecomendacao
import com.pdm.dailydev.recomendacao.RecomendadorAdaptativo
import com.pdm.dailydev.ui.AppViewModel
import com.pdm.dailydev.ui.telas.licao.LicaoViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    // Instância única do Firestore compartilhada pelo app
    single { FirebaseFirestore.getInstance() }

    // Repositório remoto: o Koin chama o construtor e resolve o FirebaseFirestore sozinho;
    // o bind faz quem pedir um LicaoRepository receber esta implementação
    singleOf(::LicaoRepositoryFirestore) { bind<LicaoRepository>() }

    // Motor de recomendação usado pelo app (troque por RecomendadorSimples() se quiser)
    single<MotorRecomendacao> { RecomendadorAdaptativo() }

    // ViewModel principal: o Koin resolve repository e motor via get()
    viewModelOf(::AppViewModel)

    // LicaoViewModel precisa da Licao, que só é conhecida na tela -> recebida por parâmetro
    viewModel { params -> LicaoViewModel(licao = params.get()) }
}
