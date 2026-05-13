package com.londontrip.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.londontrip.app.data.Category
import com.londontrip.app.data.ScheduleEntry
import com.londontrip.app.data.TripViewModel
import com.londontrip.app.ui.theme.*

@Composable
fun PlanScreen(viewModel: TripViewModel) {
    val context = LocalContext.current
    val sites by viewModel.sites.collectAsState()
    val schedule by viewModel.schedule.collectAsState()
    var dayFilter by remember { mutableStateOf("Todos") }

    val usedDays = schedule.map { it.day }.distinct().sorted()
    val shown = if (dayFilter == "Todos") schedule
    else schedule.filter { it.day == dayFilter }
    val sorted = shown.sortedWith(compareBy({ it.day }, { it.timeStart }))

    val nextEntry = sorted.firstOrNull { e ->
        val site = sites.find { it.id == e.siteId }
        site != null && !site.visited
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Day filter pills
        LazyRow(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { FilterPill("Todos", dayFilter == "Todos") { dayFilter = "Todos" } }
            items(usedDays) { day ->
                FilterPill(day, dayFilter == day) { dayFilter = day }
            }
        }

        // Next stop banner
        if (nextEntry != null) {
            val site = sites.find { it.id == nextEntry.siteId }
            val cat = Category.fromLabel(site?.category ?: "Otro")
            val catColor = Color(android.graphics.Color.parseColor(cat.colorHex))

            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(listOf(Accent.copy(alpha = 0.12f), catColor.copy(alpha = 0.12f)))
                    )
                    .border(1.dp, Accent.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🎯", fontSize = 20.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("SIGUIENTE PARADA", color = Accent, fontSize = 9.sp, letterSpacing = 1.sp)
                        Text(site?.name ?: "", fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${nextEntry.timeStart} → ${nextEntry.timeEnd} · ${nextEntry.day}",
                            color = TextMuted, fontSize = 10.sp)
                    }
                    if (site != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(Accent)
                                .clickable {
                                    val uri = Uri.parse("google.navigation:q=${site.lat},${site.lng}&mode=w")
                                    val intent = Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.apps.maps")
                                    try {
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        // CORRECCIÓN: Sintaxis de String template
                                        val web = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${site.lat},${site.lng}&travelmode=walking")
                                        context.startActivity(Intent(Intent.ACTION_VIEW, web))
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text("🧭 IR", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (sorted.isEmpty()) {
            EmptyState(icon = "🗓", title = "PLAN VACÍO", sub = "Añade sitios al plan desde la pestaña Sitios")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                // CORRECCIÓN: Definición explícita de PaddingValues
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(sorted, key = { it.id }) { entry ->
                    val site = sites.find { it.id == entry.siteId }
                    val cat = Category.fromLabel(site?.category ?: "Otro")
                    val catColor = Color(android.graphics.Color.parseColor(cat.colorHex))
                    val isNext = entry.id == nextEntry?.id

                    PlanCard(
                        entry = entry,
                        siteName = site?.name ?: "Sitio eliminado",
                        address = site?.address ?: "",
                        catEmoji = cat.emoji,
                        catColor = catColor,
                        isNext = isNext,
                        isVisited = site?.visited ?: false,
                        onRemove = { viewModel.removeEntry(entry.id) },
                        onNavigate = {
                            site?.let { s ->
                                val uri = Uri.parse("google.navigation:q=${s.lat},${s.lng}&mode=w")
                                val intent = Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.apps.maps")
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    val web = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${s.lat},${s.lng}&travelmode=walking")
                                    context.startActivity(Intent(Intent.ACTION_VIEW, web))
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PlanCard(
    entry: ScheduleEntry,
    siteName: String,
    address: String,
    catEmoji: String,
    catColor: Color,
    isNext: Boolean,
    isVisited: Boolean,
    onRemove: () -> Unit,
    onNavigate: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (isNext) Accent.copy(alpha = 0.4f) else BorderColor, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = CardColor
    ) {
        Row(modifier = Modifier.padding(13.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Time column
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(54.dp)) {
                Text(entry.timeStart,
                    color = if (isNext) Accent else TextMutedLight,
                    fontSize = 20.sp, // Bajado un poco para evitar desbordamiento
                    fontWeight = FontWeight.Bold)
                Text("↓", color = TextMuted, fontSize = 10.sp)
                Text(entry.timeEnd, color = TextMuted, fontSize = 11.sp)
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(com.londontrip.app.ui.theme.Surface)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(entry.day, color = TextMuted, fontSize = 8.sp)
                }
            }

            // Info column
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(catEmoji, fontSize = 16.sp)
                    Text(siteName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (address.isNotBlank()) {
                    Text("📍 $address", color = TextMuted, fontSize = 11.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp))
                }
                if (entry.note.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(com.londontrip.app.ui.theme.Surface)
                            .border(
                                width = 3.dp,
                                color = catColor,
                                shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp)
                            )
                            .padding(5.dp)
                    ) {
                        Text(entry.note, color = TextMutedLight, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (isVisited) {
                    Text("✓ VISITADO", color = Green, fontSize = 10.sp, letterSpacing = 1.sp)
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(NavBlueDark)
                            .border(1.dp, NavBlue.copy(alpha = 0.3f), RoundedCornerShape(7.dp))
                            .clickable { onNavigate() }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("🧭 Navegar", color = NavBlue, fontSize = 11.sp)
                    }
                }
            }

            // Delete
            Box(
                modifier = Modifier
                    .clickable { onRemove() }
                    .padding(4.dp)
            ) {
                Text("×", color = TextMuted, fontSize = 22.sp)
            }
        }
    }
}