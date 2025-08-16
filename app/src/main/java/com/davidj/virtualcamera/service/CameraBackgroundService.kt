package com.davidj.virtualcamera.service

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.SurfaceTexture
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.Surface
import android.view.TextureView
import android.view.WindowManager
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat

class CameraBackgroundService : Service() {
    private lateinit var cameraService: CameraService
    private lateinit var textureView: TextureView
    private lateinit var windowManager: WindowManager

    @SuppressLint("ForegroundServiceType")
    override fun onCreate() {
        super.onCreate()
        setupOverlayView()
        startForeground(1, createNotification())
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, "")
            .setContentTitle("Camera Preview Active")
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setOngoing(true)
            .build()
    }

    private fun setupOverlayView() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        textureView = TextureView(this).apply {
            setSurfaceTextureListener(object : TextureView.SurfaceTextureListener {
                @RequiresPermission(Manifest.permission.CAMERA)
                override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
                    initializeCameraService(surface)
                }
                override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {}
                override fun onSurfaceTextureDestroyed(surface: SurfaceTexture) = true
                override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}
            })
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        )

        windowManager.addView(textureView, params)
    }

    @RequiresPermission(Manifest.permission.CAMERA)
    private fun initializeCameraService(surfaceTexture: SurfaceTexture) {
        val surface = Surface(surfaceTexture)
        cameraService = CameraService(
            applicationContext,
            surface,
            replaceCamera = false,
            runInBackground = true
        )
        cameraService.initialize()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (::cameraService.isInitialized) {
                //cameraService.release()
            }
            if (::textureView.isInitialized) {
                windowManager.removeView(textureView)
            }
        } catch (e: Exception) {
            Log.e("CameraBackgroundService", "Error in cleanup", e)
        }
    }
}