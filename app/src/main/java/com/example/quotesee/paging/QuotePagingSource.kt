package com.example.quotesee.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.quotesee.firebase.model.Quote
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class QuotePagingSource(
    private val sortType: QuoteSortType
) : PagingSource<DocumentSnapshot, Quote>() {

    override suspend fun load(
        params: LoadParams<DocumentSnapshot>
    ): LoadResult<DocumentSnapshot, Quote> {
        return try {
            val pageSize = params.loadSize
            val orderField = getOrderField(sortType)

            var query = FirebaseFirestore.getInstance()
                .collection("quotes")
                .orderBy(orderField, Query.Direction.DESCENDING)
                .limit(pageSize.toLong())

            params.key?.let { lastDoc ->
                query = query.startAfter(lastDoc)
            }

            val snapshot = query.get().await()

            val quotes = snapshot.documents.mapNotNull {
                it.toObject(Quote::class.java)?.copy(id = it.id)
            }

            LoadResult.Page(
                data = quotes,
                prevKey = null,
                nextKey = snapshot.documents.lastOrNull()
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(
        state: PagingState<DocumentSnapshot, Quote>
    ): DocumentSnapshot? = null
}

private fun getOrderField(sortType: QuoteSortType): String {
    return when (sortType) {
        QuoteSortType.LATEST -> "timestamp"
        QuoteSortType.MOST_LIKED -> "likes"
        QuoteSortType.MOST_SAVED -> "saves"
    }
}
