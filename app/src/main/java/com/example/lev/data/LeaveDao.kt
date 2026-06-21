package com.example.lev.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LeaveDao {

    // ---------------- INSERT ----------------
    @Insert
    suspend fun insertLeave(leave: LeaveApplication)

    // ---------------- UPDATE ----------------
    @Update
    suspend fun updateLeave(leave: LeaveApplication)

    // ---------------- EMPLOYEE HISTORY ----------------
    @Query("""
        SELECT * FROM leave_application 
        WHERE employeeId = :empId 
        ORDER BY leaveId DESC
    """)
    fun getLeaveHistory(empId: Int): Flow<List<LeaveApplication>>

    // ---------------- PENDING REQUESTS (MANAGER/HR) ----------------
    @Query("""
        SELECT l.*, u.name as employeeName, u.department as employeeDepartment, u.profilePictureUri as employeeProfilePictureUri 
        FROM leave_application l
        JOIN user_account u ON l.employeeId = u.userId
        WHERE l.status = 'Pending'
        ORDER BY l.startDate DESC
    """)
    fun getPendingLeaves(): Flow<List<LeaveWithEmployee>>

    @Query("""
        SELECT l.*, u.name as employeeName, u.department as employeeDepartment, u.profilePictureUri as employeeProfilePictureUri 
        FROM leave_application l
        JOIN user_account u ON l.employeeId = u.userId
        WHERE l.status = 'Pending' AND l.approverId = :managerId
    """)
    fun getPendingLeavesForManager(managerId: Int): Flow<List<LeaveWithEmployee>>

    @Query("""
        SELECT l.*, u.name as employeeName, u.department as employeeDepartment, u.profilePictureUri as employeeProfilePictureUri 
        FROM leave_application l
        JOIN user_account u ON l.employeeId = u.userId
        WHERE l.status = 'Pending' AND l.approverRole = 'HR'
    """)
    fun getPendingLeavesForHR(): Flow<List<LeaveWithEmployee>>

    @Query("""
        SELECT l.*, u.name as employeeName, u.department as employeeDepartment, u.profilePictureUri as employeeProfilePictureUri
        FROM leave_application l
        JOIN user_account u ON l.employeeId = u.userId
        WHERE u.department = :dept AND l.status = 'Approved'
    """)
    fun getApprovedLeavesWithEmployeeByDepartment(dept: String): Flow<List<LeaveWithEmployee>>

    @Query("SELECT * FROM leave_application WHERE leaveId = :id LIMIT 1")
    suspend fun getLeaveById(id: Int): LeaveApplication?

    // ---------------- LEAVE BALANCE (USED LEAVE COUNT) ----------------
    @Query("""
        SELECT COALESCE(SUM(totalDays), 0) FROM leave_application
        WHERE employeeId = :empId
        AND status = 'Approved'
        AND leaveType = :type
    """)
    fun getUsedLeaveCount(
        empId: Int,
        type: String
    ): Flow<Int>

    // ---------------- HR REPORT: ALL PROCESSED LEAVES ----------------
    @Query("""
        SELECT l.*, u.name as employeeName, u.department as employeeDepartment, u.profilePictureUri as employeeProfilePictureUri
        FROM leave_application l
        JOIN user_account u ON l.employeeId = u.userId
        WHERE l.status != 'Pending'
        ORDER BY l.startDate DESC
    """)
    fun getAllProcessedLeaves(): Flow<List<LeaveWithEmployee>>

    // ---------------- HR REPORT: MONTHLY FILTER ----------------
    @Query("""
        SELECT * FROM leave_application
        WHERE strftime('%m', startDate / 1000, 'unixepoch') = :month
        AND strftime('%Y', startDate / 1000, 'unixepoch') = :year
        ORDER BY startDate DESC
    """)
    fun getLeavesByMonth(
        month: String,
        year: String
    ): Flow<List<LeaveApplication>>
}