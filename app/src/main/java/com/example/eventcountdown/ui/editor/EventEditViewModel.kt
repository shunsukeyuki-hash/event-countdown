package com.example.eventcountdown.ui.editor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventcountdown.data.database.AppDatabase
import com.example.eventcountdown.data.repository.EventRepository
import com.example.eventcountdown.widget.WidgetUpdateManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class EventEditUiState(
    val eventId: Long? = null,
    val title: String = "",
    val date: LocalDate = LocalDate.now(),
    val isLoading: Boolean = false,
    val isEditMode: Boolean = false,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false
) {
    val isSaveEnabled: Boolean
        get() = title.trim().isNotEmpty()
}

class EventEditViewModel(
    application: Application,
    private val initialEventId: Long?
) : AndroidViewModel(application) {

    private val repository: EventRepository
    private val _uiState = MutableStateFlow(
        EventEditUiState(
            eventId = initialEventId,
            isEditMode = initialEventId != null && initialEventId > 0
        )
    )
    val uiState: StateFlow<EventEditUiState> = _uiState.asStateFlow()

    init {
        val database = AppDatabase.getInstance(application)
        repository = EventRepository(database.eventDao())

        if (initialEventId != null && initialEventId > 0) {
            loadEvent(initialEventId)
        }
    }

    private fun loadEvent(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val entity = repository.getEventById(id)
            if (entity != null) {
                _uiState.update {
                    it.copy(
                        title = entity.title,
                        date = entity.toLocalDate(),
                        isLoading = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onTitleChanged(newTitle: String) {
        _uiState.update { it.copy(title = newTitle) }
    }

    fun onDateChanged(newDate: LocalDate) {
        _uiState.update { it.copy(date = newDate) }
    }

    fun saveEvent(onSuccess: () -> Unit) {
        val currentState = _uiState.value
        if (!currentState.isSaveEnabled) return

        viewModelScope.launch {
            repository.saveEvent(
                id = currentState.eventId,
                title = currentState.title,
                date = currentState.date
            )

            // ウィジェットに即時反映
            WidgetUpdateManager.updateAllWidgets(getApplication())

            _uiState.update { it.copy(isSaved = true) }
            onSuccess()
        }
    }

    fun deleteEvent(onSuccess: () -> Unit) {
        val eventId = _uiState.value.eventId ?: return
        viewModelScope.launch {
            repository.deleteEvent(eventId)

            // ウィジェットに即時反映
            WidgetUpdateManager.updateAllWidgets(getApplication())

            _uiState.update { it.copy(isDeleted = true) }
            onSuccess()
        }
    }
}
