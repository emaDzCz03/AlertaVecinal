package com.example.alertavecinal.presentation.map

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.alertavecinal.BuildConfig
import com.example.alertavecinal.domain.model.IncidentReport
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    viewModel: MapViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            "Radio: ${"%.1f".format(state.radiusKm)} km · ${state.incidents.size} reportes",
            modifier = Modifier.padding(16.dp)
        )
        state.message?.let { message ->
            Text(message, modifier = Modifier.padding(horizontal = 16.dp))
        }
        OsmMap(
            incidents = state.incidents,
            centerLatitude = viewModel.centerLatitude,
            centerLongitude = viewModel.centerLongitude,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}

// Mapa con teselas de MapTiler (basadas en OpenStreetMap) integrado en Compose
@Composable
fun OsmMap(
    incidents: List<IncidentReport>,
    centerLatitude: Double,
    centerLongitude: Double,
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
            controller.setCenter(GeoPoint(centerLatitude, centerLongitude))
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

    AndroidView(
        factory = { mapView },
        update = { view ->
            view.overlays.clear()
            incidents.forEach { incident ->
                val marker = Marker(view).apply {
                    position = GeoPoint(incident.latitude, incident.longitude)
                    title = incident.title
                    snippet = "${incident.category} · ${incident.status} · ${incident.votes} votos"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                view.overlays.add(marker)
            }
            view.invalidate()
        },
        modifier = modifier
    )
}