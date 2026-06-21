package com.example.lev.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.lev.repository.LeaveRepository

class LeaveViewModelFactory(
    private val repository: LeaveRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(LeaveViewModel::class.java)) {
            return LeaveViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}