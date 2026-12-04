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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.alertavecinal.domain.model.Category
import java.io.File

private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

private fun hasPermission(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

// Crea un archivo temporal en caché y devuelve su URI segura para la cámara
private fun newCameraPhotoUri(context: Context): String {
    val folder = File(context.cacheDir, "photos").apply { mkdirs() }
    val file = File(folder, "report_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file).toString()
}

@Composable
fun ReportScreen(
    modifier: Modifier = Modifier,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    // URI donde la cámara guardará la foto antes de confirmarla
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }

    // Galería del sistema: no necesita permiso de almacenamiento
    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { viewModel.onEvent(ReportUiEvent.PhotoPicked(it.toString())) }
    }

    // Cámara: guarda la foto en el archivo que creamos; si el usuario cancela, no hay foto
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val uri = pendingCameraUri
        if (saved && uri != null) viewModel.onEvent(ReportUiEvent.PhotoPicked(uri))
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = newCameraPhotoUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(android.net.Uri.parse(uri))
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { it }) viewModel.onEvent(ReportUiEvent.RequestLocation)
    }

    LaunchedEffect(Unit) {
        if (LOCATION_PERMISSIONS.any { hasPermission(context, it) }) {
            viewModel.onEvent(ReportUiEvent.RequestLocation)
        } else {
            locationPermissionLauncher.launch(LOCATION_PERMISSIONS)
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
                    label = { Text(category.name) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        Text("Foto", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    if (hasPermission(context, Manifest.permission.CAMERA)) {
                        val uri = newCameraPhotoUri(context)
                        pendingCameraUri = uri
                        cameraLauncher.launch(android.net.Uri.parse(uri))
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Tomar foto")
            }
            OutlinedButton(
                onClick = {
                    galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Galería")
            }
        }
        if (state.photoUri != null) {
            Text("Foto lista para enviar", modifier = Modifier.padding(top = 4.dp))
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
