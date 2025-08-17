package com.example.h20.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.h20.ui.theme.H20Theme
import kotlinx.coroutines.launch

// Simulación de una contraseña/PIN guardado. En una app real, esto debería
// ser manejado de forma segura (ej. SharedPreferences encriptadas).
const val CORRECT_PIN = "1234" // ¡Cambia esto en una app real!

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthenticationScreen(
    action: String, // Para saber qué acción se está autenticando (ej. "stop_service")
    onAuthSuccess: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current // Útil para Toasts o mensajes

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Autenticación Requerida") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Por favor, ingresa el PIN para continuar con la acción:",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "'${action.replace("_", " ").replaceFirstChar { it.uppercase() }}'", // Formatea el nombre de la acción
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = pinInput,
                onValueChange = { if (it.length <= 4) pinInput = it.filter { char -> char.isDigit() } }, // Limita a 4 dígitos
                label = { Text("PIN de 4 dígitos") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(0.7f)
            )
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (pinInput == CORRECT_PIN) {
                        onAuthSuccess()
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("PIN incorrecto. Inténtalo de nuevo.")
                        }
                        pinInput = "" // Limpiar campo en caso de error
                    }
                },
                enabled = pinInput.length == 4 // Habilita el botón solo si se ingresaron 4 dígitos
            ) {
                Text("Confirmar")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AuthenticationScreenPreview() {
    H20Theme {
        AuthenticationScreen(
            action = "stop_service",
            onAuthSuccess = {},
            onNavigateBack = {}
        )
    }
}