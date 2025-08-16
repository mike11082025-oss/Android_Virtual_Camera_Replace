package com.davidj.virtualcamera.utils

import android.content.Context
import android.widget.Toast
import com.davidj.virtualcamera.utils.CameraConfigModifier.CAMERA_CONFIG_PATHS

class CameraDefaultChanger(private val context: Context) {

    fun setFrontCameraAsDefault(): Boolean {
        if (!RootUtils.executeRootCommand("id")) {
            Toast.makeText(context, "Root access denied", Toast.LENGTH_LONG).show()
            return false
        }

        val frontCameraId = CameraUtils.findFrontCameraId() ?: run {
            Toast.makeText(context, "Front camera not found", Toast.LENGTH_LONG).show()
            return false
        }

        return if (CameraConfigModifier.modifyDefaultCamera(frontCameraId)) {
            // Restart camera service
            RootUtils.executeRootCommand("pkill -f cameraserver")
            Toast.makeText(context, "Success! Default camera changed to front", Toast.LENGTH_LONG).show()
            true
        } else {
            Toast.makeText(context, "Failed to modify camera config", Toast.LENGTH_LONG).show()
            false
        }
    }

    fun restoreOriginalConfig(): Boolean {
        val configPath = CAMERA_CONFIG_PATHS.split("\n")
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