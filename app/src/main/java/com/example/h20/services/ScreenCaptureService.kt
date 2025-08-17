package com.example.h20.services

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.*
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.h20.Firebase.FirebaseManager
import com.example.h20.R
import com.example.h20.Utils.DeviceInfoHelper
import com.example.h20.Utils.LogManager
import com.example.h20.Utils.PermissionHelper
import com.example.h20.Models.CaptureLog
import com.example.h20.Utils.NetworkHelper
import kotlinx.coroutines.*
import java.io.ByteArrayOutputStream

class ScreenCaptureService : Service() {

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "ParentalControlChannel"
        private const val DEFAULT_INTERVAL = 30000L // 30 segundos

        // Extras para el Intent
        const val EXTRA_RESULT_CODE = "resultCode"
        const val EXTRA_DATA = "data"
    }

    // MediaProjection components
    private var mediaProjection: MediaProjection? = null
    private var imageReader: ImageReader? = null
    private var virtualDisplay: VirtualDisplay? = null

    // Managers
    private lateinit var logManager: LogManager
    private lateinit var firebaseManager: FirebaseManager
    private lateinit var permissionHelper: PermissionHelper

    // Threading
    private lateinit var captureHandler: Handler
    private lateinit var captureThread: HandlerThread

    // Coroutines
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var captureJob: Job? = null

    // State
    private var isCapturing = false

    private val captureRunnable = object : Runnable {
        override fun run() {
            if (isCapturing) {
                captureScreenAsync()
                captureHandler.postDelayed(this, DEFAULT_INTERVAL)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        Log.d("ScreenCaptureService", "Servicio creado")
        // Inicializar managers
        logManager = LogManager(this)
        firebaseManager = FirebaseManager()
        permissionHelper = PermissionHelper(this)

        // Configurar hilo de captura
        setupCaptureThread()

        // Crear canal de notificación
        createNotificationChannel()

        logManager.logSuccess("ScreenCaptureService creado")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // ✅ INICIAR EN PRIMER PLANO INMEDIATAMENTE
        startForeground(NOTIFICATION_ID, createNotification())

        // ✅ AGREGAR LOG PARA VERIFICAR
        Log.d("ScreenCaptureService", "Servicio iniciado/reiniciado")

        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0)
            ?: permissionHelper.getScreenCapturePermission().first
        val data = intent?.getParcelableExtra<Intent>(EXTRA_DATA)
            ?: permissionHelper.getScreenCapturePermission().second

        if (resultCode != 0 && data != null) {
            initializeMediaProjection(resultCode, data)
        } else {
            logManager.logError("No hay permisos válidos de captura de pantalla")
            stopSelf()
        }

        // ✅ HACER EL SERVICIO MÁS PERSISTENTE
        return START_STICKY
    }

    // ✅ AGREGAR ESTE MÉTODO PARA MANEJAR REINICIOS
    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        Log.d("ScreenCaptureService", "Task removida, pero servicio continúa")
        // El servicio seguirá funcionando aunque la app se cierre
    }

    private fun setupCaptureThread() {
        captureThread = HandlerThread("ScreenCaptureThread").apply {
            start()
        }
        captureHandler = Handler(captureThread.looper)
    }

    private fun initializeMediaProjection(resultCode: Int, data: Intent) {
        try {
            val mediaProjectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            mediaProjection = mediaProjectionManager.getMediaProjection(resultCode, data)

            if (mediaProjection != null) {
                setupImageReader()
                startCapturing()
                logManager.logSuccess("MediaProjection inicializado correctamente")
            } else {
                logManager.logError("Error al crear MediaProjection")
                stopSelf()
            }
        } catch (e: Exception) {
            logManager.logError("Error inicializando MediaProjection: ${e.message}")
            stopSelf()
        }
    }

    private fun setupImageReader() {
        try {
            val displayMetrics = resources.displayMetrics
            val density = displayMetrics.densityDpi

            // ✅ CONFIGURACIÓN OPTIMIZADA PARA RENDIMIENTO
            imageReader = ImageReader.newInstance(
                displayMetrics.widthPixels,
                displayMetrics.heightPixels,
                PixelFormat.RGBA_8888,
                2 // Buffer de 2 imágenes para mejor rendimiento
            )

            // ✅ CREAR VIRTUAL DISPLAY SIN BLOQUEAR UI
            virtualDisplay = mediaProjection?.createVirtualDisplay(
                "ParentalControlCapture",
                displayMetrics.widthPixels,
                displayMetrics.heightPixels,
                density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                imageReader?.surface,
                null,
                captureHandler // ✅ USAR HILO SEPARADO
            )

            // ✅ LISTENER EN HILO SEPARADO
            imageReader?.setOnImageAvailableListener(
                ImageAvailableListener(),
                captureHandler
            )

        } catch (e: Exception) {
            logManager.logError("Error configurando ImageReader: ${e.message}")
            stopSelf()
        }
    }

    private fun startCapturing() {
        if (!isCapturing) {
            isCapturing = true
            captureHandler.post(captureRunnable)
            logManager.logSuccess("Captura iniciada")
        }
    }

    private fun stopCapturing() {
        isCapturing = false
        captureHandler.removeCallbacks(captureRunnable)
        captureJob?.cancel()
        logManager.logSuccess("Captura detenida")
    }

    // ✅ CAPTURA ASÍNCRONA PARA NO BLOQUEAR
    private fun captureScreenAsync() {
        captureJob = serviceScope.launch {
            try {
                // ✅ AGREGAR ESTE LOG PARA VERIFICAR
                Log.d("ScreenCapture", "Capturando pantalla... ${System.currentTimeMillis()}")

                val image = withContext(Dispatchers.Main) {
                    imageReader?.acquireLatestImage()
                }

                image?.let { img ->
                    withContext(Dispatchers.Default) {
                        val bitmap = imageTobitmap(img)
                        img.close()

                        if (bitmap != null) {
                            // ✅ AGREGAR ESTE LOG
                            Log.d("ScreenCapture", "Imagen capturada: ${bitmap.width}x${bitmap.height}")
                            processCapturedImage(bitmap)
                        } else {
                            logManager.logError("No se pudo capturar la pantalla - posible FLAG_SECURE")
                        }
                    }
                }
            } catch (e: Exception) {
                logManager.logError("Error en captura asíncrona: ${e.message}")
            }
        }
    }

    // ✅ CONVERSIÓN OPTIMIZADA DE IMAGEN
    private suspend fun imageTobitmap(image: Image): Bitmap? = withContext(Dispatchers.Default) {
        try {
            val planes = image.planes
            val buffer = planes[0].buffer
            val pixelStride = planes[0].pixelStride
            val rowStride = planes[0].rowStride
            val rowPadding = rowStride - pixelStride * image.width

            val bitmap = Bitmap.createBitmap(
                image.width + rowPadding / pixelStride,
                image.height,
                Bitmap.Config.ARGB_8888
            )
            bitmap.copyPixelsFromBuffer(buffer)

            // Recortar el padding si existe
            if (rowPadding == 0) {
                bitmap
            } else {
                Bitmap.createBitmap(bitmap, 0, 0, image.width, image.height)
            }
        } catch (e: Exception) {
            logManager.logError("Error convirtiendo imagen: ${e.message}")
            null
        }
    }

    // ✅ PROCESAMIENTO ASÍNCRONO
    private suspend fun processCapturedImage(bitmap: Bitmap) = withContext(Dispatchers.IO) {
        try {
            // Comprimir imagen
            val compressedImage = compressImage(bitmap)
            val filename = "capture_${System.currentTimeMillis()}.jpg"

            // Crear log entry
            val logEntry = CaptureLog(
                timestamp = System.currentTimeMillis(),
                filename = filename,
                deviceInfo = DeviceInfoHelper.getDeviceInfo(),
                networkInfo = NetworkHelper.getNetworkInfo(this@ScreenCaptureService),
                user = firebaseManager.getCurrentUser()?.uid ?: "unknown"
            )

            // Guardar log
            logManager.logCapture(logEntry)

            // ✅ SUBIDA A FIREBASE EN BACKGROUND
            firebaseManager.uploadImage(compressedImage, filename) { success, error ->
                if (success) {
                    logManager.logSuccess("Subida exitosa: $filename")
                } else {
                    logManager.logError("Error subiendo $filename: $error")
                }
            }

            // ✅ LIBERAR BITMAP PARA AHORRAR MEMORIA
            bitmap.recycle()

        } catch (e: Exception) {
            logManager.logError("Error procesando imagen: ${e.message}")
        }
    }

    private fun compressImage(bitmap: Bitmap): ByteArray {
        val outputStream = ByteArrayOutputStream()
        // ✅ COMPRESIÓN AJUSTABLE PARA RENDIMIENTO
        bitmap.compress(Bitmap.CompressFormat.JPEG, 75, outputStream)
        return outputStream.toByteArray()
    }

    inner class ImageAvailableListener : ImageReader.OnImageAvailableListener {
        override fun onImageAvailable(reader: ImageReader) {
            // ✅ NO BLOQUEAR - Solo iniciar captura asíncrona
            if (isCapturing) {
                captureScreenAsync()
            }
        }
    }

    // ✅ NOTIFICACIÓN OPTIMIZADA
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Control Parental",
                NotificationManager.IMPORTANCE_LOW // ✅ BAJA PRIORIDAD PARA NO MOLESTAR
            ).apply {
                description = "Servicio de monitoreo parental activo"
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
                setSound(null, null)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val intent = Intent(this, com.example.h20.MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Control Parental Activo")
            .setContentText("Capturando pantalla cada 30s") // ✅ MÁS ESPECÍFICO
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setAutoCancel(false)
            .setSilent(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            // ✅ AGREGAR ACCIÓN PARA DETENER
            .addAction(
                android.R.drawable.ic_media_pause,
                "Pausar",
                createStopIntent()
            )
            .build()
    }

    private fun createStopIntent(): PendingIntent {
        val stopIntent = Intent(this, ScreenCaptureService::class.java).apply {
            action = "STOP_CAPTURE"
        }
        return PendingIntent.getService(
            this, 0, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    override fun onDestroy() {
        Log.d("ScreenCaptureService", "Servicio destruido")
        super.onDestroy()

        // ✅ LIMPIEZA ORDENADA
        stopCapturing()

        // Cancelar corrutinas
        serviceScope.cancel()

        // Liberar recursos
        virtualDisplay?.release()
        mediaProjection?.stop()
        imageReader?.close()

        // Terminar hilo
        captureThread.quitSafely()

        logManager.logSuccess("ScreenCaptureService destruido")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // ✅ MANEJAR CASOS DE MEMORIA BAJA
    override fun onLowMemory() {
        super.onLowMemory()
        logManager.logError("Memoria baja detectada")
        // Opcional: reducir calidad de captura temporalmente
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        when (level) {
            TRIM_MEMORY_RUNNING_LOW -> {
                logManager.logError("Memoria corriendo baja")
            }
            TRIM_MEMORY_RUNNING_CRITICAL -> {
                logManager.logError("Memoria crítica")
            }
        }
    }
}