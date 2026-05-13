package com.londontrip.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.londontrip.app.data.Category
import com.londontrip.app.data.Site
import com.londontrip.app.data.TripViewModel
import com.londontrip.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteDetailSheet(
    site: Site,
    viewModel: TripViewModel,
    onAddToPlan: (Site) -> Unit,
    onDismiss: () -> Unit
) {
    val context  = LocalContext.current
    val cat      = Category.fromLabel(site.category)
    val catColor = Color(android.graphics.Color.parseColor(cat.colorHex))
    val mainColor = if (site.visited) Green else catColor

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor   = CardColor,
        shape            = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 14.dp, bottom = 6.dp)
                    .size(38.dp, 4.dp)
                    .background(BorderColor, RoundedCornerShape(2.dp))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 40.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(mainColor.copy(alpha = 0.15f))
                        .border(1.5.dp, mainColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (site.visited) "✅" else cat.emoji, fontSize = 26.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        site.name,
                        color = if (site.visited) Green else TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 26.sp
                    )
                    Text(site.category, color = TextMuted, fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp))
                    Text("📍 ${site.address}", color = TextMuted, fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp))
                }
            }

            if (site.notes.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Surface)
                        .border(3.dp, mainColor, RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp))
                        .padding(10.dp)
                ) {
                    Text(site.notes, color = TextMutedLight, fontSize = 13.sp)
                }
            }

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Visited
                Box(
                    modifier = Modifier
                        .weight(2f)
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (site.visited) GreenDark.copy(alpha = 0.35f) else Accent)
                        .border(
                            1.dp,
                            if (site.visited) Green else Color.Transparent,
                            RoundedCornerShape(13.dp)
                        )
                        .clickable { viewModel.toggleVisited(site.id); onDismiss() }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (site.visited) "✓ Visitado" else "Marcar visitado",
                        color = if (site.visited) Green else Color.Black,
                        fontWeight = FontWeight.Bold, fontSize = 14.sp
                    )
                }

                // Navigate
                Box(
                    modifier = Modifier
                        .weight(2f)
                        .clip(RoundedCornerShape(13.dp))
                        .background(NavBlueDark)
                        .border(1.dp, NavBlue.copy(alpha = 0.3f), RoundedCornerShape(13.dp))
                        .clickable {
                            val uri = Uri.parse("google.navigation:q=${site.lat},${site.lng}&mode=w")
                            val intent = Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.apps.maps")
                            if (intent.resolveActivity(context.packageManager) != null) {
                                context.startActivity(intent)
                            } else {
                                val web = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${site.lat},${site.lng}&travelmode=walking")
                                context.startActivity(Intent(Intent.ACTION_VIEW, web))
                            }
                            onDismiss()
                        }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🧭 Navegar", color = NavBlue, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }

                // Plan
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Surface)
                        .border(1.dp, BorderColor, RoundedCornerShape(13.dp))
                        .clickable { onAddToPlan(site); onDismiss() }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("📅 Plan", color = TextPrimary, fontSize = 13.sp)
                }
            }
        }
    }
}
