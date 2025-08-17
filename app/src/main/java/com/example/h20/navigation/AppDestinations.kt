package com.example.h20.navigation

// Usamos sealed class para mantener todo organizado
sealed class AppDestinations(val route: String) {

    // Pantallas iniciales
    data object Splash : AppDestinations("splash")
    data object Welcome : AppDestinations("welcome")

    // Pantallas para padres
    data object ParentLogin : AppDestinations("parent_login")
    data object ParentHome : AppDestinations("parent_home")
    data object ParentDevice : AppDestinations("parent_device/{childId}") {
        fun buildRoute(childId: String) = "parent_device/$childId"
    }

    // Pantallas para niños
    data object KidPinSetup : AppDestinations("kid_pin_setup")
    data object KidPinEnter : AppDestinations("kid_pin_enter")

    // Pantallas adicionales que comentabas antes
    data object Logs : AppDestinations("logs")
    data object Settings : AppDestinations("settings")

    // Pantalla de autenticación con parámetro dinámico
    data object Auth : AppDestinations("auth/{action}") {
        fun withAction(action: String) = "auth/$action"
    }
}
