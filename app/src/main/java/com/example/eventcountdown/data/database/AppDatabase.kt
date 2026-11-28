package com.example.eventcountdown.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.eventcountdown.data.dao.EventDao
import com.example.eventcountdown.data.model.EventEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [EventEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun eventDao(): EventDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "event_countdown.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // 初回起動時の初期データ投入
                            CoroutineScope(Dispatchers.IO).launch {
                                getInstance(context).eventDao().insertAll(INITIAL_EVENTS)
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        /**
         * 仕様書で指定された初期サンプルデータ
         * 1. 三者面談: 2026年12月1日
         * 2. バイク保険 書類返送期限: 2027年2月21日
         * 3. 発表会: 2027年5月23日
         */
        val INITIAL_EVENTS = listOf(
            EventEntity(id = 1, title = "三者面談", dateString = "2026-12-01"),
            EventEntity(id = 2, title = "バイク保険 書類返送期限", dateString = "2027-02-21"),
            EventEntity(id = 3, title = "発表会", dateString = "2027-05-23")
        )
    }
}
