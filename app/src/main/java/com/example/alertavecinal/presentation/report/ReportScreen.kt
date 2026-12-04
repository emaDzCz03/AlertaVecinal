package com.example.alertavecinal.presentation.report

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.presentation.common.label

private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

private fun hasLocationPermission(context: Context): Boolean =
    LOCATION_PERMISSIONS.any {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

@Composable
fun ReportScreen(
    modifier: Modifier = Modifier,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    // Selector de la galería del sistema: no necesita permiso de almacenamiento
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { viewModel.onEvent(ReportUiEvent.PhotoPicked(it.toString())) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { it }) viewModel.onEvent(ReportUiEvent.RequestLocation)
    }

    LaunchedEffect(Unit) {
        if (hasLocationPermission(context)) {
            viewModel.onEvent(ReportUiEvent.RequestLocation)
        } else {
            permissionLauncher.launch(LOCATION_PERMISSIONS)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Nuevo reporte", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.title,
            onValueChange = { viewModel.onEvent(ReportUiEvent.TitleChanged(it)) },
            label = { Text("Título") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = state.description,
            onValueChange = { viewModel.onEvent(ReportUiEvent.DescriptionChanged(it)) },
            label = { Text("Descripción") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        Text("Categoría", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Category.entries.forEach { category ->
                FilterChip(
                    selected = state.category == category,
                    onClick = { viewModel.onEvent(ReportUiEvent.CategorySelected(category)) },
                    label = { Text(category.label()) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.photoUri == null) "Elegir foto de la galería" else "Cambiar foto")
        }
        if (state.photoUri != null) {
            Text("Foto seleccionada", modifier = Modifier.padding(top = 4.dp))
        }
        Spacer(Modifier.height(12.dp))

        val location = state.location
        Text(
            if (location != null) {
                "Ubicación: %.5f, %.5f".format(location.latitude, location.longitude)
            } else {
                "Sin ubicación todavía"
            }
        )
        OutlinedButton(
            onClick = { viewModel.onEvent(ReportUiEvent.RequestLocation) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isLocating) "Buscando ubicación..." else "Usar mi ubicación")
        }
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { viewModel.onEvent(ReportUiEvent.Submit) },
            enabled = !state.isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isSubmitting) "Enviando..." else "Enviar reporte")
        }

        if (state.pendingCount > 0) {
            Spacer(Modifier.height(12.dp))
            Text("Reportes pendientes por enviar: ${state.pendingCount}")
            OutlinedButton(
                onClick = { viewModel.onEvent(ReportUiEvent.SyncNow) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enviar pendientes ahora")
            }
        }

        state.message?.let { message ->
            Spacer(Modifier.height(12.dp))
            Text(message)
        }
    }
}
