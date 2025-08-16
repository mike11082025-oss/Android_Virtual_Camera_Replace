package com.davidj.virtualcamera.utils

import android.R.attr.path
import android.os.Build
import android.util.Log
import android.widget.Toast
import java.io.File

object CameraUtils {

    fun findFrontCameraId(): Int? {
        // Method 1: Check video devices
        val videoDevices = RootUtils.executeRootCommandWithOutput("ls /dev/video*")
            .split("\n")
            .filter { it.isNotBlank() }

        for (device in videoDevices) {
            val cameraName = RootUtils.executeRootCommandWithOutput(
                "cat /sys/class/video4linux/${device.removePrefix("/dev/")}/name"
            ).lowercase()

            if (cameraName.contains("front") ||
                cameraName.contains("selfie") ||
                cameraName.contains("internal")) {
                return device.removePrefix("/dev/video").toIntOrNull()
            }
        }

        // Method 2: Check camera characteristics
        val cameraDump = RootUtils.executeRootCommandWithOutput("dumpsys media.camera")
        val cameraRegex = "Camera ID=(\\d+) .*?facing=(\\w+)".toRegex()

        return cameraRegex.findAll(cameraDump)
            .firstOrNull { it.groupValues[2].equals("front", ignoreCase = true) }
            ?.groupValues?.get(1)?.toIntOrNull()
    }


    fun findFrontCameraIdAlternative(): Int? {
        // Check media_profiles.xml
        val mediaProfiles = RootUtils.executeRootCommandWithOutput(
            "cat /system/etc/media_profiles.xml 2>/dev/null || " +
                    "cat /vendor/etc/media_profiles.xml 2>/dev/null"
        )

        val profileRegex = "<Camera.*?id=\"(\\d+)\".*?facing=\"(\\w+)\"".toRegex()
        profileRegex.findAll(mediaProfiles).forEach { match ->
            if (match.groupValues[2].equals("front", ignoreCase = true)) {
                return match.groupValues[1].toIntOrNull()
            }
        }

        // Check camera HAL implementation
        val halOutput = RootUtils.executeRootCommandWithOutput(
            "ls -l /vendor/lib/hw | grep camera"
        )
        if (halOutput.contains("camera")) {
            // Try querying through HAL
            val halQuery = RootUtils.executeRootCommandWithOutput(
                "LD_LIBRARY_PATH=/vendor/lib /vendor/lib/hw/camera.*.so --list-cameras"
            )
            val halRegex = "Camera (\\d+):.*?Front".toRegex(RegexOption.IGNORE_CASE)
            return halRegex.find(halQuery)?.groupValues?.get(1)?.toIntOrNull()
        }

        return null
    }

    fun getDeviceSpecificFrontCameraId(): Int? {
        val manufacturer = Build.MANUFACTURER.lowercase()

        return when {
            manufacturer.contains("samsung") -> {
                // Samsung devices often use cameraId 1 for front
                val output = RootUtils.executeRootCommandWithOutput(
                    "dumpsys media.camera | grep -A 5 'Camera 1'"
                )
                if (output.contains("facing=front")) 1 else null
            }
            manufacturer.contains("xiaomi") -> {
                // Xiaomi often uses cameraId 2 for front
                val output = RootUtils.executeRootCommandWithOutput(
                    "getprop | grep camera"
                )
                when {
                    output.contains("camera.disable_zsl_mode=1") -> 1
                    output.contains("persist.camera.HAL3.enabled=1") -> 2
                    else -> null
                }
            }
            manufacturer.contains("oneplus") -> {
                // OnePlus typically uses cameraId 1 for front
                1
            }
            else -> null
        }
    }

    fun bruteForceFindFrontCamera(): Int? {
        // Try all possible camera IDs (0-10) and check orientation
        for (i in 0..10) {
            val result = RootUtils.executeRootCommandWithOutput(
                "am start -a android.media.action.IMAGE_CAPTURE --ei android.intent.extras.CAMERA_FACING $i && " +
                        "sleep 1 && " +
                        "dumpsys window windows | grep mCurrentFocus"
            )

            if (result.contains("facing=$i") &&
                result.contains("front", ignoreCase = true)) {
                return i
            }
        }
        return null
    }

    fun dumpAllCameraInfo(): String {
        return RootUtils.executeRootCommandWithOutput("""
        echo "=== Video Devices ==="
        ls /dev/video*
        echo "\n=== Camera Properties ==="
        getprop | grep camera
        echo "\n=== Media Profiles ==="
        cat /system/etc/media_profiles.xml 2>/dev/null | grep -A 5 "Camera"
        echo "\n=== Camera HAL ==="
        ls -l /vendor/lib/hw | grep camera
        echo "\n=== Dumpsys Camera ==="
        dumpsys media.camera
    """.trimIndent())
    }



}