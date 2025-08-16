package com.davidj.virtualcamera.utils

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import com.davidj.virtualcamera.utils.CameraUtils.bruteForceFindFrontCamera
import com.davidj.virtualcamera.utils.CameraUtils.dumpAllCameraInfo
import com.davidj.virtualcamera.utils.CameraUtils.findFrontCameraIdAlternative
import com.davidj.virtualcamera.utils.CameraUtils.getDeviceSpecificFrontCameraId

class CameraChanger (private val context: Context) {

    private var rootAccessRetryCount = 0
    private val MAX_ROOT_RETRIES = 3


    fun setFrontCameraAsDefault(): Boolean {
        if (!RootUtils.executeRootCommand("id")) {
            showToast("Root access denied")
            return false
        }

        val frontCameraId = findFrontCameraWithFallbacks() ?: run {
            showToast("""
                Front camera not found. 
                Debug info: ${dumpAllCameraInfo()}
            """.trimIndent())
            return false
        }

        return if (CameraConfigModifier.modifyDefaultCamera(frontCameraId)) {
            RootUtils.executeRootCommand("pkill -f cameraserver")

            true
        } else {
            showToast("Failed to modify camera config")
            false
        }
    }

    private fun findFrontCameraWithFallbacks(): Int? {
        return CameraUtils.findFrontCameraId()
            ?: findFrontCameraIdAlternative()
            ?: getDeviceSpecificFrontCameraId()
            ?: bruteForceFindFrontCamera()
    }

    private fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }


    fun restoreOriginalConfig(): Boolean {
        val configPath = CameraConfigModifier.CAMERA_CONFIG_PATHS.split("\n")
            .firstOrNull { path ->
                RootUtils.executeRootCommandWithOutput("ls ${path}.bak").isNotEmpty()
            } ?: return false

        return RootUtils.executeRootCommand(
            "mount -o remount,rw /system && " +
                    "cp ${configPath}.bak $configPath && " +
                    "chmod 644 $configPath && " +
                    "mount -o remount,ro /system && " +
                    "pkill -f cameraserver"
        )
    }




}