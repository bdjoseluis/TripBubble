package com.londontrip.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.londontrip.app.data.DAYS
import com.londontrip.app.data.ScheduleEntry
import com.londontrip.app.data.Site
import com.londontrip.app.data.TripViewModel
import com.londontrip.app.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlanSheet(
    site: Site,
    viewModel: TripViewModel,
    onDismiss: () -> Unit
) {
    var selectedDay by remember { mutableStateOf(DAYS[0]) }
    var timeStart   by remember { mutableStateOf("10:00") }
    var timeEnd     by remember { mutableStateOf("11:30") }
    var note        by remember { mutableStateOf("") }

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 40.dp)
        ) {
            Text(
                "AÑADIR AL PLAN",
                color = Accent, fontSize = 22.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 2.sp
            )
            Text(
                site.name,
                color = TextMuted, fontSize = 12.sp,
                modifier = Modifier.padding(top = 2.dp, bottom = 18.dp)
            )

            FieldLabel("Día del viaje")
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(bottom = 18.dp)
            ) {
                items(DAYS) { day ->
                    val selected = day == selectedDay
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) Accent.copy(alpha = 0.15f) else Surface)
                            .border(1.dp, if (selected) Accent else BorderColor, RoundedCornerShape(9.dp))
                            .clickable { selectedDay = day }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(day,
                            color = if (selected) Accent else TextMuted,
                            fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    FieldLabel("Llegada")
                    OutlinedTextField(
                        value         = timeStart,
                        onValueChange = { timeStart = it },
                        modifier      = Modifier.fillMaxWidth(),
                        singleLine    = true,
                        placeholder   = { Text("10:00", color = TextMuted) },
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = Accent,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor     = TextPrimary,
                            unfocusedTextColor   = TextPrimary,
                            cursorColor          = Accent,
                            focusedContainerColor   = Surface,
                            unfocusedContainerColor = Surface,
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    FieldLabel("Salida")
                    OutlinedTextField(
                        value         = timeEnd,
                        onValueChange = { timeEnd = it },
                        modifier      = Modifier.fillMaxWidth(),
                        singleLine    = true,
                        placeholder   = { Text("11:30", color = TextMuted) },
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = Accent,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor     = TextPrimary,
                            unfocusedTextColor   = TextPrimary,
                            cursorColor          = Accent,
                            focusedContainerColor   = Surface,
                            unfocusedContainerColor = Surface,
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            FieldLabel("Nota (opcional)")
            FieldInput(
                value       = note,
                onChange    = { note = it },
                placeholder = "Ej: Reserva previa, llevar paraguas..."
            )

            Button(
                onClick = {
                    val entry = ScheduleEntry(
                        id        = UUID.randomUUID().toString(),
                        siteId    = site.id,
                        day       = selectedDay,
                        timeStart = timeStart,
                        timeEnd   = timeEnd,
                        note      = note.trim()
                    )
                    viewModel.addEntry(entry)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(13.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = Accent,
                    contentColor   = Color.Black
                )
            ) {
                Text("📅 Confirmar", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}
