package com.example.alertavecinal

import android.app.Application
import com.example.alertavecinal.di.dataModule
import com.example.alertavecinal.di.domainModule
import com.example.alertavecinal.presentation.di.presentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

// Paso 3) Arranca Koin al abrir la app y carga los módulos
class AlertaVecinalApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@AlertaVecinalApp)
            modules(dataModule, domainModule, presentationModule)
        }
    }
}