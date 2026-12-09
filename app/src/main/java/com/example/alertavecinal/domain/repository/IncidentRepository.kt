package com.example.alertavecinal.domain.repository

import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.NewReport
import com.example.alertavecinal.domain.model.ReportStatus
import kotlinx.coroutines.flow.Flow

// Paso 2) Contrato de reportes: la UI no sabe si vienen de la nube o de Room
interface IncidentRepository {
    fun observeIncidents(): Flow<List<IncidentReport>>
    fun observeIncident(id: String): Flow<IncidentReport?>
    suspend fun createReport(report: NewReport, authorId: String): Result<Unit>
    suspend fun confirmReport(reportId: String, userId: String): Result<Unit>
    suspend fun updateStatus(reportId: String, status: ReportStatus): Result<Unit>
    suspend fun syncPendingReports()
}