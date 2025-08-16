package com.davidj.virtualcamera.service

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.ImageFormat
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.media.ImageReader
import android.media.MediaPlayer
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.util.Size
import android.view.Surface
import androidx.annotation.RequiresPermission
import androidx.core.net.toUri
import com.davidj.virtualcamera.R

class CameraService(
    private val context: Context,
    private val videoSurface: Surface,
    private var replaceCamera: Boolean = false,
    private var runInBackground: Boolean = false
) : CameraDevice.StateCallback() {

    private lateinit var cameraManager: CameraManager
    private lateinit var handler: Handler
    private lateinit var handlerThread: HandlerThread
    private lateinit var cameraDevice: CameraDevice
    private lateinit var captureSession: CameraCaptureSession
    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var imageReader: ImageReader

    @RequiresPermission(Manifest.permission.CAMERA)
    fun initialize() {
        handlerThread = HandlerThread("CameraBackground").apply { start() }
        handler = Handler(handlerThread.looper)

        setupMediaPlayer()
        setupCameraManager()
    }

    private fun setupMediaPlayer() {
        mediaPlayer = MediaPlayer().apply {
            setSurface(videoSurface)
            setDataSource(context, "android.resource://${context.packageName}/${R.raw.sample}".toUri())
            isLooping = true
            prepareAsync()
            setOnPreparedListener {
                if (replaceCamera || runInBackground) {
                    startVideoPreview()
                }
            }
        }
    }

    @RequiresPermission(Manifest.permission.CAMERA)
    private fun setupCameraManager() {
        cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val frontCameraId = findFrontCameraId() ?: run {
            Log.e("CameraService", "No front camera found")
            return
        }

        try {
            cameraManager.openCamera(frontCameraId, this, handler)
        } catch (e: Exception) {
            Log.e("CameraService", "Error opening camera", e)
        }
    }

    private fun findFrontCameraId(): String? {
        return cameraManager.cameraIdList.firstOrNull { id ->
            val characteristics = cameraManager.getCameraCharacteristics(id)
            characteristics.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_FRONT
        }
    }

    fun setMode(replaceCamera: Boolean, runInBackground: Boolean) {
        this.replaceCamera = replaceCamera
        this.runInBackground = runInBackground

        if (replaceCamera || runInBackground) {
            startVideoPreview()
        } else {
            stopVideoPreview()
        }
    }

    private fun startVideoPreview() {
        if (::mediaPlayer.isInitialized && !mediaPlayer.isPlaying) {
            mediaPlayer.start()
        }
    }

    private fun stopVideoPreview() {
        if (::mediaPlayer.isInitialized && mediaPlayer.isPlaying) {
            mediaPlayer.pause()
        }
    }

    override fun onDisconnected(camera: CameraDevice) {

    }

    override fun onError(camera: CameraDevice, error: Int) {

    }

    override fun onOpened(camera: CameraDevice) {
        cameraDevice = camera
        if (replaceCamera || runInBackground) {
            createCameraSession()
        }
    }

    private fun createCameraSession() {
        try {
            val surfaces = mutableListOf<Surface>().apply {
                add(videoSurface)
                if (!replaceCamera) { // For background mode, still need camera feed
                    add(createImageReaderSurface())
                }
            }

            cameraDevice.createCaptureSession(surfaces, object : CameraCaptureSession.StateCallback() {
                override fun onConfigured(session: CameraCaptureSession) {
                    captureSession = session
                    if (replaceCamera) {
                        startVideoPreview()
                    }
                }

                override fun onConfigureFailed(session: CameraCaptureSession) {
                    Log.e("CameraService", "Session configuration failed")
                }
            }, handler)
        } catch (e: CameraAccessException) {
            Log.e("CameraService", "Cannot create session", e)
        }
    }

    private fun createImageReaderSurface(): Surface {
        val size = Size(1920, 1080)
        imageReader = ImageReader.newInstance(
            size.width, size.height,
            ImageFormat.YUV_420_888, 2
        )
        return imageReader.surface
    }


}