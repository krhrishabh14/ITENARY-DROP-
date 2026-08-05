package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.db.ItineraryItemEntity
import com.example.data.db.TripEntity
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.LiveSyncGreen
import com.example.util.PdfExporter
import com.example.util.WeatherService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    trip: TripEntity?,
    items: List<ItineraryItemEntity>,
    onBack: () -> Unit,
    onNavigateToChat: (Long) -> Unit,
    onNavigateToMap: (Long) -> Unit,
    onNavigateToHotels: (Long) -> Unit,
    onNavigateToCurrency: () -> Unit,
    onAddItem: (ItineraryItemEntity) -> Unit,
    onDeleteItem: (Long) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var selectedDay by remember { mutableIntStateOf(1) }
    var showAddItemDialog by remember { mutableStateOf(false) }

    if (trip == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = BrandAccent)
        }
        return
    }

    val weather = remember(trip.destination) {
        WeatherService.getWeatherForCity(trip.destination)
    }

    val filteredItems = items.filter { it.dayNumber == selectedDay }
    val totalCost = items.sumOf { it.cost }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = trip.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Text(
                            text = "📍 ${trip.destination}",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    // Export PDF Button
                    IconButton(
                        onClick = {
                            val file = PdfExporter.exportItineraryToPdfAndShare(context, trip, items)
                            if (file != null) {
                                Toast.makeText(context, "PDF Itinerary Exported!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.testTag("export_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF", tint = Color.White)
                    }

                    // Share Code Button
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(trip.shareCode))
                            Toast.makeText(context, "Invite Code '${trip.shareCode}' copied!", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share Code", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BrandPrimary)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddItemDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "Add Activity") },
                text = { Text("Add Activity") },
                containerColor = BrandAccent,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_activity_fab")
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Real-time Collaborators & Sync Banner
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(LiveSyncGreen)
                                )
                                Text(
                                    text = "LIVE COLLABORATION SYNCED",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LiveSyncGreen
                                )
                            }

                            // Share invite code pill
                            Surface(
                                shape = CircleShape,
                                color = BrandPrimary.copy(alpha = 0.1f),
                                modifier = Modifier.clickable {
                                    clipboardManager.setText(AnnotatedString(trip.shareCode))
                                    Toast.makeText(context, "Code copied!", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.GroupAdd,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = BrandPrimary
                                    )
                                    Text(
                                        text = trip.shareCode,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPrimary
                                    )
                                }
                            }
                        }

                        // Collaborator Avatars Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                                val avatars = listOf(
                                    "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=120&q=80",
                                    "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=120&q=80",
                                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=120&q=80"
                                )
                                avatars.forEach { avatarUrl ->
                                    AsyncImage(
                                        model = avatarUrl,
                                        contentDescription = "Collaborator",
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, Color.White, CircleShape)
                                    )
                                }
                            }

                            Text(
                                text = "3 active editors planning now",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            // Quick Tool Action Bar (Group Chat, Interactive Map, Hotels, PDF, Budget)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Chat Button
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToChat(trip.id) }
                            .testTag("open_chat_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = BrandPrimary)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Forum,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Group Chat", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    // Map Pins Button
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToMap(trip.id) }
                            .testTag("open_map_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = BrandAccent)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Map Pins", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    // Hotels Button
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToHotels(trip.id) }
                            .testTag("open_hotels_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = BrandSecondary)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Hotel,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Hotels", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    // Currency / Budget Button
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToCurrency() },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Calculate,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Converter", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandPrimary)
                        }
                    }
                }
            }

            // Destination Weather Widget
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2E1C52))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "DESTINATION WEATHER",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.7f),
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = weather.cityName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${weather.currentTempC}°C",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    color = Color.White
                                )
                                Text(text = " ☀️", fontSize = 20.sp)
                            }
                        }

                        // 5-Day Forecast Row
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(weather.forecast) { day ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(text = day.dayLabel, fontSize = 10.sp, color = Color.White)
                                    Text(text = day.icon, fontSize = 16.sp)
                                    Text(text = "${day.tempC}°C", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // Day Selector Tabs
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Itinerary Schedule",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Total Spent: $totalCost ${trip.currency}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = BrandPrimary
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(7) { index ->
                            val dayNum = index + 1
                            val isSelected = dayNum == selectedDay
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedDay = dayNum },
                                label = { Text("Day $dayNum") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandAccent,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // Itinerary Items for selected day
            if (filteredItems.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EventNote,
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                                tint = BrandAccent
                            )
                            Text(
                                text = "No plans added for Day $selectedDay",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Tap 'Add Activity' to add landmarks, meals, tours, or hotels.",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    ItineraryCardItem(
                        item = item,
                        currency = trip.currency,
                        onDelete = { onDeleteItem(item.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    if (showAddItemDialog) {
        AddItineraryItemDialog(
            dayNumber = selectedDay,
            onDismiss = { showAddItemDialog = false },
            onAdd = { title, time, loc, cat, desc, cost, booked ->
                onAddItem(
                    ItineraryItemEntity(
                        tripId = trip.id,
                        dayNumber = selectedDay,
                        time = time,
                        title = title,
                        description = desc,
                        locationName = loc,
                        category = cat,
                        cost = cost,
                        isBooked = booked,
                        addedBy = "You"
                    )
                )
                showAddItemDialog = false
            }
        )
    }
}

@Composable
fun ItineraryCardItem(
    item: ItineraryItemEntity,
    currency: String,
    onDelete: () -> Unit
) {
    val categoryColor = when (item.category.lowercase()) {
        "landmark" -> BrandAccent
        "food" -> Color(0xFFFF9800)
        "hotel" -> BrandSecondary
        "activity" -> Color(0xFF2196F3)
        else -> Color(0xFF9C27B0)
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Time Badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .background(BrandPrimary.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = item.time,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = BrandPrimary
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = categoryColor,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = item.category.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = item.locationName,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                if (item.description.isNotBlank()) {
                    Text(
                        text = item.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    if (item.isBooked) {
                        Surface(
                            shape = CircleShape,
                            color = LiveSyncGreen.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "✓ Reserved / Booked",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = LiveSyncGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "Added by ${item.addedBy}",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                if (item.cost > 0) {
                    Text(
                        text = "${item.cost.toInt()} $currency",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = BrandPrimary
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete",
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddItineraryItemDialog(
    dayNumber: Int,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, String, Double, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("10:00 AM") }
    var location by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Landmark") }
    var description by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("0") }
    var isBooked by remember { mutableStateOf(true) }

    val categories = listOf("Landmark", "Food", "Hotel", "Activity", "Transit")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Activity for Day $dayNumber", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    placeholder = { Text("e.g. Visit Louvre Museum") },
                    modifier = Modifier.fillMaxWidth().testTag("input_item_title"),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Time") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = cost,
                        onValueChange = { cost = it },
                        label = { Text("Est Cost") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Category chips
                Text("Category", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Notes / Details") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(checked = isBooked, onCheckedChange = { isBooked = it })
                    Text("Pre-booked / Ticket Confirmed", fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAdd(
                            title,
                            time,
                            location.ifBlank { "Destination Point" },
                            category,
                            description,
                            cost.toDoubleOrNull() ?: 0.0,
                            isBooked
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandAccent),
                modifier = Modifier.testTag("submit_add_item")
            ) {
                Text("Add Activity")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
