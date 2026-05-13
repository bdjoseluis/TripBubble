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
import com.londontrip.app.data.Category
import com.londontrip.app.data.TripViewModel
import com.londontrip.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSiteSheet(
    viewModel: TripViewModel,
    onDismiss: () -> Unit
) {
    val geocoding    by viewModel.geocoding.collectAsState()
    val geocodeError by viewModel.geocodeError.collectAsState()

    var name     by remember { mutableStateOf("") }
    var address  by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(Category.MONUMENT) }
    var notes    by remember { mutableStateOf("") }

    LaunchedEffect(geocodeError) {
        // error clears itself after user edits
    }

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
                "AÑADIR SITIO",
                color = Accent, fontSize = 24.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 3.sp,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            FieldLabel("Nombre del sitio")
            FieldInput(
                value       = name,
                onChange    = { name = it },
                placeholder = "Ej: Torre de Londres"
            )

            FieldLabel("Dirección (en inglés funciona mejor)")
            FieldInput(
                value       = address,
                onChange    = { address = it; viewModel.clearGeocodeError() },
                placeholder = "Ej: Tower of London, Tate Modern..."
            )

            FieldLabel("Categoría")
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 18.dp)
            ) {
                items(Category.entries) { cat ->
                    val selected = cat == category
                    val catColor = Color(android.graphics.Color.parseColor(cat.colorHex))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) catColor.copy(alpha = 0.15f) else Surface)
                            .border(1.dp, if (selected) catColor else BorderColor, RoundedCornerShape(10.dp))
                            .clickable { category = cat }
                            .padding(horizontal = 11.dp, vertical = 7.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(cat.emoji, fontSize = 14.sp)
                            Text(cat.label,
                                color = if (selected) catColor else TextMuted,
                                fontSize = 12.sp)
                        }
                    }
                }
            }

            FieldLabel("Notas (opcional)")
            OutlinedTextField(
                value         = notes,
                onValueChange = { notes = it },
                placeholder   = { Text("Horario, precio, lo que quieras recordar...", color = TextMuted) },
                modifier      = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .padding(bottom = 16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = Accent,
                    unfocusedBorderColor = BorderColor,
                    focusedTextColor     = TextPrimary,
                    unfocusedTextColor   = TextPrimary,
                    cursorColor          = Accent,
                    focusedContainerColor   = Surface,
                    unfocusedContainerColor = Surface,
                ),
                shape    = RoundedCornerShape(10.dp),
                maxLines = 3
            )

            if (geocodeError != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Red.copy(alpha = 0.1f))
                        .padding(10.dp)
                ) {
                    Text("⚠ $geocodeError", color = Red, fontSize = 12.sp)
                }
            }

            Button(
                onClick = {
                    if (name.isNotBlank() && address.isNotBlank()) {
                        viewModel.geocodeAndAdd(
                            name     = name,
                            address  = address,
                            category = category.label,
                            notes    = notes,
                            onSuccess = onDismiss
                        )
                    }
                },
                enabled  = !geocoding && name.isNotBlank() && address.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(13.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = Accent,
                    contentColor   = Color.Black,
                    disabledContainerColor = AccentDark,
                    disabledContentColor   = Color.Black.copy(alpha = 0.5f)
                )
            ) {
                if (geocoding) {
                    CircularProgressIndicator(
                        modifier  = Modifier.size(20.dp),
                        color     = Color.Black,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Buscando...", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                } else {
                    Text("📍 Añadir al mapa", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
fun FieldLabel(text: String) {
    Text(
        text     = text,
        color    = TextMuted,
        fontSize = 10.sp,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(bottom = 7.dp)
    )
}

@Composable
fun FieldInput(value: String, onChange: (String) -> Unit, placeholder: String) {
    OutlinedTextField(
        value         = value,
        onValueChange = onChange,
        placeholder   = { Text(placeholder, color = TextMuted, fontSize = 14.sp) },
        modifier      = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        singleLine    = true,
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
