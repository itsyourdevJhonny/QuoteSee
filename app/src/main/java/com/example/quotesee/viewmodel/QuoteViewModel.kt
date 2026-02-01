/*
package com.example.quotesee.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quotesee.firebase.model.Quote
import com.example.quotesee.firebase.repository.QuoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuoteViewModel @Inject constructor(
    private val quoteRepository: QuoteRepository
) : ViewModel() {

    private val _allQuotes = MutableStateFlow<List<Quote>>(emptyList())
    val allQuotes: StateFlow<List<Quote>> = _allQuotes.asStateFlow()

    private val _userQuotes = MutableStateFlow<List<Quote>>(emptyList())
    val userQuotes: StateFlow<List<Quote>> = _userQuotes.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun observeAllQuotes() {
        viewModelScope.launch {
            _isLoading.value = true
            quoteRepository
                .getAllQuotes()
                .catch { e ->
                    _errorMessage.value = e.message
                    _isLoading.value = false
                }
                .collect { quotes ->
                    _allQuotes.value = quotes
                    _isLoading.value = false
                }
        }
    }

    fun getQuotesBy(field: String, userId: String) = quoteRepository.getQuotesBy(field, userId)
    fun getAllQuotes() = quoteRepository.getAllQuotes()

    fun observeQuotesByUser(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            quoteRepository
                .getQuotesByUserId(userId)
                .catch { e ->
                    _errorMessage.value = e.message
                    _isLoading.value = false
                }
                .collect { quotes ->
                    _userQuotes.value = quotes.filterNotNull()
                    _isLoading.value = false
                }
        }
    }

    fun insertQuote(quote: Quote) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                quoteRepository.insertQuote(quote)
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateQuote(quote: Quote) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                quoteRepository.updateQuote(quote)
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteQuote(quote: Quote) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                quoteRepository.deleteQuote(quote)
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun getQuoteByAuthorId(
        authorId: String,
        onResult: (Quote?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                onResult(quoteRepository.getQuoteUserId(authorId))
            } catch (_: Exception) {
                onResult(null)
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
*/

package com.example.quotesee.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import androidx.paging.PagingData
import com.example.quotesee.firebase.model.Quote
import com.example.quotesee.firebase.repository.QuoteRepository
import com.example.quotesee.paging.QuoteSortType
import com.example.quotesee.paging.syncLikeToServer
import com.example.quotesee.paging.syncSaveToServer
import com.example.quotesee.paging.syncShareToServer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuoteViewModel @Inject constructor(
    private val quoteRepository: QuoteRepository
) : ViewModel() {

    private val _allQuotes = MutableStateFlow<List<Quote>>(emptyList())
    val allQuotes: StateFlow<List<Quote>> = _allQuotes.asStateFlow()

    private val _userQuotes = MutableStateFlow<List<Quote>>(emptyList())
    val userQuotes: StateFlow<List<Quote>> = _userQuotes.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun observeAllQuotes() {
        viewModelScope.launch {
            _isLoading.value = true
            quoteRepository.getAllQuotes()
                .catch { e ->
                    _errorMessage.value = e.message
                }
                .collect { quotes ->
                    _allQuotes.value = quotes
                }
            _isLoading.value = false
        }
    }

    private val sortType = MutableStateFlow(QuoteSortType.LATEST)

    @OptIn(ExperimentalCoroutinesApi::class)
    val pagedQuotes: StateFlow<PagingData<Quote>> = sortType
        .flatMapLatest { sort ->
            quoteRepository.getPagedQuotes(sort)
        }
        .cachedIn(viewModelScope)
        .stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())

    fun changeSort(type: QuoteSortType) {
        sortType.value = type
    }

    fun toggleLikeOptimistic(quote: Quote, userId: String) {
        _allQuotes.update { list ->
            list.map {
                if (it.id == quote.id) {
                    val liked = it.likerIds.contains(userId)
                    it.copy(
                        likes = if (liked) it.likes - 1 else it.likes + 1,
                        likerIds = if (liked) it.likerIds - userId else it.likerIds + userId
                    )
                } else it
            }
        }

        viewModelScope.launch {
            try {
                syncLikeToServer(quote.id, userId)
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
        }
    }

    fun toggleSaveOptimistic(quote: Quote, userId: String) {
        _allQuotes.update { list ->
            list.map {
                if (it.id == quote.id) {
                    val saved = it.saverIds.contains(userId)
                    it.copy(
                        saves = if (saved) it.saves - 1 else it.saves + 1,
                        saverIds = if (saved) it.saverIds - userId else it.saverIds + userId
                    )
                } else it
            }
        }

        viewModelScope.launch {
            try {
                syncSaveToServer(quote.id, userId)
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
        }
    }

    fun toggleShareOptimistic(quote: Quote, userId: String) {
        _allQuotes.update { list ->
            list.map {
                if (it.id == quote.id) {
                    val shared = it.sharerIds.contains(userId)
                    it.copy(
                        shares = if (shared) it.shares - 1 else it.shares + 1,
                        sharerIds = if (shared) it.sharerIds - userId else it.sharerIds + userId
                    )
                } else it
            }
        }

        viewModelScope.launch {
            try {
                syncShareToServer(quote.id, userId)
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
        }
    }

    fun getQuotesBy(field: String, userId: String) = quoteRepository.getQuotesBy(field, userId)
    fun getAllQuotes() = quoteRepository.getAllQuotes()

    fun observeQuotesByUser(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            quoteRepository.getQuotesByUserId(userId)
                .catch { e -> _errorMessage.value = e.message }
                .collect { quotes -> _userQuotes.value = quotes.filterNotNull() }
            _isLoading.value = false
        }
    }

    fun insertQuote(quote: Quote) = launchWithLoading {
        quoteRepository.insertQuote(quote)
    }

    fun updateQuote(quote: Quote) = launchWithLoading {
        quoteRepository.updateQuote(quote)
    }

    fun deleteQuote(quote: Quote) = launchWithLoading {
        quoteRepository.deleteQuote(quote)
    }

    fun getQuoteByAuthorId(authorId: String, onResult: (Quote?) -> Unit) {
        viewModelScope.launch {
            try {
                onResult(quoteRepository.getQuoteUserId(authorId))
            } catch (_: Exception) {
                onResult(null)
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    private fun launchWithLoading(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                block()
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
}

