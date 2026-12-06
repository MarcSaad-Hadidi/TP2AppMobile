package com.example.evenementsmshgh.retrofit

import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("events.json")
    suspend fun getEvents(
        @Query("apikey") apiKey: String,
        @Query("countryCode") countryCode: String = "CA",
        @Query("classificationName") classificationName: String? = null,
        @Query("locale") locale: String? = "*",
        @Query("city") city: String? = null,
        @Query("startDateTime") startDateTime: String? = null,
        @Query("endDateTime") endDateTime: String? = null,
        @Query("size") size: Int = 20,
        @Query("page") page: Int = 0
    ): EventsResponse
}