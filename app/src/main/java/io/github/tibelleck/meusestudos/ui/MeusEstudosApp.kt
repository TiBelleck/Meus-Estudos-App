package io.github.tibelleck.meusestudos.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import io.github.tibelleck.meusestudos.ui.screens.HojeScreen
import io.github.tibelleck.meusestudos.ui.screens.ProgressoScreen
import io.github.tibelleck.meusestudos.ui.screens.ProjetoScreen
import io.github.tibelleck.meusestudos.ui.screens.ProjetosScreen
import io.github.tibelleck.meusestudos.ui.screens.PromptsScreen
import io.github.tibelleck.meusestudos.ui.screens.RevisaoScreen
import io.github.tibelleck.meusestudos.ui.screens.StepNav
import io.github.tibelleck.meusestudos.ui.screens.TrilhaScreen

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("hoje", "Hoje", Icons.Filled.Home),
    Tab("trilha", "Trilha", Icons.Filled.DateRange),
    Tab("cronometro", "Estudar", Icons.Filled.PlayArrow),
    Tab("projetos", "Projetos", Icons.Filled.Build),
    Tab("progresso", "Progresso", Icons.Filled.Star),
)

@Composable
fun MeusEstudosApp() {
    val vm: AppViewModel = viewModel()
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route

    val stepNav = remember(nav) {
        StepNav(
            onCourse = { nav.navigate("curso/$it") },
            onProject = { nav.navigate("projeto/$it") },
            onReview = { nav.navigate("revisao") },
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = current == tab.route,
                        onClick = { nav.goToTab(tab.route) },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.label, maxLines = 1) },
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
                    nav = stepNav,
                    onStudy = { nav.goToTab("cronometro") },
                    onSettings = { nav.navigate("ajustes") },
                )
            }
            composable("trilha") { TrilhaScreen(vm = vm, nav = stepNav) }
            composable("cronometro") { CronometroScreen(vm = vm) }
            composable("projetos") {
                ProjetosScreen(vm = vm, onOpenProject = { nav.navigate("projeto/$it") })
            }
            composable("progresso") {
                ProgressoScreen(
                    vm = vm,
                    onSettings = { nav.navigate("ajustes") },
                    onReview = { nav.navigate("revisao") },
                    onPrompts = { nav.navigate("prompts") },
                )
            }
            composable("curso/{id}") { entry ->
                val id = entry.arguments?.getString("id").orEmpty()
                CursoScreen(vm = vm, courseId = id, onBack = { nav.popBackStack() })
            }
            composable("projeto/{id}") { entry ->
                val id = entry.arguments?.getString("id").orEmpty()
                ProjetoScreen(vm = vm, projectId = id, onBack = { nav.popBackStack() })
            }
            composable("revisao") { RevisaoScreen(vm = vm, onBack = { nav.popBackStack() }) }
            composable("prompts") { PromptsScreen(onBack = { nav.popBackStack() }) }
            composable("ajustes") { AjustesScreen(vm = vm, onBack = { nav.popBackStack() }) }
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
