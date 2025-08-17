package com.example.h20

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity

class LogsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Aquí deberías poner tu layout, por ejemplo:
        // setContentView(R.layout.activity_logs)
        Log.d("ScreenCaptureService", "Servicio creado")
    }
}