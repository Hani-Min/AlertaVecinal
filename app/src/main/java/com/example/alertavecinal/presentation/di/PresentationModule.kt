package com.example.alertavecinal.presentation.di

import com.example.alertavecinal.presentation.auth.AuthViewModel
import com.example.alertavecinal.presentation.detail.DetailViewModel
import com.example.alertavecinal.presentation.map.MapViewModel
import com.example.alertavecinal.presentation.newreport.NewReportViewModel
import com.example.alertavecinal.presentation.settings.SettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    viewModel { AuthViewModel(get()) }
    viewModel { MapViewModel(get(), get(), get()) }
    viewModel { NewReportViewModel(get(), get()) }
    viewModel { DetailViewModel(get(), get(), get(), get()) }
    viewModel { SettingsViewModel(get(), get(), get()) }
}
