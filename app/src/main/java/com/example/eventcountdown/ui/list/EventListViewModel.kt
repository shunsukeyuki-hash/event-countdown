package com.example.eventcountdown.ui.list

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventcountdown.data.database.AppDatabase
import com.example.eventcountdown.data.repository.EventRepository
import com.example.eventcountdown.domain.CountdownEvent
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EventListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EventRepository

    val eventsState: StateFlow<List<CountdownEvent>>

    init {
        val database = AppDatabase.getInstance(application)
        repository = EventRepository(database.eventDao())

        viewModelScope.launch {
            repository.ensureInitialData()
        }

        eventsState = repository.getActiveEventsFlow()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }
}
