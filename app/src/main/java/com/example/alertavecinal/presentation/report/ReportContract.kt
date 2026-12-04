package com.example.alertavecinal.presentation.report

import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.GeoLocation

data class ReportUiState(
    val title: String = "",
    val description: String = "",
    val category: Category = Category.BACHE,
    val photoUri: String? = null,
    val location: GeoLocation? = null,
    val isLocating: Boolean = false,
    val isSubmitting: Boolean = false,
    val pendingCount: Int = 0,
    val message: String? = null
)

sealed interface ReportUiEvent {
    data class TitleChanged(val value: String) : ReportUiEvent
    data class DescriptionChanged(val value: String) : ReportUiEvent
    data class CategorySelected(val category: Category) : ReportUiEvent
    data class PhotoPicked(val uri: String) : ReportUiEvent
    data object RequestLocation : ReportUiEvent
    data object Submit : ReportUiEvent
    data object SyncNow : ReportUiEvent
}
