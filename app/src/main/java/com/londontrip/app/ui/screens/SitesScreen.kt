package com.londontrip.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.londontrip.app.data.Category
import com.londontrip.app.data.Site
import com.londontrip.app.data.TripViewModel
import com.londontrip.app.ui.theme.*

enum class ListFilter { ALL, PENDING, VISITED }

@Composable
fun SitesScreen(
    viewModel: TripViewModel,
    onAddToPlan: (Site) -> Unit
) {
    val sites by viewModel.sites.collectAsState()
    var filter by remember { mutableStateOf(ListFilter.ALL) }

    val shown = when (filter) {
        ListFilter.ALL     -> sites
        ListFilter.PENDING -> sites.filter { !it.visited }
        ListFilter.VISITED -> sites.filter { it.visited }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Filter pills
        LazyRow(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { FilterPill("Todos", filter == ListFilter.ALL) { filter = ListFilter.ALL } }
            item { FilterPill("Pendientes", filter == ListFilter.PENDING) { filter = ListFilter.PENDING } }
            item { FilterPill("Visitados", filter == ListFilter.VISITED) { filter = ListFilter.VISITED } }
        }

        if (shown.isEmpty()) {
            EmptyState(icon = "📋", title = "NADA POR AQUÍ", sub = "Añade sitios con el botón +")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(shown, key = { it.id }) { site ->
                    SiteCard(
                        site = site,
                        onToggleVisited = { viewModel.toggleVisited(site.id) },
                        onRemove = { viewModel.removeSite(site.id) },
                        onAddToPlan = { onAddToPlan(site) }
                    )
                }
            }
        }
    }
}

@Composable
fun FilterPill(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (active) Accent else CardColor)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 7.dp)
    ) {
        Text(label, color = if (active) Color.Black else TextMuted, fontSize = 12.sp)
    }
}

@Composable
fun SiteCard(
    site: Site,
    onToggleVisited: () -> Unit,
    onRemove: () -> Unit,
    onAddToPlan: () -> Unit
) {
    val context = LocalContext.current
    val cat = Category.fromLabel(site.category)
    val catColor = Color(android.graphics.Color.parseColor(cat.colorHex))
    val borderColor = if (site.visited) GreenDark else BorderColor
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = CardColor,
        tonalElevation = 0.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            if (site.visited) GreenDark.copy(alpha = 0.2f) else catColor.copy(alpha = 0.1f),
                            RoundedCornerShape(13.dp)
                        )
                        .border(1.dp, if (site.visited) Green.copy(alpha = 0.3f) else catColor.copy(alpha = 0.2f), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (site.visited) "✅" else cat.emoji, fontSize = 20.sp)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = site.name,
                        color = if (site.visited) Green else TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "📍 ${site.address}",
                        color = TextMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 13.dp, end = 13.dp, bottom = 13.dp)
                ) {
                    HorizontalDivider(color = BorderColor, thickness = 1.dp,
                        modifier = Modifier.padding(bottom = 10.dp))

                    if (site.notes.isNotBlank()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = com.londontrip.app.ui.theme.Surface
                        ) {
                            Box(
                                modifier = Modifier
                                    .border(
                                        width = 3.dp,
                                        color = catColor,
                                        shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp)
                                    )
                                    .padding(8.dp)
                            ) {
                                Text(site.notes, color = TextMutedLight, fontSize = 12.sp)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        ActionButton(
                            label = if (site.visited) "✓ Visitado" else "Marcar visitado",
                            bgColor = if (site.visited) GreenDark.copy(alpha = 0.4f) else Accent,
                            textColor = if (site.visited) Green else Color.Black,
                            borderColor = if (site.visited) Green else Color.Transparent,
                            modifier = Modifier.weight(2f),
                            onClick = onToggleVisited
                        )
                        
                        ActionButton(
                            label = "🧭 Ir",
                            bgColor = NavBlueDark,
                            textColor = NavBlue,
                            borderColor = NavBlue.copy(alpha = 0.3f),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val uri = Uri.parse("google.navigation:q=${site.lat},${site.lng}&mode=w")
                                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                    setPackage("com.google.android.apps.maps")
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    val web = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${site.lat},${site.lng}&travelmode=walking")
                                    context.startActivity(Intent(Intent.ACTION_VIEW, web))
                                }
                            }
                        )

                        ActionButton(
                            label = "📅",
                            bgColor = com.londontrip.app.ui.theme.Surface,
                            textColor = TextPrimary,
                            borderColor = BorderColor,
                            modifier = Modifier.weight(0.7f),
                            onClick = onAddToPlan
                        )

                        ActionButton(
                            label = "🗑",
                            bgColor = com.londontrip.app.ui.theme.Surface,
                            textColor = Red,
                            borderColor = Red.copy(alpha = 0.3f),
                            modifier = Modifier.weight(0.7f),
                            onClick = onRemove
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActionButton(
    label: String, bgColor: Color, textColor: Color, borderColor: Color,
    modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(9.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun EmptyState(icon: String, title: String, sub: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(icon, fontSize = 48.sp, modifier = Modifier.padding(bottom = 12.dp))
        Text(title, color = Accent, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Text(sub, color = TextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
    }
}