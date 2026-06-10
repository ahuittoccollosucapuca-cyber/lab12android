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

    // Estado para verificar si el permiso de ubicación fue concedido
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Lanzador interactivo para solicitar el permiso al usuario en pantalla
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasLocationPermission = isGranted
    }

    // Solicitar permisos inmediatamente al abrir la pantalla
    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // Coordenadas base
    val arequipaLocation = LatLng(-16.398866, -71.536961)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(arequipaLocation, 14f)
    }

    // 4.1. Manipulación programática de la cámara (Mover automáticamente a Yura)
    LaunchedEffect(Unit) {
        cameraPositionState.animate(
            update = CameraUpdateFactory.newLatLngZoom(LatLng(-16.2520984, -71.6836503), 12f),
            durationMs = 3000
        )
    }

    var currentMapType by remember { mutableStateOf(MapType.NORMAL) }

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
            // 1. Marcador Principal - Cambiado a color VERDE nativo
            Marker(
                state = rememberMarkerState(position = arequipaLocation),
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN),
                title = "Plaza de Armas de Arequipa",
                snippet = "Centro Histórico"
            )

            // 3.2. Añadir varios marcadores (JLByR, Paucarpata, Zamacola)
            val locations = listOf(
                LatLng(-16.433415, -71.5442652),  // JLByR
                LatLng(-16.4205151, -71.4945209), // Paucarpata
                LatLng(-16.3524187, -71.5675994)  // Zamacola
            )

            locations.forEachIndexed { index, location ->
                Marker(
                    state = rememberMarkerState(position = location),
                    title = "Ubicación ${index + 1}",
                    snippet = "Punto de interés"
                )
            }

            // 5.1. Dibujar formas - Polígonos
            val mallAventuraPolygon = listOf(
                LatLng(-16.432292, -71.509145), LatLng(-16.432757, -71.509626),
                LatLng(-16.433013, -71.509310), LatLng(-16.432566, -71.508853)
            )
            val parqueLambramaniPolygon = listOf(
                LatLng(-16.422704, -71.530830), LatLng(-16.422920, -71.531340),
                LatLng(-16.423264, -71.531110), LatLng(-16.423050, -71.530600)
            )
            val plazaDeArmasPolygon = listOf(
                LatLng(-16.398866, -71.536961), LatLng(-16.398744, -71.536529),
                LatLng(-16.399178, -71.536289), LatLng(-16.399299, -71.536721)
            )

            Polygon(points = plazaDeArmasPolygon, strokeColor = Color.Red, fillColor = Color.Blue.copy(alpha = 0.3f), strokeWidth = 5f)
            Polygon(points = parqueLambramaniPolygon, strokeColor = Color.Red, fillColor = Color.Blue.copy(alpha = 0.3f), strokeWidth = 5f)
            Polygon(points = mallAventuraPolygon, strokeColor = Color.Red, fillColor = Color.Blue.copy(alpha = 0.3f), strokeWidth = 5f)

            // 5.2. Dibujar formas - Políneas (Ejemplos de Rutas Conectadas)
            // Ruta 1: Desde Plaza de Armas hasta Parque Lambramani (Línea Verde)
            Polyline(
                points = listOf(
                    LatLng(-16.398866, -71.536961),
                    LatLng(-16.422704, -71.530830)
                ),
                color = Color.Green,
                width = 8f
            )

            // Ruta 2: Conexión entre Parque Lambramani y Mall Aventura (Línea Magenta)
            Polyline(
                points = listOf(
                    LatLng(-16.422704, -71.530830),
                    LatLng(-16.432292, -71.509145)
                ),
                color = Color.Magenta,
                width = 8f
            )

            // Ruta 3: Conexión extensa hacia el punto de interés en Zamacola (Línea Cian)
            Polyline(
                points = listOf(
                    LatLng(-16.398866, -71.536961),
                    LatLng(-16.3524187, -71.5675994)
                ),
                color = Color.Cyan,
                width = 6f
            )
        }

        // Selector flotante superior de tipos de mapas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = { currentMapType = MapType.NORMAL }) { Text("Normal") }
            Button(onClick = { currentMapType = MapType.SATELLITE }) { Text("Satélite") }
            Button(onClick = { currentMapType = MapType.HYBRID }) { Text("Híbrido") }
            Button(onClick = { currentMapType = MapType.TERRAIN }) { Text("Terreno") }
        }
    }
}