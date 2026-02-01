package com.example.quotesee.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quotesee.firebase.model.User
import com.example.quotesee.firebase.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun observeCurrentUser() {
        viewModelScope.launch {
            _isLoading.value = true
            userRepository
                .getCurrentLoggedUser()
                .catch { e ->
                    _errorMessage.value = e.message
                    _isLoading.value = false
                }
                .collect { user ->
                    _currentUser.value = user
                    _isLoading.value = false
                }
        }
    }

    fun registerUser(
        username: String,
        email: String,
        password: String,
        profilePictureUrl: String,
        onResult: (Result<User>) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = userRepository.registerUser(
                username = username,
                email = email,
                password = password,
                profilePictureUrl = profilePictureUrl
            )
            result
                .onFailure { _errorMessage.value = it.message }
                .also { onResult(it) }
            _isLoading.value = false
        }
    }

    fun loginUser(
        email: String,
        password: String,
        onResult: (Result<User>) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = userRepository.loginUser(email, password)
            result
                .onFailure { _errorMessage.value = it.message }
                .also { onResult(it) }
            _isLoading.value = false
        }
    }


    suspend fun getUser(userId: String): User? {
        return userRepository.getUser(userId)
    }

    fun observeUserById(
        uid: String,
        onResult: (Result<User>) -> Unit
    ) {
        viewModelScope.launch {
            userRepository
                .getUserById(uid)
                .collect { result ->
                    result.onFailure { _errorMessage.value = it.message }
                    onResult(result)
                }
        }
    }

    fun updateUser(user: User) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                userRepository.updateUser(user)
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun logout() = userRepository.logout()
}
