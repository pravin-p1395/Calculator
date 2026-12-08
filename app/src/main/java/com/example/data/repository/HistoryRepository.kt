package com.example.data.repository

import com.example.data.local.CalculationHistoryDao
import com.example.data.local.CalculationHistoryEntity
import com.example.domain.model.ToolId
import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val dao: CalculationHistoryDao) {

    val allHistory: Flow<List<CalculationHistoryEntity>> = dao.getAllHistory()

    suspend fun saveCalculation(
        tool: ToolId,
        expression: String,
        result: String
    ) {
        if (expression.isBlank() || result.isBlank()) return
        dao.insert(
            CalculationHistoryEntity(
                toolId = tool.name,
                toolTitle = tool.title,
                category = tool.category.label,
                expression = expression,
                result = result,
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteById(id: Long) {
        dao.deleteById(id)
    }

    suspend fun clearAll() {
        dao.clearAll()
    }
}
