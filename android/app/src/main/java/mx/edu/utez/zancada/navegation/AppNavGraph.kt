package mx.edu.utez.zancada.navegacion

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import mx.edu.utez.zancada.ui.screens.LoginScreen
import mx.edu.utez.zancada.ui.screens.MainScreen
import mx.edu.utez.zancada.ui.viewmodels.AuthViewModel

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.Login.route
    ) {
        composable(AppRoutes.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(AppRoutes.Main.route) {
                        popUpTo(AppRoutes.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.Main.route) {
            MainScreen(
                authViewModel = authViewModel,
                onLogout = {
                    navController.navigate(AppRoutes.Login.route) {
                        popUpTo(AppRoutes.Main.route) { inclusive = true }
                    }
                }
            )
        }
    }
}