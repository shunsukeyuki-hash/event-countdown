package com.example.eventcountdown.domain

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

object DateCalculator {

    private val LIST_DATE_FORMATTER = DateTimeFormatter.ofPattern("M月d日（E）", Locale.JAPAN)
    private val WIDGET_DATE_FORMATTER = DateTimeFormatter.ofPattern("M月d日", Locale.JAPAN)

    /**
     * 残り日数を計算する（暦の日数で計算、時刻は切り捨て）
     * 残り日数 = イベントの日付 - 今日の日付
     */
    fun calculateDaysRemaining(targetDate: LocalDate, today: LocalDate = LocalDate.now()): Long {
        return ChronoUnit.DAYS.between(today, targetDate)
    }

    /**
     * 残り日数の表示文字列を取得する
     * 当日の場合は「今日」、それ以外は「あと◯日」
     */
    fun formatDaysRemaining(daysRemaining: Long): String {
        return when {
            daysRemaining == 0L -> "今日"
            daysRemaining > 0L -> "あと${daysRemaining}日"
            else -> "終了"
        }
    }

    /**
     * 残り7日以内（0日〜7日）かどうかを判定する
     * 該当する場合は濃いテラコッタ赤にする
     */
    fun isUrgent(daysRemaining: Long): Boolean {
        return daysRemaining in 0L..7L
    }

    /**
     * 一覧画面用の日付文字列（例：12月1日（火））
     */
    fun formatForList(date: LocalDate): String {
        return date.format(LIST_DATE_FORMATTER)
    }

    /**
     * ウィジェット用の日付文字列（例：12月1日）
     */
    fun formatForWidget(date: LocalDate): String {
        return date.format(WIDGET_DATE_FORMATTER)
    }

    /**
     * 過去のイベントかどうか（今日より前）
     */
    fun isPast(date: LocalDate, today: LocalDate = LocalDate.now()): Boolean {
        return date.isBefore(today)
    }
}
