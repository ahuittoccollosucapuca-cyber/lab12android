package com.example.lab12_maps

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.BitmapDescriptorFactory

@Composable
fun MapScreen() {
    // Coordenadas base: Plaza de Armas de Arequipa
    val arequipaLocation = LatLng(-16.398866, -71.536961)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(arequipaLocation, 14f)
    }

    // Estado para cambiar dinámicamente el tipo de mapa (Ejercicio de Desarrollo 1)
    var currentMapType by remember { mutableStateOf(MapType.NORMAL) }

    // Propiedades del mapa
    val mapProperties = MapProperties(
        mapType = currentMapType,
        isMyLocationEnabled = true // Capa para mostrar la ubicación actual del usuario (Ejercicio de Desarrollo 2)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = mapProperties
        ) {
            // 1. Marcador Principal Personalizado en Arequipa (Icono Azul)
            Marker(
                state = rememberMarkerState(position = arequipaLocation),
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE),
                title = "Plaza de Armas de Arequipa",
                snippet = "Centro Histórico"
            )

            // 2. Múltiples Marcadores en puntos de interés de la ciudad
            val locations = listOf(
                LatLng(-16.433415, -71.5442652), // José Luis Bustamante y Rivero
                LatLng(-16.4205151, -71.4945209), // Paucarpata
                LatLng(-16.3524187, -71.5675994) // Zamacola
            )
            locations.forEachIndexed { index, latLng ->
                Marker(
                    state = rememberMarkerState(position = latLng),
                    title = "Punto de Interés ${index + 1}",
                    snippet = "Coordenadas: ${latLng.latitude}, ${latLng.longitude}"
                )
            }

            // 3. Polígonos de zonas comerciales pedidos en la guía
            val mallAventuraPolygon = listOf(
                LatLng(-16.432292, -71.509145),
                LatLng(-16.432757, -71.509626),
                LatLng(-16.433013, -71.509310),
                LatLng(-16.432566, -71.508853)
            )
            val parqueLambramaniPolygon = listOf(
                LatLng(-16.422704, -71.530830),
                LatLng(-16.422920, -71.531340),
                LatLng(-16.423264, -71.531110),
                LatLng(-16.423050, -71.530600)
            )
            val plazaDeArmasArea = listOf(
                LatLng(-16.398866, -71.536961),
                LatLng(-16.398744, -71.536529),
                LatLng(-16.399178, -71.536289),
                LatLng(-16.399299, -71.536721)
            )

            Polygon(points = plazaDeArmasArea, strokeColor = Color.Red, fillColor = Color.Blue.copy(alpha = 0.3f), strokeWidth = 5f)
            Polygon(points = parqueLambramaniPolygon, strokeColor = Color.Red, fillColor = Color.Blue.copy(alpha = 0.3f), strokeWidth = 5f)
            Polygon(points = mallAventuraPolygon, strokeColor = Color.Red, fillColor = Color.Blue.copy(alpha = 0.3f), strokeWidth = 5f)

            // 4. Polilínea: Línea verde de conexión entre la Plaza de Armas y Parque Lambramani
            Polyline(
                points = listOf(arequipaLocation, LatLng(-16.422704, -71.530830)),
                color = Color.Green,
                width = 8f
            )
        }

        // Fila flotante superior de botones para alternar tipos de mapas (Ejercicio 1)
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