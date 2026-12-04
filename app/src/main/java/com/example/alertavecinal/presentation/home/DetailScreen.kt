package com.example.alertavecinal.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.IncidentStatus
import com.example.alertavecinal.presentation.common.label

@Composable
fun DetailScreen(
    incident: IncidentReport,
    onBack: () -> Unit,
    onVote: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(incident.photoUrl) { viewModel.loadPhoto(incident.photoUrl) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        OutlinedButton(onClick = onBack) { Text("Volver a la lista") }
        Spacer(Modifier.height(12.dp))

        Text(incident.title, style = MaterialTheme.typography.titleLarge)
        Text(
            detailStatusLabel(incident.status),
            color = detailStatusColor(incident.status),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))
        Text("Categoría: ${incident.category.label()}")
        Text("Votos: ${incident.votes}")
        Spacer(Modifier.height(12.dp))
        Text(incident.description, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))

        when {
            state.photo != null -> Image(
                bitmap = state.photo!!,
                contentDescription = "Foto del reporte",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(240.dp)
            )
            state.isLoadingPhoto -> Text("Cargando foto...")
            state.photoError != null -> Text(state.photoError!!, color = MaterialTheme.colorScheme.error)
            incident.photoUrl == null -> Text("Este reporte no tiene foto")
        }

        Spacer(Modifier.height(16.dp))
        Button(onClick = onVote, modifier = Modifier.fillMaxWidth()) {
            Text("Votar este reporte")
        }
    }
}

private fun detailStatusLabel(status: IncidentStatus): String = when (status) {
    IncidentStatus.PENDIENTE -> "Pendiente"
    IncidentStatus.EN_REVISION -> "En revisión"
    IncidentStatus.RESUELTO -> "Resuelto"
}

private fun detailStatusColor(status: IncidentStatus): Color = when (status) {
    IncidentStatus.PENDIENTE -> Color(0xFFE53935)
    IncidentStatus.EN_REVISION -> Color(0xFFFB8C00)
    IncidentStatus.RESUELTO -> Color(0xFF43A047)
}
