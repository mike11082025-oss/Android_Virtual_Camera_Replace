package com.davidj.virtualcamera.views.preview

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.davidj.virtualcamera.R
import com.davidj.virtualcamera.databinding.FragmentPreviewBinding

class PreviewFragment : Fragment() {


    private var binding : FragmentPreviewBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPreviewBinding.inflate(inflater,container,false)
        return binding?.root
    }

}