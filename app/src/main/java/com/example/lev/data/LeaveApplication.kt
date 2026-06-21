package com.example.lev.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leave_application")
data class LeaveApplication(

    @PrimaryKey(autoGenerate = true)
    val leaveId: Int = 0,
    val employeeId: Int,
    val applicantRole: String = "",
    val approverId: Int? = null,
    val approverRole: String = "",
    val leaveType: String,
    val startDate: Long,
    val endDate: Long,
    val totalDays: Int,
    val reason: String,
    val attachmentUri: String? = null,
    val status: String = "Pending",
    val managerComment: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class LeaveWithEmployee(
    val leaveId: Int,
    val employeeId: Int,
    val leaveType: String,
    val startDate: Long,
    val endDate: Long,
    val totalDays: Int,
    val reason: String,
    val attachmentUri: String? = null,
    val status: String,
    val managerComment: String?,
    val employeeName: String,
    val employeeDepartment: String = "",
    val employeeProfilePictureUri: String? = null,
    val applicantRole: String = "",
    val approverId: Int? = null,
    val approverRole: String = ""
)
