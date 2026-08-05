package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.db.HotelEntity
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.LiveSyncGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotelBookingScreen(
    hotels: List<HotelEntity>,
    tripId: Long?,
    onBack: () -> Unit,
    onReserveHotel: (HotelEntity, Long) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedHotelForBooking by remember { mutableStateOf<HotelEntity?>(null) }
    var bookingVoucherCode by remember { mutableStateOf<String?>(null) }

    val filteredHotels = remember(hotels, searchQuery, selectedFilter) {
        hotels.filter { h ->
            val matchesQuery = h.name.contains(searchQuery, ignoreCase = true) ||
                    h.city.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                "4.8+ ⭐" -> h.starRating >= 4.8f
                "Pool" -> h.amenities.contains("Pool", ignoreCase = true)
                "Spa" -> h.amenities.contains("Spa", ignoreCase = true)
                "Reserved" -> h.isReserved
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("In-App Hotel Reservations", fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Reserve accommodations & auto-sync to trip", fontSize = 11.sp, color = Color.White.copy(0.8f))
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
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search city, hotel name, or neighborhood...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hotel_search_input"),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            // Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filters = listOf("All", "4.8+ ⭐", "Pool", "Spa", "Reserved")
                items(filters) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandAccent,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Hotel Cards List
            if (filteredHotels.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hotels found matching search.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredHotels, key = { it.id }) { hotel ->
                        HotelCardItem(
                            hotel = hotel,
                            onBook = {
                                selectedHotelForBooking = hotel
                            }
                        )
                    }
                }
            }
        }
    }

    selectedHotelForBooking?.let { hotel ->
        HotelBookingDialog(
            hotel = hotel,
            onDismiss = { selectedHotelForBooking = null },
            onConfirmBooking = {
                val targetTripId = tripId ?: 1L
                onReserveHotel(hotel, targetTripId)
                Toast.makeText(context, "Reservation Confirmed for ${hotel.name}!", Toast.LENGTH_LONG).show()
                selectedHotelForBooking = null
            }
        )
    }
}

@Composable
fun HotelCardItem(
    hotel: HotelEntity,
    onBook: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                if (hotel.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = hotel.imageUrl,
                        contentDescription = hotel.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize().background(BrandPrimary))
                }

                // Rating Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.7f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(14.dp))
                        Text("${hotel.starRating}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                if (hotel.isReserved) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = LiveSyncGreen,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "✓ RESERVED (${hotel.confirmationCode})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = hotel.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(14.dp))
                    Text(hotel.address, fontSize = 12.sp, color = Color.Gray)
                }

                Text(
                    text = "Room: ${hotel.roomType}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrandAccent
                )

                // Amenities Tags
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(hotel.amenities.split(",")) { amenity ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = amenity.trim(),
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Price / Night", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = "${hotel.pricePerNight.toInt()} ${hotel.currency}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = BrandPrimary
                        )
                    }

                    Button(
                        onClick = onBook,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hotel.isReserved) LiveSyncGreen else BrandAccent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("book_hotel_${hotel.id}")
                    ) {
                        Text(if (hotel.isReserved) "View Voucher" else "Reserve Room")
                    }
                }
            }
        }
    }
}

@Composable
fun HotelBookingDialog(
    hotel: HotelEntity,
    onDismiss: () -> Unit,
    onConfirmBooking: () -> Unit
) {
    var guestName by remember { mutableStateOf("Traveler") }
    var nights by remember { mutableIntStateOf(3) }

    val totalPrice = hotel.pricePerNight * nights

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirm Hotel Reservation", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(hotel.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandPrimary)
                Text("📍 ${hotel.address}", fontSize = 12.sp, color = Color.Gray)

                OutlinedTextField(
                    value = guestName,
                    onValueChange = { guestName = it },
                    label = { Text("Primary Guest Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Duration of Stay:", fontSize = 13.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (nights > 1) nights-- }) {
                            Icon(Icons.Default.Remove, contentDescription = "Minus")
                        }
                        Text("$nights Nights", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { nights++ }) {
                            Icon(Icons.Default.Add, contentDescription = "Plus")
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandPrimary.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Reservation Cost:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("${totalPrice.toInt()} ${hotel.currency}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandPrimary)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmBooking,
                colors = ButtonDefaults.buttonColors(containerColor = BrandAccent),
                modifier = Modifier.testTag("confirm_hotel_reservation")
            ) {
                Text("Instant Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
