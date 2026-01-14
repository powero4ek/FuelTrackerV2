package com.example.avto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
// Пакет может отличаться, проверь где лежит твой FirebaseRepository
import com.example.avto.data.repository.FirebaseRepository
import com.example.avto.presentation.viewmodel.AuthViewModel
import com.example.avto.presentation.viewmodel.FuelViewModel

class FuelViewModelFactory(private val repository: FirebaseRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(FuelViewModel::class.java) -> {
                FuelViewModel(repository) as T
            }
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                // AuthViewModel не требует репозитория в нашей текущей реализации
                AuthViewModel() as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}