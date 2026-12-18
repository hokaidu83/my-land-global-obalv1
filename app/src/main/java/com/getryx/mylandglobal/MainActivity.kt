package com.getryx.mylandglobal

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Typeface
import android.location.LocationManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polygon
import com.google.android.gms.maps.model.PolygonOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.gms.maps.model.TileOverlay
import com.google.android.gms.maps.model.TileOverlayOptions
import com.google.android.gms.maps.model.UrlTileProvider
import java.net.URL
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.*

private val DarkBg = Color(0xFF050510)
private val SurfaceCard = Color(0xFF0D0F24)
private val NeonCyan = Color(0xFF00F0FF)
private val NeonPurple = Color(0xFF8B5CF6)
private val GlobeGreen = Color(0xFF10B981)
private val OceanBlue = Color(0xFF0284C7)
private val PinRed = Color(0xFFEF4444)
private val TextPrimary = Color(0xFFF8FAFC)
private val TextMuted = Color(0xFF94A3B8)

class EsriSatelliteTileProvider : UrlTileProvider(256, 256) {
    override fun getTileUrl(x: Int, y: Int, zoom: Int): URL? {
        return try {
            URL("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$zoom/$y/$x")
        } catch (e: Exception) {
            null
        }
    }
}

data class SavedLandRecord(
    val title: String,
    val areaM2: Double,
    val perimeterM: Double,
    val pointsCount: Int,
    val savedAt: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = NeonCyan,
                    secondary = NeonPurple,
                    background = DarkBg,
                    surface = SurfaceCard,
                    onBackground = TextPrimary,
                    onSurface = TextPrimary
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = DarkBg) {
                    MyLandRootScreen()
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyLandRootScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("myland_prefs", Context.MODE_PRIVATE) }

    var selectedLang by remember { mutableStateOf(prefs.getString("selected_lang", null)) }
    var activeTab by remember { mutableIntStateOf(0) }

    // Measurement State: min 3, max 20 draggable points
    var points by remember { mutableStateOf(listOf<LatLng>()) }
    var pointsStateRef = remember { mutableStateOf(points) }
    pointsStateRef.value = points

    var mapType by remember { mutableIntStateOf(GoogleMap.MAP_TYPE_HYBRID) } // Default Hybrid (Satelit + Nama Jalan)
    var mapLayerMenuExpanded by remember { mutableStateOf(false) }
    var isMapLoading by remember { mutableStateOf(true) }
    var mapLoadError by remember { mutableStateOf<String?>(null) }
    val hasMapsApiKey = remember {
        runCatching {
            val ai = context.packageManager.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
            val key = ai.metaData?.getString("com.google.android.geo.API_KEY") ?: ""
            key.isNotBlank() && !key.contains("YOUR_") && !key.contains("MAPS_API_KEY")
        }.getOrDefault(false)
    }
    var useEsriSatellite by remember { mutableStateOf(!hasMapsApiKey) }

    var googleMapRef by remember { mutableStateOf<GoogleMap?>(null) }
    var activePolygonRef by remember { mutableStateOf<Polygon?>(null) }
    var activePolylineRef by remember { mutableStateOf<Polyline?>(null) }
    var activeMarkersRef by remember { mutableStateOf(listOf<Marker>()) }
    var satelliteOverlayRef by remember { mutableStateOf<TileOverlay?>(null) }
    var isDraggingMarker by remember { mutableStateOf(false) }

    var savedRecords by remember {
        mutableStateOf(loadSavedRecords(prefs.getString("saved_records", "") ?: ""))
    }

    val hasLocationPermission = remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission.value = granted
        if (granted) {
            runCatching { googleMapRef?.isMyLocationEnabled = true }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission.value) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    if (selectedLang == null) {
        LanguagePickerScreen(
            onSelect = { lang ->
                prefs.edit().putString("selected_lang", lang).apply()
                selectedLang = lang
            }
        )
        return
    }

    val areaM2 = remember(points) { calculatePolygonAreaM2(points) }
    val perimeterM = remember(points) { calculatePolygonPerimeterM(points) }
    val areaHectare = areaM2 / 10000.0
    val estimatedPrice = areaM2 * 1500000.0

    val activeLayerLabel = when {
        useEsriSatellite -> "Satelit HD"
        mapType == GoogleMap.MAP_TYPE_NORMAL -> "Standar"
        mapType == GoogleMap.MAP_TYPE_SATELLITE -> "Satelit"
        mapType == GoogleMap.MAP_TYPE_TERRAIN -> "Terrain"
        else -> "Hybrid"
    }

    Scaffold(
        containerColor = DarkBg,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0A1A)),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(OceanBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = PinRed,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("MY LAND GLOBAL", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                            Text("Google Maps SDK · v1.1.3", fontSize = 11.sp, color = GlobeGreen)
                            Text("Build: 18 Des 2026 15:55 WIB", fontSize = 9.sp, color = TextMuted)
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0A0A1A)) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.Default.Map, contentDescription = null) },
                    label = { Text("Peta Ukur") }
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text("Riwayat") }
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(Icons.Default.Info, contentDescription = null) },
                    label = { Text("Tentang") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (activeTab == 0) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Interactive Google Maps View with Draggable Polygon Vertices
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        AndroidView(
                            factory = { ctx ->
                                runCatching {
                                    MapsInitializer.initialize(ctx.applicationContext)
                                }
                                MapView(ctx).apply {
                                    onCreate(Bundle())
                                    onStart()
                                    onResume()
                                    getMapAsync { googleMap ->
                                        googleMapRef = googleMap
                                        googleMap.mapType = mapType
                                        googleMap.uiSettings.isZoomControlsEnabled = false
                                        googleMap.uiSettings.isCompassEnabled = true
                                        googleMap.uiSettings.isMyLocationButtonEnabled = false

                                        if (hasLocationPermission.value) {
                                            runCatching { googleMap.isMyLocationEnabled = true }
                                        }

                                        // Default Lhoksukon, Aceh (lat 5.0456, lng 97.3197) zoom 16.5
                                        val lhoksukon = LatLng(5.0456, 97.3197)
                                        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(lhoksukon, 16.5f))

                                        if (useEsriSatellite && satelliteOverlayRef == null) {
                                            runCatching {
                                                satelliteOverlayRef = googleMap.addTileOverlay(
                                                    TileOverlayOptions()
                                                        .tileProvider(EsriSatelliteTileProvider())
                                                        .zIndex(-1f)
                                                        .transparency(0f)
                                                )
                                            }
                                        }

                                        googleMap.setOnMapLoadedCallback {
                                            isMapLoading = false
                                            mapLoadError = null
                                        }

                                        // Timeout fallback in case map tiles are slow or offline
                                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                            if (isMapLoading) {
                                                isMapLoading = false
                                            }
                                        }, 3500)

                                        googleMap.setOnMapClickListener { latLng ->
                                            val cur = pointsStateRef.value
                                            if (cur.size < 20) {
                                                val updated = cur + latLng
                                                points = updated
                                                val res = redrawMapShapes(googleMap, updated, activeMarkersRef, activePolygonRef, activePolylineRef)
                                                activeMarkersRef = res.first
                                                activePolygonRef = res.second
                                                activePolylineRef = res.third
                                            } else {
                                                Toast.makeText(ctx, "Maksimal 20 titik sudut.", Toast.LENGTH_SHORT).show()
                                            }
                                        }

                                        googleMap.setOnMarkerDragListener(object : GoogleMap.OnMarkerDragListener {
                                            override fun onMarkerDragStart(marker: Marker) {
                                                isDraggingMarker = true
                                            }

                                            override fun onMarkerDrag(marker: Marker) {
                                                val idx = marker.tag as? Int ?: return
                                                val cur = pointsStateRef.value.toMutableList()
                                                if (idx in cur.indices) {
                                                    cur[idx] = marker.position
                                                    points = cur
                                                    updateShapesInPlace(activePolygonRef, activePolylineRef, cur)
                                                }
                                            }

                                            override fun onMarkerDragEnd(marker: Marker) {
                                                val idx = marker.tag as? Int ?: return
                                                val cur = pointsStateRef.value.toMutableList()
                                                if (idx in cur.indices) {
                                                    cur[idx] = marker.position
                                                    points = cur
                                                }
                                                isDraggingMarker = false
                                                val res = redrawMapShapes(googleMap, cur, activeMarkersRef, activePolygonRef, activePolylineRef)
                                                activeMarkersRef = res.first
                                                activePolygonRef = res.second
                                                activePolylineRef = res.third
                                            }
                                        })
                                    }
                                }
                            },
                            update = { mapView ->
                                mapView.getMapAsync { googleMap ->
                                    googleMap.mapType = mapType
                                    if (useEsriSatellite) {
                                        if (satelliteOverlayRef == null) {
                                            runCatching {
                                                satelliteOverlayRef = googleMap.addTileOverlay(
                                                    TileOverlayOptions()
                                                        .tileProvider(EsriSatelliteTileProvider())
                                                        .zIndex(-1f)
                                                        .transparency(0f)
                                                )
                                            }
                                        }
                                    } else {
                                        satelliteOverlayRef?.remove()
                                        satelliteOverlayRef = null
                                    }
                                    if (!isDraggingMarker) {
                                        val res = redrawMapShapes(googleMap, points, activeMarkersRef, activePolygonRef, activePolylineRef)
                                        activeMarkersRef = res.first
                                        activePolygonRef = res.second
                                        activePolylineRef = res.third
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        if (isMapLoading) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Color(0xAA050510)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CircularProgressIndicator(color = NeonCyan)
                                    Text("Memuat satelit...", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }

                        if (mapLoadError != null) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Color(0xDD050510)).padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(36.dp))
                                    Text(mapLoadError ?: "Gagal memuat satelit, cek internet / API Key", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                    Button(
                                        onClick = {
                                            isMapLoading = true
                                            mapLoadError = null
                                            googleMapRef?.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(5.0456, 97.3197), 16.5f))
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, tint = DarkBg)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Refresh Satelit Lhoksukon", color = DarkBg, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Top-Left Status Hint
                        Surface(
                            color = SurfaceCard.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GlobeGreen.copy(alpha = 0.6f)),
                            modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(
                                    "Titik Sudut: ${points.size}/20 · $activeLayerLabel",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GlobeGreen
                                )
                                Text(
                                    if (hasMapsApiKey) "Satelit Lhoksukon Aktif (5.0456°N, 97.3197°E)" else "API Key Maps kosong · Mode Satelit HD",
                                    fontSize = 10.sp,
                                    color = TextPrimary
                                )
                            }
                        }

                        // Top-Right Layer Switcher & Refresh Button
                        Row(
                            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SmallFloatingActionButton(
                                onClick = {
                                    isMapLoading = true
                                    mapLoadError = null
                                    googleMapRef?.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(5.0456, 97.3197), 16.5f))
                                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ isMapLoading = false }, 1200)
                                },
                                containerColor = SurfaceCard,
                                contentColor = GlobeGreen
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh Satelit Lhoksukon")
                            }

                            Box {
                                Button(
                                    onClick = { mapLayerMenuExpanded = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard.copy(alpha = 0.94f)),
                                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.7f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Default.Layers, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(activeLayerLabel, fontSize = 11.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                }

                                DropdownMenu(
                                    expanded = mapLayerMenuExpanded,
                                    onDismissRequest = { mapLayerMenuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Hybrid (Satelit Google + Jalan)") },
                                        onClick = { useEsriSatellite = false; mapType = GoogleMap.MAP_TYPE_HYBRID; mapLayerMenuExpanded = false }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Satelit Google (Foto Asli)") },
                                        onClick = { useEsriSatellite = false; mapType = GoogleMap.MAP_TYPE_SATELLITE; mapLayerMenuExpanded = false }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Satelit HD Lhoksukon (Anti Blank)") },
                                        onClick = { useEsriSatellite = true; mapType = GoogleMap.MAP_TYPE_NONE; mapLayerMenuExpanded = false }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Peta Standar") },
                                        onClick = { useEsriSatellite = false; mapType = GoogleMap.MAP_TYPE_NORMAL; mapLayerMenuExpanded = false }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Terrain / Medan") },
                                        onClick = { useEsriSatellite = false; mapType = GoogleMap.MAP_TYPE_TERRAIN; mapLayerMenuExpanded = false }
                                    )
                                }
                            }
                        }

                        // Bottom-End Floating Actions: My Location, Undo, Reset
                        Row(
                            modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SmallFloatingActionButton(
                                onClick = {
                                    val loc = getLastKnownLatLng(context)
                                    if (loc != null) {
                                        googleMapRef?.animateCamera(CameraUpdateFactory.newLatLngZoom(loc, 18.5f))
                                    } else {
                                        Toast.makeText(context, "Lokasi GPS belum tersedia. Aktifkan GPS perangkat.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                containerColor = SurfaceCard,
                                contentColor = NeonCyan
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = "Lokasi Saya")
                            }
                            if (points.isNotEmpty()) {
                                SmallFloatingActionButton(
                                    onClick = {
                                        if (points.isNotEmpty()) {
                                            points = points.dropLast(1)
                                        }
                                    },
                                    containerColor = SurfaceCard,
                                    contentColor = NeonCyan
                                ) {
                                    Icon(Icons.Default.Undo, contentDescription = "Hapus Titik Terakhir")
                                }
                                SmallFloatingActionButton(
                                    onClick = { points = emptyList() },
                                    containerColor = Color(0xFFEF4444),
                                    contentColor = Color.White
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Reset Peta")
                                }
                            }
                        }
                    }

                    // Real-Time Measurement HUD Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("Luas Bidang (Real-time)", fontSize = 11.sp, color = TextMuted)
                                    Text(
                                        String.format(Locale.ROOT, "%.1f m² (%.4f Ha)", areaM2, areaHectare),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonCyan
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Keliling Garis", fontSize = 11.sp, color = TextMuted)
                                    Text(
                                        String.format(Locale.ROOT, "%.1f meter", perimeterM),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                }
                            }
                            HorizontalDivider(color = Color(0xFF1E293B))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Est. Nilai: " + NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(estimatedPrice),
                                        fontSize = 12.sp,
                                        color = NeonPurple,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            if (points.size < 3) {
                                                Toast.makeText(context, "Minimal buat 3 titik sudut untuk menyimpan.", Toast.LENGTH_SHORT).show()
                                            } else {
                                                val stamp = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date())
                                                val rec = SavedLandRecord(
                                                    title = "Bidang Tanah #${savedRecords.size + 1}",
                                                    areaM2 = areaM2,
                                                    perimeterM = perimeterM,
                                                    pointsCount = points.size,
                                                    savedAt = stamp
                                                )
                                                val nextList = listOf(rec) + savedRecords
                                                savedRecords = nextList
                                                prefs.edit().putString("saved_records", serializeSavedRecords(nextList)).apply()
                                                Toast.makeText(context, "Hasil ukur tersimpan ke Riwayat.", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        border = BorderStroke(1.dp, NeonPurple),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Simpan", color = TextPrimary, fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = {
                                            if (points.size < 3) {
                                                Toast.makeText(context, "Minimal buat 3 titik sudut.", Toast.LENGTH_SHORT).show()
                                            } else {
                                                val summary = "MY LAND GLOBAL - Hasil Ukur Tanah:\nLuas: %.1f m² (%.4f Ha)\nKeliling: %.1f m\nTitik Sudut: %d".format(Locale.ROOT, areaM2, areaHectare, perimeterM, points.size)
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, summary)
                                                }
                                                context.startActivity(Intent.createChooser(intent, "Bagikan Hasil Ukur"))
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, tint = DarkBg, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Bagikan", color = DarkBg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (activeTab == 1) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Riwayat Pengukuran Tanah", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    if (savedRecords.isEmpty()) {
                        Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Belum ada bidang tersimpan", fontWeight = FontWeight.Bold, color = NeonCyan)
                                Text("Buka tab Peta Ukur, ketuk minimal 3 titik sudut, lalu tekan Simpan.", fontSize = 12.sp, color = TextMuted)
                            }
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(savedRecords) { item ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.25f))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(item.title, fontWeight = FontWeight.Bold, color = NeonCyan)
                                        Text(
                                            String.format(Locale.ROOT, "Luas: %.1f m² (%.4f Ha) · Keliling: %.1f m", item.areaM2, item.areaM2 / 10000.0, item.perimeterM),
                                            fontSize = 13.sp,
                                            color = TextPrimary
                                        )
                                        Text("${item.pointsCount} titik sudut · ${item.savedAt}", fontSize = 11.sp, color = TextMuted)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Tentang MY LAND GLOBAL v1.1.3", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlobeGreen)
                    Text("Versi: v1.1.3 · Build 18 Des 2026 15:55 WIB", fontSize = 11.sp, color = GlobeGreen)
                    Text(
                        "Aplikasi pemetaan tanah profesional dengan Google Maps SDK (Standar, Satelit, Hybrid, Terrain), titik sudut poligon yang bisa digeser real-time, serta kalkulasi luas m² & Hektar akurat.",
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                    Button(onClick = { prefs.edit().remove("selected_lang").apply(); selectedLang = null }) {
                        Text("Ganti Bahasa ($selectedLang)")
                    }
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
fun getLastKnownLatLng(context: Context): LatLng? {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!fine && !coarse) return null
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val loc = runCatching {
        lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
    }.getOrNull() ?: return null
    return LatLng(loc.latitude, loc.longitude)
}

