package com.example.lev.repository

import com.example.lev.data.UserAccount
import com.example.lev.data.UserDao

class AuthRepository(
    private val userDao: UserDao
) {

    suspend fun login(email: String, password: String): UserAccount? {
        return userDao.login(email, password)
    }

    suspend fun register(user: UserAccount) {
        userDao.insertUser(user)
    }

    suspend fun updateUser(user: UserAccount) {
        userDao.updateUser(user)
    }

    suspend fun getUserById(id: Int) =
        userDao.getUserById(id)

    suspend fun getUserByEmail(email: String) =
        userDao.getUserByEmail(email)

    fun getUserByIdFlow(id: Int) = userDao.getUserByIdFlow(id)

    fun getAllUsers() = userDao.getAllUsers()

    suspend fun getUserCountByRole(role: String) = userDao.getUserCountByRole(role)

    suspend fun deleteUserById(id: Int) = userDao.deleteUserById(id)
}