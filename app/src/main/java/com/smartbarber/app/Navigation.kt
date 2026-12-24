package com.smartbarber.app

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun SmartBarberNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "role_selection"
    ) {

        composable("role_selection") {
            RoleSelectionScreen(navController)
        }

        composable("barber_home") {
            BarberHomeScreen(navController)
        }

        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home")
                }
            )
        }

        composable("home") {
            CustomerHomeScreen(navController)
        }

        composable("booking/{barberId}") { backStackEntry ->

            val barberId =
                backStackEntry.arguments?.getString("barberId") ?: ""

            BookingScreen(
                barberId = barberId
            )
        }

        composable("my_bookings") {
            MyBookingsScreen()
        }

        composable("customer_profile") {
            CustomerProfileScreen()
        }

        composable("appointment_history") {
            AppointmentHistoryScreen()
        }

        composable("review") {
            ReviewScreen()
        }

        composable("barber_search") {
            BarberSearchScreen(navController)
        }

        // 🔥 Barber Profile with barberId
        composable("barber_profile/{barberId}") { backStackEntry ->

            val barberId =
                backStackEntry.arguments?.getString("barberId") ?: ""

            BarberProfileScreen(
                navController = navController,
                barberId = barberId
            )
        }

        composable("favorite_barbers") {
            FavoriteBarbersScreen(navController)
        }

        composable("barber_reviews") {
            BarberReviewsScreen()
        }
    }
}