fun createVertexMarkerIcon(indexOneBased: Int): BitmapDescriptor {
    val sizePx = 64
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val cx = sizePx / 2f
    val cy = sizePx / 2f

    val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#8B5CF6")
        style = Paint.Style.FILL
    }
    val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#00F0FF")
        style = Paint.Style.FILL
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#050510")
        textSize = 24f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }

    canvas.drawCircle(cx, cy, 26f, outerPaint)
    canvas.drawCircle(cx, cy, 19f, innerPaint)
    canvas.drawCircle(cx, cy, 26f, strokePaint)
    val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
    canvas.drawText(indexOneBased.toString(), cx, textY, textPaint)
    return BitmapDescriptorFactory.fromBitmap(bmp)
}

fun redrawMapShapes(
    googleMap: GoogleMap,
    points: List<LatLng>,
    oldMarkers: List<Marker>,
    oldPolygon: Polygon?,
    oldPolyline: Polyline?
): Triple<List<Marker>, Polygon?, Polyline?> {
    oldMarkers.forEach { it.remove() }
    oldPolygon?.remove()
    oldPolyline?.remove()

    val nextMarkers = mutableListOf<Marker>()
    for (i in points.indices) {
        val marker = googleMap.addMarker(
            MarkerOptions()
                .position(points[i])
                .title("Titik ${i + 1}")
                .snippet("Tahan & geser untuk ubah garis")
                .draggable(true)
                .anchor(0.5f, 0.5f)
                .icon(createVertexMarkerIcon(i + 1))
        )
        if (marker != null) {
            marker.tag = i
            nextMarkers.add(marker)
        }
    }
    var polygon: Polygon? = null
    var polyline: Polyline? = null
    if (points.size >= 3) {
        polygon = googleMap.addPolygon(
            PolygonOptions()
                .addAll(points)
                .fillColor(AndroidColor.parseColor("#3800F0FF"))
                .strokeColor(AndroidColor.parseColor("#00F0FF"))
                .strokeWidth(9f)
        )
    } else if (points.size == 2) {
        polyline = googleMap.addPolyline(
            PolylineOptions()
                .addAll(points)
                .color(AndroidColor.parseColor("#00F0FF"))
                .width(9f)
        )
    }
    return Triple(nextMarkers, polygon, polyline)
}

