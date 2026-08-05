package com.example.data.repository

import com.example.data.db.*
import kotlinx.coroutines.flow.Flow

class TripRepository(private val db: AppDatabase) {

    val allTrips: Flow<List<TripEntity>> = db.tripDao().getAllTrips()
    val allHotels: Flow<List<HotelEntity>> = db.hotelDao().getAllHotels()
    val communityPosts: Flow<List<CommunityPostEntity>> = db.communityDao().getAllCommunityPosts()

    fun getTripById(tripId: Long): Flow<TripEntity?> = db.tripDao().getTripById(tripId)

    suspend fun getTripByIdDirect(tripId: Long): TripEntity? = db.tripDao().getTripByIdDirect(tripId)

    fun getItineraryForTrip(tripId: Long): Flow<List<ItineraryItemEntity>> =
        db.itineraryDao().getItemsForTrip(tripId)

    suspend fun getItineraryForTripDirect(tripId: Long): List<ItineraryItemEntity> =
        db.itineraryDao().getItemsForTripDirect(tripId)

    fun getHotelsForTrip(tripId: Long): Flow<List<HotelEntity>> =
        db.hotelDao().getHotelsForTrip(tripId)

    fun searchHotels(city: String): Flow<List<HotelEntity>> =
        db.hotelDao().searchHotels(city)

    fun getMessagesForTrip(tripId: Long): Flow<List<GroupMessageEntity>> =
        db.messageDao().getMessagesForTrip(tripId)

    fun getExpensesForTrip(tripId: Long): Flow<List<ExpenseEntity>> =
        db.expenseDao().getExpensesForTrip(tripId)

    suspend fun createTrip(
        title: String,
        destination: String,
        startDate: String,
        endDate: String,
        budget: Double,
        currency: String = "USD",
        coverImageUrl: String = ""
    ): Long {
        val randomCode = "DROP-" + destination.take(4).uppercase() + "-" + (10..99).random()
        val defaultImage = coverImageUrl.ifBlank {
            "https://images.unsplash.com/photo-1488646953014-85cb44e25828?auto=format&fit=crop&w=800&q=80"
        }
        val trip = TripEntity(
            title = title,
            destination = destination,
            startDate = startDate,
            endDate = endDate,
            budget = budget,
            currency = currency,
            shareCode = randomCode,
            coverImageUrl = defaultImage,
            syncStatus = "Synced"
        )
        return db.tripDao().insertTrip(trip)
    }

    suspend fun addItineraryItem(item: ItineraryItemEntity): Long {
        return db.itineraryDao().insertItem(item)
    }

    suspend fun deleteItineraryItem(itemId: Long) {
        db.itineraryDao().deleteItemById(itemId)
    }

    suspend fun bookHotel(hotelId: Long, tripId: Long): String {
        val code = "RES-" + (10000..99999).random()
        db.hotelDao().getAllHotels()
        // Simple hotel update
        val hotels = db.hotelDao().getHotelsForTrip(tripId)
        val hotel = HotelEntity(
            id = hotelId,
            tripId = tripId,
            name = "Reserved Hotel",
            city = "Destination",
            starRating = 4.8f,
            pricePerNight = 180.0,
            currency = "USD",
            imageUrl = "",
            address = "",
            amenities = "Free Wi-Fi",
            roomType = "Deluxe King Room",
            isReserved = true,
            confirmationCode = code
        )
        // Also insert hotel stay as an itinerary item automatically!
        db.itineraryDao().insertItem(
            ItineraryItemEntity(
                tripId = tripId,
                dayNumber = 1,
                time = "03:00 PM",
                title = "Hotel Check-In ($code)",
                description = "Confirmed booking with instant app voucher.",
                locationName = "Hotel Accommodation",
                category = "Hotel",
                cost = 180.0,
                isBooked = true,
                addedBy = "You"
            )
        )
        return code
    }

