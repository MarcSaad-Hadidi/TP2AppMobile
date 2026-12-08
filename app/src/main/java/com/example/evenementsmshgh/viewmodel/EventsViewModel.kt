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
import android.util.Log
import com.example.evenementsmshgh.BuildConfig
import com.example.evenementsmshgh.R
import com.example.evenementsmshgh.firebase.SearchCriteria
import com.example.evenementsmshgh.firebase.UserProfile
import com.example.evenementsmshgh.retrofit.ApiClient
import com.example.evenementsmshgh.retrofit.convertEvent
import kotlinx.coroutines.CancellationException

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

    val loading = MutableStateFlow(false)
    val message = MutableStateFlow<Int?>(null)
    val requestCacheKey = MutableStateFlow("")
    val query = MutableStateFlow("")
    val sort = MutableStateFlow("default")
    private var sessionUid = ""

    fun add(event: Event) = viewModelScope.launch(Dispatchers.IO) {
        dao.insert(event)
    }

    fun changeUser(uid: String) {
        if (sessionUid != uid) {
            sessionUid = uid
            selectedEvent.value = Event()
            query.value = ""
            sort.value = "default"
            message.value = null
        }
    }

    fun cacheKey(profile: UserProfile): String {
        val criteria = profile.criteria

        val values = listOf(
            profile.uid,
            criteria.countryCode,
            criteria.classificationName,
            criteria.locale,
            criteria.city,
            criteria.startDateTime,
            criteria.endDateTime
        )

        var key = ""

        for (value in values) {
            key = "$key${value.length}:$value"
        }

        return key
    }

    fun refresh(profile: UserProfile, onError: (Int) -> Unit = {}) {
        if (loading.value || profile.uid != sessionUid) return

        val key = cacheKey(profile)

        requestCacheKey.value = key
        message.value = null

        if (BuildConfig.TICKETMASTER_API_KEY == "") {
            message.value = R.string.missing_api_key
            onError(R.string.missing_api_key)
            return
        }

        loading.value = true

        viewModelScope.launch {
            try {
                val newEvents = fetchEvents(profile.criteria)

                if (newEvents == null) {
                    message.value = R.string.events_error
                } else {
                    dao.replaceEvents(key, newEvents)

                    if (newEvents.count() == 0) {
                        message.value = R.string.no_events
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("EventsVM", "Unable to refresh events")
                message.value = R.string.events_error
            } finally {
                loading.value = false
            }
            if (sessionUid == profile.uid &&
                message.value == R.string.events_error
            ) {
                onError(R.string.events_error)
            }
        }
    }

    private fun optionalQuery(value: String): String? {
        if (value.trim() == "") return null

        return value.trim()
    }

    private suspend fun fetchEvents(criteria: SearchCriteria): List<Event>? {
        val response = ApiClient.apiService.getEvents(
            apiKey = BuildConfig.TICKETMASTER_API_KEY,
            countryCode = criteria.countryCode,
            classificationName = optionalQuery(criteria.classificationName),
            locale = optionalQuery(criteria.locale),
            city = optionalQuery(criteria.city),
            startDateTime = optionalQuery(criteria.startDateTime),
            endDateTime = optionalQuery(criteria.endDateTime)
        )

        val ticketmasterEvents =
            response.embedded?.events ?: emptyList()

        val receivedEvents = mutableListOf<Event>()
        val receivedIds = mutableListOf<String>()

        for (ticketmasterEvent in ticketmasterEvents) {
            if (ticketmasterEvent.id != "" &&
                !(ticketmasterEvent.id in receivedIds)
            ) {
                receivedEvents.add(convertEvent(ticketmasterEvent))
                receivedIds.add(ticketmasterEvent.id)
            }
        }

        if (ticketmasterEvents.count() > 0 &&
            receivedEvents.count() == 0
        ) {
            return null
        }

        return receivedEvents
    }
}