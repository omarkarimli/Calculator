package com.omarkarimli.calculator.domain.usecase.history

import com.omarkarimli.calculator.domain.model.HistoryItem
import com.omarkarimli.calculator.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveHistoryUseCase @Inject constructor(private val repository: HistoryRepository) {
    operator fun invoke(): Flow<List<HistoryItem>> = repository.observeHistory()
}

class AddHistoryUseCase @Inject constructor(private val repository: HistoryRepository) {
    suspend operator fun invoke(
        expression: String,
        result: String,
        timestamp: Long = System.currentTimeMillis(),
    ): Long? {
        if (expression.isBlank() || result.isBlank() || expression == result) return null
        return repository.add(expression, result, timestamp)
    }
}

class DeleteHistoryItemUseCase @Inject constructor(private val repository: HistoryRepository) {
    suspend operator fun invoke(id: Long) = repository.delete(id)
}

/** Puts a deleted item back with its original id and timestamp (undo). */
class RestoreHistoryItemUseCase @Inject constructor(private val repository: HistoryRepository) {
    suspend operator fun invoke(item: HistoryItem) = repository.restore(item)
}

class ClearHistoryUseCase @Inject constructor(private val repository: HistoryRepository) {
    suspend operator fun invoke() = repository.clear()
}
