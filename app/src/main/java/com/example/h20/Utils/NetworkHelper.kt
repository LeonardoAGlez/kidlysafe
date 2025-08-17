package com.example.h20.Utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager // Para obtener el nombre del WiFi
import android.os.Build
import androidx.compose.ui.input.key.type
import com.example.h20.Models.NetworkInfo // Asegúrate de importar tu data class

object NetworkHelper {

    /**
     * Devuelve un objeto NetworkInfo con información sobre el estado de la red.
     * Necesita el contexto para acceder a ConnectivityManager y WifiManager.
     */
    fun getNetworkInfo(context: Context): NetworkInfo { // Cambia el tipo de retorno a NetworkInfo
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        var connectionType = "Disconnected"
        var wifiSsid: String? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork
            if (network != null) {
                val capabilities = connectivityManager.getNetworkCapabilities(network)
                if (capabilities != null) {
                    connectionType = when {
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                            // Intenta obtener el SSID del WiFi si está conectado a WiFi
                            // Requiere permiso ACCESS_WIFI_STATE
                            // Y a partir de Android 9 (API 28), se necesita permiso de ubicación fina
                            // y que los servicios de ubicación estén habilitados para obtener el SSID.
                            // Esto puede ser complejo, así que manejamos el caso donde no se pueda obtener.
                            try {
                                if (context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
                                    Build.VERSION.SDK_INT < Build.VERSION_CODES.P) { // Antes de P, ACCESS_WIFI_STATE era suficiente
                                    val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager?
                                    @Suppress("DEPRECATION") // ConnectionInfo está deprecado pero aún se usa para SSID en algunos casos
                                    val connectionInfo = wifiManager?.connectionInfo
                                    if (connectionInfo != null && connectionInfo.ssid != null && connectionInfo.ssid != "<unknown ssid>") {
                                        wifiSsid = connectionInfo.ssid.removeSurrounding("\"") // Quita las comillas
                                    }
                                }
                            } catch (e: SecurityException) {
                                // Manejar excepción si no hay permisos (aunque el checkSelfPermission debería prevenirlo)
                                wifiSsid = "N/A (Permiso denegado)"
                            } catch (e: Exception){
                                // Otras excepciones
                                wifiSsid = "N/A"
                            }
                            "WiFi"
                        }
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
                        else -> "Unknown"
                    }
                } else {
                    connectionType = "Unknown (No capabilities)"
                }
            }
        } else {
            // Para versiones anteriores a Android M (API 23)
            @Suppress("DEPRECATION")
            val activeNetworkInfo = connectivityManager.activeNetworkInfo
            if (activeNetworkInfo != null && activeNetworkInfo.isConnected) {
                connectionType = when (activeNetworkInfo.type) {
                    ConnectivityManager.TYPE_WIFI -> {
                        try {
                            if (context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
                                Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
                                val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager?
                                @Suppress("DEPRECATION")
                                val connectionInfo = wifiManager?.connectionInfo
                                if (connectionInfo != null && connectionInfo.ssid != null && connectionInfo.ssid != "<unknown ssid>") {
                                    wifiSsid = connectionInfo.ssid.removeSurrounding("\"")
                                }
                            }
                        } catch (e: Exception) { wifiSsid = "N/A" }
                        "WiFi"
                    }
                    ConnectivityManager.TYPE_MOBILE -> "Cellular"
                    ConnectivityManager.TYPE_ETHERNET -> "Ethernet"
                    ConnectivityManager.TYPE_VPN -> "VPN"
                    else -> "Unknown (${activeNetworkInfo.typeName})"
                }
            }
        }

        return NetworkInfo(
            wifiName = wifiSsid,
            connectionType = connectionType
        )
    }
}

