package com.example.quotesee.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quotesee.room.UserDao
import com.example.quotesee.room.UserRoom
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserRoomViewModel @Inject constructor(
    private val userDao: UserDao
) : ViewModel() {

    fun getLoggedUser() = viewModelScope.launch {
        userDao.getLoggedUser()
    }

    fun getUserById(id: String) = userDao.getUserById(id)

    fun insertUser(user: UserRoom) {
        viewModelScope.launch {
            userDao.insertUser(user)
        }
    }

    fun updateUser(user: UserRoom) {
        viewModelScope.launch {
            userDao.updateUser(user)
        }
    }

    fun clearUser(id: String) {
        viewModelScope.launch {
            userDao.clearUser(id)
        }
    }
}