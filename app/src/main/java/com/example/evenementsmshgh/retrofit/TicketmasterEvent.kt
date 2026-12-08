package com.example.evenementsmshgh.retrofit

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TicketmasterEvent(
    val id: String = "",
    val name: String = "",
    val url: String? = null,
    val images: List<EventImage> = emptyList(),
    val dates: EventDates? = null,
    val classifications: List<EventClassification> = emptyList(),
    val priceRanges: List<EventPriceRange> = emptyList(),
    val sales: EventSales? = null,
    val info: String? = null,
    val pleaseNote: String? = null,
    @SerialName("_embedded")
    val embedded: EventEmbedded? = null
)

@Serializable
data class EventImage(
    val url: String = ""
)

@Serializable
data class EventDates(
    val start: EventStart? = null,
    val status: EventStatus? = null
)

@Serializable
data class EventStart(
    val localDate: String? = null,
    val localTime: String? = null
)

@Serializable
data class EventStatus(
    val code: String = ""
)

@Serializable
data class EventClassification(
    val segment: NamedValue? = null,
    val genre: NamedValue? = null
)

@Serializable
data class NamedValue(
    val name: String = ""
)

@Serializable
data class EventPriceRange(
    val min: Double? = null,
    val max: Double? = null,
    val currency: String = ""
)

@Serializable
data class EventSales(
    @SerialName("public")
    val publicSale: EventPublicSale? = null
)

@Serializable
data class EventPublicSale(
    val startDateTime: String? = null
)

@Serializable
data class EventEmbedded(
    val venues: List<EventVenue> = emptyList()
)

@Serializable
data class EventVenue(
    val name: String = "",
    val address: EventAddress? = null,
    val city: NamedValue? = null,
    val country: NamedValue? = null
)

@Serializable
data class EventAddress(
    val line1: String = ""
)