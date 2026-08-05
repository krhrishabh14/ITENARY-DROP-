package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.viewmodel.TripViewModel

object NavRoutes {
    const val HOME = "home"
    const val TRIP_DETAIL = "trip_detail/{tripId}"
    const val HOTEL_BOOKING = "hotel_booking/{tripId}"
    const val MAP_PINS = "map_pins/{tripId}"
    const val GROUP_CHAT = "group_chat/{tripId}"
    const val COMMUNITY = "community"
    const val CURRENCY = "currency"
    const val PHOTO_SHARE = "photo_share"

    fun tripDetail(tripId: Long) = "trip_detail/$tripId"
    fun hotelBooking(tripId: Long) = "hotel_booking/$tripId"
    fun mapPins(tripId: Long) = "map_pins/$tripId"
    fun groupChat(tripId: Long) = "group_chat/$tripId"
}

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    viewModel: TripViewModel = viewModel()
) {
    val trips by viewModel.trips.collectAsState()
    val hotels by viewModel.hotels.collectAsState()
    val communityPosts by viewModel.communityPosts.collectAsState()

    NavHost(
        navController = navController,
        startDestination = NavRoutes.HOME
    ) {
        composable(NavRoutes.HOME) {
            HomeScreen(
                trips = trips,
                onTripClick = { tripId ->
                    navController.navigate(NavRoutes.tripDetail(tripId))
                },
                onNavigateToCommunity = {
                    navController.navigate(NavRoutes.COMMUNITY)
                },
                onNavigateToHotels = {
                    val firstTripId = trips.firstOrNull()?.id ?: 1L
                    navController.navigate(NavRoutes.hotelBooking(firstTripId))
                },
                onNavigateToCurrency = {
                    navController.navigate(NavRoutes.CURRENCY)
                },
                onCreateTrip = { title, dest, start, end, budget, curr ->
                    viewModel.createTrip(title, dest, start, end, budget, curr)
                }
            )
        }

        composable(
            route = NavRoutes.TRIP_DETAIL,
            arguments = listOf(navArgument("tripId") { type = NavType.LongType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getLong("tripId") ?: 1L
            val trip by viewModel.getTripById(tripId).collectAsState(initial = null)
            val items by viewModel.getItineraryForTrip(tripId).collectAsState(initial = emptyList())

            TripDetailScreen(
                trip = trip,
                items = items,
                onBack = { navController.popBackStack() },
                onNavigateToChat = { id -> navController.navigate(NavRoutes.groupChat(id)) },
                onNavigateToMap = { id -> navController.navigate(NavRoutes.mapPins(id)) },
                onNavigateToHotels = { id -> navController.navigate(NavRoutes.hotelBooking(id)) },
                onNavigateToCurrency = { navController.navigate(NavRoutes.CURRENCY) },
                onAddItem = { item -> viewModel.addItineraryItem(item) },
                onDeleteItem = { itemId -> viewModel.deleteItineraryItem(itemId) }
            )
        }

        composable(
            route = NavRoutes.HOTEL_BOOKING,
            arguments = listOf(navArgument("tripId") { type = NavType.LongType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getLong("tripId") ?: 1L
            HotelBookingScreen(
                hotels = hotels,
                tripId = tripId,
                onBack = { navController.popBackStack() },
                onReserveHotel = { hotel, id -> viewModel.reserveHotel(hotel, id) }
            )
        }

        composable(
            route = NavRoutes.MAP_PINS,
            arguments = listOf(navArgument("tripId") { type = NavType.LongType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getLong("tripId") ?: 1L
            val items by viewModel.getItineraryForTrip(tripId).collectAsState(initial = emptyList())

            InteractiveMapScreen(
                tripId = tripId,
                items = items,
                onBack = { navController.popBackStack() },
                onAddPinToItinerary = { title, loc, day ->
                    viewModel.addItineraryItem(
                        com.example.data.db.ItineraryItemEntity(
                            tripId = tripId,
                            dayNumber = day,
                            time = "02:00 PM",
                            title = title,
                            description = "Landmark added from Interactive Map",
                            locationName = loc,
                            category = "Landmark",
                            cost = 0.0,
                            isBooked = true,
                            addedBy = "You"
                        )
                    )
                }
            )
        }

        composable(
            route = NavRoutes.GROUP_CHAT,
            arguments = listOf(navArgument("tripId") { type = NavType.LongType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getLong("tripId") ?: 1L
            val messages by viewModel.getMessagesForTrip(tripId).collectAsState(initial = emptyList())

            GroupChatScreen(
                tripId = tripId,
                messages = messages,
                onBack = { navController.popBackStack() },
                onSendMessage = { text -> viewModel.sendMessage(tripId, text) },
                onCreatePoll = { question, options -> viewModel.createPoll(tripId, question, options) },
                onVotePoll = { msg, optIdx -> viewModel.votePoll(msg, optIdx) }
            )
        }

        composable(NavRoutes.COMMUNITY) {
            CommunityDiscoverScreen(
                posts = communityPosts,
                onBack = { navController.popBackStack() },
                onLikePost = { id -> viewModel.likePost(id) },
                onReplicatePost = { post -> viewModel.replicatePost(post) },
                onPublishPost = { author, title, dest, days, budget, curr, desc, tags, img ->
                    viewModel.publishPost(author, title, dest, days, budget, curr, desc, tags, img)
                }
            )
        }

        composable(NavRoutes.CURRENCY) {
            val defaultTripId = trips.firstOrNull()?.id ?: 1L
            val expenses by viewModel.getExpensesForTrip(defaultTripId).collectAsState(initial = emptyList())

            CurrencyBudgetScreen(
                expenses = expenses,
                onBack = { navController.popBackStack() },
                onAddExpense = { title, amt, curr, cat, payer ->
                    viewModel.addExpense(defaultTripId, title, amt, curr, cat, payer)
                },
                onDeleteExpense = { id -> viewModel.deleteExpense(id) }
            )
        }

        composable(NavRoutes.PHOTO_SHARE) {
            PhotoShareScreen(onBack = { navController.popBackStack() })
        }
    }
}
