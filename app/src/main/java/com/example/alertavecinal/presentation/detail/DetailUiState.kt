package com.example.alertavecinal.presentation.detail

import com.example.alertavecinal.domain.model.IncidentReport

data class DetailUiState(
    val report: IncidentReport? = null,
    val isLoading: Boolean = true,
    val isConfirming: Boolean = false,
    val hasConfirmed: Boolean = false,
    val error: String? = null,
    val currentUserId: String? = null,
    val isAuthor: Boolean = false
)
