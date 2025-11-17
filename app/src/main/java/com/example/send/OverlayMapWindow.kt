package com.example.send

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.provider.Settings
import android.view.*
import android.widget.ImageView
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*

class OverlayMapWindow(private val context: Context) : OnMapReadyCallback {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var mapView: MapView? = null
    private var googleMap: GoogleMap? = null

    private var targetLat = 0.0
    private var targetLng = 0.0

    fun show(lat: Double, lng: Double) {
        if (!Settings.canDrawOverlays(context)) return

        targetLat = lat
        targetLng = lng

        windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.CENTER

        overlayView = LayoutInflater.from(context)
            .inflate(R.layout.overlay_map, null)

        mapView = overlayView!!.findViewById(R.id.overlayMap)
        mapView!!.onCreate(null)
        mapView!!.getMapAsync(this)

        overlayView!!.findViewById<ImageView>(R.id.btnClose).setOnClickListener {
            remove()
        }

        windowManager?.addView(overlayView, params)
    }

    override fun onMapReady(gm: GoogleMap) {
        googleMap = gm
        gm.uiSettings.isZoomControlsEnabled = false
        gm.uiSettings.isScrollGesturesEnabled = true

        val pos = LatLng(targetLat, targetLng)

        gm.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 16f))
        gm.addMarker(MarkerOptions().position(pos).title("Location"))

        mapView?.onResume()
    }

    fun remove() {
        try {
            overlayView?.let { windowManager?.removeView(it) }
            overlayView = null
        } catch (_: Exception) { }
    }
}
