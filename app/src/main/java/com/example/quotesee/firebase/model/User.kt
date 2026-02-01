package com.example.quotesee.firebase.model

data class User(
    val id: String = "",
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val profilePictureUri: String = "",
)