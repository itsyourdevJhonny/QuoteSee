package com.example.quotesee.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user LIMIT 1")
    suspend fun getLoggedUser(): UserRoom?

    @Query("SELECT * FROM user WHERE id = :id LIMIT 1")
    fun getUserById(id: String): Flow<UserRoom?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserRoom)

    @Update
    suspend fun updateUser(user: UserRoom)

    @Query("DELETE FROM user WHERE id = :id")
    suspend fun clearUser(id: String)
}
