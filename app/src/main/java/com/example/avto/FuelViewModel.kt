package com.example.avto.presentation.viewmodel

import androidx.lifecycle.ViewModel // Используем обычный ViewModel
import androidx.lifecycle.viewModelScope
import com.example.avto.data.model.FuelFill
import com.example.avto.data.repository.FirebaseRepository
import com.example.avto.data.repository.FuelStatistics
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Принимаем repository напрямую через конструктор
class FuelViewModel(private val repository: FirebaseRepository) : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    private val _fuelFills = MutableStateFlow<List<FuelFill>>(emptyList())
    val fuelFills = _fuelFills.asStateFlow()

    private val _statistics = MutableStateFlow<FuelStatistics?>(null)
    val statistics = _statistics.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    init {
        loadFuelFills()
    }

    fun loadFuelFills() {
        viewModelScope.launch {
            repository.getFuelFillsFlow().collect { fills ->
                _fuelFills.value = fills
                _statistics.value = repository.calculateStatistics(fills)
            }
        }
    }

    fun addFuelFill(
        mileageStr: String,
        litersStr: String,
        priceStr: String,
        stationName: String?,
        comment: String?,
        isFullTank: Boolean,
        onSuccess: () -> Unit
    ) {
        val mileage = mileageStr.toDoubleOrNull()
        val liters = litersStr.toDoubleOrNull()
        val price = priceStr.toDoubleOrNull()

        if (mileage == null || liters == null || price == null) {
            _errorMessage.value = "Пожалуйста, введите корректные числа"
            return
        }

        if (mileage <= 0 || liters <= 0 || price <= 0) {
            _errorMessage.value = "Значения должны быть больше нуля"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val latest = repository.getLatestFuelFill()
                if (latest != null && mileage <= latest.mileage) {
                    _errorMessage.value = "Пробег должен быть больше предыдущего (${latest.mileage.toInt()} км)"
                    return@launch
                }

                val fill = FuelFill(
                    userId = auth.currentUser?.uid ?: "",
                    dateTime = repository.getCurrentDateTime(),
                    mileage = mileage,
                    liters = liters,
                    pricePerLiter = price,
                    stationName = stationName,
                    comment = comment,
                    isFullTank = isFullTank
                )
                repository.addFuelFill(fill)
                _errorMessage.value = null
                onSuccess()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка сохранения: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteFuelFill(id: String) {
        viewModelScope.launch {
            repository.deleteFuelFill(id)
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}