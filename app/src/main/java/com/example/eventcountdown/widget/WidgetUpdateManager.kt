package com.example.eventcountdown.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import com.example.eventcountdown.MainActivity
import com.example.eventcountdown.R
import com.example.eventcountdown.data.database.AppDatabase
import com.example.eventcountdown.data.repository.EventRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

object WidgetUpdateManager {

    /**
     * すべての配置済みウィジェットを最新データで更新する
     */
    fun updateAllWidgets(context: Context) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val database = AppDatabase.getInstance(appContext)
            val repository = EventRepository(database.eventDao())
            repository.ensureInitialData()

            val events = repository.getActiveEventsForWidget(limit = 3)
            val appWidgetManager = AppWidgetManager.getInstance(appContext)
            val componentName = ComponentName(appContext, EventCountdownWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)

            for (appWidgetId in appWidgetIds) {
                val views = RemoteViews(appContext.packageName, R.layout.widget_event_countdown)

                // ウィジェット全体タップでアプリ本体（MainActivity）を開く
                val intent = Intent(appContext, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val pendingIntent = PendingIntent.getActivity(
                    appContext,
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

                if (events.isEmpty()) {
                    // 0件の場合
                    views.setViewVisibility(R.id.layout_events_container, View.GONE)
                    views.setViewVisibility(R.id.tv_empty_message, View.VISIBLE)
                } else {
                    views.setViewVisibility(R.id.layout_events_container, View.VISIBLE)
                    views.setViewVisibility(R.id.tv_empty_message, View.GONE)

                    // 1件目：大きなカード
                    val first = events[0]
                    views.setViewVisibility(R.id.layout_event_1, View.VISIBLE)
                    views.setTextViewText(R.id.tv_event_1_title, first.title)
                    views.setTextViewText(R.id.tv_event_1_date, first.dateTextForWidget)
                    views.setTextViewText(R.id.tv_event_1_days, first.daysRemainingText)

                    // 残り7日以内の場合は濃い赤、それ以外は通常テラコッタ
                    val cardBgRes = if (first.isUrgent) {
                        R.drawable.bg_card_large_urgent
                    } else {
                        R.drawable.bg_card_large_normal
                    }
                    views.setInt(R.id.layout_event_1, "setBackgroundResource", cardBgRes)

                    // 2件目
                    if (events.size >= 2) {
                        val second = events[1]
                        views.setViewVisibility(R.id.layout_event_2, View.VISIBLE)
                        views.setTextViewText(R.id.tv_event_2_title, second.title)
                        views.setTextViewText(R.id.tv_event_2_date, second.dateTextForWidget)
                        views.setTextViewText(R.id.tv_event_2_days, second.daysRemainingText)
                    } else {
                        views.setViewVisibility(R.id.layout_event_2, View.GONE)
                    }

                    // 3件目および区切り線
                    if (events.size >= 3) {
                        val third = events[2]
                        views.setViewVisibility(R.id.divider_event_2_3, View.VISIBLE)
                        views.setViewVisibility(R.id.layout_event_3, View.VISIBLE)
                        views.setTextViewText(R.id.tv_event_3_title, third.title)
                        views.setTextViewText(R.id.tv_event_3_date, third.dateTextForWidget)
                        views.setTextViewText(R.id.tv_event_3_days, third.daysRemainingText)
                    } else {
                        views.setViewVisibility(R.id.divider_event_2_3, View.GONE)
                        views.setViewVisibility(R.id.layout_event_3, View.GONE)
                    }
                }

                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }

        // 次の0時の自動更新アラームをスケジュール
        scheduleMidnightUpdate(appContext)
    }

    /**
     * 翌日00:00:05にウィジェットを更新するためのAlarmManagerスケジュール
     * スリープ中（Dozeモード）でも正確に起床して計算・更新する
     */
    fun scheduleMidnightUpdate(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, MidnightAlarmReceiver::class.java).apply {
            action = MidnightAlarmReceiver.ACTION_MIDNIGHT_UPDATE
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 翌日の00:00:05のエポックミリ秒を計算
        val tomorrowMidnight = LocalDate.now()
            .plusDays(1)
            .atStartOfDay()
            .plusSeconds(5)
        val triggerAtMillis = tomorrowMidnight.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            // 万一権限エラーが発生した場合は非厳密アラームでフォールバック
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }
}
