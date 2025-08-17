package com.example.h20.Utils

import android.os.Build
import com.example.h20.Models.DeviceInfo // Asegúrate de importar tu data class

object DeviceInfoHelper {

    /**
     * Devuelve un objeto DeviceInfo con información básica del dispositivo.
     */
    fun getDeviceInfo(): DeviceInfo { // Cambia el tipo de retorno a DeviceInfo
        // Intenta obtener un nombre más amigable para el dispositivo si está disponible
        val deviceName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            Build.DEVICE // O podrías intentar obtenerlo de Settings.Global.DEVICE_NAME (requiere más cuidado)
        } else {
            Build.MODEL // Fallback a model si no hay un nombre de dispositivo fácilmente accesible
        }

        return DeviceInfo(
            model = Build.MODEL,
            manufacturer = Build.MANUFACTURER,
            androidVersion = Build.VERSION.RELEASE,
            deviceName = deviceName // Usar el nombre de dispositivo obtenido
        )
    }
}