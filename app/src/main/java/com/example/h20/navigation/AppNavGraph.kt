package com.example.h20.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

// Aquí luego importaremos las pantallas
// import com.example.h20.screens.launch.SplashScreen
// import com.example.h20.screens.launch.WelcomeScreen
// import com.example.h20.screens.parents.ParentLoginScreen
// import com.example.h20.screens.parents.ParentHomeScreen
// import com.example.h20.screens.parents.ParentDeviceScreen
// import com.example.h20.screens.kids.KidPinSetupScreen
// import com.example.h20.screens.kids.KidPinEnterScreen

@Composable
fun AppNavGraph(startDestination: String = AppDestinations.Splash.route) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        // Pantallas de inicio
        composable(AppDestinations.Splash.route) {
            // TODO: SplashScreen(onFinish = { navController.navigate(AppDestinations.Welcome.route) })
        }

        composable(AppDestinations.Welcome.route) {
            // TODO: WelcomeScreen(
            //   onSelectParents = { navController.navigate(AppDestinations.ParentLogin.route) },
            //   onSelectKids = { navController.navigate(AppDestinations.KidPinEnter.route) }
            // )
        }

        // Pantallas de padres
        composable(AppDestinations.ParentLogin.route) {
            // TODO: ParentLoginScreen(onLoggedIn = { navController.navigate(AppDestinations.ParentHome.route) })
        }

        composable(AppDestinations.ParentHome.route) {
            // TODO: ParentHomeScreen(onOpenDevice = { childId ->
            //   navController.navigate(AppDestinations.ParentDevice.buildRoute(childId))
            // })
        }

        composable(
            route = AppDestinations.ParentDevice.route,
            arguments = listOf(navArgument("childId") { type = NavType.StringType })
        ) { backStackEntry ->
            val childId = backStackEntry.arguments?.getString("childId").orEmpty()
            // TODO: ParentDeviceScreen(childId = childId, onBack = { navController.popBackStack() })
        }

        // Pantallas de niños
        composable(AppDestinations.KidPinSetup.route) {
            // TODO: KidPinSetupScreen(onDone = { navController.popBackStack() })
        }

        composable(AppDestinations.KidPinEnter.route) {
            // TODO: KidPinEnterScreen(onValidated = { /* TODO: acción */ })
        }
    }
}
