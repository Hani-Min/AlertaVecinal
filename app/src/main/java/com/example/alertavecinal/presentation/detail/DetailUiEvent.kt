package com.example.alertavecinal.presentation.detail

sealed class DetailUiEvent {
    data object ConfirmReport : DetailUiEvent()
    data object ClearError : DetailUiEvent()
}
