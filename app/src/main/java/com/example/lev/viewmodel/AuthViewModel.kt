package com.example.lev.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lev.data.SessionManager
import com.example.lev.data.UserAccount
import com.example.lev.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    // UI-ready cached values for dashboard
    var currentUserId: Int = 0
        private set

    var currentUserName: String = ""
        private set

    var currentDepartment: String = ""
        private set

    var currentRole: String = ""
        private set

    var notificationCount: Int = 0
        private set

    fun login(
        email: String,
        password: String,
        onResult: (UserAccount?) -> Unit
    ) {
        viewModelScope.launch {
            val cleanEmail = email.trim()
            val cleanPassword = password.trim()

            val user = repository.login(cleanEmail, cleanPassword)

            if (user != null) {
                // SESSION
                SessionManager.currentUserId = user.userId
                SessionManager.currentRole = user.role

                // CACHE FOR UI
                currentUserId = user.userId
                currentUserName = user.name
                currentDepartment = user.department
                currentRole = user.role

                notificationCount = 0
            }

            onResult(user)
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        role: String,
        department: String,
        managerId: Int? = null,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val count = repository.getUserCountByRole(role)
                val year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)

                val prefix = when (role) {
                    "HR" -> "HR"
                    "Manager" -> "MGR"
                    else -> "EMP"
                }

                val employeeDisplayId =
                    "$prefix-$year-${String.format(java.util.Locale.US, "%04d", count + 1)}"

                val user = UserAccount(
                    employeeDisplayId = employeeDisplayId,
                    name = name.trim(),
                    email = email.trim(),
                    password = password.trim(),
                    role = role,
                    department = department,
                    managerId = managerId
                )

                repository.register(user)

                android.util.Log.d(
                    "AuthViewModel",
                    "Registration successful for: ${user.email} with ID: $employeeDisplayId"
                )

                onResult(true)
            } catch (e: Exception) {
                android.util.Log.e("AuthViewModel", "Registration failed", e)
                onResult(false)
            }
        }
    }

    suspend fun getUserById(id: Int): UserAccount? {
        return repository.getUserById(id)
    }

    fun getAllUsers() = repository.getAllUsers()

    fun getUserByIdFlow(id: Int) = repository.getUserByIdFlow(id)

    fun updateUser(
        user: UserAccount,
        onResult: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                repository.updateUser(user)
                onResult(true)
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    fun logout() {
        SessionManager.currentUserId = 0
        SessionManager.currentRole = ""

        currentUserId = 0
        currentUserName = ""
        currentDepartment = ""
        currentRole = ""
        notificationCount = 0
    }

    fun deleteUserById(
        id: Int,
        onResult: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                repository.deleteUserById(id)
                onResult(true)
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    private fun generateSimpleTemporaryPassword(): String {
        val words = listOf(
            "Blue",
            "Moon",
            "Star",
            "Leaf",
            "Cloud",
            "River",
            "Tiger",
            "Happy",
            "Swift",
            "Nova"
        )

        val word = words.random()
        val number = (10..99).random()

        return "$word$number"
    }

    fun resetPasswordByEmail(
        email: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val cleanEmail = email.trim()

                if (cleanEmail.isBlank()) {
                    onResult(false, "Please enter your email address.")
                    return@launch
                }

                val user = repository.getUserByEmail(cleanEmail)

                if (user == null) {
                    onResult(false, "Email not found. Please enter a registered email address.")
                    return@launch
                }

                // Offline prototype reset.
                // No real email is sent because this app uses local Room database only.
                // The app generates a simple random temporary password instead.
                val temporaryPassword = generateSimpleTemporaryPassword()

                repository.updateUser(
                    user.copy(password = temporaryPassword)
                )

                onResult(
                    true,
                    "Password reset successful.\nTemporary Password: $temporaryPassword\n\nMake sure to change your password through Profile > Change Password."
                )
            } catch (e: Exception) {
                onResult(false, "Password reset failed. Please try again.")
            }
        }
    }
}