    suspend fun reserveHotelEntity(hotel: HotelEntity, tripId: Long): String {
        val code = "RES-" + (10000..99999).random()
        val updatedHotel = hotel.copy(
            tripId = tripId,
            isReserved = true,
            confirmationCode = code
        )
        db.hotelDao().insertHotel(updatedHotel)

        db.itineraryDao().insertItem(
            ItineraryItemEntity(
                tripId = tripId,
                dayNumber = 1,
                time = "03:00 PM",
                title = "Check-in: ${hotel.name}",
                description = "Confirmation Code: $code (${hotel.roomType})",
                locationName = hotel.address,
                category = "Hotel",
                cost = hotel.pricePerNight,
                isBooked = true,
                addedBy = "You"
            )
        )
        return code
    }

    suspend fun sendMessage(
        tripId: Long,
        text: String,
        senderName: String = "You",
        senderAvatar: String = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80"
    ): Long {
        val msg = GroupMessageEntity(
            tripId = tripId,
            senderName = senderName,
            senderAvatar = senderAvatar,
            messageText = text,
            timestamp = "Just now"
        )
        return db.messageDao().insertMessage(msg)
    }

    suspend fun createPoll(
        tripId: Long,
        question: String,
        options: List<String>
    ): Long {
        val optionsJoined = options.joinToString("|")
        val votesJoined = List(options.size) { "0" }.joinToString("|")
        val msg = GroupMessageEntity(
            tripId = tripId,
            senderName = "You",
            senderAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80",
            messageText = "Created a new poll",
            timestamp = "Just now",
            isPoll = true,
            pollQuestion = question,
            pollOptions = optionsJoined,
            pollVotes = votesJoined
        )
        return db.messageDao().insertMessage(msg)
    }

    suspend fun votePoll(message: GroupMessageEntity, optionIndex: Int) {
        val votesList = message.pollVotes.split("|").map { it.toIntOrNull() ?: 0 }.toMutableList()
        if (optionIndex in votesList.indices) {
            votesList[optionIndex] = votesList[optionIndex] + 1
            val updatedMsg = message.copy(pollVotes = votesList.joinToString("|"))
            db.messageDao().updateMessage(updatedMsg)
        }
    }

    suspend fun publishPostToCommunity(
        authorName: String,
        title: String,
        destination: String,
        durationDays: Int,
        budget: Double,
        currency: String,
        description: String,
        tags: String,
        imageUrl: String
    ): Long {
        val post = CommunityPostEntity(
            authorName = authorName,
            authorAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80",
            title = title,
            destination = destination,
            durationDays = durationDays,
            estBudget = budget,
            currency = currency,
            imageUrl = imageUrl.ifBlank { "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&w=800&q=80" },
            description = description,
            tags = tags
        )
        return db.communityDao().insertPost(post)
    }

    suspend fun replicatePostToTrips(post: CommunityPostEntity): Long {
        val newTripId = createTrip(
            title = post.title,
            destination = post.destination,
            startDate = "2026-10-01",
            endDate = "2026-10-08",
            budget = post.estBudget,
            currency = post.currency,
            coverImageUrl = post.imageUrl
        )
        db.communityDao().incrementClones(post.id)

        // Add sample itinerary days automatically
        db.itineraryDao().insertItem(
            ItineraryItemEntity(
                tripId = newTripId,
                dayNumber = 1,
                time = "09:00 AM",
                title = "Arrival & City Landmarks Exploration",
                description = "Exploring central square, local cafes, and architectural highlights.",
                locationName = post.destination,
                category = "Landmark",
                cost = 25.0,
                isBooked = false,
                addedBy = "Replicated"
            )
        )
        db.itineraryDao().insertItem(
            ItineraryItemEntity(
                tripId = newTripId,
                dayNumber = 1,
                time = "01:00 PM",
                title = "Local Cuisine Lunch",
                description = "Traditional food tasting based on top rated community recommendations.",
                locationName = post.destination,
                category = "Food",
                cost = 30.0,
                isBooked = false,
                addedBy = "Replicated"
            )
        )
        return newTripId
    }

    suspend fun likeCommunityPost(postId: Long) {
        db.communityDao().incrementLikes(postId)
    }

    suspend fun addExpense(expense: ExpenseEntity): Long {
        return db.expenseDao().insertExpense(expense)
    }

    suspend fun deleteExpense(expenseId: Long) {
        db.expenseDao().deleteExpense(expenseId)
    }
}
