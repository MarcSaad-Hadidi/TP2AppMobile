package com.example.evenementsmshgh.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.evenementsmshgh.data.AppDatabase
import com.example.evenementsmshgh.data.Event
import com.example.evenementsmshgh.data.EventDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EventsViewModel(application: Application) : AndroidViewModel(application) {

    private val dao: EventDao =
        AppDatabase.getDatabase(application.applicationContext).eventDao()

    val events: StateFlow<List<Event>> = dao.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val selectedEvent = MutableStateFlow(Event())

    fun add(event: Event) = viewModelScope.launch(Dispatchers.IO) {
        dao.insert(event)
    }
}