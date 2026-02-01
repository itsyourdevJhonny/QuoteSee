package com.example.quotesee.firebase.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.quotesee.firebase.model.Quote
import com.example.quotesee.paging.QuotePagingSource
import com.example.quotesee.paging.QuoteSortType
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class QuoteRepository(
    private val firestore: FirebaseFirestore
) {
    private val collection = firestore.collection("quotes")

    suspend fun insertQuote(quote: Quote) {
        val docRef = collection.document()
        collection.document(docRef.id).set(quote.copy(id = docRef.id)).await()
    }

    fun getPagedQuotes(sortType: QuoteSortType): Flow<PagingData<Quote>> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                QuotePagingSource(sortType)
            }
        ).flow
    }

    fun getAllQuotes(): Flow<List<Quote>> = callbackFlow {
        val listener = collection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val posts = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Quote::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(posts)
            }
        awaitClose { listener.remove() }
    }

    fun getQuotesByUserId(userId: String): Flow<List<Quote?>> = callbackFlow {
        val listener = collection
            .whereEqualTo("authorId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val quotes = snapshot?.toObjects(Quote::class.java) ?: emptyList()
                trySend(quotes)
            }

        awaitClose {
            listener.remove()
        }
    }

    fun getQuotesBy(field: String, userId: String): Flow<List<Quote?>> = callbackFlow {
        val listener = collection
            .whereArrayContains(field, userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val quotes = snapshot?.toObjects(Quote::class.java) ?: emptyList()
                trySend(quotes)
            }

        awaitClose {
            listener.remove()
        }
    }

    suspend fun getQuoteUserId(authorId: String): Quote? {
        if (authorId.isBlank()) return null

        return try {
            val snapshot = collection
                .whereEqualTo("authorId", authorId)
                .get()
                .await()

            snapshot.documents.firstOrNull()?.toObject(Quote::class.java)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun updateQuote(quote: Quote) {
        collection.document(quote.id).set(quote).await()
    }

    suspend fun deleteQuote(quote: Quote) {
        collection.document(quote.id).delete().await()
    }
}
