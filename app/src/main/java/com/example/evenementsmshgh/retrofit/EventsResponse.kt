package com.example.evenementsmshgh.retrofit

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EventsResponse(
    @SerialName("_embedded")
    val embedded: EmbeddedEvents? = null
)

@Serializable
data class EmbeddedEvents(
    val events: List<TicketmasterEvent> = emptyList()
)