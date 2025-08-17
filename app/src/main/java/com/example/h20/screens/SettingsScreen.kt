package com.example.h20.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.h20.ui.theme.H20Theme // Asegúrate que tu tema exista

// Aquí es donde normalmente interactuarías con SharedPreferences o DataStore
// para leer/escribir las preferencias. Por simplicidad, usaremos estados locales.

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit
) {
    // Estados de ejemplo para las configuraciones
    // En una app real, leerías estos valores de SharedPreferences/DataStore
    // y los guardarías cuando cambien.
    var notificationEnabled by remember { mutableStateOf(true) }
    var darkModeEnabled by remember { mutableStateOf(false) } // Podrías leer el tema actual

    val context = LocalContext.current // Útil para SharedPreferences

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuración") },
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
                .padding(16.dp)
        ) {
            SettingItemSwitch(
                title = "Habilitar Notificaciones",
                checked = notificationEnabled,
                onCheckedChange = {
                    notificationEnabled = it
                    // Aquí guardarías el valor en SharedPreferences/DataStore
                    // Ejemplo:
                    // val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE).edit()
                    // prefs.putBoolean("notifications_enabled", it)
                    // prefs.apply()
                }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingItemSwitch(
                title = "Modo Oscuro",
                checked = darkModeEnabled,
                onCheckedChange = {
                    darkModeEnabled = it
                    // Aquí manejarías el cambio de tema de la app
                    // Esto es más complejo y usualmente involucra un ViewModel
                    // o un estado global para el tema.
                }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Puedes añadir más configuraciones aquí (ej. para cambiar PIN, etc.)
            Text(
                text = "Cambiar PIN de Acceso",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                // .clickable { /* Navegar a una pantalla de cambio de PIN */ } // TODO
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Versión de la App: 1.0.0", // Podrías obtener esto dinámicamente
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
fun SettingItemSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    H20Theme {
        SettingsScreen(onNavigateBack = {})
    }
}
