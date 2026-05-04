package com.example.lab_3.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.lab_3.data.Habit
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    navController: NavController,
    viewModel: HabitViewModel,
    habitId: Int
) {
    var habit by remember { mutableStateOf<Habit?>(null) }
    val history by viewModel.getHabitHistoryFlow(habitId).collectAsState(initial = emptyList())

    LaunchedEffect(habitId) {
        habit = viewModel.getHabit(habitId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(habit?.name ?: "Detalles") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        viewModel.deleteHabit(habitId)
                        navController.popBackStack() 
                    }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar Hábito", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { paddingValues ->
        if (habit == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Tarjeta de estadísticas
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(habit!!.color).copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Descripción: ${habit!!.description}", style = MaterialTheme.typography.bodyLarge)
                        Divider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Racha Actual: ${habit!!.currentStreak} 🔥", fontWeight = FontWeight.Bold)
                            Text("Mejor Racha: ${habit!!.highestStreak} 🌟", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text("Historial (Días Completados)", style = MaterialTheme.typography.titleMedium)

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val completedDays = history.filter { it.isCompleted }
                    if (completedDays.isEmpty()) {
                        item {
                            Text("Aún no has completado este hábito.", color = MaterialTheme.colorScheme.outline)
                        }
                    } else {
                        items(completedDays) { entry ->
                            val date = LocalDate.ofEpochDay(entry.dateEpochDay)
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(date.toString(), fontWeight = FontWeight.Medium)
                                    Text("✅", color = Color.Green)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
