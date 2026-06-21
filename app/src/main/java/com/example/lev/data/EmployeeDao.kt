package com.example.lev.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeDao {

    @Insert
    suspend fun insertEmployee(employee: Employee)

    @Query("SELECT * FROM employee WHERE userId = :userId")
    fun getEmployee(userId: Int): Flow<Employee>

    @Query("SELECT * FROM employee")
    fun getAllEmployees(): Flow<List<Employee>>
}