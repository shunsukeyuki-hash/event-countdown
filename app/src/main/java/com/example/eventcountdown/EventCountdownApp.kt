package com.example.eventcountdown

import android.app.Application
import com.example.eventcountdown.data.database.AppDatabase
import com.example.eventcountdown.data.repository.EventRepository
import com.example.eventcountdown.widget.WidgetUpdateManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EventCountdownApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // データベースの初期化と初期サンプルデータ投入の確認
        CoroutineScope(Dispatchers.IO).launch {
            val database = AppDatabase.getInstance(this@EventCountdownApp)
            val repository = EventRepository(database.eventDao())
            repository.ensureInitialData()

            // 起動時にウィジェット更新＆0時アラームスケジュール
            WidgetUpdateManager.updateAllWidgets(this@EventCountdownApp)
            WidgetUpdateManager.scheduleMidnightUpdate(this@EventCountdownApp)
        }
    }
}
