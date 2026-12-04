package com.example.alertavecinal.presentation.common

import androidx.compose.ui.graphics.Color
import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.IncidentStatus
import com.example.alertavecinal.ui.theme.StatusPending
import com.example.alertavecinal.ui.theme.StatusResolved
import com.example.alertavecinal.ui.theme.StatusReview

// Textos y colores para mostrar categorías y estados al ciudadano (en español y sin nombres técnicos)
fun Category.label(): String = when (this) {
    Category.BACHE -> "Bache"
    Category.ALUMBRADO -> "Alumbrado"
    Category.BASURA -> "Basura"
    Category.INSEGURIDAD -> "Inseguridad"
    Category.FUGA_AGUA -> "Fuga de agua"
    Category.OTRO -> "Otro"
}

fun IncidentStatus.label(): String = when (this) {
    IncidentStatus.PENDIENTE -> "Pendiente"
    IncidentStatus.EN_REVISION -> "En revisión"
    IncidentStatus.RESUELTO -> "Resuelto"
}

fun IncidentStatus.color(): Color = when (this) {
    IncidentStatus.PENDIENTE -> StatusPending
    IncidentStatus.EN_REVISION -> StatusReview
    IncidentStatus.RESUELTO -> StatusResolved
}
