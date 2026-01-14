package com.example.avto.data.repository

import android.content.Context
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await // Обязательно для работы метода .await()
import com.example.avto.data.model.FuelFill
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.text.SimpleDateFormat
import java.util.*

data class FuelStatistics(
    val totalDistanceKm: Double = 0.0,
    val totalLiters: Double = 0.0,
    val totalCost: Double = 0.0,
    val averageConsumption: Double = 0.0,
    val averageCostPerKm: Double = 0.0,
    val fillCount: Int = 0
)

class FirebaseRepository(context: Context) {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    private fun getUserRef(): DatabaseReference? {
        val uid = auth.currentUser?.uid ?: return null
        return database.child("users").child(uid).child("fills")
    }

    fun getFuelFillsFlow(): Flow<List<FuelFill>> = callbackFlow {
        val ref = getUserRef()
        if (ref == null) {
            trySend(emptyList())
            return@callbackFlow
        }

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val fills = snapshot.children.mapNotNull { it.getValue(FuelFill::class.java) }
                    .sortedByDescending { it.dateTime }
                trySend(fills)
            }
            override fun onCancelled(error: DatabaseError) {
                // Вместо того чтобы кидать исключение, просто закрываем поток или логируем
                // close(error.toException()) // УДАЛИТЕ ИЛИ ЗАКОММЕНТИРУЙТЕ ЭТО, если оно вызывает краш
                println("Firebase Error: ${error.message}") // Просто выводим в консоль
                close() // Безопасно закрываем flow
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    suspend fun addFuelFill(fill: FuelFill) {
        val ref = getUserRef()?.push() ?: return
        val finalFill = fill.copy(id = ref.key ?: "")
        ref.setValue(finalFill).await()
    }

    suspend fun deleteFuelFill(id: String) {
        getUserRef()?.child(id)?.removeValue()?.await()
    }

    suspend fun getLatestFuelFill(): FuelFill? {
        val snapshot = getUserRef()?.get()?.await() ?: return null
        return snapshot.children.mapNotNull { it.getValue(FuelFill::class.java) }
            .maxByOrNull { it.dateTime }
    }

    fun getCurrentDateTime(): String {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).format(Date())
    }

    fun calculateStatistics(fills: List<FuelFill>): FuelStatistics {
        if (fills.isEmpty()) return FuelStatistics()
        val sorted = fills.sortedBy { it.mileage }

        val totalCost = fills.sumOf { it.totalCost }
        val totalLiters = fills.sumOf { it.liters }
        val overallDistance = if (sorted.size > 1) sorted.last().mileage - sorted.first().mileage else 0.0

        var avgCons = 0.0
        if (overallDistance > 0) {
            // Расчет расхода (литры со второй заправки / дистанцию)
            val litersForConsumption = fills.sortedBy { it.dateTime }.drop(1).sumOf { it.liters }
            avgCons = (litersForConsumption / overallDistance) * 100
        }

        return FuelStatistics(
            totalDistanceKm = overallDistance,
            totalLiters = totalLiters,
            totalCost = totalCost,
            averageConsumption = avgCons,
            averageCostPerKm = if (overallDistance > 0) totalCost / overallDistance else 0.0,
            fillCount = fills.size
        )
    }
    // Внутри класса FirebaseRepository
    suspend fun signIn(email: String, password: String): Result<com.google.firebase.auth.FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Result.success(result.user!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUp(email: String, password: String, displayName: String): Result<com.google.firebase.auth.FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user!!

            // Обновляем имя профиля (displayName)
            val profileUpdates = com.google.firebase.auth.userProfileChangeRequest {
                this.displayName = displayName
            }
            user.updateProfile(profileUpdates).await()

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut() {
        auth.signOut()
    }
}