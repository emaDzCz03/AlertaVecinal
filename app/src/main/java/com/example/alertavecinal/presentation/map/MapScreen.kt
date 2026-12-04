package com.example.alertavecinal.presentation.map

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.alertavecinal.BuildConfig
import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.GeoLocation
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.IncidentStatus
import com.example.alertavecinal.presentation.common.color
import com.example.alertavecinal.presentation.common.label
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

// Centro del mapa mientras no hay ubicación real
private const val FALLBACK_LATITUDE = 17.0
private const val FALLBACK_LONGITUDE = -96.7

private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

private fun hasLocationPermission(context: Context): Boolean =
    LOCATION_PERMISSIONS.any {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    viewModel: MapViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        viewModel.onPermissionResult(granted = results.values.any { it })
    }

    fun requestLocation() {
        if (hasLocationPermission(context)) {
            viewModel.refreshLocation()
        } else {
            permissionLauncher.launch(LOCATION_PERMISSIONS)
        }
    }

    LaunchedEffect(Unit) { requestLocation() }

    Column(modifier = modifier.fillMaxSize()) {
        // Barra superior: radio, filtros por categoría y leyenda de estados
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Radio ${"%.0f".format(state.radiusKm)} km · ${state.incidents.size} reportes",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                OutlinedButton(onClick = { requestLocation() }) {
                    Text(if (state.isLocating) "Buscando..." else "Mi ubicación")
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Category.entries.forEach { category ->
                    FilterChip(
                        selected = category in state.visibleCategories,
                        onClick = { viewModel.toggleCategory(category) },
                        label = { Text(category.label()) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                IncidentStatus.entries.forEach { status ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(status.color(), CircleShape)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            status.label(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            state.message?.let { message ->
                Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }

        // El mapa ocupa el espacio restante
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clipToBounds()
        ) {
            OsmMap(
                incidents = state.incidents,
                userLocation = state.userLocation,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// Mapa con teselas de MapTiler (basadas en OpenStreetMap) integrado en Compose
@Composable
fun OsmMap(
    incidents: List<IncidentReport>,
    userLocation: GeoLocation?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        MapView(context).apply {
            setTileSource(MapTiles.create(BuildConfig.MAPTILER_KEY))
            setTilesScaledToDpi(true)
            setMultiTouchControls(true)
            controller.setZoom(15.0)
            controller.setCenter(GeoPoint(FALLBACK_LATITUDE, FALLBACK_LONGITUDE))
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    LaunchedEffect(userLocation) {
        userLocation?.let {
            mapView.controller.animateTo(GeoPoint(it.latitude, it.longitude))
        }
    }

    AndroidView(
        factory = { mapView },
        update = { view ->
            view.overlays.clear()

            userLocation?.let { location ->
                view.overlays.add(
                    Marker(view).apply {
                        position = GeoPoint(location.latitude, location.longitude)
                        title = "Tú estás aquí"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    }
                )
            }

            incidents.forEach { incident ->
                view.overlays.add(
                    Marker(view).apply {
                        position = GeoPoint(incident.latitude, incident.longitude)
                        title = incident.title
                        snippet = "${incident.category.label()} · ${incident.status.label()} · ${incident.votes} votos"
                        icon = IncidentMarkerIcons.get(context, incident.status, incident.category)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    }
                )
            }
            view.invalidate()
        },
        modifier = modifier
    )
}
