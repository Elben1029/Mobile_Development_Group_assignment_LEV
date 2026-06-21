package com.example.lev.repository

import com.example.lev.data.LeaveApplication
import com.example.lev.data.LeaveDao
import com.example.lev.data.Notification
import com.example.lev.data.NotificationDao
import com.example.lev.data.UserDao

class LeaveRepository(
    private val leaveDao: LeaveDao,
    private val notificationDao: NotificationDao,
    private val userDao: UserDao
) {

    // ---------------- LEAVE ----------------

    suspend fun applyLeave(leave: LeaveApplication) {
        leaveDao.insertLeave(leave)

        // 🔔 Auto notification (Leave Submitted)
        notificationDao.insertNotification(
            Notification(
                userId = leave.employeeId,
                title = "Leave Submitted",
                message = "Your leave request has been submitted.",
                type = "SUBMITTED",
                timestamp = System.currentTimeMillis()
            )
        )
    }

    fun getLeaveHistory(empId: Int) =
        leaveDao.getLeaveHistory(empId)

    fun getPendingLeaves(): kotlinx.coroutines.flow.Flow<List<com.example.lev.data.LeaveWithEmployee>> =
        leaveDao.getPendingLeaves()

    fun getPendingLeavesForManager(managerId: Int): kotlinx.coroutines.flow.Flow<List<com.example.lev.data.LeaveWithEmployee>> =
        leaveDao.getPendingLeavesForManager(managerId)

    fun getPendingLeavesForHR(): kotlinx.coroutines.flow.Flow<List<com.example.lev.data.LeaveWithEmployee>> =
        leaveDao.getPendingLeavesForHR()

    fun getApprovedLeavesWithEmployeeByDepartment(dept: String) =
        leaveDao.getApprovedLeavesWithEmployeeByDepartment(dept)

    suspend fun getLeaveById(id: Int) =
        leaveDao.getLeaveById(id)

    suspend fun updateLeave(leave: LeaveApplication) {
        leaveDao.updateLeave(leave)
    }

    // ---------------- NOTIFICATION ----------------

    suspend fun insertNotification(notification: Notification) {
        notificationDao.insertNotification(notification)
    }

    fun getNotifications(userId: Int) =
        notificationDao.getNotifications(userId)

    fun getUsedLeaveCount(empId: Int, type: String) =
        leaveDao.getUsedLeaveCount(empId, type)

    fun getAllProcessedLeaves(): kotlinx.coroutines.flow.Flow<List<com.example.lev.data.LeaveWithEmployee>> =
        leaveDao.getAllProcessedLeaves()

    fun getLeavesByMonth(month: String, year: String) =
        leaveDao.getLeavesByMonth(month, year)

    suspend fun getUserById(id: Int) =
        userDao.getUserById(id)

    suspend fun markNotificationAsRead(id: Int) = notificationDao.markAsRead(id)

    suspend fun markNotificationAsUnread(id: Int) = notificationDao.markAsUnread(id)

    suspend fun markAllNotificationsAsRead(userId: Int) = notificationDao.markAllAsRead(userId)

    fun getUnreadNotificationCount(userId: Int) = notificationDao.getUnreadCount(userId)
}