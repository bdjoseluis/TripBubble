package com.londontrip.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.*
import com.google.maps.android.compose.*
import com.londontrip.app.data.Category
import com.londontrip.app.data.Site
import com.londontrip.app.data.TripViewModel
import com.londontrip.app.ui.theme.*

// London dark map style JSON
private val MAP_STYLE = """
[{"elementType":"geometry","stylers":[{"color":"#1a1f2e"}]},
 {"elementType":"labels.text.fill","stylers":[{"color":"#8ec3b9"}]},
 {"elementType":"labels.text.stroke","stylers":[{"color":"#1a3646"}]},
 {"featureType":"water","elementType":"geometry","stylers":[{"color":"#0e1626"}]},
 {"featureType":"water","elementType":"labels.text.fill","stylers":[{"color":"#4e6d70"}]},
 {"featureType":"road","elementType":"geometry","stylers":[{"color":"#2c4a57"}]},
 {"featureType":"road","elementType":"geometry.stroke","stylers":[{"color":"#1a3040"}]},
 {"featureType":"road","elementType":"labels.text.fill","stylers":[{"color":"#98a5be"}]},
 {"featureType":"road.highway","elementType":"geometry","stylers":[{"color":"#2c6675"}]},
 {"featureType":"road.highway","elementType":"geometry.stroke","stylers":[{"color":"#255763"}]},
 {"featureType":"poi","elementType":"geometry","stylers":[{"color":"#283d6a"}]},
 {"featureType":"poi","elementType":"labels.text.fill","stylers":[{"color":"#6f9ba5"}]},
 {"featureType":"poi.park","elementType":"geometry.fill","stylers":[{"color":"#023e58"}]},
 {"featureType":"transit","elementType":"labels.text.fill","stylers":[{"color":"#98a5be"}]}]
""".trimIndent()

@Composable
fun MapScreen(
    viewModel: TripViewModel,
    onSiteTapped: (Site) -> Unit
) {
    val context = LocalContext.current
    val sites by viewModel.sites.collectAsState()

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(51.5074, -0.1278), 13f)
    }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasLocationPermission = granted }

    // Fly to last added site
    val lastSite = sites.lastOrNull()
    LaunchedEffect(sites.size) {
        if (lastSite?.lat != null && sites.isNotEmpty()) {
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(LatLng(lastSite.lat, lastSite.lng), 15f),
                1200
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = hasLocationPermission,
                mapStyleOptions = MapStyleOptions(MAP_STYLE),
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = false,
                compassEnabled = false,
                mapToolbarEnabled = false,
            )
        ) {
            sites.forEach { site ->
                val cat = Category.fromLabel(site.category)
                MarkerComposable(
                    state = MarkerState(position = LatLng(site.lat, site.lng)),
                    title = site.name,
                    onClick = { onSiteTapped(site); true }
                ) {
                    PinMarker(site = site, cat = cat, isVisited = site.visited)
                }
            }
        }

        // Stats badge
        if (sites.isNotEmpty()) {
            StatsBadge(
                total = sites.size,
                visited = sites.count { it.visited },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
            )
        }

        // Empty hint
        if (sites.isEmpty()) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 90.dp),
                shape = RoundedCornerShape(14.dp),
                color = CardColor.copy(alpha = 0.95f),
                tonalElevation = 4.dp
            ) {
                Text(
                    text = "Pulsa + para añadir sitios",
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                    color = Accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // My location FAB
        FloatingActionButton(
            onClick = {
                if (!hasLocationPermission) {
                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                } else {
                    val fusedClient = LocationServices.getFusedLocationProviderClient(context)
                    try {
                        fusedClient.lastLocation.addOnSuccessListener { loc ->
                            loc?.let {
                                val target = LatLng(it.latitude, it.longitude)
                                cameraPositionState.move(CameraUpdateFactory.newLatLngZoom(target, 16f))
                            }
                        }
                    } catch (e: SecurityException) {
                        // Manejo de excepción
                    }
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 90.dp),
            containerColor = CardColor,
            contentColor = Accent,
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationSearching, 
                contentDescription = "Mi ubicación"
            )
        }
    }
}

@Composable
fun PinMarker(site: Site, cat: Category, isVisited: Boolean) {
    val bgColor = if (isVisited) Green else Color(android.graphics.Color.parseColor(cat.colorHex))
    Box(contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(bgColor, RoundedCornerShape(50, 50, 50, 0))
                    .border(2.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(50, 50, 50, 0)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isVisited) "✓" else cat.emoji,
                    fontSize = 20.sp
                )
            }
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(8.dp)
                    .background(bgColor)
            )
        }
    }
}

@Composable
fun StatsBadge(total: Int, visited: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CardColor.copy(alpha = 0.92f),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatItem("TOTAL", total, Accent)
            VerticalDivider(
                modifier = Modifier.height(28.dp).padding(horizontal = 12.dp),
                color = BorderColor,
                thickness = 1.dp
            )
            StatItem("VISIT.", visited, Green)
            VerticalDivider(
                modifier = Modifier.height(28.dp).padding(horizontal = 12.dp),
                color = BorderColor,
                thickness = 1.dp
            )
            StatItem("PEND.", total - visited, TextMuted)
        }
    }
}

@Composable
fun StatItem(label: String, value: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$value", 
            color = color, 
            fontSize = 22.sp,
            fontFamily = FontFamily.Default, 
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label, 
            color = TextMuted, 
            fontSize = 8.sp, 
            letterSpacing = 1.sp
        )
    }
}