package com.example.send

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LocationAdapter(private val items: List<LocationData>) :
    RecyclerView.Adapter<LocationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtLat: TextView = view.findViewById(R.id.txtLat)
        val txtLng: TextView = view.findViewById(R.id.txtLng)
        val txtTime: TextView = view.findViewById(R.id.txtTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val loc = items[position]

        holder.txtLat.text = "Lat: ${loc.latitude}"
        holder.txtLng.text = "Lng: ${loc.longitude}"
        holder.txtTime.text = "Time: ${loc.timestamp}"
    }

    override fun getItemCount(): Int = items.size
}
