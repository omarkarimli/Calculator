package com.omarkarimli.calculator.data.repository

import com.omarkarimli.calculator.data.local.HistoryDao
import com.omarkarimli.calculator.data.local.HistoryEntity
import com.omarkarimli.calculator.domain.model.HistoryItem
import com.omarkarimli.calculator.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepositoryImpl @Inject constructor(
    private val dao: HistoryDao,
) : HistoryRepository {

    override fun observeHistory(): Flow<List<HistoryItem>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun add(expression: String, result: String, timestamp: Long): Long {
        val id = dao.insert(HistoryEntity(expression = expression, result = result, timestamp = timestamp))
        dao.trim(MAX_ENTRIES)
        return id
    }

    override suspend fun restore(item: HistoryItem) {
        dao.insert(HistoryEntity(item.id, item.expression, item.result, item.timestamp))
    }

    override suspend fun delete(id: Long) = dao.delete(id)

    override suspend fun clear() = dao.clear()

    private fun HistoryEntity.toDomain() = HistoryItem(id, expression, result, timestamp)

    private companion object {
        const val MAX_ENTRIES = 500
    }
}
