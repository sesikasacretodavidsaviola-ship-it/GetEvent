package com.ourapp.unievents.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ourapp.unievents.data.model.Event
import com.ourapp.unievents.data.repository.EventRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class EventViewModel(private val repository: EventRepository) : ViewModel() {
    val events: StateFlow<List<Event>> = repository.getAllEvents()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun getEventById(id: Int): Flow<Event?> = repository.getEventById(id)

    fun addEvent(event: Event) = viewModelScope.launch { repository.insertEvent(event) }
    fun updateEvent(event: Event) = viewModelScope.launch { repository.updateEvent(event) }
    fun deleteEvent(event: Event) = viewModelScope.launch { repository.deleteEvent(event) }
}

class EventViewModelFactory(private val repository: EventRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EventViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST") return EventViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}