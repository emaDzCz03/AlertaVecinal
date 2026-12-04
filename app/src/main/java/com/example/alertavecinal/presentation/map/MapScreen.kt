package com.example.alertavecinal.presentation.map

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.alertavecinal.BuildConfig
import com.example.alertavecinal.domain.model.GeoLocation
import com.example.alertavecinal.domain.model.IncidentReport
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
        // Encabezado: ocupa su espacio natural, no se superpone con el mapa
        Text(
            "Radio: ${"%.1f".format(state.radiusKm)} km · ${state.incidents.size} reportes",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("● Pendiente", color = Color(0xFFE53935))
            Text("● En revisión", color = Color(0xFFFB8C00))
            Text("● Resuelto", color = Color(0xFF43A047))
        }

        Button(
            onClick = { requestLocation() },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(if (state.isLocating) "Buscando tu ubicación..." else "Mi ubicación")
        }

        state.message?.let { message ->
            Text(message, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        }

        // El mapa ocupa exactamente el espacio que sobra debajo del encabezado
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

    // OSMDroid necesita avisar cuando la pantalla pausa o se destruye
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

    // Cuando llega la ubicación real, centramos el mapa en ella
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
                        snippet = "${incident.category} · ${incident.status} · ${incident.votes} votos"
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
