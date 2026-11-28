package com.example.eventcountdown.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class MidnightAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_MIDNIGHT_UPDATE = "com.example.eventcountdown.ACTION_MIDNIGHT_UPDATE"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        when (action) {
            ACTION_MIDNIGHT_UPDATE,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_SET,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                // ウィジェットを再計算・更新
                WidgetUpdateManager.updateAllWidgets(context)
                // 次の0時のアラームを再設定
                WidgetUpdateManager.scheduleMidnightUpdate(context)
            }
        }
    }
}
