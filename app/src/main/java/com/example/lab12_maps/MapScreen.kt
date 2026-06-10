package com.example.lab12_maps

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.maps.android.compose.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.BitmapDescriptorFactory

@Composable
fun MapScreen() {
    val context = LocalContext.current

    // 1. Estado para controlar el tipo de mapa (EJERCICIO 1)
    var currentMapType by remember { mutableStateOf(MapType.NORMAL) }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted -> hasLocationPermission = isGranted }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val arequipaLocation = LatLng(-16.398866, -71.536961)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(arequipaLocation, 14f)
    }

    // 2. Propiedades del mapa vinculadas al estado dinámico
    val mapProperties = MapProperties(
        mapType = currentMapType,
        isMyLocationEnabled = hasLocationPermission
    )

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = mapProperties
        ) {
            // Marcador Principal Verde
            Marker(
                state = rememberMarkerState(position = arequipaLocation),
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN),
                title = "Arequipa",
                snippet = "Centro Histórico"
            )

            // Marcadores adicionales (Evidence)
            val locations = listOf(
                LatLng(-16.433415, -71.5442652),
                LatLng(-16.4205151, -71.4945209),
                LatLng(-16.3524187, -71.5675994)
            )
            locations.forEach { location ->
                Marker(state = rememberMarkerState(position = location), title = "Punto de Interés")
            }

            // Polilínea de ejemplo
            Polyline(
                points = listOf(arequipaLocation, LatLng(-16.4205151, -71.4945209)),
                color = Color.Blue,
                width = 8f
            )
        }

        // 3. UI: Fila de botones para cambiar el tipo de mapa (EJERCICIO 1)
        // Coloca esto para tomar la captura de pantalla de la funcionalidad
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Cambiar Tipo de Mapa", color = Color.Black, modifier = Modifier.padding(bottom = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(onClick = { currentMapType = MapType.NORMAL }, contentPadding = PaddingValues(8.dp)) {
                    Text("Normal", fontSize = androidx.compose.ui.unit.TextUnit.Unspecified)
                }
                Button(onClick = { currentMapType = MapType.SATELLITE }, contentPadding = PaddingValues(8.dp)) {
                    Text("Satélite")
                }
                Button(onClick = { currentMapType = MapType.HYBRID }, contentPadding = PaddingValues(8.dp)) {
                    Text("Híbrido")
                }
                Button(onClick = { currentMapType = MapType.TERRAIN }, contentPadding = PaddingValues(8.dp)) {
                    Text("Terreno")
                }
            }
        }
    }
}