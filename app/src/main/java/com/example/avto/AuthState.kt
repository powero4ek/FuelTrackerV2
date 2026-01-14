package com.example.avto.presentation.model

sealed class AuthState {
    object Loading : AuthState()
    // Проверь написание: Authenticated (без лишних 'i')
    data class Authenticated(val userId: String) : AuthState()
    // Проверь написание: Unauthenticated
    object Unauthenticated : AuthState()
    data class Error(val message: String) : AuthState()
}