package com.example.lev

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lev.data.DatabaseInstance
import com.example.lev.navigation.NavGraph
import com.example.lev.repository.AuthRepository
import com.example.lev.repository.LeaveRepository
import com.example.lev.viewmodel.AuthViewModel
import com.example.lev.viewmodel.AuthViewModelFactory
import com.example.lev.viewmodel.LeaveViewModel
import com.example.lev.viewmodel.LeaveViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val db = DatabaseInstance.getDatabase(applicationContext)

            val leaveRepository = LeaveRepository(
                leaveDao = db.leaveDao(),
                notificationDao = db.notificationDao(),
                userDao = db.userDao()
            )
            val leaveFactory = LeaveViewModelFactory(leaveRepository)
            val leaveViewModel: LeaveViewModel = viewModel(factory = leaveFactory)

            val authRepository = AuthRepository(db.userDao())
            val authFactory = AuthViewModelFactory(authRepository)
            val authViewModel: AuthViewModel = viewModel(factory = authFactory)

            NavGraph(
                leaveViewModel = leaveViewModel,
                authViewModel = authViewModel
            )
        }
    }
}