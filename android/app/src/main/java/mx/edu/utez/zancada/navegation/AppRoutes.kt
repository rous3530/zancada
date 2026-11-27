package mx.edu.utez.zancada.navegacion

sealed class AppRoutes(val route: String) {
    object Login : AppRoutes("login")
    object Main : AppRoutes("main")


    object Walk : AppRoutes("walk")
    object Missions : AppRoutes("missions")
    object Favorites : AppRoutes("favorites")
    object Profile : AppRoutes("profile")
}