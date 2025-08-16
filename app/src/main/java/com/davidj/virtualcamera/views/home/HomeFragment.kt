package com.davidj.virtualcamera.views.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.davidj.virtualcamera.databinding.FragmentHomeBinding
import com.davidj.virtualcamera.utils.CameraChanger
import com.davidj.virtualcamera.utils.CameraDefaultChanger
import com.davidj.virtualcamera.utils.RootUtils

class HomeFragment : Fragment() {

    private var binding : FragmentHomeBinding? = null

    //private val cameraChanger by lazy { CameraDefaultChanger(requireContext()) }

    private lateinit var cameraChanger: CameraChanger



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(inflater,container,false)
        return binding?.root



    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //testCameraDefault()

        cameraChanger = CameraChanger(requireContext())

        binding?.btnChangeFrontCamera?.setOnClickListener {
            if (cameraChanger.setFrontCameraAsDefault()) {
                // Success
                Toast.makeText(requireContext(), "attached to front camera", Toast.LENGTH_SHORT).show()
            }
        }

    }

    fun testCameraDefault(): Boolean {
        val output = RootUtils.executeRootCommandWithOutput(
            "am start -a android.media.action.IMAGE_CAPTURE && " +
                    "dumpsys media.camera | grep 'Camera ID'"
        )
        return output.contains("facing front")
    }
}