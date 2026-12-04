package com.example.alertavecinal.presentation.home

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.alertavecinal.domain.model.IncidentStatus

private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

private fun hasLocationPermission(context: Context): Boolean =
    LOCATION_PERMISSIONS.any {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    // Guardamos el id, no el objeto: así el detalle se actualiza con los votos nuevos
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { it }) viewModel.onEvent(HomeUiEvent.RequestLocation)
    }

    LaunchedEffect(Unit) {
        if (hasLocationPermission(context)) {
            viewModel.onEvent(HomeUiEvent.RequestLocation)
        } else {
            permissionLauncher.launch(LOCATION_PERMISSIONS)
        }
    }

    val selected = state.incidents.find { it.id == selectedId }

    if (selected != null) {
        DetailScreen(
            incident = selected,
            onBack = { selectedId = null },
            onVote = { viewModel.onEvent(HomeUiEvent.Vote(selected.id)) },
            modifier = modifier
        )
        return
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text("Seguimiento de reportes", style = MaterialTheme.typography.titleLarge)
        Text(
            if (state.isLocating) "Buscando tu ubicación..."
            else "Se actualiza cada 30 segundos · ${state.incidents.size} reportes",
            modifier = Modifier.padding(vertical = 4.dp)
        )
        state.message?.let { message ->
            Text(message, modifier = Modifier.padding(vertical = 4.dp))
        }

        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            items(state.incidents, key = { it.id }) { incident ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedId = incident.id }
                        .padding(vertical = 10.dp)
                ) {
                    Text(incident.title, style = MaterialTheme.typography.titleMedium)
                    Text(incident.category.name, style = MaterialTheme.typography.bodySmall)
                    Text(
                        statusLabel(incident.status),
                        color = statusColor(incident.status),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${incident.votes} votos")
                        OutlinedButton(onClick = { viewModel.onEvent(HomeUiEvent.Vote(incident.id)) }) {
                            Text("Votar")
                        }
                    }
                }
                HorizontalDivider()
            }
        }
    }
}

private fun statusLabel(status: IncidentStatus): String = when (status) {
    IncidentStatus.PENDIENTE -> "Pendiente"
    IncidentStatus.EN_REVISION -> "En revisión"
    IncidentStatus.RESUELTO -> "Resuelto"
}

private fun statusColor(status: IncidentStatus): Color = when (status) {
    IncidentStatus.PENDIENTE -> Color(0xFFE53935)
    IncidentStatus.EN_REVISION -> Color(0xFFFB8C00)
    IncidentStatus.RESUELTO -> Color(0xFF43A047)
}
