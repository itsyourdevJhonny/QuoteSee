package com.example.quotesee.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(tableName = "user")
data class UserRoom(
    @PrimaryKey val id: String,
    val username: String,
    val email: String,
    val password: String,
    val avatarUrl: String
)