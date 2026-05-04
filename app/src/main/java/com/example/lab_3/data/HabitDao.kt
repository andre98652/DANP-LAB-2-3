package com.example.lab_3.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertHabit(habit: Habit): Long

    @Update
    fun updateHabit(habit: Habit): Int

    @Query("DELETE FROM habits WHERE id = :habitId")
    fun deleteHabit(habitId: Int): Int

    @Query("SELECT * FROM habits")
    fun getAllHabits(): Flow<List<Habit>>

    @Query("SELECT * FROM habits WHERE id = :habitId")
    fun getHabitById(habitId: Int): Habit?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertHabitHistory(history: HabitHistory): Long

    @Query("SELECT * FROM habit_history WHERE habitId = :habitId ORDER BY dateEpochDay DESC")
    fun getHabitHistory(habitId: Int): Flow<List<HabitHistory>>

    @Query("SELECT isCompleted FROM habit_history WHERE habitId = :habitId AND dateEpochDay = :dateEpochDay")
    fun isHabitCompletedOnDate(habitId: Int, dateEpochDay: Long): Flow<Boolean?>
}
