package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val destination: String,
    val startDate: String,
    val endDate: String,
    val budget: Double,
    val currency: String = "USD",
    val shareCode: String,
    val isPublic: Boolean = false,
    val coverImageUrl: String = "",
    val syncStatus: String = "Synced",
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "itinerary_items")
data class ItineraryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: Long,
    val dayNumber: Int,
    val time: String,
    val title: String,
    val description: String,
    val locationName: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val category: String, // Landmark, Hotel, Food, Transit, Activity
    val cost: Double = 0.0,
    val isBooked: Boolean = false,
    val addedBy: String = "You"
)

@Entity(tableName = "hotels")
data class HotelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: Long? = null,
    val name: String,
    val city: String,
    val starRating: Float,
    val pricePerNight: Double,
    val currency: String = "USD",
    val imageUrl: String,
    val address: String,
    val amenities: String, // Comma separated: Wifi, Pool, Breakfast, Gym, Spa
    val roomType: String,
    val isReserved: Boolean = false,
    val confirmationCode: String = ""
)

@Entity(tableName = "group_messages")
data class GroupMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: Long,
    val senderName: String,
    val senderAvatar: String,
    val messageText: String,
    val timestamp: String,
    val isPoll: Boolean = false,
    val pollQuestion: String = "",
    val pollOptions: String = "", // JSON or pipe-separated
    val pollVotes: String = ""    // Pipe-separated vote counts
)

@Entity(tableName = "community_posts")
data class CommunityPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorName: String,
    val authorAvatar: String,
    val title: String,
    val destination: String,
    val durationDays: Int,
    val estBudget: Double,
    val currency: String,
    val likesCount: Int = 0,
    val clonesCount: Int = 0,
    val imageUrl: String,
    val description: String,
    val tags: String
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: Long,
    val title: String,
    val amount: Double,
    val currency: String,
    val category: String, // Food, Stay, Flight, Activity, Shopping
    val paidBy: String = "You",
    val date: String = ""
)
