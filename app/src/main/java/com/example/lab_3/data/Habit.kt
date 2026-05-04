package com.example.lab_3.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val description: String,
    val color: Long, // Almacenar el color como un valor numérico (Color.value.toLong())
    val currentStreak: Int = 0,
    val highestStreak: Int = 0,
    val createdAtEpochDay: Long
)
