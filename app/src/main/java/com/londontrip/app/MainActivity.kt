package com.londontrip.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.londontrip.app.data.Site
import com.londontrip.app.data.TripViewModel
import com.londontrip.app.ui.screens.*
import com.londontrip.app.ui.theme.*

sealed class Screen { object Map : Screen(); object Sites : Screen(); object Plan : Screen() }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LondonTripTheme {
                LondonTripApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LondonTripApp() {
    val viewModel: TripViewModel = viewModel()
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Map) }
    var showAddSheet   by remember { mutableStateOf(false) }
    var showPlanSheet  by remember { mutableStateOf<Site?>(null) }
    var showDetailSheet by remember { mutableStateOf<Site?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ── Header ────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgColor)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🇬🇧", fontSize = 26.sp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("LONDON TRIP", color = Accent, fontSize = 24.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 3.sp, lineHeight = 24.sp)
                    Text("TRAVEL PLANNER · 2025", color = TextMuted, fontSize = 9.sp,
                        letterSpacing = 1.5.sp)
                }
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Green.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("● MAPS", color = Green, fontSize = 9.sp, letterSpacing = 1.sp)
                }
            }

            HorizontalDivider(color = BorderColor, thickness = 1.dp)

            // ── Content ───────────────────────────────────────────
            Box(modifier = Modifier.weight(1f)) {
                when (currentScreen) {
                    Screen.Map   -> MapScreen(viewModel = viewModel) { site -> showDetailSheet = site }
                    Screen.Sites -> SitesScreen(viewModel = viewModel) { site -> showPlanSheet = site }
                    Screen.Plan  -> PlanScreen(viewModel = viewModel)
                }
            }

            HorizontalDivider(color = BorderColor, thickness = 1.dp)

            // ── Bottom Tab Bar ────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface)
                    .navigationBarsPadding()
            ) {
                TabItem("🗺", "MAPA",   currentScreen == Screen.Map)   { currentScreen = Screen.Map }
                TabItem("📋", "SITIOS", currentScreen == Screen.Sites) { currentScreen = Screen.Sites }
                TabItem("🗓", "PLAN",   currentScreen == Screen.Plan)  { currentScreen = Screen.Plan }
            }
        }

        // ── FAB ───────────────────────────────────────────────────
        FloatingActionButton(
            onClick        = { showAddSheet = true },
            modifier       = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = 76.dp),
            containerColor = Accent,
            contentColor   = Color.Black,
            shape          = RoundedCornerShape(18.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = "Añadir sitio", modifier = Modifier.size(30.dp))
        }

        // ── Sheets ────────────────────────────────────────────────
        if (showAddSheet) {
            AddSiteSheet(
                viewModel = viewModel,
                onDismiss = { showAddSheet = false }
            )
        }

        showPlanSheet?.let { site ->
            AddToPlanSheet(
                site      = site,
                viewModel = viewModel,
                onDismiss = { showPlanSheet = null }
            )
        }

        showDetailSheet?.let { site ->
            // Get live site from viewmodel (so visited state is up to date)
            val liveSite by viewModel.sites.collectAsState()
            val current = liveSite.find { it.id == site.id } ?: site
            SiteDetailSheet(
                site        = current,
                viewModel   = viewModel,
                onAddToPlan = { showPlanSheet = it },
                onDismiss   = { showDetailSheet = null }
            )
        }
    }
}

@Composable
fun RowScope.TabItem(icon: String, label: String, active: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(icon, fontSize = 22.sp)
        Text(label, color = if (active) Accent else TextMuted,
            fontSize = 9.sp, letterSpacing = 1.sp)
        Box(
            modifier = Modifier
                .height(2.5.dp)
                .width(if (active) 22.dp else 0.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (active) Accent else Color.Transparent)
        )
    }
}
