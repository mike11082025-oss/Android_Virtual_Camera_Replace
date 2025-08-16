package com.davidj.virtualcamera

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.media.MediaPlayer
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.provider.MediaStore
import android.util.Size
import android.view.MenuItem
import android.view.Surface
import android.view.TextureView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.davidj.virtualcamera.databinding.ActivityMainBinding
import com.davidj.virtualcamera.service.CameraService
import com.davidj.virtualcamera.service.VirtualCameraService
import com.davidj.virtualcamera.views.home.HomeFragment
import com.davidj.virtualcamera.views.preview.PreviewFragment
import com.davidj.virtualcamera.views.setting.SettingFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationBarView

class MainActivity : AppCompatActivity(), NavigationBarView.OnItemSelectedListener{

    lateinit var binding: ActivityMainBinding


    companion object {
        private const val REQUEST_CAMERA_PERMISSION = 200
        private const val REPLACE_CAMERA_ACTION = "${BuildConfig.APPLICATION_ID}.REPLACE_CAMERA"
        private const val RUN_IN_BG_ACTION = "${BuildConfig.APPLICATION_ID}.RUN_IN_BACKGROUND"
        private const val OVERLAY_PERMISSION_REQUEST_CODE = 1001
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadFragment(HomeFragment())

        binding.bottomNav.setOnItemSelectedListener(this)
    }

    private  fun loadFragment(fragment: Fragment){
        val transaction = supportFragmentManager.beginTransaction()
        transaction.replace(R.id.fragmentContainer,fragment)
        transaction.commit()
    }

    override fun onNavigationItemSelected(menuItem: MenuItem): Boolean {
        when(menuItem.itemId) {
            R.id.action_home -> {
                loadFragment(HomeFragment())
                true
            }
            R.id.action_specific -> {
                loadFragment(PreviewFragment())
                true
            }
            R.id.action_setting -> {
                loadFragment(SettingFragment())
                true
            }
            else -> {}
        }
        return false
    }


}