package com.example.lab_3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lab_3.data.HabitDatabase
import com.example.lab_3.ui.AddEditHabitScreen
import com.example.lab_3.ui.HabitDetailScreen
import com.example.lab_3.ui.HabitViewModel
import com.example.lab_3.ui.HabitViewModelFactory
import com.example.lab_3.ui.HomeScreen
import com.example.lab_3.ui.Screen
import com.example.lab_3.ui.theme.Lab3Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab3Theme {
                val database = HabitDatabase.getDatabase(this)
                val factory = HabitViewModelFactory(database.habitDao())
                val habitViewModel: HabitViewModel = viewModel(factory = factory)

                Surface(color = MaterialTheme.colorScheme.background) {
                    HabitApp(habitViewModel)
                }
            }
        }
    }
}

@Composable
fun HabitApp(viewModel: HabitViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(navController, viewModel)
        }
        composable(
            route = "add_edit_habit?habitId={habitId}",
            arguments = listOf(navArgument("habitId") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getInt("habitId")
            AddEditHabitScreen(navController, viewModel, habitId)
        }
        composable(
            route = "habit_detail/{habitId}",
            arguments = listOf(navArgument("habitId") { type = NavType.IntType })
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getInt("habitId") ?: return@composable
            HabitDetailScreen(navController, viewModel, habitId)
        }
    }
}