fun updateShapesInPlace(polygon: Polygon?, polyline: Polyline?, points: List<LatLng>) {
    if (points.size >= 3 && polygon != null) {
        polygon.points = points
    } else if (points.size == 2 && polyline != null) {
        polyline.points = points
    }
}

fun calculatePolygonAreaM2(pts: List<LatLng>): Double {
    if (pts.size < 3) return 0.0
    var area = 0.0
    val earthRadiusM = 6378137.0
    for (i in pts.indices) {
        val p1 = pts[i]
        val p2 = pts[(i + 1) % pts.size]
        val lat1 = Math.toRadians(p1.latitude)
        val lat2 = Math.toRadians(p2.latitude)
        val lon1 = Math.toRadians(p1.longitude)
        val lon2 = Math.toRadians(p2.longitude)
        area += (lon2 - lon1) * (2.0 + sin(lat1) + sin(lat2))
    }
    area = abs(area * earthRadiusM * earthRadiusM / 2.0)
    return area
}

fun calculatePolygonPerimeterM(pts: List<LatLng>): Double {
    if (pts.size < 2) return 0.0
    var perimeter = 0.0
    for (i in pts.indices) {
        val p1 = pts[i]
        val p2 = pts[(i + 1) % pts.size]
        perimeter += distanceBetweenLatLng(p1.latitude, p1.longitude, p2.latitude, p2.longitude)
    }
    return perimeter
}

