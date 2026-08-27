# TripBubble

**Planificador de viaje a Londres para Android.** Guardas los sitios que quieres ver,
los colocas en el mapa y los organizas por días hasta tener el plan cerrado.

Nativo en Kotlin con Jetpack Compose — sin WebView ni framework híbrido de por medio.

---

## Qué hace

| | |
|---|---|
| 🗺️ **Mapa** | Todos los sitios guardados sobre Google Maps, con su ficha al tocarlos |
| 📍 **Sitios** | Listado propio: añades el que quieras con su nombre, notas y coordenadas |
| 🗓️ **Plan** | Repartes los sitios por días y reordenas hasta que cuadre |
| 💾 **Sin cuenta** | Todo se guarda en el móvil con DataStore. Ni registro ni servidor |

## Cómo está montado

```
app/src/main/java/com/londontrip/app/
├── MainActivity.kt          punto de entrada, navegación
├── data/
│   ├── Models.kt            modelos de sitio y plan
│   ├── TripRepository.kt    persistencia con DataStore
│   └── TripViewModel.kt     estado de la pantalla
└── ui/screens/
    ├── MapScreen.kt         mapa + marcadores
    ├── SitesScreen.kt       listado de sitios
    ├── PlanScreen.kt        plan por días
    └── *Sheet.kt            hojas modales de añadir/detalle
```

Patrón habitual de Compose: el `ViewModel` expone el estado, el repositorio lo persiste
y las pantallas sólo pintan y mandan eventos.

## Stack

Kotlin · Jetpack Compose · Material 3 · Navigation Compose · Coroutines ·
DataStore · Google Maps Compose · Gradle 8.7

## Ejecutarlo

Hace falta una clave de Google Maps propia. **No viene ninguna en el repositorio**
(a propósito: `local.properties` está en el `.gitignore`).

```bash
# 1. crea local.properties en la raíz con tu clave
echo "MAPS_API_KEY=tu_clave_aqui" >> local.properties

# 2. ábrelo en Android Studio y dale a Run, o desde consola:
./gradlew assembleDebug
```

La clave se saca en Google Cloud Console → APIs y servicios → Credenciales,
activando *Maps SDK for Android*. Conviene restringirla a tu paquete y tu huella SHA-1.

## Estado

Proyecto personal, funcional y terminado para lo que se pensó: un viaje concreto.
No está en Google Play.
