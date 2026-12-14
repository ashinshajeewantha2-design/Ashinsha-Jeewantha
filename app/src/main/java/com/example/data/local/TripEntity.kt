package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripCode: String,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val durationSeconds: Long,
    val waitingSeconds: Long,
    val distanceKm: Double,
    val baseFareLkr: Double,
    val distanceFareLkr: Double,
    val waitingFareLkr: Double,
    val surgeExtraLkr: Double,
    val totalFareLkr: Double,
    val startingFareRate: Double,
    val perKmRate: Double,
    val waitingPerMinRate: Double,
    val nightMultiplierApplied: Double,
    val pickupAddress: String,
    val dropoffAddress: String,
    val pickupLat: Double?,
    val pickupLng: Double?,
    val dropoffLat: Double?,
    val dropoffLng: Double?,
    val driverName: String,
    val vehicleNumber: String,
    val vehicleModel: String,
    val routePointsSerialized: String
)
