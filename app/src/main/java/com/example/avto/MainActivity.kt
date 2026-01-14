package com.example.avto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.avto.data.repository.FirebaseRepository
import com.example.avto.presentation.navigation.AppNavigation
import com.example.avto.ui.theme.AvtoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Создаем экземпляр репозитория
        val repository = FirebaseRepository(this)

        setContent {
            AvtoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Теперь передаем repository, ошибка "Too many arguments" исчезнет
                    AppNavigation(repository = repository)
                }
            }
        }
    }
}