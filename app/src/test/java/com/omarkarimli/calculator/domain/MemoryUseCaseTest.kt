package com.omarkarimli.calculator.domain

import com.omarkarimli.calculator.domain.repository.MemoryRepository
import com.omarkarimli.calculator.domain.usecase.memory.MemoryOperation
import com.omarkarimli.calculator.domain.usecase.memory.RecallMemoryUseCase
import com.omarkarimli.calculator.domain.usecase.memory.UpdateMemoryUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class FakeMemoryRepository : MemoryRepository {
    private val state = MutableStateFlow<Double?>(null)
    override val memory: StateFlow<Double?> = state
    override suspend fun current(): Double? = state.value
    override suspend fun set(value: Double?) { state.value = value }
}

class MemoryUseCaseTest {
    private val repo = FakeMemoryRepository()
    private val update = UpdateMemoryUseCase(repo)
    private val recall = RecallMemoryUseCase(repo)

    @Test fun storeAddSubtractClear() = runBlocking {
        assertNull(recall())
        update(MemoryOperation.STORE, 10.0)
        assertEquals(10.0, recall()!!, 0.0)
        update(MemoryOperation.ADD, 5.0)
        assertEquals(15.0, recall()!!, 0.0)
        update(MemoryOperation.SUBTRACT, 20.0)
        assertEquals(-5.0, recall()!!, 0.0)
        update(MemoryOperation.CLEAR, null)
        assertNull(recall())
    }

    @Test fun addOnEmptyMemoryStartsFromZero() = runBlocking {
        update(MemoryOperation.ADD, 3.0)
        assertEquals(3.0, recall()!!, 0.0)
        update(MemoryOperation.SUBTRACT, 1.0)
        assertEquals(2.0, recall()!!, 0.0)
    }

    @Test fun decimalSumsAreExact() = runBlocking {
        repeat(3) { update(MemoryOperation.ADD, 0.1) }
        assertEquals(0.3, recall()!!, 0.0)
    }

    @Test fun invalidValueIsRejected() = runBlocking {
        update(MemoryOperation.STORE, 7.0)
        assertFalse(update(MemoryOperation.ADD, null))
        assertFalse(update(MemoryOperation.STORE, Double.NaN))
        assertEquals(7.0, recall()!!, 0.0)
    }
}
