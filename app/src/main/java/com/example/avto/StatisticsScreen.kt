package com.example.avto.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.avto.presentation.viewmodel.FuelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(navController: NavController, viewModel: FuelViewModel) {
    val stats by viewModel.statistics.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Аналитика", fontWeight = FontWeight.ExtraBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFFFFE1E1), Color(0xFFE2D1F9))))
                .padding(padding)
        ) {
            stats?.let { s ->
                Column(modifier = Modifier.padding(16.dp)) {
                    // Главная карточка с расходом
                    MainStatCard(
                        label = "Средний расход",
                        value = "${String.format("%.1f", s.averageConsumption)}",
                        unit = "л / 100 км",
                        icon = Icons.Default.LocalGasStation
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Сетка с остальными данными
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item { MinorStatCard("Пробег", "${s.totalDistanceKm.toInt()} км", Icons.Default.Route) }
                        item { MinorStatCard("Затраты", "${s.totalCost.toInt()} ₽", Icons.Default.Payments) }
                        item { MinorStatCard("Всего литров", "${String.format("%.1f", s.totalLiters)} л", Icons.Default.EvStation) }
                        item { MinorStatCard("Цена 1 км", "${String.format("%.2f", s.averageCostPerKm)} ₽", Icons.Default.TrendingUp) }
                        item { MinorStatCard("Заправок", "${s.fillCount}", Icons.Default.History) }
                    }
                }
            } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Нет данных для отображения", color = Color.Gray)
            }
        }
    }
}

@Composable
fun MainStatCard(label: String, value: String, unit: String, icon: ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(Color(0xFFE2D1F9), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = Color(0xFF4A4E69), modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(label, fontSize = 14.sp, color = Color.Gray)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(value, fontSize = 32.sp, fontWeight = FontWeight.Black, color = Color(0xFF2D3436))
                    Text(unit, fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp), color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun MinorStatCard(label: String, value: String, icon: ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, null, tint = Color(0xFF92A9BD), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4A4E69))
        }
    }
}