package mx.edu.utez.zancada.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import mx.edu.utez.zancada.navegacion.AppRoutes
import mx.edu.utez.zancada.ui.viewmodels.AuthViewModel

private data class BottomNavItem(
    val label: String,
    val route: String,
    val icon: ImageVector
)

@Composable
fun MainScreen(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit
) {
    val bottomNavController = rememberNavController()
    val items = listOf(
        BottomNavItem("Recorrido", AppRoutes.Walk.route, Icons.Default.DirectionsWalk),
        BottomNavItem("Misiones", AppRoutes.Missions.route, Icons.Default.EmojiEvents),
        BottomNavItem("Favoritos", AppRoutes.Favorites.route, Icons.Default.Favorite),
        BottomNavItem("Perfil", AppRoutes.Profile.route, Icons.Default.Person)
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                items.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            bottomNavController.navigate(item.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = AppRoutes.Walk.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppRoutes.Walk.route) { WalkScreen() }
            composable(AppRoutes.Missions.route) { MissionsScreen() }
            composable(AppRoutes.Favorites.route) { FavoritesScreen() }
            composable(AppRoutes.Profile.route) {
                ProfileScreen(viewModel = authViewModel, onLogout = onLogout)
            }
        }
    }
}