package com.example.model

import kotlin.math.max

enum class AppLanguage(val code: String, val displayName: String) {
    EN("en", "English"),
    SI("si", "සිංහල")
}

enum class MeterStatus {
    IDLE,
    RUNNING,
    PAUSED_WAITING,
    STOPPED
}

enum class VehiclePreset(
    val id: String,
    val baseFare: Double,
    val baseDistanceKm: Double,
    val perKmRate: Double,
    val waitingPerMin: Double
) {
    TUK_TUK("tuk", 100.0, 1.0, 90.0, 5.0),
    MINI_CAR("mini", 130.0, 1.0, 110.0, 7.0),
    SEDAN("sedan", 150.0, 1.0, 130.0, 8.0),
    VAN("van", 200.0, 1.0, 165.0, 10.0),
    CUSTOM("custom", 100.0, 1.0, 90.0, 5.0)
}

data class FareRates(
    val startingFareLkr: Double = 100.0,
    val baseDistanceKm: Double = 1.0,
    val perKmRateLkr: Double = 90.0,
    val waitingChargePerMinLkr: Double = 5.0,
    val nightModeEnabled: Boolean = false,
    val nightMultiplier: Double = 1.2,
    val selectedPresetId: String = VehiclePreset.TUK_TUK.id
)

data class DriverProfile(
    val driverName: String = "Kasun Perera",
    val vehicleNumber: String = "WP CAB-4829",
    val vehicleModel: String = "Bajaj RE / Taxi",
    val licenseNumber: String = "DL-LK-904821",
    val phoneNumber: String = "+94 77 452 8910"
)

data class LatLngPoint(
    val latitude: Double,
    val longitude: Double
)

data class LocationTelemetry(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val speedKmh: Float = 0f,
    val accuracyMeters: Float? = null,
    val bearing: Float = 0f,
    val addressLabel: String = "",
    val hasFix: Boolean = false,
    val isGpsEnabled: Boolean = true,
    val hasPermission: Boolean = false,
    val permissionPermanentlyDenied: Boolean = false,
    val errorReason: LocationError? = null
)

enum class LocationError {
    PERMISSION_REQUIRED,
    PERMISSION_DENIED,
    GPS_DISABLED,
    WAITING_FOR_SIGNAL
}

data class FareBreakdown(
    val baseFareLkr: Double = 0.0,
    val distanceFareLkr: Double = 0.0,
    val waitingFareLkr: Double = 0.0,
    val surgeExtraLkr: Double = 0.0,
    val totalFareLkr: Double = 0.0
)

object FareCalculator {
    fun calculate(
        distanceMeters: Double,
        waitingSeconds: Long,
        rates: FareRates,
        meterActiveOrStopped: Boolean
    ): FareBreakdown {
        if (!meterActiveOrStopped) {
            return FareBreakdown()
        }
        val baseFare = max(0.0, rates.startingFareLkr)
        val distanceKm = max(0.0, distanceMeters / 1000.0)
        val extraKm = max(0.0, distanceKm - max(0.0, rates.baseDistanceKm))
        val distanceFare = extraKm * max(0.0, rates.perKmRateLkr)
        val waitingFare = (max(0L, waitingSeconds) / 60.0) * max(0.0, rates.waitingChargePerMinLkr)
        val subtotal = baseFare + distanceFare + waitingFare
        val multiplier = if (rates.nightModeEnabled && rates.nightMultiplier > 1.0) rates.nightMultiplier else 1.0
        val surgeExtra = subtotal * (multiplier - 1.0)
        val total = subtotal + surgeExtra
        return FareBreakdown(
            baseFareLkr = baseFare,
            distanceFareLkr = distanceFare,
            waitingFareLkr = waitingFare,
            surgeExtraLkr = surgeExtra,
            totalFareLkr = total
        )
    }
}
