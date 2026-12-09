package com.example.alertavecinal.domain.model

// Paso 1) Datos que captura el formulario antes de guardarse
data class NewReport(
    val title: String,
    val description: String,
    val category: Category,
    val location: GeoPoint?,
    // Ruta de la foto tomada (la capa data la comprime y la sube)
    val photoPath: String?
)