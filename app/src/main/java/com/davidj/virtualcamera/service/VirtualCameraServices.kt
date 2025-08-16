package com.davidj.virtualcamera.service

import android.content.Context
import android.hardware.camera2.CameraManager
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.projection.MediaProjection
import android.util.DisplayMetrics
import android.view.Surface
import android.view.WindowManager

class VirtualCameraServices(
    private val context: Context,
    private val mediaProjection: MediaProjection
) {
    private lateinit var virtualDisplay: VirtualDisplay
    private val displayMetrics = DisplayMetrics()

    private lateinit var cameraManager: CameraManager

    private val windowManager: WindowManager by lazy {
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    fun startVirtualDisplay(surface: Surface) {
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        virtualDisplay = mediaProjection.createVirtualDisplay(
            "VirtualCamera",
            displayMetrics.widthPixels,
            displayMetrics.heightPixels,
            displayMetrics.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            surface,
            null,
            null
        )!!

    }

    fun stopVirtualDisplay() {
        if (::virtualDisplay.isInitialized) {
            virtualDisplay.release()
        }
    }
}