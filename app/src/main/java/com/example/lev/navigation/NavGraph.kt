package com.example.lev.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.lev.data.SessionManager
import com.example.lev.leave.ApplyLeaveScreen
import com.example.lev.ui.notifications.NotificationScreen
import com.example.lev.ui.screens.EmployeeDashboardScreen
import com.example.lev.ui.screens.HRReportScreen
import com.example.lev.viewmodel.AuthViewModel
import com.example.lev.viewmodel.LeaveViewModel
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast

@Composable
fun NavGraph(
    leaveViewModel: LeaveViewModel,
    authViewModel: AuthViewModel
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = Screen.Welcome.route
    ) {
        // ---------------- WELCOME (SPLASH) ----------------
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onTimeout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        // ---------------- LOGIN ----------------
        composable(Screen.Login.route) {
            LoginScreen(
                onLogin = { email, password ->
                    authViewModel.login(email, password) { user ->
                        if (user != null) {
                            val route = when (user.role) {
                                "HR" -> Screen.HRDashboard.route
                                "Manager" -> Screen.ManagerHome.route
                                else -> Screen.Home.route
                            }
                            navController.navigate(route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        } else {
                            Toast.makeText(context, "Invalid credentials", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onForgotPasswordClick = {
                    navController.navigate(Screen.ForgotPassword.route)
                },
                onRegisterClick = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        // ---------------- REGISTER ----------------
        composable(Screen.Register.route) {
            RegisterScreen(
                onBackClick = { navController.popBackStack() },
                onRegisterClick = { name, email, password, role, department ->
                    authViewModel.register(name, email, password, role, department) { success ->
                        if (success) {
                            Toast.makeText(context, "Registration successful", Toast.LENGTH_SHORT).show()
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Register.route) { inclusive = true }
                            }
                        } else {
                            Toast.makeText(context, "Registration failed", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            )
        }

        // ---------------- FORGOT PASSWORD ----------------
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                onBackClick = { navController.popBackStack() },
                onResetPasswordClick = { email, callback ->
                    authViewModel.resetPasswordByEmail(email, callback)
                }
            )
        }

        // ---------------- HR DASHBOARD ----------------
        composable(Screen.HRDashboard.route) {
            HRDashboardScreen(
                leaveViewModel = leaveViewModel,
                authViewModel = authViewModel,
                onNavigateToAddEmployee = { navController.navigate(Screen.AddEmployee.route) },
                onNavigateToAssignManager = { navController.navigate(Screen.AssignManager.route) },
                onNavigateToSetLeaveQuota = { navController.navigate(Screen.SetLeaveQuota.route) },
                onNavigateToReports = { navController.navigate(Screen.HRReports.route) },
                onNotificationClick = { navController.navigate(Screen.Notification.route) },
                onEmployeesClick = { navController.navigate(Screen.EmployeeManagement.route) },
                onProfileClick = { navController.navigate(Screen.Profile.route) },
                onPendingClick = { navController.navigate(Screen.Manager.route) } // HR sees Manager requests in Manager screen
            )
        }

        // ---------------- EMPLOYEE MANAGEMENT ----------------
        composable(Screen.EmployeeManagement.route) {
            EmployeeManagementScreen(
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() },
                onAddEmployeeClick = { navController.navigate(Screen.AddEmployee.route) },
                onEditEmployee = { id -> navController.navigate(Screen.EditEmployee.createRoute(id)) },
                onDashboardClick = { navController.navigate(Screen.HRDashboard.route) },
                onReportsClick = { navController.navigate(Screen.HRReports.route) },
                onProfileClick = { navController.navigate(Screen.Profile.route) }
            )
        }

        composable(Screen.AddEmployee.route) {
            AddEmployeeScreen(
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditEmployee.route,
            arguments = listOf(navArgument("employeeId") { type = NavType.IntType })
        ) { backStackEntry ->
            val empId = backStackEntry.arguments?.getInt("employeeId") ?: 0
            EditEmployeeScreen(
                employeeId = empId,
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.SetLeaveQuota.route) {
            SetLeaveQuotaScreen(
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.AssignManager.route) {
            AssignManagerScreen(
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.TeamCalendar.route) {
            TeamCalendarScreen(
                viewModel = leaveViewModel,
                department = authViewModel.currentDepartment,
                onBackClick = { navController.popBackStack() }
            )
        }

        // ---------------- HR REPORTS ----------------
        composable(Screen.HRReports.route) {
            HRReportsScreen(
                leaveViewModel = leaveViewModel,
                onBackClick = { navController.popBackStack() },
                onFilterClick = { navController.navigate(Screen.ReportFilter.route) },
                onDashboardClick = { navController.navigate(Screen.HRDashboard.route) },
                onEmployeesClick = { navController.navigate(Screen.EmployeeManagement.route) },
                onProfileClick = { navController.navigate(Screen.Profile.route) }
            )
        }

        composable(Screen.ReportFilter.route) {
            ReportFilterScreen(
                leaveViewModel = leaveViewModel,
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // ---------------- EMPLOYEE DASHBOARD ----------------
        composable(Screen.Home.route) {
            EmployeeDashboardScreen(
                leaveViewModel = leaveViewModel,

                onNavigateToApplyLeave = {
                    navController.navigate(Screen.ApplyLeave.route)
                },

                onNavigateToLeaveHistory = {
                    navController.navigate(Screen.LeaveHistory.route)
                },

                onNavigateToNotifications = {
                    navController.navigate(Screen.Notification.route)
                },

                onNavigateToTeamCalendar = {
                    navController.navigate(Screen.TeamCalendar.route)
                },

                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }

        // ---------------- APPLY LEAVE ----------------
        composable(Screen.ApplyLeave.route) {
            ApplyLeaveScreen(
                viewModel = leaveViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // ---------------- EDIT LEAVE REQUEST ----------------
        composable(
            route = Screen.EditLeaveRequest.route,
            arguments = listOf(navArgument("leaveId") { type = NavType.IntType })
        ) { backStackEntry ->
            val leaveId = backStackEntry.arguments?.getInt("leaveId") ?: 0
            EditLeaveRequestScreen(
                leaveId = leaveId,
                viewModel = leaveViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // ---------------- LEAVE HISTORY ----------------
        composable(Screen.LeaveHistory.route) {
            LeaveHistoryScreen(
                viewModel = leaveViewModel,
                employeeId = SessionManager.currentUserId,
                onBackClick = { navController.popBackStack() },
                onLeaveClick = { leave ->
                    if (leave.status == "Pending") {
                        navController.navigate(Screen.EditLeaveRequest.createRoute(leave.leaveId))
                    }
                }
            )
        }

        // ---------------- MANAGER HOME ----------------
        composable(Screen.ManagerHome.route) {
            ManagerHomeScreen(
                viewModel = leaveViewModel,
                onApprovalsClick = { navController.navigate(Screen.Manager.route) },
                onLeaveClick = { navController.navigate(Screen.LeaveHistory.route) },
                onProfileClick = { navController.navigate(Screen.Profile.route) },
                onNotificationClick = { navController.navigate(Screen.Notification.route) },
                onApplyLeaveClick = { navController.navigate(Screen.ApplyLeave.route) },
                onTeamCalendarClick = { navController.navigate(Screen.TeamCalendar.route) }
            )
        }

        // ---------------- MANAGER APPROVALS (PENDING) ----------------
        composable(Screen.Manager.route) {
            ManagerScreen(
                viewModel = leaveViewModel,
                navController = navController
            )
        }

        // ---------------- APPROVAL DETAILS ----------------
        composable(
            route = Screen.ApprovalDetails.route,
            arguments = listOf(navArgument("leaveId") { type = NavType.IntType })
        ) { backStackEntry ->
            val leaveId = backStackEntry.arguments?.getInt("leaveId") ?: 0
            ApprovalDetailsScreen(
                leaveId = leaveId,
                leaveViewModel = leaveViewModel,
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // ---------------- NOTIFICATIONS ----------------
        composable(Screen.Notification.route) {
            NotificationScreen(
                viewModel = leaveViewModel,
                userId = SessionManager.currentUserId,
                role = SessionManager.currentRole,
                onHomeClick = { 
                    if (SessionManager.currentRole == "Manager") navController.navigate(Screen.ManagerHome.route)
                    else navController.navigate(Screen.Home.route)
                },
                onLeaveClick = { navController.navigate(Screen.LeaveHistory.route) },
                onApprovalsClick = { navController.navigate(Screen.Manager.route) },
                onProfileClick = { navController.navigate(Screen.Profile.route) },
                onDashboardClick = { navController.navigate(Screen.HRDashboard.route) },
                onEmployeesClick = { navController.navigate(Screen.EmployeeManagement.route) },
                onReportsClick = { navController.navigate(Screen.HRReports.route) }
            )
        }
        
        // ---------------- PROFILE ----------------
        composable(Screen.Profile.route) {
            ProfileScreen(
                authViewModel = authViewModel,
                leaveViewModel = leaveViewModel,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onHomeClick = { 
                    if (SessionManager.currentRole == "Manager") navController.navigate(Screen.ManagerHome.route)
                    else navController.navigate(Screen.Home.route)
                },
                onLeaveClick = { navController.navigate(Screen.LeaveHistory.route) },
                onApprovalsClick = { navController.navigate(Screen.Manager.route) },
                onDashboardClick = { navController.navigate(Screen.HRDashboard.route) },
                onEmployeesClick = { navController.navigate(Screen.EmployeeManagement.route) },
                onReportsClick = { navController.navigate(Screen.HRReports.route) },
                onNotificationClick = { navController.navigate(Screen.Notification.route) },
                onEditProfileClick = { navController.navigate(Screen.EditProfile.route) },
                onChangePasswordClick = { navController.navigate(Screen.ChangePassword.route) },
                onNotificationPreferencesClick = { navController.navigate(Screen.NotificationPreferences.route) }
            )
        }

        composable(Screen.EditProfile.route) {
            EditProfileScreen(
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.ChangePassword.route) {
            ChangePasswordScreen(
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.NotificationPreferences.route) {
            NotificationPreferencesScreen(
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.HRReport.route) {
            val context = LocalContext.current

            HRReportScreen(
                viewModel = leaveViewModel,
                context = context
            )
        }
    }
}