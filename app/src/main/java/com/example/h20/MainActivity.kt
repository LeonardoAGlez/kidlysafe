package com.example.h20

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.h20.screens.MainScreen
import com.example.h20.screens.AuthenticationScreen
import com.example.h20.screens.LogsScreen
import com.example.h20.ui.theme.H20Theme
import com.example.h20.Utils.PermissionHelper
import com.example.h20.Models.PermissionStatus
import com.example.h20.screens.SettingsScreen
import com.example.h20.services.ScreenCaptureService
import androidx.compose.runtime.getValue
import com.example.h20.navigation.AppNavGraph

object AppDestinations {
    const val HOME_ROUTE = "home" // Asumo que "main" en tu NavHost es tu ruta HOME
    const val AUTH_ROUTE = "authentication/{action}"
    const val SETTINGS_ROUTE = "settings" // Ya está definido, ¡perfecto!
    const val LOGS_ROUTE = "logs" // Añadido para consistencia si no lo tenías

    fun authRouteWithAction(action: String) = "authentication/$action"
}


class MainActivity : ComponentActivity() {
    private lateinit var mediaProjectionManager: MediaProjectionManager
    private lateinit var permissionHelper: PermissionHelper

    // Hazlo global para poder actualizarlo desde cualquier parte
    private var _permissionStatus = mutableStateOf(PermissionStatus())
    private var permissionStatus: PermissionStatus
        get() = _permissionStatus.value
        set(value) { _permissionStatus.value = value }
    private var mediaProjectionIntent: Intent? = null
    private var mediaProjectionResultCode: Int = 0


