package com.example.h20

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.h20.screens.AuthenticationScreen // Importa tu Composable
import com.example.h20.screens.SettingsHostActivity
import com.example.h20.services.ScreenCaptureService
import com.example.h20.ui.theme.H20Theme // Asegúrate que tu tema exista
import com.example.h20.screens.SettingsScreen

class AuthenticationActivity : ComponentActivity() {
    // Ya no necesitas 'binding' ni 'parentalAuthManager' directamente aquí si
    // la lógica de autenticación (comparar PIN) se maneja en AuthenticationScreen
    // o en un ViewModel.

    private var action: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        action = intent.getStringExtra("action")

        // La lógica de ParentalAuthManager para verificar el PIN
        // se moverá a donde se consume la entrada del PIN, idealmente un ViewModel
        // o directamente en el Composable si es simple.
        // Por ahora, para simplificar, la lógica de validación del PIN
        // estará en AuthenticationScreen.kt como se mostró en el ejemplo anterior.

        setContent {
            H20Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AuthenticationScreen(
                        action = action ?: "Autenticación", // Proporciona un valor predeterminado
                        onAuthSuccess = {
                            handleSuccessfulAuthentication()
                        },
                        onNavigateBack = {
                            // Si el usuario presiona "atrás" en la pantalla de autenticación
                            finish() // Cierra la actividad sin hacer nada
                        }
                    )
                }
            }
        }
    }

    private fun handleSuccessfulAuthentication() {
        when (action) {
            "stop_service" -> {
                stopService(Intent(this, ScreenCaptureService::class.java))
                Toast.makeText(this, "Servicio detenido", Toast.LENGTH_SHORT).show()
            }
            "settings" -> {
                // Abrir la nueva actividad anfitriona para la pantalla de configuración de Compose
                startActivity(Intent(this, SettingsHostActivity::class.java)) // CAMBIO AQUÍ
            }
            else -> {
                Toast.makeText(this, "Acción autenticada", Toast.LENGTH_SHORT).show()
            }
        }
        finish()
    }
}
