package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.CommunityPostEntity
import com.example.data.db.ExpenseEntity
import com.example.data.db.GroupMessageEntity
import com.example.data.db.HotelEntity
import com.example.data.db.ItineraryItemEntity
import com.example.data.db.TripEntity
import com.example.data.repository.TripRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TripViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TripRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = TripRepository(db)
    }

    val trips: StateFlow<List<TripEntity>> = repository.allTrips
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hotels: StateFlow<List<HotelEntity>> = repository.allHotels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val communityPosts: StateFlow<List<CommunityPostEntity>> = repository.communityPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getTripById(tripId: Long): Flow<TripEntity?> = repository.getTripById(tripId)

    fun getItineraryForTrip(tripId: Long): Flow<List<ItineraryItemEntity>> =
        repository.getItineraryForTrip(tripId)

    fun getMessagesForTrip(tripId: Long): Flow<List<GroupMessageEntity>> =
        repository.getMessagesForTrip(tripId)

    fun getExpensesForTrip(tripId: Long): Flow<List<ExpenseEntity>> =
        repository.getExpensesForTrip(tripId)

    fun createTrip(
        title: String,
        destination: String,
        startDate: String,
        endDate: String,
        budget: Double,
        currency: String
    ) {
        viewModelScope.launch {
            repository.createTrip(title, destination, startDate, endDate, budget, currency)
        }
    }

    fun addItineraryItem(item: ItineraryItemEntity) {
        viewModelScope.launch {
            repository.addItineraryItem(item)
        }
    }

    fun deleteItineraryItem(itemId: Long) {
        viewModelScope.launch {
            repository.deleteItineraryItem(itemId)
        }
    }

    fun reserveHotel(hotel: HotelEntity, tripId: Long) {
        viewModelScope.launch {
            repository.reserveHotelEntity(hotel, tripId)
        }
    }

    fun sendMessage(tripId: Long, text: String) {
        viewModelScope.launch {
            repository.sendMessage(tripId, text)
        }
    }

    fun createPoll(tripId: Long, question: String, options: List<String>) {
        viewModelScope.launch {
            repository.createPoll(tripId, question, options)
        }
    }

    fun votePoll(message: GroupMessageEntity, optionIndex: Int) {
        viewModelScope.launch {
            repository.votePoll(message, optionIndex)
        }
    }

    fun likePost(postId: Long) {
        viewModelScope.launch {
            repository.likeCommunityPost(postId)
        }
    }

    fun replicatePost(post: CommunityPostEntity) {
        viewModelScope.launch {
            repository.replicatePostToTrips(post)
        }
    }

    fun publishPost(
        author: String,
        title: String,
        destination: String,
        days: Int,
        budget: Double,
        currency: String,
        description: String,
        tags: String,
        imageUrl: String
    ) {
        viewModelScope.launch {
            repository.publishPostToCommunity(
                authorName = author,
                title = title,
                destination = destination,
                durationDays = days,
                budget = budget,
                currency = currency,
                description = description,
                tags = tags,
                imageUrl = imageUrl
            )
        }
    }

    fun addExpense(
        tripId: Long,
        title: String,
        amount: Double,
        currency: String,
        category: String,
        paidBy: String
    ) {
        viewModelScope.launch {
            repository.addExpense(
                ExpenseEntity(
                    tripId = tripId,
                    title = title,
                    amount = amount,
                    currency = currency,
                    category = category,
                    paidBy = paidBy
                )
            )
        }
    }

    fun deleteExpense(expenseId: Long) {
        viewModelScope.launch {
            repository.deleteExpense(expenseId)
        }
    }
}
