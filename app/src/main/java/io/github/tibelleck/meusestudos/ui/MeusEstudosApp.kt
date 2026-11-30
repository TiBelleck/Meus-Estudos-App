package io.github.tibelleck.meusestudos.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.tibelleck.meusestudos.ui.screens.AjustesScreen
import io.github.tibelleck.meusestudos.ui.screens.CronometroScreen
import io.github.tibelleck.meusestudos.ui.screens.CursoScreen
import io.github.tibelleck.meusestudos.ui.screens.CursosScreen
import io.github.tibelleck.meusestudos.ui.screens.HojeScreen
import io.github.tibelleck.meusestudos.ui.screens.ProgressoScreen

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("hoje", "Hoje", Icons.Filled.Home),
    Tab("cursos", "Cursos", Icons.AutoMirrored.Filled.List),
    Tab("cronometro", "Estudar", Icons.Filled.PlayArrow),
    Tab("progresso", "Progresso", Icons.Filled.Star),
)

@Composable
fun MeusEstudosApp() {
    val vm: AppViewModel = viewModel()
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = current == tab.route,
                        onClick = { nav.goToTab(tab.route) },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            indicatorColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                }
            }
        },
    ) { inner ->
        NavHost(
            navController = nav,
            startDestination = "hoje",
            modifier = Modifier.padding(inner),
        ) {
            composable("hoje") {
                HojeScreen(
                    vm = vm,
                    onOpenCourse = { nav.navigate("curso/$it") },
                    onStudy = { nav.goToTab("cronometro") },
                    onSettings = { nav.navigate("ajustes") },
                )
            }
            composable("cursos") {
                CursosScreen(vm = vm, onOpenCourse = { nav.navigate("curso/$it") })
            }
            composable("curso/{id}") { entry ->
                val id = entry.arguments?.getString("id").orEmpty()
                CursoScreen(vm = vm, courseId = id, onBack = { nav.popBackStack() })
            }
            composable("cronometro") {
                CronometroScreen(vm = vm)
            }
            composable("progresso") {
                ProgressoScreen(vm = vm, onSettings = { nav.navigate("ajustes") })
            }
            composable("ajustes") {
                AjustesScreen(vm = vm, onBack = { nav.popBackStack() })
            }
        }
    }
}

private fun NavHostController.goToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
