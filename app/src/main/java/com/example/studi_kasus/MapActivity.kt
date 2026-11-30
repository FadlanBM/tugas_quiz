package com.example.studi_kasus

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap

class MapActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_RUNNER = "runner"
        const val EXTRA_TARGET_KM = "target_km"
        private const val STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"
    }

    private lateinit var mapView: MapView
    private val locationClient by lazy { LocationServices.getFusedLocationProviderClient(this) }
    private var map: MapLibreMap? = null
    private var marker: Marker? = null
    private var currentPosition: LatLng? = null
    private var started = false
    private var tracking = false
    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            for (location in result.locations) {
                currentPosition = LatLng(location.latitude, location.longitude)
                showPosition()
            }
        }
    }
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            startTracking()
        } else {
            Toast.makeText(this, R.string.location_denied, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)
        setContentView(R.layout.activity_map)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<TextView>(R.id.run_info).text = getString(
            R.string.run_label,
            intent.getStringExtra(EXTRA_RUNNER) ?: getString(R.string.default_runner),
            intent.getDoubleExtra(EXTRA_TARGET_KM, 1.0)
        )
        mapView = findViewById(R.id.map_view)
        mapView.onCreate(savedInstanceState)
        mapView.getMapAsync { readyMap ->
            readyMap.setStyle(STYLE_URL) {
                map = readyMap
                showPosition()
            }
        }
        findViewById<Button>(R.id.my_position).setOnClickListener {
            currentPosition?.let { position ->
                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 16.0))
            } ?: Toast.makeText(this, R.string.location_unavailable, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showPosition() {
        val position = currentPosition ?: return
        val readyMap = map ?: return
        val existing = marker
        if (existing == null) {
            marker = readyMap.addMarker(MarkerOptions().position(position).title(getString(R.string.my_position)))
            readyMap.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 16.0))
        } else {
            existing.position = position
        }
    }

    private fun hasLocationPermission() =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun startTracking() {
        if (!started || tracking || !hasLocationPermission()) return
        val priority = if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
            Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY
        val request = LocationRequest.Builder(priority, 3000L).setMinUpdateIntervalMillis(1000L).build()
        tracking = true
        try {
            locationClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
                .addOnFailureListener {
                    tracking = false
                    Toast.makeText(this, R.string.location_failed, Toast.LENGTH_SHORT).show()
                }
        } catch (_: SecurityException) {
            tracking = false
            Toast.makeText(this, R.string.location_denied, Toast.LENGTH_LONG).show()
        }
    }

    override fun onStart() {
        super.onStart()
        mapView.onStart()
        started = true
        if (hasLocationPermission()) startTracking()
        else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        mapView.onPause()
        super.onPause()
    }

    override fun onStop() {
        started = false
        if (tracking) {
            locationClient.removeLocationUpdates(locationCallback)
            tracking = false
        }
        mapView.onStop()
        super.onStop()
    }

    override fun onDestroy() {
        mapView.onDestroy()
        super.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView.onLowMemory()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        mapView.onSaveInstanceState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