    // ✅ Reemplaza startActivityForResult con Activity Result APIs
    private val screenCapturePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            mediaProjectionIntent = result.data
            mediaProjectionResultCode = result.resultCode
        }
    }

    private val deviceAdminPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        // Actualiza el estado aquí
        permissionStatus = permissionHelper.checkAllPermissions()
        if (permissionHelper.isDeviceAdminActive()) {
            Toast.makeText(this, "Permisos de administrador otorgados", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Permisos de administrador necesarios", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initializeComponents()

        setContent {
            H20Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ParentalControlApp()
                }
            }
        }
        Log.d("ScreenCaptureService", "Servicio creado")
    }


    private fun initializeComponents() {
        mediaProjectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        permissionHelper = PermissionHelper(this)
    }

    @Composable
    fun ParentalControlApp() {
        val navController = rememberNavController()
        val context = LocalContext.current

    // Usa el estado global
        val permissionStatus by rememberUpdatedState(_permissionStatus.value)
        var isServiceRunning by remember { mutableStateOf(isServiceRunning(ScreenCaptureService::class.java)) }

        // Efecto para actualizar estados cuando se vuelve a la pantalla
        LaunchedEffect(Unit) {
            _permissionStatus.value = permissionHelper.checkAllPermissions()
            isServiceRunning = isServiceRunning(ScreenCaptureService::class.java)
        }

        // En tu MainActivity.kt, dentro de @Composable fun ParentalControlApp()

// ... (código existente: navController, context, permissionStatus, isServiceRunning) ...

        NavHost(
            navController = navController,
            startDestination = "main" // o AppDestinations.HOME_ROUTE si lo cambiaste
        ) {
            composable("main") {
                MainScreen(
                    permissionStatus = permissionStatus,
                    isServiceRunning = isServiceRunning,
                    onStartStopService = {
                        if (isServiceRunning) {
                            // Si está corriendo, navega a autenticación para detener
                            navController.navigate(AppDestinations.authRouteWithAction("stop_service"))
                        } else {
                            // Si no está corriendo, inicia el servicio
                            startCaptureService {
                                isServiceRunning = isServiceRunning(ScreenCaptureService::class.java)
                            }
                        }
                    },
                    onRequestScreenCapture = {
                        requestScreenCapturePermission {
                            _permissionStatus.value = permissionHelper.checkAllPermissions()                        }
                    },
                    onRequestDeviceAdmin = {
                        requestDeviceAdminPermission {
                            _permissionStatus.value = permissionHelper.checkAllPermissions()
                        }
                    },
                    onNavigateToLogs = { navController.navigate(AppDestinations.LOGS_ROUTE) },
                    onNavigateToSettings = { navController.navigate(AppDestinations.authRouteWithAction("settings")) }
                )
            }

            composable(AppDestinations.LOGS_ROUTE) { // Usar constante
                LogsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(AppDestinations.AUTH_ROUTE) { backStackEntry -> // Usar constante
                val action = backStackEntry.arguments?.getString("action") ?: ""
                AuthenticationScreen(
                    action = action,
                    onAuthSuccess = {
                        when (action) {
                            "stop_service" -> {
                                stopCaptureService()
                                isServiceRunning = isServiceRunning(ScreenCaptureService::class.java)
                                navController.popBackStack() // Volver después de detener el servicio
                            }
                            "settings" -> {
                                // Navegar a la pantalla de configuración REAL después de la autenticación
                                navController.navigate(AppDestinations.SETTINGS_ROUTE) {
                                    // Opcional: limpiar la pantalla de autenticación del backstack
                                    popUpTo(AppDestinations.authRouteWithAction("settings")) {
                                        inclusive = true
                                    }
                                }
                            }
                            // Puedes añadir más acciones aquí si es necesario
                        }
                        // No llames a popBackStack aquí para el caso "settings"
                        // porque ya navegamos a una nueva pantalla.
                        // Solo llama a popBackStack para acciones que deben volver
                        // a la pantalla anterior después de completarse.
                        if (action != "settings") { // Solo haz pop si no es la acción de configuración
                            navController.popBackStack()
                        }
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // NUEVA RUTA PARA SETTINGS
            composable(AppDestinations.SETTINGS_ROUTE) {
                SettingsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            // Dentro de NavHost en MainActivity.kt
            composable("auth/{action}") { backStackEntry ->
                val action = backStackEntry.arguments?.getString("action") ?: ""
                AuthenticationScreen( // Este es el Composable
                    action = action,
                    onAuthSuccess = {
                        when (action) {
                            "stop_service" -> { /* ... */ }
                            "settings" -> {
                                navController.navigate(AppDestinations.SETTINGS_ROUTE) {
                                    popUpTo(AppDestinations.authRouteWithAction("settings")) { inclusive = true }
                                }
                            }
                        }
                        if (action != "settings") {
                            navController.popBackStack()
                        }
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

    }


    private fun startCaptureService(onComplete: () -> Unit = {}) {
        if (!permissionHelper.hasScreenCapturePermission()) {
            requestScreenCapturePermission()
            return
        }

        if (!permissionHelper.isDeviceAdminActive()) {
            requestDeviceAdminPermission()
            return
        }

        // ✅ PASAR PERMISOS AL SERVICIO
        val serviceIntent = Intent(this, ScreenCaptureService::class.java).apply {
            val (resultCode, data) = permissionHelper.getScreenCapturePermission()
            putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, resultCode)
            putExtra(ScreenCaptureService.EXTRA_DATA, data)
        }

        startForegroundService(serviceIntent)
        Toast.makeText(this, "Monitoreo iniciado en segundo plano", Toast.LENGTH_SHORT).show()
        onComplete()
    }

    private fun stopCaptureService() {
        val serviceIntent = Intent(this, ScreenCaptureService::class.java)
        stopService(serviceIntent)
        Toast.makeText(this, "Monitoreo detenido", Toast.LENGTH_SHORT).show()
    }

    private fun requestScreenCapturePermission(onComplete: () -> Unit = {}) {
        val intent = mediaProjectionManager.createScreenCaptureIntent()
        screenCapturePermissionLauncher.launch(intent)

        // Llamar onComplete después de un breve delay para dar tiempo al launcher
        android.os.Handler(mainLooper).postDelayed(onComplete, 500)
    }

    private fun requestDeviceAdminPermission(onComplete: () -> Unit = {}) {
        val intent = permissionHelper.requestDeviceAdminPermission()
        deviceAdminPermissionLauncher.launch(intent)

        // Llamar onComplete después de un breve delay
        android.os.Handler(mainLooper).postDelayed(onComplete, 500)
    }

    private fun isServiceRunning(serviceClass: Class<*>): Boolean {
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        @Suppress("DEPRECATION")
        for (service in manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                return true
            }
        }
        return false
    }



}