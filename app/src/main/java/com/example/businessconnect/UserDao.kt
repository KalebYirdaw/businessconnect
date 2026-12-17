package com.example.businessconnect

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun registerUser(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Int): UserEntity?

    @Query("UPDATE users SET passwordHash = :hash WHERE id = :userId")
    suspend fun updatePassword(userId: Int, hash: String)

    @Query("UPDATE users SET securityQuestion = :question, securityAnswerHash = :answerHash WHERE id = :userId")
    suspend fun updateRecovery(userId: Int, question: String, answerHash: String)
}
