package com.example.lev.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lev.data.LeaveApplication
import com.example.lev.data.Notification
import com.example.lev.repository.LeaveRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class LeaveViewModel(
    private val repository: LeaveRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun resetUiState() {
        _uiState.value = UiState.Idle
    }

    private val _currentUser = MutableStateFlow<com.example.lev.data.UserAccount?>(null)
    val currentUser: StateFlow<com.example.lev.data.UserAccount?> = _currentUser.asStateFlow()

    fun loadUser(userId: Int) {
        viewModelScope.launch {
            _currentUser.value = repository.getUserById(userId)
        }
    }

    // ================= APPLY LEAVE =================

    fun applyLeave(
        employeeId: Int,
        leaveType: String,
        startDate: Long,
        endDate: Long,
        reason: String,
        attachmentUri: String? = null
    ) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading

            try {
                val cleanReason = reason.trim()

                if (cleanReason.isBlank()) {
                    _uiState.value = UiState.Error("Please fill in all required fields.")
                    return@launch
                }

                val totalDays = ((endDate - startDate) / (1000 * 60 * 60 * 24)).toInt() + 1

                if (totalDays <= 0) {
                    _uiState.value = UiState.Error("End date must be after start date.")
                    return@launch
                }

                val user = repository.getUserById(employeeId)

                if (user == null) {
                    _uiState.value = UiState.Error("User not found.")
                    return@launch
                }

                val leaveQuota = when (leaveType) {
                    "Annual Leave" -> user.annualQuota
                    "Medical Leave" -> user.medicalQuota
                    "Emergency Leave" -> user.emergencyQuota
                    else -> Int.MAX_VALUE
                }

                if (leaveType != "Unpaid Leave") {
                    val usedDays = repository.getUsedLeaveCount(employeeId, leaveType).first()
                    val remainingDays = (leaveQuota - usedDays).coerceAtLeast(0)

                    if (totalDays > remainingDays) {
                        _uiState.value = UiState.Error(
                            "Insufficient leave balance. You only have $remainingDays days left."
                        )
                        return@launch
                    }
                }

                val applicantRole = user.role
                var approverId: Int? = null
                var approverRole = ""

                if (applicantRole == "Employee") {
                    if (user.managerId == null) {
                        _uiState.value = UiState.Error("No manager assigned. Please contact HR.")
                        return@launch
                    }

                    approverId = user.managerId
                    approverRole = "MANAGER"

                    android.util.Log.d(
                        "LeaveViewModel",
                        "Routing: Employee -> Manager (ID: $approverId)"
                    )
                } else if (applicantRole == "Manager" || applicantRole == "HR") {
                    approverRole = "HR"

                    android.util.Log.d(
                        "LeaveViewModel",
                        "Routing: $applicantRole -> HR"
                    )
                }

                val leave = LeaveApplication(
                    employeeId = employeeId,
                    applicantRole = applicantRole,
                    approverId = approverId,
                    approverRole = approverRole,
                    leaveType = leaveType,
                    startDate = startDate,
                    endDate = endDate,
                    totalDays = totalDays,
                    reason = cleanReason,
                    attachmentUri = attachmentUri,
                    status = "Pending"
                )

                repository.applyLeave(leave)

                android.util.Log.d(
                    "LeaveViewModel",
                    "Leave application saved. ID: ${leave.leaveId}, Applicant: $employeeId, Role: $applicantRole, Approver: $approverId, ApproverRole: $approverRole"
                )

                _uiState.value = UiState.Success("Leave applied successfully.")
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Something went wrong.")
            }
        }
    }

    // ================= HISTORY =================

    fun getLeaveHistory(empId: Int) =
        repository.getLeaveHistory(empId)

    fun getPendingLeaves() =
        repository.getPendingLeaves()

    fun getPendingLeavesForManager(managerId: Int) =
        repository.getPendingLeavesForManager(managerId)

    fun getPendingLeavesForHR() =
        repository.getPendingLeavesForHR()

    fun getApprovedLeavesWithEmployeeByDepartment(dept: String) =
        repository.getApprovedLeavesWithEmployeeByDepartment(dept)

    suspend fun getLeaveById(id: Int) =
        repository.getLeaveById(id)

    fun getAllProcessedLeaves(): Flow<List<com.example.lev.data.LeaveWithEmployee>> =
        repository.getAllProcessedLeaves()

    fun updateLeaveRequest(leave: LeaveApplication) {
        viewModelScope.launch {
            repository.updateLeave(leave)
        }
    }

    fun cancelLeaveRequest(leave: LeaveApplication) {
        viewModelScope.launch {
            repository.updateLeave(leave.copy(status = "Cancelled"))
        }
    }

    // ================= APPROVE =================

    fun approveLeave(leave: LeaveApplication, comment: String? = null) {
        viewModelScope.launch {
            val updated = leave.copy(
                status = "Approved",
                managerComment = comment
            )

            repository.updateLeave(updated)

            repository.insertNotification(
                Notification(
                    userId = leave.employeeId,
                    title = "Leave Approved",
                    message = "Your leave request has been approved.",
                    type = "APPROVED",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    // ================= REJECT =================

    fun rejectLeave(leave: LeaveApplication, comment: String? = null) {
        viewModelScope.launch {
            val updated = leave.copy(
                status = "Rejected",
                managerComment = comment
            )

            repository.updateLeave(updated)

            repository.insertNotification(
                Notification(
                    userId = leave.employeeId,
                    title = "Leave Rejected",
                    message = "Your leave request has been rejected.",
                    type = "REJECTED",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    // ================= NOTIFICATIONS =================

    fun getNotifications(userId: Int) =
        repository.getNotifications(userId)

    fun markNotificationAsRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun markNotificationAsUnread(id: Int) {
        viewModelScope.launch {
            repository.markNotificationAsUnread(id)
        }
    }

    fun markAllNotificationsAsRead(userId: Int) {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead(userId)
        }
    }

    fun getUnreadNotificationCount(userId: Int) =
        repository.getUnreadNotificationCount(userId)

    // ================= LEAVE BALANCE SYSTEM =================

    suspend fun getLeaveQuota(userId: Int, type: String): Int {
        val user = repository.getUserById(userId) ?: return 0

        return when (type) {
            "Annual Leave" -> user.annualQuota
            "Medical Leave" -> user.medicalQuota
            "Emergency Leave" -> user.emergencyQuota
            else -> 0
        }
    }

    fun getUsedLeave(empId: Int, type: String): Flow<Int> {
        return repository.getUsedLeaveCount(empId, type)
    }

    fun getLeaveBalance(empId: Int, type: String): Flow<Int> {
        return repository.getUsedLeaveCount(empId, type).map { used ->
            val user = _currentUser.value

            val quota = when (type) {
                "Annual Leave" -> user?.annualQuota ?: 14
                "Medical Leave" -> user?.medicalQuota ?: 14
                "Emergency Leave" -> user?.emergencyQuota ?: 3
                else -> 0
            }

            (quota - used).coerceAtLeast(0)
        }
    }

    fun calculateRemainingLeave(used: Int, total: Int): Int {
        return (total - used).coerceAtLeast(0)
    }
}
