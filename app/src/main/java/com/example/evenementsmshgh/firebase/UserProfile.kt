package com.example.evenementsmshgh.firebase

import com.example.evenementsmshgh.data.Event

data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val criteria: SearchCriteria = SearchCriteria(),
    val favorites: List<Event> = emptyList()
)