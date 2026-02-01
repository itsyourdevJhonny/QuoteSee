package com.example.quotesee.paging

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

suspend fun syncLikeToServer(
    quoteId: String,
    userId: String
) {
    val firestore = FirebaseFirestore.getInstance()
    val quoteRef = firestore.collection("quotes").document(quoteId)

    firestore.runTransaction { transaction ->
        val snapshot = transaction.get(quoteRef)

        val likerIds =
            snapshot.get("likerIds") as? List<String> ?: emptyList()

        val alreadyLiked = likerIds.contains(userId)

        if (alreadyLiked) {
            transaction.update(quoteRef, mapOf(
                "likes" to FieldValue.increment(-1),
                "likerIds" to FieldValue.arrayRemove(userId)
            ))
        } else {
            transaction.update(quoteRef, mapOf(
                "likes" to FieldValue.increment(1),
                "likerIds" to FieldValue.arrayUnion(userId)
            ))
        }
    }.await()
}

suspend fun syncSaveToServer(
    quoteId: String,
    userId: String
) {
    val firestore = FirebaseFirestore.getInstance()
    val quoteRef = firestore.collection("quotes").document(quoteId)

    firestore.runTransaction { transaction ->
        val snapshot = transaction.get(quoteRef)

        val saverIds =
            snapshot.get("saverIds") as? List<String> ?: emptyList()

        val alreadySaved = saverIds.contains(userId)

        if (alreadySaved) {
            transaction.update(quoteRef, mapOf(
                "saves" to FieldValue.increment(-1),
                "saverIds" to FieldValue.arrayRemove(userId)
            ))
        } else {
            transaction.update(quoteRef, mapOf(
                "saves" to FieldValue.increment(1),
                "saverIds" to FieldValue.arrayUnion(userId)
            ))
        }
    }.await()
}

suspend fun syncShareToServer(
    quoteId: String,
    userId: String
) {
    val firestore = FirebaseFirestore.getInstance()
    val quoteRef = firestore.collection("quotes").document(quoteId)

    firestore.runTransaction { transaction ->
        val snapshot = transaction.get(quoteRef)

        val sharerIds = snapshot.get("sharerIds") as List<String>

        val alreadyHearted = sharerIds.contains(userId)

        if (alreadyHearted) {
            transaction.update(quoteRef, mapOf(
                "shares" to FieldValue.increment(-1),
                "sharerIds" to FieldValue.arrayRemove(userId)
            ))
        } else {
            transaction.update(quoteRef, mapOf(
                "shares" to FieldValue.increment(1),
                "sharerIds" to FieldValue.arrayUnion(userId)
            ))
        }
    }.await()
}