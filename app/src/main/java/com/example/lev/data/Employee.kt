package com.example.lev.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "employee")
data class Employee(

    @PrimaryKey(autoGenerate = true)
    val employeeId: Int = 0,

    val userId: Int,

    val fullName: String,

    val phoneNumber: String,

    val position: String
)