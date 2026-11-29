package com.example.evenementsmshgh.firebase

data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val criteria: SearchCriteria = SearchCriteria()
)