package com.example.send



import io.realm.kotlin.types.RealmObject

class LocationData : RealmObject {
    var latitude: Double = 0.0
    var longitude: Double = 0.0
    var timestamp: Long = 0
}
