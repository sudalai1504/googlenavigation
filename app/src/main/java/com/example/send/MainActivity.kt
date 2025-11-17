package com.example.send

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.ext.query

class MainActivity : AppCompatActivity() {

    private lateinit var realm: Realm
    private lateinit var recycler: RecyclerView
    private lateinit var btnStartNav: Button
    private lateinit var btnReplayNav: Button
    private lateinit var locationList: List<LocationData>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnStartNav = findViewById(R.id.btnStartNav)
        btnReplayNav = findViewById(R.id.btnReplayNav)

        recycler = findViewById(R.id.recyclerView)
        recycler.layoutManager = LinearLayoutManager(this)

        val config = RealmConfiguration.Builder(
            schema = setOf(LocationData::class)
        ).build()

        realm = try { Realm.open(config) }
        catch (e: Exception) {
            Realm.deleteRealm(config)
            Realm.open(config)
        }

        loadData()

        // Go to MapActivity (start live GPS tracking)
        btnStartNav.setOnClickListener {
            val intent = Intent(this, MapActivity::class.java)
            startActivity(intent)
        }

        // Go to ReplayMapActivity (bike moving from saved locations)
        btnReplayNav.setOnClickListener {
            val latList = ArrayList<Double>()
            val lngList = ArrayList<Double>()

            locationList.forEach {
                latList.add(it.latitude)
                lngList.add(it.longitude)
            }

            val intent = Intent(this, ReplayMapActivity::class.java)
            intent.putExtra("latList", latList)
            intent.putExtra("lngList", lngList)

            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        locationList = realm.query<LocationData>().find()
        recycler.adapter = LocationAdapter(locationList)
    }
}
