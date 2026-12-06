package com.example.evenementsmshgh.retrofit

import com.example.evenementsmshgh.data.Event

fun convertEvent(ticketmasterEvent: TicketmasterEvent): Event {
    val images = ticketmasterEvent.images
    val classifications = ticketmasterEvent.classifications
    val venues = ticketmasterEvent.embedded?.venues ?: emptyList()
    val prices = ticketmasterEvent.priceRanges

    val image = if (images.count() > 0) images[0] else null
    val classification = if (classifications.count() > 0) classifications[0] else null
    val venue = if (venues.count() > 0) venues[0] else null
    val price = if (prices.count() > 0) prices[0] else null

    var info = ticketmasterEvent.info ?: ""
    val note = ticketmasterEvent.pleaseNote ?: ""

    if (note != "") {
        info = if (info == "") note else "$info\n\n$note"
    }

    return Event(
        id = ticketmasterEvent.id,
        name = ticketmasterEvent.name,
        image = image?.url ?: "",
        date = ticketmasterEvent.dates?.start?.localDate ?: "",
        time = ticketmasterEvent.dates?.start?.localTime ?: "",
        status = ticketmasterEvent.dates?.status?.code ?: "",
        category = classification?.segment?.name ?: "",
        genre = classification?.genre?.name ?: "",
        venue = venue?.name ?: "",
        address = venue?.address?.line1 ?: "",
        city = venue?.city?.name ?: "",
        country = venue?.country?.name ?: "",
        minPrice = price?.min,
        maxPrice = price?.max,
        currency = price?.currency ?: "",
        saleStartDate = ticketmasterEvent.sales?.publicSale?.startDateTime ?: "",
        info = info,
        url = ticketmasterEvent.url ?: ""
    )
}