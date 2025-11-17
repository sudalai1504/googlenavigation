package com.example.send

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Looper
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.*
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import kotlinx.coroutines.*

class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mapView: MapView
    private var googleMap: GoogleMap? = null
    private lateinit var switchTracking: Switch
    private lateinit var realm: Realm

    private var bikeMarker: Marker? = null
    private var locationCallback: LocationCallback? = null

    private val ioScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        // 🔥 REALM INIT FIRST (FAST)
        realm = Realm.open(
            RealmConfiguration.Builder(
                schema = setOf(LocationData::class)
            )
                .compactOnLaunch()
                .build()
        )

        // 🔥 LOAD MAPVIEW EARLY
        mapView = findViewById(R.id.mapView)
        mapView.onCreate(savedInstanceState)
        mapView.getMapAsync(this)

        switchTracking = findViewById(R.id.switchTracking)

        switchTracking.setOnCheckedChangeListener { _, isOn ->
            if (isOn) startTracking() else stopTracking()
        }
    }

    override fun onMapReady(gm: GoogleMap) {

        // 🔥 MAP READY IMMEDIATELY
        googleMap = gm

        gm.mapType = GoogleMap.MAP_TYPE_NORMAL
        gm.uiSettings.isCompassEnabled = false
        gm.uiSettings.isZoomControlsEnabled = true
        gm.setMinZoomPreference(10f)
        gm.setMaxZoomPreference(20f)

        // 🔥 FASTEST: load location quickly on startup
        showLastKnownLocationFast()
    }

    private fun getBikeIcon(): BitmapDescriptor {
        val bitmap = BitmapFactory.decodeResource(resources, R.drawable.bike)
        val resized = Bitmap.createScaledBitmap(bitmap, 130, 130, true)
        return BitmapDescriptorFactory.fromBitmap(resized)
    }

    // 🔥 Lightning fast display
    private fun showLastKnownLocationFast() {
        val client = LocationServices.getFusedLocationProviderClient(this)

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        client.lastLocation.addOnSuccessListener { loc ->
            val map = googleMap ?: return@addOnSuccessListener

            if (loc != null) {
                val pos = LatLng(loc.latitude, loc.longitude)

                // 🔥 Instant camera move
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 18f))

                if (bikeMarker == null) {
                    bikeMarker = map.addMarker(
                        MarkerOptions()
                            .position(pos)
                            .icon(getBikeIcon())
                            .flat(true)
                            .anchor(0.5f, 0.5f)
                    )
                } else {
                    bikeMarker!!.position = pos
                }
            }
        }
    }

    private fun startTracking() {

        // 🔥 Always show instantly
        showLastKnownLocationFast()

        val req = LocationRequest.Builder(1500)
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setMinUpdateIntervalMillis(800)
            .build()

        val client = LocationServices.getFusedLocationProviderClient(this)

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                100
            )
            return
        }

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                val map = googleMap ?: return

                val pos = LatLng(loc.latitude, loc.longitude)

                if (bikeMarker == null) {

                    bikeMarker = map.addMarker(
                        MarkerOptions()
                            .position(pos)
                            .icon(getBikeIcon())
                            .flat(true)
                            .anchor(0.5f, 0.5f)
                    )
                    map.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 18f))

                } else {
                    bikeMarker!!.position = pos
                    map.animateCamera(CameraUpdateFactory.newLatLng(pos))
                }

                saveLocation(loc.latitude, loc.longitude)
            }
        }

        client.requestLocationUpdates(req, locationCallback!!, Looper.getMainLooper())
    }

    private fun stopTracking() {
        val client = LocationServices.getFusedLocationProviderClient(this)

        locationCallback?.let { client.removeLocationUpdates(it) }

        // 🔥 NO BLUE SCREEN – MAP STAYS SAME
    }

    private fun saveLocation(lat: Double, lng: Double) {
        ioScope.launch {
            try {
                realm.write {
                    copyToRealm(LocationData().apply {
                        latitude = lat
                        longitude = lng
                        timestamp = System.currentTimeMillis()
                    })
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        mapView.onDestroy()
        ioScope.cancel()
    }
}
