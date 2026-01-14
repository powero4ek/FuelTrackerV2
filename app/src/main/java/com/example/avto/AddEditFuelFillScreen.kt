package com.example.avto.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.avto.presentation.viewmodel.FuelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditFuelFillScreen(navController: NavController, viewModel: FuelViewModel) {
    var mileage by remember { mutableStateOf("") }
    var liters by remember { mutableStateOf("") }
    var pricePerLiter by remember { mutableStateOf("") }
    var stationName by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }
    var isFullTank by remember { mutableStateOf(false) }

    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Новая заправка", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, "Назад")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFE1E1), Color(0xFFE2D1F9)))).padding(padding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        StyledTextField(mileage, { mileage = it }, "Пробег (км)", Icons.Default.DirectionsCar)
                        StyledTextField(liters, { liters = it }, "Литры", Icons.Default.LocalGasStation)
                        StyledTextField(pricePerLiter, { pricePerLiter = it }, "Цена (₽/л)", Icons.Default.Payments)
                        StyledTextField(stationName, { stationName = it }, "Название АЗС", Icons.Default.Place, false)
                        StyledTextField(comment, { comment = it }, "Комментарий", Icons.Default.EditNote, false)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = isFullTank, onCheckedChange = { isFullTank = it })
                            Text("Полный бак", color = Color(0xFF4A4E69))
                        }
                    }
                }

                errorMessage?.let { Text(it, color = Color.Red, fontSize = 14.sp, modifier = Modifier.padding(8.dp)) }

                Button(
                    onClick = {
                        // Исправлено: передаем mileageStr, litersStr, priceStr как строки
                        viewModel.addFuelFill(
                            mileageStr = mileage,
                            litersStr = liters,
                            priceStr = pricePerLiter,
                            stationName = stationName,
                            comment = comment,
                            isFullTank = isFullTank,
                            onSuccess = { navController.popBackStack() }
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF92A9BD)),
                    enabled = !isLoading
                ) {
                    if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    else Text("Сохранить", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StyledTextField(value: String, onValueChange: (String) -> Unit, label: String, icon: ImageVector, isNumeric: Boolean = true) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, null, modifier = Modifier.size(20.dp), tint = Color(0xFF92A9BD)) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = if (isNumeric) KeyboardType.Decimal else KeyboardType.Text),
        singleLine = true
    )
}