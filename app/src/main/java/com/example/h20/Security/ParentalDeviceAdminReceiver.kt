package com.example.h20.Security

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class ParentalDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.d("DeviceAdmin", "Administrador de dispositivos habilitado")
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.d("DeviceAdmin", "Administrador de dispositivos deshabilitado")
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        return "¿Estás seguro de que deseas desactivar el control parental?"
    }
}