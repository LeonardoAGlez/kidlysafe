package com.example.h20.Utils

import android.content.Context
import android.util.Log
import com.example.h20.Models.CaptureLog
import com.google.type.Date
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

class LogManager(private val context: Context) {
    private val logFile = File(context.filesDir, "screen_capture_logs.txt")
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    init {
        if (!logFile.exists()) {
            logFile.createNewFile()
        }
    }

    fun logCapture(captureLog: CaptureLog) {
        val logEntry = buildString {
            append("[CAPTURE] ${dateFormat.format(java.util.Date(captureLog.timestamp))}\n")
            append("File: ${captureLog.filename}\n")
            append("User: ${captureLog.user}\n")
            append("Device: ${captureLog.deviceInfo.model} (${captureLog.deviceInfo.androidVersion})\n")
            append("Network: ${captureLog.networkInfo.wifiName ?: "No conectado"}\n")
            append("---\n")
        }
        writeLog(logEntry)
    }

    fun logError(message: String) {
        val logEntry = "[ERROR] ${dateFormat.format(java.util.Date())}: $message\n---\n"
        writeLog(logEntry)
    }

    fun logSuccess(message: String) {
        val logEntry = "[SUCCESS] ${dateFormat.format(java.util.Date())}: $message\n---\n"
        writeLog(logEntry)
    }

    private fun writeLog(entry: String) {
        try {
            logFile.appendText(entry)
        } catch (e: Exception) {
            Log.e("LogManager", "Error escribiendo log: ${e.message}")
        }
    }

    fun getAllLogs(): String {
        return try {
            logFile.readText()
        } catch (e: Exception) {
            "Error leyendo logs: ${e.message}"
        }
    }

    fun clearLogs() {
        try {
            logFile.writeText("")
        } catch (e: Exception) {
            Log.e("LogManager", "Error limpiando logs: ${e.message}")
        }
    }
}