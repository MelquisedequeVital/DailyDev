package com.pdm.dailydev

import android.app.Application
import com.pdm.dailydev.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/** Liga o Koin quando o app abre: a partir daqui, as dependências vêm do appModule. */
class DailyDevApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@DailyDevApplication)
            modules(appModule)
        }
    }
}
