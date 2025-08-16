package com.davidj.virtualcamera.views.setting

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.createBitmap
import com.davidj.virtualcamera.R
import com.davidj.virtualcamera.databinding.FragmentSettingBinding

class SettingFragment : Fragment() {

    private var binding : FragmentSettingBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding = FragmentSettingBinding.inflate(inflater,container,false)
        return binding?.root
    }

}