package com.omarkarimli.calculator.domain.usecase.memory

import com.omarkarimli.calculator.domain.repository.MemoryRepository
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import javax.inject.Inject

enum class MemoryOperation { CLEAR, ADD, SUBTRACT, STORE }

class ObserveMemoryUseCase @Inject constructor(private val repository: MemoryRepository) {
    operator fun invoke(): Flow<Double?> = repository.memory
}

class RecallMemoryUseCase @Inject constructor(private val repository: MemoryRepository) {
    suspend operator fun invoke(): Double? = repository.current()
}

/**
 * Updates the memory register with the current value. Sums use decimal arithmetic so that,
 * for example, M+ 0.1 three times recalls exactly 0.3.
 *
 * @return false when the operation needs a value but [value] is null (invalid expression).
 */
class UpdateMemoryUseCase @Inject constructor(private val repository: MemoryRepository) {
    suspend operator fun invoke(operation: MemoryOperation, value: Double?): Boolean {
        if (operation == MemoryOperation.CLEAR) {
            repository.set(null)
            return true
        }
        if (value == null || value.isNaN() || value.isInfinite()) return false
        val current = repository.current()
        val newValue = when (operation) {
            MemoryOperation.STORE -> value
            MemoryOperation.ADD -> add(current ?: 0.0, value)
            MemoryOperation.SUBTRACT -> add(current ?: 0.0, -value)
            MemoryOperation.CLEAR -> error("handled above")
        }
        if (newValue.isInfinite()) return false
        repository.set(newValue)
        return true
    }

    private fun add(a: Double, b: Double): Double = BigDecimal(a.toString()).add(BigDecimal(b.toString())).toDouble()
}
