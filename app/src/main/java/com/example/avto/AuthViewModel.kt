package com.example.avto.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun login(email: String, pass: String, onSuccess: () -> Unit) {
        if (email.isBlank() || pass.isBlank()) {
            _errorMessage.value = "Заполните все поля"
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        auth.signInWithEmailAndPassword(email.trim(), pass.trim())
            .addOnCompleteListener { task ->
                _isLoading.value = false
                if (task.isSuccessful) {
                    onSuccess()
                } else {
                    _errorMessage.value = translateFirebaseError(task.exception?.message)
                }
            }
    }

    fun register(email: String, pass: String, onSuccess: () -> Unit) {
        if (email.isBlank() || pass.isBlank()) {
            _errorMessage.value = "Заполните все поля"
            return
        }
        if (pass.length < 6) {
            _errorMessage.value = "Пароль слишком короткий (мин. 6 симв.)"
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        auth.createUserWithEmailAndPassword(email.trim(), pass.trim())
            .addOnCompleteListener { task ->
                _isLoading.value = false
                if (task.isSuccessful) {
                    onSuccess()
                } else {
                    _errorMessage.value = translateFirebaseError(task.exception?.message)
                }
            }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    private fun translateFirebaseError(message: String?): String {
        val msg = message ?: ""
        return when {
            msg.contains("badly formatted", true) || msg.contains("invalid email", true) -> "Неверный формат почты"
            msg.contains("already in use", true) -> "Эта почта уже зарегистрирована"
            msg.contains("weak-password", true) -> "Слишком слабый пароль"
            msg.contains("user-not-found", true) -> "Пользователь не найден"
            msg.contains("wrong-password", true) || msg.contains("invalid-credential", true) -> "Неверный логин или пароль"
            msg.contains("network-request-failed", true) -> "Ошибка сети. Проверьте интернет"
            else -> "Ошибка доступа. Проверьте данные"
        }
    }
}