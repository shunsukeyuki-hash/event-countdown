package com.example.eventcountdown.data.repository

import com.example.eventcountdown.data.dao.EventDao
import com.example.eventcountdown.data.database.AppDatabase
import com.example.eventcountdown.data.model.EventEntity
import com.example.eventcountdown.domain.CountdownEvent
import com.example.eventcountdown.domain.DateCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDate

class EventRepository(private val eventDao: EventDao) {

    /**
     * 空データチェックと初期サンプルデータ投入（確実性担保）
     */
    suspend fun ensureInitialData() = withContext(Dispatchers.IO) {
        if (eventDao.getCount() == 0) {
            eventDao.insertAll(AppDatabase.INITIAL_EVENTS)
        }
    }

    /**
     * 今日以降のイベントを日付昇順で取得し、CountdownEventにマッピングしたFlowを返す
     */
    fun getActiveEventsFlow(): Flow<List<CountdownEvent>> {
        val today = LocalDate.now()
        val todayString = today.toString()
        return eventDao.getActiveEventsFlow(todayString).map { entities ->
            val currentToday = LocalDate.now()
            entities.map { entity ->
                val date = entity.toLocalDate()
                val daysRemaining = DateCalculator.calculateDaysRemaining(date, currentToday)
                CountdownEvent(
                    id = entity.id,
                    title = entity.title,
                    date = date,
                    daysRemaining = daysRemaining,
                    daysRemainingText = DateCalculator.formatDaysRemaining(daysRemaining),
                    dateTextForList = DateCalculator.formatForList(date),
                    dateTextForWidget = DateCalculator.formatForWidget(date),
                    isUrgent = DateCalculator.isUrgent(daysRemaining)
                )
            }
        }
    }

    /**
     * ウィジェット用：今日以降の直近最大3件を取得する
     */
    suspend fun getActiveEventsForWidget(limit: Int = 3): List<CountdownEvent> = withContext(Dispatchers.IO) {
        val today = LocalDate.now()
        val todayString = today.toString()
        val entities = eventDao.getActiveEventsWithLimit(todayString, limit)
        entities.map { entity ->
            val date = entity.toLocalDate()
            val daysRemaining = DateCalculator.calculateDaysRemaining(date, today)
            CountdownEvent(
                id = entity.id,
                title = entity.title,
                date = date,
                daysRemaining = daysRemaining,
                daysRemainingText = DateCalculator.formatDaysRemaining(daysRemaining),
                dateTextForList = DateCalculator.formatForList(date),
                dateTextForWidget = DateCalculator.formatForWidget(date),
                isUrgent = DateCalculator.isUrgent(daysRemaining)
            )
        }
    }

    /**
     * IDからイベントを1件取得
     */
    suspend fun getEventById(id: Long): EventEntity? = withContext(Dispatchers.IO) {
        eventDao.getEventById(id)
    }

    /**
     * イベントを保存（新規作成または更新）
     */
    suspend fun saveEvent(id: Long?, title: String, date: LocalDate): Long = withContext(Dispatchers.IO) {
        val trimmedTitle = title.trim()
        if (id == null || id == 0L) {
            val newEntity = EventEntity.from(id = 0, title = trimmedTitle, date = date)
            eventDao.insert(newEntity)
        } else {
            val updatedEntity = EventEntity.from(id = id, title = trimmedTitle, date = date)
            eventDao.update(updatedEntity)
            id
        }
    }

    /**
     * イベントを削除
     */
    suspend fun deleteEvent(id: Long) = withContext(Dispatchers.IO) {
        eventDao.deleteById(id)
    }
}
