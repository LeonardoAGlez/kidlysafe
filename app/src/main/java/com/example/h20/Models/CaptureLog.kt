package com.example.h20.Models

data class CaptureLog(
    val timestamp: Long,
    val filename: String,
    val deviceInfo: DeviceInfo,
    val networkInfo: NetworkInfo,
    val user: String
)

data class DeviceInfo(
    val model: String,
    val manufacturer: String,
    val androidVersion: String,
    val deviceName: String
)

data class NetworkInfo(
    val wifiName: String?,
    val connectionType: String
)

data class PermissionStatus(
    val isScreenCaptureGranted: Boolean = false,
    val isDeviceAdminEnabled: Boolean = false
    // Puedes añadir más permisos aquí si los necesitas en el futuro
    // val isLocationGranted: Boolean = false,
    // val isStorageGranted: Boolean = false,
) {
    /**
     * Propiedad computada para verificar fácilmente si todos los permisos
     * definidos en esta clase están concedidos.
     */
    val allGranted: Boolean
        get() = isScreenCaptureGranted && isDeviceAdminEnabled
    // && isLocationGranted (si añades más, inclúyelos aquí)
    // && isStorageGranted
}


