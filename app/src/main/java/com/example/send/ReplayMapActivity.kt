package com.example.send

import android.animation.ValueAnimator
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.animation.LinearInterpolator
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.animation.doOnEnd
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import kotlin.math.*

class ReplayMapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mapView: MapView
    private lateinit var mMap: GoogleMap
    private var bikeMarker: Marker? = null

    private lateinit var latList: ArrayList<Double>
    private lateinit var lngList: ArrayList<Double>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_replay_map)

        latList = intent.getSerializableExtra("latList") as? ArrayList<Double> ?: arrayListOf()
        lngList = intent.getSerializableExtra("lngList") as? ArrayList<Double> ?: arrayListOf()

        mapView = findViewById(R.id.mapViewReplay)
        mapView.onCreate(savedInstanceState)
        mapView.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        mMap = map
        mMap.uiSettings.isZoomControlsEnabled = true

        if (latList.isEmpty() || lngList.isEmpty()) {
            Toast.makeText(this, "No location data", Toast.LENGTH_SHORT).show()
            return
        }

        val straightPath = mutableListOf<LatLng>()
        for (i in latList.indices)
            straightPath.add(LatLng(latList[i], lngList[i]))

        drawStraightLine(straightPath)

        val bounds = LatLngBounds.Builder()
        for (p in straightPath) bounds.include(p)
        mMap.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(), 150))

        startBikeSmoothMovement(straightPath)
    }

    // ------------------------
    // STRAIGHT SINGLE LINE ONLY
    // ------------------------
    private fun drawStraightLine(points: List<LatLng>) {
        val poly = PolylineOptions()
            .width(6f)
            .color(0xFF0A84FF.toInt())  // blue straight line
            .addAll(points)

        mMap.addPolyline(poly)
    }

    private fun startBikeSmoothMovement(path: List<LatLng>) {
        if (path.size < 2) return

        val bikeBitmap = Bitmap.createScaledBitmap(
            BitmapFactory.decodeResource(resources, R.drawable.bike),
            120,
            120,
            true
        )

        val bikeIcon = BitmapDescriptorFactory.fromBitmap(bikeBitmap)

        bikeMarker = mMap.addMarker(
            MarkerOptions()
                .position(path[0])
                .flat(true)
                .anchor(0.5f, 0.5f)
                .icon(bikeIcon)
        )

        animateBike(path, 0)
    }

    private fun animateBike(path: List<LatLng>, index: Int) {
        if (index >= path.size - 1) {
            mapView.postDelayed({
                bikeMarker?.position = path[0]
                animateBike(path, 0)
            }, 2000)
            return
        }

        val start = path[index]
        val end = path[index + 1]

        val animator = ValueAnimator.ofFloat(0f, 1f)
        animator.duration = 80L
        animator.interpolator = LinearInterpolator()

        animator.addUpdateListener { a ->
            val t = a.animatedFraction

            val lat = start.latitude + (end.latitude - start.latitude) * t
            val lng = start.longitude + (end.longitude - start.longitude) * t

            val pos = LatLng(lat, lng)

            bikeMarker?.position = pos
            bikeMarker?.rotation = getBearing(start, end)
        }

        animator.doOnEnd { animateBike(path, index + 1) }
        animator.start()
    }

    private fun getBearing(start: LatLng, end: LatLng): Float {
        val lat1 = Math.toRadians(start.latitude)
        val lon1 = Math.toRadians(start.longitude)
        val lat2 = Math.toRadians(end.latitude)
        val lon2 = Math.toRadians(end.longitude)

        val dLon = lon2 - lon1
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)

        return (((Math.toDegrees(atan2(y, x)) + 360) % 360).toFloat())
    }

    override fun onResume() { super.onResume(); mapView.onResume() }
    override fun onStart() { super.onStart(); mapView.onStart() }
    override fun onPause() { mapView.onPause(); super.onPause() }
    override fun onStop() { mapView.onStop(); super.onStop() }
    override fun onDestroy() { mapView.onDestroy(); super.onDestroy() }
    override fun onLowMemory() { super.onLowMemory(); mapView.onLowMemory() }
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView.onSaveInstanceState(outState)
    }
}
