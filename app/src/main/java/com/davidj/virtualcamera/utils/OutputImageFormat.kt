package com.davidj.virtualcamera.utils

internal enum class OutputImageFormat(friendlyName: String) {
    I420("I420"),
    NV21("NV21"),
    JPEG("JPEG");

    private val friendlyName: String?

    init {
        this.friendlyName = friendlyName
    }

    override fun toString(): String {
        return friendlyName!!
    }
}