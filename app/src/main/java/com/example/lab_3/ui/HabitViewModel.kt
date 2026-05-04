package com.example.lab_3.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lab_3.data.Habit
import com.example.lab_3.data.HabitDao
import com.example.lab_3.data.HabitHistory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

enum class HabitFilter {
    ALL, COMPLETED, PENDING
}

class HabitViewModel(private val habitDao: HabitDao) : ViewModel() {

    private val _filter = MutableStateFlow(HabitFilter.ALL)
    val filter: StateFlow<HabitFilter> = _filter

    // Flujo de todos los hábitos
    private val _habits = habitDao.getAllHabits()

    // Para saber el estado de completado de HOY para cada hábito, necesitamos combinar los hábitos con su historial de hoy.
    // Esto lo haremos más fácil en la UI, pero el ViewModel manejará la lógica de marcar/desmarcar.

    val habits = _habits.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setFilter(filter: HabitFilter) {
        _filter.value = filter
    }

    fun addHabit(name: String, description: String, color: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val habit = Habit(
                name = name,
                description = description,
                color = color,
                createdAtEpochDay = LocalDate.now().toEpochDay()
            )
            habitDao.insertHabit(habit)
        }
    }

    fun updateHabit(habit: Habit) {
        viewModelScope.launch(Dispatchers.IO) {
            habitDao.updateHabit(habit)
        }
    }

    fun deleteHabit(habitId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            habitDao.deleteHabit(habitId)
        }
    }

    suspend fun getHabit(habitId: Int): Habit? {
        return withContext(Dispatchers.IO) {
            habitDao.getHabitById(habitId)
        }
    }

    fun toggleHabitCompleted(habit: Habit, dateEpochDay: Long = LocalDate.now().toEpochDay(), isCompleted: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            // Guardar el historial
            val history = HabitHistory(
                habitId = habit.id,
                dateEpochDay = dateEpochDay,
                isCompleted = isCompleted
            )
            habitDao.insertHabitHistory(history)

            // Lógica simple de rachas
            var newStreak = habit.currentStreak
            if (isCompleted) {
                newStreak += 1
            } else {
                newStreak = maxOf(0, newStreak - 1)
            }
            
            val newHighestStreak = maxOf(habit.highestStreak, newStreak)

            val updatedHabit = habit.copy(
                currentStreak = newStreak,
                highestStreak = newHighestStreak
            )
            habitDao.updateHabit(updatedHabit)
        }
    }
    
    fun getHabitHistoryFlow(habitId: Int): Flow<List<HabitHistory>> {
        return habitDao.getHabitHistory(habitId)
    }

    fun isHabitCompletedTodayFlow(habitId: Int): Flow<Boolean?> {
        return habitDao.isHabitCompletedOnDate(habitId, LocalDate.now().toEpochDay())
    }
}

class HabitViewModelFactory(private val habitDao: HabitDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HabitViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HabitViewModel(habitDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
