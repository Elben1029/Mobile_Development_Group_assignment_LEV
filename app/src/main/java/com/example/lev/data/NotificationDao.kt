package com.example.lev.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {

    @Insert
    suspend fun insertNotification(notification: Notification)

    @Query("SELECT * FROM notification WHERE userId = :userId ORDER BY timestamp DESC")
    fun getNotifications(userId: Int): Flow<List<Notification>>

    @Query("UPDATE notification SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)

    @Query("UPDATE notification SET isRead = 0 WHERE id = :id")
    suspend fun markAsUnread(id: Int)

    @Query("UPDATE notification SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllAsRead(userId: Int)

    @Query("SELECT COUNT(*) FROM notification WHERE userId = :userId AND isRead = 0")
    fun getUnreadCount(userId: Int): Flow<Int>
}