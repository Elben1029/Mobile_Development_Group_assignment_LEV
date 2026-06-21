package com.example.lev.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface UserDao {

    @Insert
    suspend fun insertUser(user: UserAccount)

    @Update
    suspend fun updateUser(user: UserAccount)

    @Query("SELECT * FROM user_account WHERE email = :email AND password = :password LIMIT 1")
    suspend fun login(email: String, password: String): UserAccount?

    @Query("SELECT * FROM user_account WHERE userId = :id LIMIT 1")
    fun getUserByIdFlow(id: Int): kotlinx.coroutines.flow.Flow<UserAccount?>

    @Query("SELECT * FROM user_account WHERE userId = :id LIMIT 1")
    suspend fun getUserById(id: Int): UserAccount?

    @Query("SELECT * FROM user_account WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserAccount?

    @Query("SELECT * FROM user_account")
    fun getAllUsers(): kotlinx.coroutines.flow.Flow<List<UserAccount>>

    @Query("SELECT COUNT(*) FROM user_account WHERE role = :role")
    suspend fun getUserCountByRole(role: String): Int

    @Query("DELETE FROM user_account WHERE userId = :id")
    suspend fun deleteUserById(id: Int)
}