fun distanceBetweenLatLng(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371000.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}

fun serializeSavedRecords(records: List<SavedLandRecord>): String {
    return records.take(25).joinToString("\n") { r ->
        listOf(r.title.replace("|", " "), r.areaM2.toString(), r.perimeterM.toString(), r.pointsCount.toString(), r.savedAt.replace("|", " ")).joinToString("|")
    }
}

fun loadSavedRecords(raw: String): List<SavedLandRecord> {
    if (raw.isBlank()) return emptyList()
    return raw.split("\n").mapNotNull { line ->
        val cols = line.split("|")
        if (cols.size < 5) return@mapNotNull null
        SavedLandRecord(
            title = cols[0],
            areaM2 = cols[1].toDoubleOrNull() ?: 0.0,
            perimeterM = cols[2].toDoubleOrNull() ?: 0.0,
            pointsCount = cols[3].toIntOrNull() ?: 0,
            savedAt = cols[4]
        )
    }
}

@Composable
fun LanguagePickerScreen(onSelect: (String) -> Unit) {
    val langs = listOf("id" to "Bahasa Indonesia", "en" to "English", "ms" to "Bahasa Melayu", "ar" to "العربية", "ja" to "日本語")
    Column(
        modifier = Modifier.fillMaxSize().background(DarkBg).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("MY LAND GLOBAL", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
        Spacer(Modifier.height(6.dp))
        Text("Choose your language to continue", fontSize = 14.sp, color = TextMuted)
        Spacer(Modifier.height(20.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(langs) { (code, label) ->
                OutlinedButton(
                    onClick = { onSelect(code) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(label, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}