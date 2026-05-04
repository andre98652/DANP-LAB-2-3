package com.example.lab_3.ui

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddEditHabit : Screen("add_edit_habit?habitId={habitId}") {
        fun createRoute(habitId: Int? = null): String {
            return if (habitId != null) "add_edit_habit?habitId=$habitId" else "add_edit_habit"
        }
    }
    object HabitDetail : Screen("habit_detail/{habitId}") {
        fun createRoute(habitId: Int): String {
            return "habit_detail/$habitId"
        }
    }
}
