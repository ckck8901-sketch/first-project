package com.example.gpstracker.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.example.gpstracker.R
import com.example.gpstracker.databinding.FragmentMapBinding
import com.example.gpstracker.service.LocationService
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.material.snackbar.Snackbar

class MapFragment : Fragment(), OnMapReadyCallback {
    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MapViewModel by viewModels()
    private val args: MapFragmentArgs by navArgs()

    private var googleMap: GoogleMap? = null
    private var isFirstLocation = true

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            enableMyLocation()
            requestBackgroundPermission()
        } else {
            Snackbar.make(binding.root, "需要位置權限才能追蹤", Snackbar.LENGTH_LONG).show()
        }
    }

    private val backgroundPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Snackbar.make(binding.root, "建議開啟背景位置權限，讓 App 在背景持續追蹤", Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        val isHistoryMode = args.trackId != -1L

        if (isHistoryMode) {
            binding.btnTracking.visibility = View.GONE
            viewModel.loadTrack(args.trackId)
        } else {
            binding.btnTracking.visibility = View.VISIBLE
            viewModel.isTracking.value = LocationService.isRunning
            setupTrackingButton()
        }

        viewModel.isTracking.observe(viewLifecycleOwner) { tracking ->
            binding.btnTracking.text = if (tracking) "停止追蹤" else "開始追蹤"
        }

        viewModel.locations.observe(viewLifecycleOwner) { locations ->
            drawPolyline(locations.map { LatLng(it.latitude, it.longitude) })
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        enableMyLocation()
    }

    @SuppressLint("MissingPermission")
    private fun enableMyLocation() {
        if (hasLocationPermission()) {
            googleMap?.isMyLocationEnabled = true
        }
    }

    private fun setupTrackingButton() {
        binding.btnTracking.setOnClickListener {
            if (LocationService.isRunning) {
                viewModel.stopTracking()
            } else {
                if (hasLocationPermission()) {
                    viewModel.startTracking()
                } else {
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            }
        }
    }

    private fun drawPolyline(points: List<LatLng>) {
        val map = googleMap ?: return
        if (points.isEmpty()) return

        map.clear()
        if (points.size > 1) {
            map.addPolyline(
                PolylineOptions()
                    .addAll(points)
                    .color(ContextCompat.getColor(requireContext(), R.color.track_color))
                    .width(8f)
            )
        }

        if (isFirstLocation || !LocationService.isRunning) {
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(points.last(), 16f))
            isFirstLocation = false
        }
    }

    private fun requestBackgroundPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                requireContext(), Manifest.permission.ACCESS_BACKGROUND_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            backgroundPermissionLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }
    }

    private fun hasLocationPermission() = ContextCompat.checkSelfPermission(
        requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
