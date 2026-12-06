package com.example.evenementsmshgh.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class Event(
    val id: String = "",
    val name: String = "",
    val image: String = "",
    val date: String = "",
    val time: String = "",
    val status: String = "",
    val category: String = "",
    val genre: String = "",
    val venue: String = "",
    val address: String = "",
    val city: String = "",
    val country: String = "",
    val minPrice: Double? = null,
    val maxPrice: Double? = null,
    val currency: String = "",
    val saleStartDate: String = "",
    val info: String = "",
    val url: String = "",
    val cacheKey: String = "",
    @PrimaryKey(autoGenerate = true)
    val localId: Int = 0
)