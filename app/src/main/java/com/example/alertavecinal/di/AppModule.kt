package com.example.alertavecinal.di

import com.example.alertavecinal.data.local.AlertaVecinalDatabase
import com.example.alertavecinal.data.local.PreferencesRepositoryImpl
import com.example.alertavecinal.data.location.LocationTrackerImpl
import com.example.alertavecinal.data.remote.AuthRepositoryImpl
import com.example.alertavecinal.data.remote.RemoteIncidentDataSource
import com.example.alertavecinal.data.remote.SupabaseProvider
import com.example.alertavecinal.data.repository.IncidentRepositoryImpl
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.repository.LocationTracker
import com.example.alertavecinal.domain.repository.PreferencesRepository
import com.example.alertavecinal.domain.usecase.ConfirmReportUseCase
import com.example.alertavecinal.domain.usecase.CreateReportUseCase
import com.example.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import com.example.alertavecinal.domain.usecase.UpdatePreferencesUseCase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

// Paso 1) Capa data: cada interfaz del dominio se une con su implementación
// single = una sola instancia para toda la app
val dataModule = module {
    single { AlertaVecinalDatabase.getDatabase(androidContext()) }
    single { get<AlertaVecinalDatabase>().incidentDao() }
    single { SupabaseProvider.client }
    single { RemoteIncidentDataSource(get()) }

    // Declaraciones de interfaz -> implementación
    single<IncidentRepository> { IncidentRepositoryImpl(get(), get()) }
    single<PreferencesRepository> { PreferencesRepositoryImpl(androidContext()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<LocationTracker> { LocationTrackerImpl(androidContext()) }
}

// Paso 2) Capa domain: casos de uso
// factory = se crea uno nuevo cada vez que se pide
val domainModule = module {
    factory { GetNearbyIncidentsUseCase(get(), get()) }
    factory { CreateReportUseCase(get(), get()) }
    factory { ConfirmReportUseCase(get(), get()) }
    factory { UpdatePreferencesUseCase(get()) }
}