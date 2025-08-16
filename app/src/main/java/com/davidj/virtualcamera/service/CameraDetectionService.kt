package com.davidj.virtualcamera.service

import android.Manifest
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import com.davidj.virtualcamera.R

class CameraDetectionService : Service() {

    private lateinit var usageStatsManager: UsageStatsManager
    private lateinit var cameraManager: CameraManager
    private lateinit var handler: Handler
    private val checkInterval = 1000L
    private var lastDetectedTime = 0L


    private val cameraPackageNames = setOf(
        "com.android.camera",
        "com.google.android.GoogleCamera",
        "com.sec.android.app.camera",
        "com.huawei.camera",
        "com.oneplus.camera"
    )


    override fun onCreate() {
        super.onCreate()

        usageStatsManager = getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager
        cameraManager = getSystemService(CAMERA_SERVICE) as CameraManager
        handler = Handler(Looper.getMainLooper())

        // Create foreground notification
        val notification = NotificationCompat.Builder(this, "camera_detection_channel")
            .setContentTitle("Camera Detection Service")
            .setContentText("Monitoring for camera usage")
            .setSmallIcon(R.drawable.baseline_notifications_active_24)
            .build()

        startForeground(1, notification)
        startCameraDetection()


    }

    private fun startCameraDetection() {
        handler.postDelayed(object : Runnable {
            override fun run() {
                checkForCameraUsage()
                handler.postDelayed(this, checkInterval)
            }
        }, checkInterval)
    }

    private fun checkForCameraUsage() {
        val currentTime = System.currentTimeMillis()
        val events = usageStatsManager.queryEvents(currentTime - 10000, currentTime)
        val event = UsageEvents.Event()

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                val packageName = event.packageName
                if (isCameraApp(
                        packageName,
                        function = TODO()
                    )) {  // Added missing parenthesis here
                    if (currentTime - lastDetectedTime > 5000) { // Throttle detection
                        lastDetectedTime = currentTime
                        Log.d("CameraDetection", "Camera app detected: $packageName")
                        notifyCameraActive(packageName)
                    }
                }
            }
        }
    }

    private fun isCameraApp(packageName: String, function: () -> Unit): Boolean {
        // Check against known camera packages
        if (cameraPackageNames.contains(packageName)) {
            return true
        }

        // Check if app has camera permission
        try {
            val packageInfo = packageManager.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
            packageInfo?.requestedPermissions?.forEach { permission ->
                if (permission == Manifest.permission.CAMERA) {
                    return true
                }
            }
        } catch (e: Exception) {
            Log.e("CameraDetection", "Error checking package permissions", e)
        }

        return false
    }


    private fun notifyCameraActive(packageName: String) {
        // Implement your notification logic here
        // This could be a broadcast, notification, or callback to your activity
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}