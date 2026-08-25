package com.pymobile.ide.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object ProjectDashboard : Screen("project_dashboard/{projectId}") {
        fun createRoute(projectId: String) = "project_dashboard/$projectId"
    }
    object Editor : Screen("editor/{projectId}") {
        fun createRoute(projectId: String) = "editor/$projectId"
    }
    object Terminal : Screen("terminal/{projectId}") {
        fun createRoute(projectId: String) = "terminal/$projectId"
    }
    object Git : Screen("git/{projectId}") {
        fun createRoute(projectId: String) = "git/$projectId"
    }
    object RunningProcesses : Screen("running_processes")
    object Logs : Screen("logs/{projectId}") {
        fun createRoute(projectId: String) = "logs/$projectId"
    }
    object Settings : Screen("settings")
}
