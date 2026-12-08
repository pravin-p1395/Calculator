package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class CalculationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val toolId: String,
    val toolTitle: String,
    val category: String,
    val expression: String,
    val result: String,
    val timestampMillis: Long = System.currentTimeMillis()
)
