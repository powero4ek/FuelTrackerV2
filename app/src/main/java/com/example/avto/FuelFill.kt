package com.example.avto.data.model

import com.google.firebase.database.Exclude
import com.google.firebase.database.IgnoreExtraProperties
import java.text.SimpleDateFormat
import java.util.*

@IgnoreExtraProperties
data class FuelFill(
    val id: String = "",
    val userId: String = "",
    val dateTime: String = "",
    val mileage: Double = 0.0,
    val liters: Double = 0.0,
    val pricePerLiter: Double = 0.0,
    val stationName: String? = null,
    val comment: String? = null,
    val isFullTank: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    @get:Exclude
    val totalCost: Double
        get() = liters * pricePerLiter

    @get:Exclude
    val formattedDate: String
        get() = try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            val date = inputFormat.parse(dateTime)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            if (dateTime.length >= 10) dateTime.substring(0, 10) else dateTime
        }
}