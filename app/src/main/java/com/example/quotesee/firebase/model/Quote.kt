package com.example.quotesee.firebase.model

data class Quote(
    val id: String = "",
    val text: String = "",
    val category: String = "",
    val authorId: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val likes: Long = 0L,
    val likerIds: List<String> = emptyList(),
    val saves: Long = 0L,
    val saverIds: List<String> = emptyList(),
    val shares: Long = 0L,
    val sharerIds: List<String> = emptyList()
)
