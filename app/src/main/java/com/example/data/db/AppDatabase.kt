package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        TripEntity::class,
        ItineraryItemEntity::class,
        HotelEntity::class,
        GroupMessageEntity::class,
        CommunityPostEntity::class,
        ExpenseEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun tripDao(): TripDao
    abstract fun itineraryDao(): ItineraryDao
    abstract fun hotelDao(): HotelDao
    abstract fun messageDao(): MessageDao
    abstract fun communityDao(): CommunityDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "itinerary_drop_db"
                )
                .addCallback(DatabaseCallback(context))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val context: Context
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database)
                    }
                }
            }

            private suspend fun populateInitialData(db: AppDatabase) {
                // Pre-populate sample trips
                val parisTripId = db.tripDao().insertTrip(
                    TripEntity(
                        title = "Paris & French Riviera Explorer",
                        destination = "Paris, France",
                        startDate = "2026-09-10",
                        endDate = "2026-09-17",
                        budget = 2800.0,
                        currency = "EUR",
                        shareCode = "DROP-PARIS-26",
                        isPublic = true,
                        coverImageUrl = "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&w=800&q=80",
                        syncStatus = "Synced"
                    )
                )

                val kyotoTripId = db.tripDao().insertTrip(
                    TripEntity(
                        title = "Kyoto Autumn Temple & Food Trail",
                        destination = "Kyoto, Japan",
                        startDate = "2026-10-15",
                        endDate = "2026-10-22",
                        budget = 350000.0,
                        currency = "JPY",
                        shareCode = "DROP-KYOTO-26",
                        isPublic = true,
                        coverImageUrl = "https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?auto=format&fit=crop&w=800&q=80",
                        syncStatus = "Synced"
                    )
                )

                // Populate Paris Itinerary
                db.itineraryDao().insertItem(
                    ItineraryItemEntity(
                        tripId = parisTripId,
                        dayNumber = 1,
                        time = "09:00 AM",
                        title = "Eiffel Tower Sunrise Summit & Photo Pass",
                        description = "Skip-the-line summit tickets for early morning panoramic light and photography.",
                        locationName = "Champ de Mars, 5 Av. Anatole France",
                        latitude = 48.8584,
                        longitude = 2.2945,
                        category = "Landmark",
                        cost = 32.0,
                        isBooked = true,
                        addedBy = "Sarah M."
                    )
                )
                db.itineraryDao().insertItem(
                    ItineraryItemEntity(
                        tripId = parisTripId,
                        dayNumber = 1,
                        time = "01:00 PM",
                        title = "Lunch at Bistro Du Coin",
                        description = "Classic French duck confit and fresh baguettes on Saint-Germain boulevard.",
                        locationName = "Saint-Germain-des-Prés",
                        latitude = 48.8532,
                        longitude = 2.3332,
                        category = "Food",
                        cost = 28.0,
                        isBooked = true,
                        addedBy = "Alex K."
                    )
                )
                db.itineraryDao().insertItem(
                    ItineraryItemEntity(
                        tripId = parisTripId,
                        dayNumber = 1,
                        time = "03:30 PM",
                        title = "Louvre Museum Masterpieces Guided Tour",
                        description = "Guided gallery walk covering Mona Lisa, Winged Victory, and Venus de Milo.",
                        locationName = "Musée du Louvre, Rue de Rivoli",
                        latitude = 48.8606,
                        longitude = 2.3376,
                        category = "Landmark",
                        cost = 22.0,
                        isBooked = true,
                        addedBy = "You"
                    )
                )
                db.itineraryDao().insertItem(
                    ItineraryItemEntity(
                        tripId = parisTripId,
                        dayNumber = 2,
                        time = "10:00 AM",
                        title = "Montmartre Artisanal Bakery Walk & Sacré-Cœur",
                        description = "Exploring cobblestone streets, local artists, and Basilica views.",
                        locationName = "Sacré-Cœur, Montmartre",
                        latitude = 48.8867,
                        longitude = 2.3431,
                        category = "Activity",
                        cost = 15.0,
                        isBooked = false,
                        addedBy = "Sarah M."
                    )
                )
                db.itineraryDao().insertItem(
                    ItineraryItemEntity(
                        tripId = parisTripId,
                        dayNumber = 2,
                        time = "07:30 PM",
                        title = "Seine River Evening Sunset Cruise",
                        description = "Gliding past illuminated landmarks with glass of Champagne.",
                        locationName = "Pont Neuf Dock",
                        latitude = 48.8571,
                        longitude = 2.3414,
                        category = "Activity",
                        cost = 45.0,
                        isBooked = true,
                        addedBy = "You"
                    )
                )

                // Populate Kyoto Itinerary
                db.itineraryDao().insertItem(
                    ItineraryItemEntity(
                        tripId = kyotoTripId,
                        dayNumber = 1,
                        time = "08:00 AM",
                        title = "Fushimi Inari Taisha Thousand Gates",
                        description = "Early morning hike through sacred orange Torii gates before crowds arrive.",
                        locationName = "Fushimi Inari, Kyoto",
                        latitude = 34.9671,
                        longitude = 135.7727,
                        category = "Landmark",
                        cost = 0.0,
                        isBooked = true,
                        addedBy = "You"
                    )
                )
                db.itineraryDao().insertItem(
                    ItineraryItemEntity(
                        tripId = kyotoTripId,
                        dayNumber = 1,
                        time = "12:30 PM",
                        title = "Nishiki Market Culinary Feast",
                        description = "Sampling matcha soft serve, wagyu skewers, and fresh sashimi.",
                        locationName = "Nishiki Market",
                        latitude = 35.0050,
                        longitude = 135.7648,
                        category = "Food",
                        cost = 2500.0,
                        isBooked = false,
                        addedBy = "Kenji T."
                    )
                )

                // Populate Hotels
                db.hotelDao().insertHotels(
                    listOf(
                        HotelEntity(
                            tripId = parisTripId,
                            name = "Le Grand Hôtel de Paris",
                            city = "Paris, France",
                            starRating = 4.8f,
                            pricePerNight = 240.0,
                            currency = "EUR",
                            imageUrl = "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=800&q=80",
                            address = "12 Boulevard Capucines, 9th arr., Paris",
                            amenities = "Free Wi-Fi, Rooftop Bar, Spa, Breakfast, Gym",
                            roomType = "Deluxe Eiffel View King Suite",
                            isReserved = true,
                            confirmationCode = "RES-PAR-88912"
                        ),
                        HotelEntity(
                            name = "Hôtel Saint-Germain Boutique",
                            city = "Paris, France",
                            starRating = 4.6f,
                            pricePerNight = 185.0,
                            currency = "EUR",
                            imageUrl = "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?auto=format&fit=crop&w=800&q=80",
                            address = "24 Rue de Seine, 6th arr., Paris",
                            amenities = "Free Wi-Fi, Boutique Cafe, Concierge",
                            roomType = "Classic Parisian Double Room"
                        ),
                        HotelEntity(
                            tripId = kyotoTripId,
                            name = "Kyoto Traditional Ryokan & Onsen",
                            city = "Kyoto, Japan",
                            starRating = 4.9f,
                            pricePerNight = 32000.0,
                            currency = "JPY",
                            imageUrl = "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?auto=format&fit=crop&w=800&q=80",
                            address = "Gion District, Higashiyama, Kyoto",
                            amenities = "Thermal Onsen, Kaiseki Dinner, Tatami Suites, Garden View",
                            roomType = "Superior Tatami Suite with Private Bath",
                            isReserved = true,
                            confirmationCode = "RES-KYO-44210"
                        ),
                        HotelEntity(
                            name = "The Ritz-Carlton New York, Central Park",
                            city = "New York, USA",
                            starRating = 5.0f,
                            pricePerNight = 650.0,
                            currency = "USD",
                            imageUrl = "https://images.unsplash.com/photo-1542314831-068cd1dbfeeb?auto=format&fit=crop&w=800&q=80",
                            address = "50 Central Park S, New York, NY 10019",
                            amenities = "Central Park View, Spa, Fine Dining, Gym",
                            roomType = "Park View Executive Suite"
                        )
                    )
                )

                // Populate Group Messages
                db.messageDao().insertMessage(
                    GroupMessageEntity(
                        tripId = parisTripId,
                        senderName = "Sarah M.",
                        senderAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=150&q=80",
                        messageText = "Hey everyone! I just booked our Eiffel Tower morning tickets! 🎉",
                        timestamp = "10:14 AM"
                    )
                )
                db.messageDao().insertMessage(
                    GroupMessageEntity(
                        tripId = parisTripId,
                        senderName = "Alex K.",
                        senderAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=150&q=80",
                        messageText = "Awesome Sarah! Should we reserve dinner near Le Marais on Day 2?",
                        timestamp = "10:18 AM"
                    )
                )
                db.messageDao().insertMessage(
                    GroupMessageEntity(
                        tripId = parisTripId,
                        senderName = "You",
                        senderAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80",
                        messageText = "Yes! I added a poll for dinner options below. Vote your favorite place!",
                        timestamp = "10:22 AM",
                        isPoll = true,
                        pollQuestion = "Which restaurant for Day 2 dinner in Le Marais?",
                        pollOptions = "L'As du Fallafel|Chez Janou Bistro|Le Petit Marché",
                        pollVotes = "1|2|1"
                    )
                )

                // Populate Community Posts
                db.communityDao().insertPosts(
                    listOf(
                        CommunityPostEntity(
                            authorName = "Elena Rostova",
                            authorAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=150&q=80",
                            title = "Ultimate 7-Day Amalfi Coast & Capri Itinerary",
                            destination = "Amalfi, Italy",
                            durationDays = 7,
                            estBudget = 2200.0,
                            currency = "EUR",
                            likesCount = 342,
                            clonesCount = 128,
                            imageUrl = "https://images.unsplash.com/photo-1533105079780-92b9be482077?auto=format&fit=crop&w=800&q=80",
                            description = "Full daily route covering Positano cliffside dining, private Capri boat tours, and lemon grove tasting walks.",
                            tags = "Coastal, Luxury, Italian Food, Photography"
                        ),
                        CommunityPostEntity(
                            authorName = "Marcus Vance",
                            authorAvatar = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=150&q=80",
                            title = "Backpacking Bali: Waterfalls, Rice Terraces & Surf",
                            destination = "Bali, Indonesia",
                            durationDays = 10,
                            estBudget = 850.0,
                            currency = "USD",
                            likesCount = 518,
                            clonesCount = 204,
                            imageUrl = "https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=800&q=80",
                            description = "Budget friendly adventure guide through Ubud, Canggu, and Nusa Penida islands with motorbike tips.",
                            tags = "Backpacking, Budget, Adventure, Island"
                        ),
                        CommunityPostEntity(
                            authorName = "Sophia Chen",
                            authorAvatar = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=150&q=80",
                            title = "5-Day Tokyo Tech, Anime & Culinary Discovery",
                            destination = "Tokyo, Japan",
                            durationDays = 5,
                            estBudget = 1800.0,
                            currency = "USD",
                            likesCount = 689,
                            clonesCount = 312,
                            imageUrl = "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?auto=format&fit=crop&w=800&q=80",
                            description = "Shibuya night photography, Michelin ramen spots, teamLab Planets, and Akihabara secret shops.",
                            tags = "City, Tech, Culinary, Culture"
                        )
                    )
                )

                // Populate Expenses
                db.expenseDao().insertExpense(
                    ExpenseEntity(
                        tripId = parisTripId,
                        title = "Eiffel Tower Summit Tickets",
                        amount = 96.0,
                        currency = "EUR",
                        category = "Activity",
                        paidBy = "Sarah M.",
                        date = "2026-09-10"
                    )
                )
                db.expenseDao().insertExpense(
                    ExpenseEntity(
                        tripId = parisTripId,
                        title = "Boutique Hotel Deposit",
                        amount = 480.0,
                        currency = "EUR",
                        category = "Stay",
                        paidBy = "You",
                        date = "2026-09-08"
                    )
                )
                db.expenseDao().insertExpense(
                    ExpenseEntity(
                        tripId = parisTripId,
                        title = "Bistro Du Coin Lunch",
                        amount = 84.0,
                        currency = "EUR",
                        category = "Food",
                        paidBy = "Alex K.",
                        date = "2026-09-10"
                    )
                )
            }
        }
    }
}
