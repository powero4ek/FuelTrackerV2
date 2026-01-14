package com.example.avto.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.avto.data.model.FuelFill
import com.example.avto.presentation.viewmodel.FuelViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(navController: NavController, viewModel: FuelViewModel) {
    val fuelFills by viewModel.fuelFills.collectAsState()
    val stats by viewModel.statistics.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Мои заправки", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { navController.navigate("statistics") }) {
                        Icon(Icons.Default.BarChart, "Статистика")
                    }
                    IconButton(onClick = {
                        FirebaseAuth.getInstance().signOut()
                        navController.navigate("auth") { popUpTo(0) }
                    }) {
                        Icon(Icons.Default.ExitToApp, "Выход")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("add_fuel") },
                containerColor = Color(0xFF92A9BD),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, "Добавить")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFE1E1), Color(0xFFE2D1F9)))).padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp)
            ) {
                item {
                    stats?.let { s ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF4A4E69))
                        ) {
                            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Средний расход", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                                Text(
                                    text = "${String.format("%.1f", s.averageConsumption)} л/100км",
                                    color = Color.White,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // ПРОГРЕСС-БАР РАСХОДА (0.0 до 20.0 л)
                                val progress = (s.averageConsumption / 20f).coerceIn(0.0, 1.0).toFloat()
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth().height(8.dp),
                                    color = if (progress > 0.6f) Color(0xFFFFC0D9) else Color(0xFF92A9BD),
                                    trackColor = Color.White.copy(alpha = 0.1f),
                                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text("Пробег", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                        Text("${s.totalDistanceKm.toInt()} км", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Затраты", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                        Text("${s.totalCost.toInt()} ₽", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                items(fuelFills) { fill ->
                    FuelCard(fill, onDelete = { viewModel.deleteFuelFill(fill.id) })
                }
            }
        }
    }
}

@Composable
fun FuelCard(fuelFill: FuelFill, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(fuelFill.formattedDate, fontSize = 12.sp, color = Color.Gray)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${fuelFill.liters} л",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2D3436)
                    )
                    if (fuelFill.isFullTank) {
                        Surface(
                            modifier = Modifier.padding(start = 8.dp),
                            color = Color(0xFFE2D1F9),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "Полный бак",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4A4E69)
                            )
                        }
                    }
                }

                // Отображение АЗС
                if (!fuelFill.stationName.isNullOrBlank()) {
                    Text(
                        fuelFill.stationName,
                        fontSize = 14.sp,
                        color = Color(0xFF92A9BD),
                        fontWeight = FontWeight.Medium
                    )
                }

                // ДОБАВЛЕНО: Отображение комментария
                if (!fuelFill.comment.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Notes,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            fuelFill.comment,
                            fontSize = 13.sp,
                            color = Color(0xFF636E72),
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${fuelFill.totalCost.toInt()} ₽",
                    fontSize = 21.sp,
                    color = Color(0xFF4A4E69),
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "${fuelFill.mileage.toInt()} км",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Default.Delete,
                        "Удалить",
                        tint = Color(0xFFFF7675),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}