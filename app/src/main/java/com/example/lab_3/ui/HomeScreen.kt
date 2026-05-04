package com.example.lab_3.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.lab_3.data.Habit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HabitViewModel
) {
    val habits by viewModel.habits.collectAsState()
    val currentFilter by viewModel.filter.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Hábitos") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(Screen.AddEditHabit.createRoute()) }) {
                Icon(Icons.Filled.Add, contentDescription = "Añadir Hábito")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Filtros
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FilterChip(
                    selected = currentFilter == HabitFilter.ALL,
                    onClick = { viewModel.setFilter(HabitFilter.ALL) },
                    label = { Text("Todos") }
                )
                FilterChip(
                    selected = currentFilter == HabitFilter.COMPLETED,
                    onClick = { viewModel.setFilter(HabitFilter.COMPLETED) },
                    label = { Text("Completados") }
                )
                FilterChip(
                    selected = currentFilter == HabitFilter.PENDING,
                    onClick = { viewModel.setFilter(HabitFilter.PENDING) },
                    label = { Text("Pendientes") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Lista de Hábitos
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(habits, key = { it.id }) { habit ->
                    HabitItem(
                        habit = habit,
                        viewModel = viewModel,
                        currentFilter = currentFilter,
                        onClick = {
                            navController.navigate(Screen.HabitDetail.createRoute(habit.id))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun HabitItem(
    habit: Habit,
    viewModel: HabitViewModel,
    currentFilter: HabitFilter,
    onClick: () -> Unit
) {
    val isCompletedFlow = remember(habit.id) { viewModel.isHabitCompletedTodayFlow(habit.id) }
    val isCompleted by isCompletedFlow.collectAsState(initial = false)

    val actualCompleted = isCompleted ?: false

    // Aplicar filtros
    if (currentFilter == HabitFilter.COMPLETED && !actualCompleted) return
    if (currentFilter == HabitFilter.PENDING && actualCompleted) return

    val containerColor = if (actualCompleted) Color(habit.color).copy(alpha = 0.8f) else MaterialTheme.colorScheme.surfaceVariant

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (actualCompleted) Color.White else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Racha actual: ${habit.currentStreak} 🔥",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (actualCompleted) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = {
                    viewModel.toggleHabitCompleted(habit, isCompleted = !actualCompleted)
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Completar",
                    tint = if (actualCompleted) Color.White else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}
