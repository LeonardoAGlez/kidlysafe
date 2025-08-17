package com.example.h20.screens // O donde tengas tus screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.h20.Models.PermissionStatus // Asumiendo que esta es tu data class o enum

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    permissionStatus: PermissionStatus,
    isServiceRunning: Boolean,
    onStartStopService: () -> Unit, // Unificado: si no está corriendo, inicia; si está, navega para detener
    onRequestScreenCapture: () -> Unit,
    onRequestDeviceAdmin: () -> Unit,
    onNavigateToLogs: () -> Unit,
    onNavigateToSettings: () -> Unit, // Esta podría ser la misma acción que onStartStopService si el servicio está corriendo
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Control Parental H20") },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Configuración")
                    }
                    IconButton(onClick = onNavigateToLogs) {
                        Icon(Icons.Filled.Info, contentDescription = "Ver Logs")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues) // Aplicar padding del Scaffold
                .padding(16.dp), // Padding adicional para el contenido
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            ServiceStatusSection(
                isServiceRunning = isServiceRunning,
                onStartStopClick = onStartStopService
            )

            Divider()

            PermissionsSection(
                permissionStatus = permissionStatus,
                onRequestScreenCapture = onRequestScreenCapture,
                onRequestDeviceAdmin = onRequestDeviceAdmin
            )

            // Puedes añadir más secciones aquí si es necesario
            // Spacer(modifier = Modifier.weight(1.0f)) // Para empujar los botones de abajo si los hubiera

        }
    }
}

@Composable
fun ServiceStatusSection(
    isServiceRunning: Boolean,
    onStartStopClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Estado del Servicio de Monitoreo",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (isServiceRunning) "Activo" else "Detenido",
            color = if (isServiceRunning) Color(0xFF4CAF50) else Color(0xFFF44336), // Verde si activo, Rojo si detenido
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Button(
            onClick = onStartStopClick,
            modifier = Modifier.fillMaxWidth(0.8f),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isServiceRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        ) {
            Text(if (isServiceRunning) "DETENER MONITOREO (Requiere Auth)" else "INICIAR MONITOREO")
        }
    }
}

@Composable
fun PermissionsSection(
    permissionStatus: PermissionStatus,
    onRequestScreenCapture: () -> Unit,
    onRequestDeviceAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Estado de los Permisos",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        PermissionStatusItem(
            name = "Captura de Pantalla",
            granted = permissionStatus.isScreenCaptureGranted,
            onRequestPermission = onRequestScreenCapture
        )

        PermissionStatusItem(
            name = "Administrador de Dispositivo",
            granted = permissionStatus.isDeviceAdminEnabled,
            onRequestPermission = onRequestDeviceAdmin
        )

        if (permissionStatus.allGranted) {
            Text(
                text = "Todos los permisos necesarios están concedidos.",
                color = Color(0xFF4CAF50), // Verde
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            Text(
                text = "Algunos permisos son necesarios para el funcionamiento completo.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun PermissionStatusItem(
    name: String,
    granted: Boolean,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, fontWeight = FontWeight.SemiBold)
            Text(
                text = if (granted) "Concedido" else "No concedido",
                color = if (granted) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
        }
        if (!granted) {
            Button(onClick = onRequestPermission,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text("Otorgar")
            }
        }
    }
}

// Preview para ayudarte a diseñar (opcional pero recomendado)
// @Preview(showBackground = true)
// @Composable
// fun MainScreenPreview_ServiceRunning_AllPermissions() {
//    H20Theme { // Asegúrate de tener tu tema
//        MainScreen(
//            permissionStatus = PermissionStatus(isScreenCaptureGranted = true, isDeviceAdminEnabled = true),
//            isServiceRunning = true,
//            onStartStopService = {},
//            onRequestScreenCapture = {},
//            onRequestDeviceAdmin = {},
//            onNavigateToLogs = {},
//            onNavigateToSettings = {}
//        )
//    }
// }

// @Preview(showBackground = true)
// @Composable
// fun MainScreenPreview_ServiceStopped_PermissionsNeeded() {
//    H20Theme {
//        MainScreen(
//            permissionStatus = PermissionStatus(isScreenCaptureGranted = false, isDeviceAdminEnabled = false),
//            isServiceRunning = false,
//            onStartStopService = {},
//            onRequestScreenCapture = {},
//            onRequestDeviceAdmin = {},
//            onNavigateToLogs = {},
//            onNavigateToSettings = {}
//        )
//    }
// }

