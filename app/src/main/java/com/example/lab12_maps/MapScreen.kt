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

    // Disparar la solicitud de permisos inmediatamente al abrir la pantalla
    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val arequipaLocation = LatLng(-16.398866, -71.536961)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(arequipaLocation, 14f)
    }

    var currentMapType by remember { mutableStateOf(MapType.NORMAL) }

    // Propiedades dinámicas del mapa con validación de permisos
    val mapProperties = MapProperties(
        mapType = currentMapType,
        isMyLocationEnabled = hasLocationPermission // Solo se activa si el usuario aceptó el permiso
    )

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = mapProperties
        ) {
            // 1. Marcador Principal MODIFICADO para usar tu imagen personalizada 'pika.jpg'
            Marker(
                state = rememberMarkerState(position = arequipaLocation),
                icon = BitmapDescriptorFactory.fromResource(R.drawable.pika),
                title = "Plaza de Armas de Arequipa",
                snippet = "Centro Histórico"
            )

            // 2. Múltiples Marcadores
            val locations = listOf(
                LatLng(-16.433415, -71.5442652),
                LatLng(-16.4205151, -71.4945209),
                LatLng(-16.3524187, -71.5675994)
            )
            locations.forEachIndexed { index, latLng ->
                Marker(
                    state = rememberMarkerState(position = latLng),
                    title = "Punto de Interés ${index + 1}",
                    snippet = "Coordenadas: ${latLng.latitude}, ${latLng.longitude}"
                )
            }

            // 3. Polígonos
            val mallAventuraPolygon = listOf(
                LatLng(-16.432292, -71.509145), LatLng(-16.432757, -71.509626),
                LatLng(-16.433013, -71.509310), LatLng(-16.432566, -71.508853)
            )
            val parqueLambramaniPolygon = listOf(
                LatLng(-16.422704, -71.530830), LatLng(-16.422920, -71.531340),
                LatLng(-16.423264, -71.531110), LatLng(-16.423050, -71.530600)
            )
            val plazaDeArmasArea = listOf(
                LatLng(-16.398866, -71.536961), LatLng(-16.398744, -71.536529),
                LatLng(-16.399178, -71.536289), LatLng(-16.399299, -71.536721)
            )

            Polygon(points = plazaDeArmasArea, strokeColor = Color.Red, fillColor = Color.Blue.copy(alpha = 0.3f), strokeWidth = 5f)
            Polygon(points = parqueLambramaniPolygon, strokeColor = Color.Red, fillColor = Color.Blue.copy(alpha = 0.3f), strokeWidth = 5f)
            Polygon(points = mallAventuraPolygon, strokeColor = Color.Red, fillColor = Color.Blue.copy(alpha = 0.3f), strokeWidth = 5f)

            // 4. Polilínea
            Polyline(
                points = listOf(arequipaLocation, LatLng(-16.422704, -71.530830)),
                color = Color.Green,
                width = 8f
            )
        }

        // Selector flotante superior de mapas (Ejercicio 1)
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