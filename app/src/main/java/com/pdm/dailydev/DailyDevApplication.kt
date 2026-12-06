package com.pdm.dailydev

import android.app.Application
import com.pdm.dailydev.di.AppContainer

/** Cria o AppContainer uma vez, quando o app abre, e o mantém vivo enquanto o app existir. */
class DailyDevApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
    }
}
