package com.davidj.virtualcamera.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaPlayer
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.Surface
import androidx.core.app.NotificationCompat
import com.davidj.virtualcamera.MainActivity
import com.davidj.virtualcamera.R

class VirtualCameraService : Service() {
    private lateinit var cameraManager: CameraManager
    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var virtualDisplay: VirtualDisplay
    private lateinit var mediaProjectionManager: MediaProjectionManager
    private lateinit var mediaProjection: MediaProjection
    private var resultCode: Int = 0
    private var resultData: Intent? = null
    private var videoSurface: Surface? = null

    companion object {
        const val CHANNEL_ID = "virtual_camera_channel"
        const val NOTIFICATION_ID = 101
        var isRunning = false
    }

    override fun onCreate() {
        super.onCreate()
        cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        mediaProjectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        createNotificationChannel()
        isRunning = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        resultCode = intent?.getIntExtra("resultCode", 0) ?: 0
        resultData = intent?.getParcelableExtra("resultData")
        val videoResId = intent?.getIntExtra("videoResId", R.raw.sample) ?: R.raw.sample

        startForegroundService()

        videoSurface?.let { surface ->
            startVirtualCamera(videoResId, surface)
        }

        return START_STICKY
    }

    fun setVideoSurface(surface: Surface) {
        videoSurface = surface
    }

    fun startVirtualCamera(videoResId: Int, surface: Surface) {
        try {
            // Release previous instances if they exist
            mediaPlayer?.release()
            virtualDisplay?.release()

            // Initialize media player
            mediaPlayer = MediaPlayer.create(this, videoResId).apply {
                setSurface(surface)
                isLooping = true
                setOnPreparedListener { start() }
                prepareAsync()
            }

            // Create virtual display
            if (resultCode != 0 && resultData != null) {
                mediaProjection = mediaProjectionManager.getMediaProjection(resultCode, resultData!!)!!

                val metrics = resources.displayMetrics
                virtualDisplay = mediaProjection.createVirtualDisplay(
                    "VirtualCamera",
                    metrics.widthPixels,
                    metrics.heightPixels,
                    metrics.densityDpi,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_PUBLIC,
                    surface,
                    null,
                    null
                )!!
            }
        } catch (e: Exception) {
            Log.e("VirtualCamera", "Error starting virtual camera", e)
            stopSelf()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Virtual Camera Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Displaying virtual camera feed"
                setShowBadge(false)
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun startForegroundService() {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Virtual Camera")
            .setContentText("Running in background")
            .setSmallIcon(R.drawable.baseline_notifications_active_24)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setContentIntent(pendingIntent)
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            mediaPlayer.release()
            virtualDisplay.release()
            mediaProjection.stop()
        } catch (e: Exception) {
            Log.e("VirtualCamera", "Error cleaning up resources", e)
        }
        isRunning = false
    }

    override fun onBind(intent: Intent?): IBinder? = null
}