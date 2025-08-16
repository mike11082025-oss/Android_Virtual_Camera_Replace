package com.davidj.virtualcamera.utils

import android.annotation.SuppressLint
import android.graphics.ImageFormat
import android.graphics.Rect
import android.media.Image
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.util.Log
import android.view.Surface
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.util.concurrent.LinkedBlockingQueue



class VideoToFrames : Runnable {

    companion object {
        private const val TAG = "VideoToFrames"
        private const val VERBOSE = false
        private const val DEFAULT_TIMEOUT_US = 10000L

        private const val COLOR_FormatI420 = 1
        private const val COLOR_FormatNV21 = 2
    }

    private val decodeColorFormat = MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible

    private var mQueue: LinkedBlockingQueue<ByteArray>? = null
    private var outputImageFormat: OutputImageFormat? = null
    private var stopDecode = false

    private var videoFilePath: String? = null
    private var throwable: Throwable? = null
    private var childThread: Thread? = null
    private var play_surf: Surface? = null


    override fun run() {

    }
}