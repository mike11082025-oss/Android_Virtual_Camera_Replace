package com.davidj.virtualcamera.utils

import java.io.File

object CameraConfigModifier {
    const val CAMERA_CONFIG_PATHS = """
        /system/etc/camera_config.xml
        /vendor/etc/camera/camera_config.xml
        /vendor/etc/camera_config.xml
        /system/vendor/etc/camera/camera_config.xml
    """

    fun modifyDefaultCamera(frontCameraId: Int): Boolean {
        // Find existing camera config file
        val configPath = CAMERA_CONFIG_PATHS.split("\n")
            .firstOrNull { path ->
                RootUtils.executeRootCommandWithOutput("ls $path").isNotEmpty()
            } ?: return false

        // Backup original file
        RootUtils.executeRootCommand("cp $configPath ${configPath}.bak")

        // Read current config
        val configContent = RootUtils.executeRootCommandWithOutput("cat $configPath")

        // Modify configuration
        val modifiedContent = configContent
            .replace(Regex("""<DefaultCameraId>\d+</DefaultCameraId>"""),
                "<DefaultCameraId>$frontCameraId</DefaultCameraId>")
            .replace(Regex("""defaultId="\d+""""),
                "defaultId=\"$frontCameraId\"")

        // Write new config
        val tempPath = "/data/local/tmp/modified_camera_config.xml"
        File(tempPath).writeText(modifiedContent)

        return RootUtils.executeRootCommand(
            "mount -o remount,rw /system && " +
                    "cp $tempPath $configPath && " +
                    "chmod 644 $configPath && " +
                    "mount -o remount,ro /system"
        )
    }
}