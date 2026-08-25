package com.pymobile.ide

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pymobile.ide.domain.model.PythonProject
import com.pymobile.ide.git.GitManager
import com.pymobile.ide.runtime.ProcessManager
import com.pymobile.ide.storage.DependencyManager
import com.pymobile.ide.terminal.TerminalEngine
import com.pymobile.ide.theme.IdeBackground
import com.pymobile.ide.theme.PyMobileIDETheme
import com.pymobile.ide.ui.navigation.Screen
import com.pymobile.ide.ui.screens.*
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as PyMobileApplication
        val storageManager = app.storageManager
        val runtimeManager = app.runtimeManager
        val dependencyManager = DependencyManager(runtimeManager)
        val gitManager = GitManager(runtimeManager)
        val terminalEngine = TerminalEngine(runtimeManager)

        setContent {
            PyMobileIDETheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = IdeBackground
                ) {
                    val navController = rememberNavController()
                    val coroutineScope = rememberCoroutineScope()
                    var projects by remember { mutableStateOf<List<PythonProject>>(emptyList()) }

                    LaunchedEffect(Unit) {
                        projects = storageManager.getAllProjects()
                    }

                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route
                    ) {
                        composable(Screen.Home.route) {
                            HomeScreen(
                                projects = projects,
                                onCreateProject = { name, template, version ->
                                    coroutineScope.launch {
                                        val newProject = storageManager.createProject(name, template, version)
                                        projects = storageManager.getAllProjects()
                                        navController.navigate(Screen.ProjectDashboard.createRoute(newProject.id))
                                    }
                                },
                                onCloneRepo = { url, name ->
                                    coroutineScope.launch {
                                        val target = File(storageManager.projectsDir, name)
                                        target.mkdirs()
                                        val success = gitManager.clonePublicRepository(url, target) {}
                                        if (success) {
                                            projects = storageManager.getAllProjects()
                                            navController.navigate(Screen.ProjectDashboard.createRoute(name))
                                        }
                                    }
                                },
                                onOpenProject = { project ->
                                    navController.navigate(Screen.ProjectDashboard.createRoute(project.id))
                                },
                                onNavigateRunning = {
                                    navController.navigate(Screen.RunningProcesses.route)
                                },
                                onNavigateSettings = {
                                    navController.navigate(Screen.Settings.route)
                                }
                            )
                        }

                        composable(
                            route = Screen.ProjectDashboard.route,
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val projectId = backStackEntry.arguments?.getString("projectId")
                            val project = projects.find { it.id == projectId }

                            if (project != null) {
                                ProjectDashboardScreen(
                                    project = project,
                                    onRunProject = {
                                        ProcessManager.startProject(this@MainActivity, project, runtimeManager)
                                    },
                                    onStopProject = {
                                        ProcessManager.stopProject(project.id, runtimeManager)
                                    },
                                    onRestartProject = {
                                        ProcessManager.restartProject(this@MainActivity, project, runtimeManager)
                                    },
                                    onInstallDependencies = {
                                        coroutineScope.launch {
                                            dependencyManager.installAllDependencies(project) {}
                                        }
                                    },
                                    onOpenEditor = {
                                        navController.navigate(Screen.Editor.createRoute(project.id))
                                    },
                                    onOpenTerminal = {
                                        navController.navigate(Screen.Terminal.createRoute(project.id))
                                    },
                                    onOpenGit = {
                                        navController.navigate(Screen.Git.createRoute(project.id))
                                    },
                                    onOpenLogs = {
                                        navController.navigate(Screen.Logs.createRoute(project.id))
                                    },
                                    onBack = {
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }

                        composable(
                            route = Screen.Editor.route,
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val projectId = backStackEntry.arguments?.getString("projectId")
                            val project = projects.find { it.id == projectId }

                            if (project != null) {
                                EditorScreen(
                                    project = project,
                                    onRunProject = {
                                        ProcessManager.startProject(this@MainActivity, project, runtimeManager)
                                    },
                                    onBack = {
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }

                        composable(
                            route = Screen.Terminal.route,
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val projectId = backStackEntry.arguments?.getString("projectId")
                            val project = projects.find { it.id == projectId }

                            TerminalScreen(
                                project = project,
                                terminalEngine = terminalEngine,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = Screen.Git.route,
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val projectId = backStackEntry.arguments?.getString("projectId")
                            val project = projects.find { it.id == projectId }

                            if (project != null) {
                                GitScreen(
                                    project = project,
                                    gitManager = gitManager,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(Screen.RunningProcesses.route) {
                            RunningProcessesScreen(
                                onStopProcess = { id -> ProcessManager.stopProject(id, runtimeManager) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = Screen.Logs.route,
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val projectId = backStackEntry.arguments?.getString("projectId")
                            LogsScreen(
                                projectId = projectId,
                                runtimeManager = runtimeManager,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Screen.Settings.route) {
                            SettingsScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
