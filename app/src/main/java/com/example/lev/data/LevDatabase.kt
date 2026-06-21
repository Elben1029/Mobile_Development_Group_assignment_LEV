package com.example.lev.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserAccount::class,
        Employee::class,
        LeaveApplication::class,
        Notification::class
    ],
    version = 6,
    exportSchema = false
)
abstract class LevDatabase : RoomDatabase() {

    // DAO connections
    abstract fun userDao(): UserDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun leaveDao(): LeaveDao
    abstract fun notificationDao(): NotificationDao
}