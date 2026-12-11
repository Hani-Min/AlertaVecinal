package com.example.alertavecinal.presentation.di

import com.example.alertavecinal.presentation.auth.AuthViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    viewModel { AuthViewModel(get()) }
}
