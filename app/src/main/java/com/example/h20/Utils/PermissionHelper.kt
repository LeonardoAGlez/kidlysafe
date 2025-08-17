package com.example.h20.Utils



import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.util.Log
import com.example.h20.Security.ParentalDeviceAdminReceiver
import com.example.h20.Models.PermissionStatus

class PermissionHelper(private val context: Context) {

    companion object {
        private const val PREFS_NAME = "ParentalControlPrefs"
        private const val KEY_MEDIA_PROJECTION_RESULT_CODE = "media_projection_result_code"
        private const val KEY_MEDIA_PROJECTION_DATA = "media_projection_data"
        private const val KEY_HAS_SCREEN_CAPTURE_PERMISSION = "has_screen_capture_permission"
    }

    private val sharedPrefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val devicePolicyManager: DevicePolicyManager =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

    private val adminComponent = ComponentName(context, ParentalDeviceAdminReceiver::class.java)

    /**
     * Verifica si tenemos permisos de captura de pantalla guardados
     */
    fun hasScreenCapturePermission(): Boolean {
        return sharedPrefs.getBoolean(KEY_HAS_SCREEN_CAPTURE_PERMISSION, false)
    }

    /**
     * Guarda los permisos de captura de pantalla obtenidos
     */
    fun saveScreenCapturePermission(resultCode: Int, data: Intent) {
        try {
            with(sharedPrefs.edit()) {
                putInt(KEY_MEDIA_PROJECTION_RESULT_CODE, resultCode)
                putString(KEY_MEDIA_PROJECTION_DATA, intentToString(data))
                putBoolean(KEY_HAS_SCREEN_CAPTURE_PERMISSION, true)
                apply()
            }
            Log.d("PermissionHelper", "Permisos de captura guardados")
        } catch (e: Exception) {
            Log.e("PermissionHelper", "Error guardando permisos: ${e.message}")
        }
    }

    /**
     * Obtiene los permisos de captura de pantalla guardados
     */
    fun getScreenCapturePermission(): Pair<Int, Intent?> {
        val resultCode = sharedPrefs.getInt(KEY_MEDIA_PROJECTION_RESULT_CODE, 0)
        val dataString = sharedPrefs.getString(KEY_MEDIA_PROJECTION_DATA, null)

        val intent = dataString?.let { stringToIntent(it) }

        return Pair(resultCode, intent)
    }

    /**
     * Verifica si la app tiene permisos de administrador de dispositivos
     */
    fun isDeviceAdminActive(): Boolean {
        return try {
            devicePolicyManager.isAdminActive(adminComponent)
        } catch (e: Exception) {
            Log.e("PermissionHelper", "Error verificando admin: ${e.message}")
            false
        }
    }

    /**
     * Solicita permisos de administrador de dispositivos
     */
    fun requestDeviceAdminPermission(): Intent {
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
        intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
        intent.putExtra(
            DevicePolicyManager.EXTRA_ADD_EXPLANATION,
            "Esta aplicación necesita permisos de administrador para funcionar como control parental y evitar su desinstalación accidental."
        )
        return intent
    }

    /**
     * Verifica todos los permisos necesarios
     */
    fun checkAllPermissions(): PermissionStatus {
    return PermissionStatus(
        isScreenCaptureGranted = hasScreenCapturePermission(),
        isDeviceAdminEnabled = isDeviceAdminActive()
    )
}

    /**
     * Limpia los permisos guardados (útil para debugging o reset)
     */
    fun clearSavedPermissions() {
        with(sharedPrefs.edit()) {
            remove(KEY_MEDIA_PROJECTION_RESULT_CODE)
            remove(KEY_MEDIA_PROJECTION_DATA)
            remove(KEY_HAS_SCREEN_CAPTURE_PERMISSION)
            apply()
        }
        Log.d("PermissionHelper", "Permisos limpiados")
    }

    /**
     * Convierte Intent a String para almacenamiento
     */
    private fun intentToString(intent: Intent): String {
        return try {
            intent.toUri(Intent.URI_INTENT_SCHEME)
        } catch (e: Exception) {
            Log.e("PermissionHelper", "Error convirtiendo intent a string: ${e.message}")
            ""
        }
    }

    /**
     * Convierte String a Intent
     */
    private fun stringToIntent(intentString: String): Intent? {
        return try {
            Intent.parseUri(intentString, Intent.URI_INTENT_SCHEME)
        } catch (e: Exception) {
            Log.e("PermissionHelper", "Error convirtiendo string a intent: ${e.message}")
            null
        }
    }

    /**
     * Valida que los permisos sigan siendo válidos
     */
    fun validateSavedPermissions(): Boolean {
        if (!hasScreenCapturePermission()) {
            return false
        }

        val (resultCode, data) = getScreenCapturePermission()
        return resultCode != 0 && data != null
    }
}