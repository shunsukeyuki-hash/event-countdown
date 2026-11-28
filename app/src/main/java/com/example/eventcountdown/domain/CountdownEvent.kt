package com.example.eventcountdown.domain

import java.time.LocalDate

data class CountdownEvent(
    val id: Long,
    val title: String,
    val date: LocalDate,
    val daysRemaining: Long,
    val daysRemainingText: String,
    val dateTextForList: String,
    val dateTextForWidget: String,
    val isUrgent: Boolean
)
