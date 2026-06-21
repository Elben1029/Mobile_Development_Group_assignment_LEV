package com.example.lev.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_account")
data class UserAccount(
    @PrimaryKey(autoGenerate = true) 
    val userId: Int = 0,
    val employeeDisplayId: String = "", // e.g., EMP-2026-0001
    val name: String,
    val email: String,
    val password: String,
    val role: String,
    val department: String,
    val phoneNumber: String = "",
    val profilePictureUri: String? = null,
    val notificationsEnabled: Boolean = true,
    val managerId: Int? = null,
    val annualQuota: Int = 14,
    val medicalQuota: Int = 14,
    val emergencyQuota: Int = 3
)