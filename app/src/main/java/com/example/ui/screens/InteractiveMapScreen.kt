package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.ItineraryItemEntity
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary

data class MapPin(
    val id: Long,
    val title: String,
    val category: String,
    val dayNumber: Int,
    val xRatio: Float, // 0.0 to 1.0 on canvas
    val yRatio: Float,
    val description: String,
    val locationName: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InteractiveMapScreen(
    tripId: Long?,
    items: List<ItineraryItemEntity>,
    onBack: () -> Unit,
    onAddPinToItinerary: (String, String, Int) -> Unit
) {
    val context = LocalContext.current
    var selectedDayFilter by remember { mutableIntStateOf(0) } // 0 = All days
    var selectedPin by remember { mutableStateOf<MapPin?>(null) }

    // Pre-configured map pins for visual interactive demonstration
    val pins = remember(items) {
        if (items.isNotEmpty()) {
            items.mapIndexed { idx, item ->
                // Distribute on canvas proportionally
                val x = 0.2f + (idx * 0.18f) % 0.65f
                val y = 0.25f + (idx * 0.15f) % 0.55f
                MapPin(
                    id = item.id,
                    title = item.title,
                    category = item.category,
                    dayNumber = item.dayNumber,
                    xRatio = x,
                    yRatio = y,
                    description = item.description,
                    locationName = item.locationName
                )
            }
        } else {
            listOf(
                MapPin(1, "Eiffel Tower", "Landmark", 1, 0.3f, 0.45f, "Iconic iron lattice tower on Champ de Mars.", "5 Av. Anatole France"),
                MapPin(2, "Louvre Museum", "Landmark", 1, 0.55f, 0.38f, "World's largest art museum.", "Rue de Rivoli"),
                MapPin(3, "Notre-Dame Cathedral", "Landmark", 2, 0.68f, 0.55f, "Medieval Catholic cathedral on Île de la Cité.", "6 Parvis Notre-Dame"),
                MapPin(4, "Montmartre & Sacré-Cœur", "Activity", 2, 0.5f, 0.2f, "Historic hilltop district & basilica views.", "Montmartre"),
                MapPin(5, "Arc de Triomphe", "Landmark", 3, 0.22f, 0.32f, "Triumphal arch at western end of Champs-Élysées.", "Pl. Charles de Gaulle")
            )
        }
    }

    val filteredPins = if (selectedDayFilter == 0) pins else pins.filter { it.dayNumber == selectedDayFilter }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Interactive Landmark Map", fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Touch pins to view route details & landmarks", fontSize = 11.sp, color = Color.White.copy(0.8f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BrandPrimary)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Day Filter Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrandPrimary.copy(alpha = 0.05f))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Filter Route:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandPrimary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedDayFilter == 0,
                            onClick = { selectedDayFilter = 0 },
                            label = { Text("All Route Pins") }
                        )
                    }
                    items(5) { day ->
                        val dayNum = day + 1
                        FilterChip(
                            selected = selectedDayFilter == dayNum,
                            onClick = { selectedDayFilter = dayNum },
                            label = { Text("Day $dayNum") }
                        )
                    }
                }
            }

            // Canvas Map Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFFE3EBF3))
                    .testTag("interactive_map_canvas")
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(filteredPins) {
                            detectTapGestures { tapOffset ->
                                val width = size.width
                                val height = size.height

                                // Find nearest pin within 40dp
                                val tapped = filteredPins.find { pin ->
                                    val px = pin.xRatio * width
                                    val py = pin.yRatio * height
                                    val dx = px - tapOffset.x
                                    val dy = py - tapOffset.y
                                    (dx * dx + dy * dy) < (45 * 45)
                                }
                                selectedPin = tapped
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height

                    // Draw Map Roads/Grid
                    val gridPaint = Color(0xFFD0DCED)
                    for (i in 0..8) {
                        drawLine(gridPaint, Offset(0f, h * i / 8), Offset(w, h * i / 8), strokeWidth = 3f)
                        drawLine(gridPaint, Offset(w * i / 8, 0f), Offset(w * i / 8, h), strokeWidth = 3f)
                    }

                    // Draw Stylized River (e.g. Seine River curve)
                    val riverPath = Path().apply {
                        moveTo(0f, h * 0.65f)
                        cubicTo(w * 0.35f, h * 0.5f, w * 0.65f, h * 0.4f, w, h * 0.55f)
                    }
                    drawPath(riverPath, color = Color(0xFFA5C9EB), style = Stroke(width = 40f))

                    // Draw Route connection lines between pins in order
                    if (filteredPins.size > 1) {
                        for (i in 0 until filteredPins.size - 1) {
                            val p1 = filteredPins[i]
                            val p2 = filteredPins[i + 1]
                            drawLine(
                                color = BrandAccent.copy(alpha = 0.6f),
                                start = Offset(p1.xRatio * w, p1.yRatio * h),
                                end = Offset(p2.xRatio * w, p2.yRatio * h),
                                strokeWidth = 6f
                            )
                        }
                    }

                    // Draw Pins
                    filteredPins.forEach { pin ->
                        val px = pin.xRatio * w
                        val py = pin.yRatio * h
                        val isSelected = selectedPin?.id == pin.id

                        // Outer glow/shadow
                        drawCircle(
                            color = if (isSelected) Color.Red.copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.15f),
                            radius = if (isSelected) 28f else 20f,
                            center = Offset(px, py)
                        )

                        // Main Pin Circle
                        drawCircle(
                            color = if (isSelected) Color.Red else BrandPrimary,
                            radius = if (isSelected) 20f else 16f,
                            center = Offset(px, py)
                        )

                        // Inner dot
                        drawCircle(
                            color = Color.White,
                            radius = 6f,
                            center = Offset(px, py)
                        )
                    }
                }

                // Legend Card Overlay
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(BrandPrimary)
                        )
                        Text("${filteredPins.size} Map Landmarks", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Bottom Drawer Sheet for Selected Landmark Pin
            selectedPin?.let { pin ->
                Card(
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BrandAccent
                            ) {
                                Text(
                                    text = "DAY ${pin.dayNumber} • ${pin.category}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(onClick = { selectedPin = null }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        }

                        Text(pin.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = BrandPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Place, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                            Text(pin.locationName, fontSize = 12.sp, color = Color.Gray)
                        }
                        Text(pin.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))

                        Button(
                            onClick = {
                                onAddPinToItinerary(pin.title, pin.locationName, pin.dayNumber)
                                Toast.makeText(context, "Added '${pin.title}' to Day ${pin.dayNumber} itinerary!", Toast.LENGTH_SHORT).show()
                                selectedPin = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Landmark to Itinerary Schedule")
                        }
                    }
                }
            }
        }
    }
}
