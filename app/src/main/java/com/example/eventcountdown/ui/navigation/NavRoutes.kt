package com.example.eventcountdown.ui.navigation

sealed class Screen(val route: String) {
    data object EventList : Screen("event_list")
    data object EventAdd : Screen("event_add")
    data object EventEdit : Screen("event_edit/{eventId}") {
        fun createRoute(eventId: Long) = "event_edit/$eventId"
    }
}
