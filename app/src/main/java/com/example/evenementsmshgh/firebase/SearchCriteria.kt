package com.example.evenementsmshgh.firebase

data class SearchCriteria(
    val countryCode: String = "CA",
    val classificationName: String = "",
    val locale: String = "*",
    val city: String = "",
    val startDateTime: String = "",
    val endDateTime: String = ""
)