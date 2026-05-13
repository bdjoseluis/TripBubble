package com.londontrip.app.data

data class Site(
    val id: String,
    val name: String,
    val address: String,
    val category: String,
    val notes: String = "",
    val lat: Double,
    val lng: Double,
    val visited: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
)

data class ScheduleEntry(
    val id: String,
    val siteId: String,
    val day: String,
    val timeStart: String,
    val timeEnd: String,
    val note: String = ""
)

enum class Category(val label: String, val emoji: String, val colorHex: String) {
    MONUMENT("Monumento", "🏛", "#FFD93D"),
    MUSEUM("Museo", "🖼", "#A78BFA"),
    RESTAURANT("Restaurante", "🍽", "#FB923C"),
    PARK("Parque", "🌿", "#3DDC84"),
    CATHEDRAL("Catedral", "⛪", "#60A5FA"),
    PUB("Bar / Pub", "🍺", "#F472B6"),
    SHOP("Tienda", "🛍", "#34D399"),
    OTHER("Otro", "📍", "#FFD93D");

    companion object {
        fun fromLabel(label: String) = entries.find { it.label == label } ?: OTHER
    }
}

val DAYS = listOf("Día 1","Día 2","Día 3","Día 4","Día 5","Día 6","Día 7")
