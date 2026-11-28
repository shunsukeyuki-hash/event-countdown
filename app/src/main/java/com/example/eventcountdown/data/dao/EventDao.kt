package com.example.eventcountdown.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.eventcountdown.data.model.EventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {

    /**
     * 今日以降のイベントを日付が近い順にFlowで取得する
     */
    @Query("SELECT * FROM events WHERE date >= :todayString ORDER BY date ASC, id ASC")
    fun getActiveEventsFlow(todayString: String): Flow<List<EventEntity>>

    /**
     * 今日以降のイベントを日付が近い順に同期取得する（ウィジェット更新用）
     */
    @Query("SELECT * FROM events WHERE date >= :todayString ORDER BY date ASC, id ASC")
    suspend fun getActiveEventsSync(todayString: String): List<EventEntity>

    /**
     * 最大N件のアクティブイベントを取得する（ウィジェット最大3件用）
     */
    @Query("SELECT * FROM events WHERE date >= :todayString ORDER BY date ASC, id ASC LIMIT :limit")
    suspend fun getActiveEventsWithLimit(todayString: String, limit: Int): List<EventEntity>

    /**
     * IDでイベントを1件取得する
     */
    @Query("SELECT * FROM events WHERE id = :id LIMIT 1")
    suspend fun getEventById(id: Long): EventEntity?

    /**
     * 登録件数を取得する（初期データ判定用）
     */
    @Query("SELECT COUNT(*) FROM events")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: EventEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<EventEntity>)

    @Update
    suspend fun update(event: EventEntity)

    @Delete
    suspend fun delete(event: EventEntity)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun deleteById(id: Long)
}
