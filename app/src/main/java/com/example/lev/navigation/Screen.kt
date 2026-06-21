package com.example.lev.navigation

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    object Home : Screen("home")
    object ApplyLeave : Screen("apply_leave")
    object EditLeaveRequest : Screen("edit_leave_request/{leaveId}") {
        fun createRoute(leaveId: Int) = "edit_leave_request/$leaveId"
    }
    object LeaveHistory : Screen("leave_history")
    object Manager : Screen("manager")
    object ManagerHome : Screen("manager_home")
    object ApprovalDetails : Screen("approval_details/{leaveId}") {
        fun createRoute(leaveId: Int) = "approval_details/$leaveId"
    }
    object Notification : Screen("notification")
    object Profile : Screen("profile")
    object EditProfile : Screen("edit_profile")
    object ChangePassword : Screen("change_password")
    object NotificationPreferences : Screen("notification_preferences")
    object HRDashboard : Screen("hr_dashboard")
    object EmployeeManagement : Screen("employee_management")
    object AddEmployee : Screen("add_employee")
    object EditEmployee : Screen("edit_employee/{employeeId}") {
        fun createRoute(employeeId: Int) = "edit_employee/$employeeId"
    }
    object SetLeaveQuota : Screen("set_leave_quota")
    object AssignManager : Screen("assign_manager")
    object TeamCalendar : Screen("team_calendar")
    object HRReports : Screen("hr_reports")
    object ReportFilter : Screen("report_filter")
    object HRReport : Screen("hr_report")
}