package com.example.avto.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
// ИМПОРТЫ ДЛЯ ИСПРАВЛЕНИЯ ОШИБОК:
import com.example.avto.FuelViewModelFactory
import com.example.avto.data.repository.FirebaseRepository
import com.example.avto.presentation.screens.*
import com.example.avto.presentation.viewmodel.AuthViewModel
import com.example.avto.presentation.viewmodel.FuelViewModel

@Composable
fun AppNavigation(repository: FirebaseRepository) {
    val navController = rememberNavController()
    val factory = FuelViewModelFactory(repository)

    NavHost(navController = navController, startDestination = "auth") {
        composable("auth") {
            val authViewModel: AuthViewModel = viewModel(factory = factory)
            AuthScreen(navController, authViewModel)
        }
        composable("main") {
            val fuelViewModel: FuelViewModel = viewModel(factory = factory)
            MainScreen(navController, fuelViewModel)
        }
        composable("add_fuel") {
            val fuelViewModel: FuelViewModel = viewModel(factory = factory)
            AddEditFuelFillScreen(navController, fuelViewModel)
        }

        // ДОБАВЬТЕ ЭТОТ БЛОК:
        composable("statistics") {
            val fuelViewModel: FuelViewModel = viewModel(factory = factory)
            StatisticsScreen(navController, fuelViewModel)
        }
    }
}