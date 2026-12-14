package com.example.viewmodel

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.local.TripEntity
import com.example.data.local.TripRepository
import com.example.data.local.UserPreferences
import com.example.location.GpsLocationTracker
import com.example.model.AppLanguage
import com.example.model.DriverProfile
import com.example.model.FareBreakdown
import com.example.model.FareCalculator
import com.example.model.FareRates
import com.example.model.LatLngPoint
import com.example.model.LocationError
import com.example.model.LocationTelemetry
import com.example.model.MeterStatus
import com.example.ui.util.FormatUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MeterUiState(
    val status: MeterStatus = MeterStatus.IDLE,
    val distanceMeters: Double = 0.0,
    val durationSeconds: Long = 0L,
    val waitingSeconds: Long = 0L,
    val fareBreakdown: FareBreakdown = FareBreakdown(),
    val telemetry: LocationTelemetry = LocationTelemetry(),
    val routePoints: List<LatLngPoint> = emptyList(),
    val pickupAddress: String = "",
    val pickupLat: Double? = null,
    val pickupLng: Double? = null,
    val tripStartedAtMillis: Long = 0L,
    val lastCompletedTrip: TripEntity? = null,
    val showTripSummaryDialog: Boolean = false
)

class TaxiMeterViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsStore = SettingsDataStore(application)
    private val tripRepository = TripRepository(AppDatabase.getInstance(application).tripDao())
    private val gpsTracker = GpsLocationTracker(application)

    val preferences: StateFlow<UserPreferences> = settingsStore.userPreferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    val tripHistory: StateFlow<List<TripEntity>> = tripRepository.allTrips
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _meterState = MutableStateFlow(MeterUiState())
    val meterState: StateFlow<MeterUiState> = _meterState.asStateFlow()

    private var gpsJob: Job? = null
    private var timerJob: Job? = null
    private var lastDistanceLocation: Location? = null
    private var lastGeocodeTimeMillis: Long = 0L
    private var lastGeocodeLocation: Location? = null

    init {
        refreshGpsStatus()
        // Recompute fare reactively whenever rates change
        viewModelScope.launch {
            combine(preferences, _meterState) { prefs, meter ->
                prefs to meter
            }.collect { (prefs, meter) ->
                val activeOrStopped = meter.status != MeterStatus.IDLE
                val recalculated = FareCalculator.calculate(
                    distanceMeters = meter.distanceMeters,
                    waitingSeconds = meter.waitingSeconds,
                    rates = prefs.rates,
                    meterActiveOrStopped = activeOrStopped
                )
                if (recalculated != meter.fareBreakdown) {
                    _meterState.update { it.copy(fareBreakdown = recalculated) }
                }
            }
        }
    }

    fun refreshGpsStatus(permanentlyDenied: Boolean = false) {
        val hasPerm = gpsTracker.hasLocationPermission()
        val gpsEnabled = gpsTracker.isLocationEnabled()
        val error = when {
            !hasPerm && permanentlyDenied -> LocationError.PERMISSION_DENIED
            !hasPerm -> LocationError.PERMISSION_REQUIRED
            !gpsEnabled -> LocationError.GPS_DISABLED
            !_meterState.value.telemetry.hasFix -> LocationError.WAITING_FOR_SIGNAL
            else -> null
        }

        _meterState.update { current ->
            current.copy(
                telemetry = current.telemetry.copy(
                    hasPermission = hasPerm,
                    isGpsEnabled = gpsEnabled,
                    permissionPermanentlyDenied = permanentlyDenied && !hasPerm,
                    errorReason = error
                )
            )
        }

        if (hasPerm && gpsEnabled) {
            startLocationCollection()
        } else {
            gpsJob?.cancel()
            gpsJob = null
        }
    }

    private fun startLocationCollection() {
        if (gpsJob?.isActive == true) return
        gpsJob = viewModelScope.launch {
            gpsTracker.locationUpdatesFlow().collect { location ->
                onNewLocation(location)
            }
        }
    }

    private fun onNewLocation(location: Location) {
        val speedKmh = if (location.hasSpeed()) (location.speed * 3.6f) else 0f
        val accuracy = if (location.hasAccuracy()) location.accuracy else null
        val bearing = if (location.hasBearing()) location.bearing else 0f

        val currentStatus = _meterState.value.status
        var addedDistanceMeters = 0.0
        var shouldAppendRoutePoint = false

        if (currentStatus == MeterStatus.RUNNING) {
            val prev = lastDistanceLocation
            val accurateEnough = accuracy == null || accuracy <= 55f
            if (accurateEnough) {
                if (prev == null) {
                    lastDistanceLocation = location
                    shouldAppendRoutePoint = true
                } else {
                    val deltaMeters = prev.distanceTo(location).toDouble()
                    val timeDeltaSec = ((location.time - prev.time).coerceAtLeast(1000L)) / 1000.0
                    val impliedSpeedMs = deltaMeters / timeDeltaSec
                    // Filter stationary GPS jitter (< 4m) and impossible GPS teleports (> 55 m/s)
                    if (deltaMeters >= 4.0 && impliedSpeedMs <= 55.0) {
                        addedDistanceMeters = deltaMeters
                        lastDistanceLocation = location
                        if (deltaMeters >= 10.0) {
                            shouldAppendRoutePoint = true
                        }
                    }
                }
            }
        }

        _meterState.update { state ->
            val updatedDistance = state.distanceMeters + addedDistanceMeters
            val updatedPoints = if (shouldAppendRoutePoint) {
                state.routePoints + LatLngPoint(location.latitude, location.longitude)
            } else {
                state.routePoints
            }
            val pickupLat = state.pickupLat ?: if (currentStatus == MeterStatus.RUNNING) location.latitude else null
            val pickupLng = state.pickupLng ?: if (currentStatus == MeterStatus.RUNNING) location.longitude else null

            val rates = preferences.value.rates
            val breakdown = FareCalculator.calculate(
                distanceMeters = updatedDistance,
                waitingSeconds = state.waitingSeconds,
                rates = rates,
                meterActiveOrStopped = state.status != MeterStatus.IDLE
            )

            state.copy(
                distanceMeters = updatedDistance,
                fareBreakdown = breakdown,
                routePoints = updatedPoints,
                pickupLat = pickupLat,
                pickupLng = pickupLng,
                telemetry = state.telemetry.copy(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    speedKmh = speedKmh,
                    accuracyMeters = accuracy,
                    bearing = bearing,
                    hasFix = true,
                    isGpsEnabled = gpsTracker.isLocationEnabled(),
                    hasPermission = true,
                    errorReason = null
                )
            )
        }

        // Reverse geocode throttled to avoid unnecessary IO calls
        val now = System.currentTimeMillis()
        val movedFarEnough = lastGeocodeLocation == null || lastGeocodeLocation!!.distanceTo(location) > 120f
        if (now - lastGeocodeTimeMillis > 15_000L || movedFarEnough) {
            lastGeocodeTimeMillis = now
            lastGeocodeLocation = location
            viewModelScope.launch {
                val label = gpsTracker.reverseGeocode(location.latitude, location.longitude)
                _meterState.update { state ->
                    val updatedPickup = if (state.status != MeterStatus.IDLE && state.pickupAddress.isBlank()) {
                        label
                    } else {
                        state.pickupAddress
                    }
                    state.copy(
                        pickupAddress = updatedPickup,
                        telemetry = state.telemetry.copy(addressLabel = label)
                    )
                }
            }
        }
    }

    fun startTrip() {
        val current = _meterState.value
        if (current.status == MeterStatus.RUNNING || current.status == MeterStatus.PAUSED_WAITING) return

        refreshGpsStatus()
        lastDistanceLocation = null
        val now = System.currentTimeMillis()
        val tel = _meterState.value.telemetry
        val initialPoints = if (tel.latitude != null && tel.longitude != null) {
            listOf(LatLngPoint(tel.latitude, tel.longitude))
        } else {
            emptyList()
        }

        val rates = preferences.value.rates
        val initialBreakdown = FareCalculator.calculate(
            distanceMeters = 0.0,
            waitingSeconds = 0L,
            rates = rates,
            meterActiveOrStopped = true
        )

        _meterState.update {
            it.copy(
                status = MeterStatus.RUNNING,
                distanceMeters = 0.0,
                durationSeconds = 0L,
                waitingSeconds = 0L,
                fareBreakdown = initialBreakdown,
                routePoints = initialPoints,
                pickupAddress = tel.addressLabel,
                pickupLat = tel.latitude,
                pickupLng = tel.longitude,
                tripStartedAtMillis = now,
                lastCompletedTrip = null,
                showTripSummaryDialog = false
            )
        }
        startMeterTicker()
    }

    fun toggleWaitMode() {
        _meterState.update { state ->
            when (state.status) {
                MeterStatus.RUNNING -> state.copy(status = MeterStatus.PAUSED_WAITING)
                MeterStatus.PAUSED_WAITING -> {
                    lastDistanceLocation = null
                    state.copy(status = MeterStatus.RUNNING)
                }
                else -> state
            }
        }
    }

    fun stopTrip() {
        val state = _meterState.value
        if (state.status != MeterStatus.RUNNING && state.status != MeterStatus.PAUSED_WAITING) return

        timerJob?.cancel()
        timerJob = null

        val endTime = System.currentTimeMillis()
        val prefs = preferences.value
        val finalBreakdown = FareCalculator.calculate(
            distanceMeters = state.distanceMeters,
            waitingSeconds = state.waitingSeconds,
            rates = prefs.rates,
            meterActiveOrStopped = true
        )

        val codeSuffix = SimpleDateFormat("HHmmss", Locale.US).format(Date(endTime))
        val dropoffAddr = state.telemetry.addressLabel.ifBlank {
            if (state.telemetry.latitude != null && state.telemetry.longitude != null) {
                GpsLocationTracker.formatCoordinates(state.telemetry.latitude, state.telemetry.longitude)
            } else {
                ""
            }
        }
        val pickupAddr = state.pickupAddress.ifBlank { dropoffAddr }

        val trip = TripEntity(
            tripCode = "AD-$codeSuffix",
            startedAtMillis = if (state.tripStartedAtMillis > 0L) state.tripStartedAtMillis else endTime,
            endedAtMillis = endTime,
            durationSeconds = state.durationSeconds,
            waitingSeconds = state.waitingSeconds,
            distanceKm = state.distanceMeters / 1000.0,
            baseFareLkr = finalBreakdown.baseFareLkr,
            distanceFareLkr = finalBreakdown.distanceFareLkr,
            waitingFareLkr = finalBreakdown.waitingFareLkr,
            surgeExtraLkr = finalBreakdown.surgeExtraLkr,
            totalFareLkr = finalBreakdown.totalFareLkr,
            startingFareRate = prefs.rates.startingFareLkr,
            perKmRate = prefs.rates.perKmRateLkr,
            waitingPerMinRate = prefs.rates.waitingChargePerMinLkr,
            nightMultiplierApplied = if (prefs.rates.nightModeEnabled) prefs.rates.nightMultiplier else 1.0,
            pickupAddress = pickupAddr,
            dropoffAddress = dropoffAddr,
            pickupLat = state.pickupLat,
            pickupLng = state.pickupLng,
            dropoffLat = state.telemetry.latitude,
            dropoffLng = state.telemetry.longitude,
            driverName = prefs.driverProfile.driverName,
            vehicleNumber = prefs.driverProfile.vehicleNumber,
            vehicleModel = prefs.driverProfile.vehicleModel,
            routePointsSerialized = FormatUtils.serializeRoutePoints(state.routePoints)
        )

        viewModelScope.launch {
            val insertedId = tripRepository.insertTrip(trip)
            val savedTrip = trip.copy(id = insertedId)
            _meterState.update {
                it.copy(
                    status = MeterStatus.STOPPED,
                    fareBreakdown = finalBreakdown,
                    lastCompletedTrip = savedTrip,
                    showTripSummaryDialog = true
                )
            }
        }
    }

    fun resetMeter() {
        timerJob?.cancel()
        timerJob = null
        lastDistanceLocation = null
        _meterState.update {
            it.copy(
                status = MeterStatus.IDLE,
                distanceMeters = 0.0,
                durationSeconds = 0L,
                waitingSeconds = 0L,
                fareBreakdown = FareBreakdown(),
                routePoints = emptyList(),
                pickupAddress = "",
                pickupLat = null,
                pickupLng = null,
                tripStartedAtMillis = 0L,
                lastCompletedTrip = null,
                showTripSummaryDialog = false
            )
        }
    }

    fun dismissTripSummary() {
        _meterState.update { it.copy(showTripSummaryDialog = false) }
    }

    fun openLastReceipt() {
        if (_meterState.value.lastCompletedTrip != null) {
            _meterState.update { it.copy(showTripSummaryDialog = true) }
        }
    }

    private fun startMeterTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _meterState.update { state ->
                    if (state.status != MeterStatus.RUNNING && state.status != MeterStatus.PAUSED_WAITING) {
                        return@update state
                    }
                    val newDuration = state.durationSeconds + 1L
                    val isWaiting = state.status == MeterStatus.PAUSED_WAITING ||
                        (state.status == MeterStatus.RUNNING && state.telemetry.hasFix && state.telemetry.speedKmh < 3.0f)
                    val newWaiting = if (isWaiting) state.waitingSeconds + 1L else state.waitingSeconds
                    val rates = preferences.value.rates
                    val breakdown = FareCalculator.calculate(
                        distanceMeters = state.distanceMeters,
                        waitingSeconds = newWaiting,
                        rates = rates,
                        meterActiveOrStopped = true
                    )
                    state.copy(
                        durationSeconds = newDuration,
                        waitingSeconds = newWaiting,
                        fareBreakdown = breakdown
                    )
                }
            }
        }
    }

    fun saveFareRates(rates: FareRates) {
        viewModelScope.launch {
            settingsStore.saveFareRates(rates)
        }
    }

    fun saveDriverProfile(profile: DriverProfile) {
        viewModelScope.launch {
            settingsStore.saveDriverProfile(profile)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setDarkMode(enabled)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsStore.setLanguage(language)
        }
    }

    fun deleteTrip(id: Long) {
        viewModelScope.launch {
            tripRepository.deleteTripById(id)
        }
    }

    fun clearAllTrips() {
        viewModelScope.launch {
            tripRepository.deleteAllTrips()
        }
    }

    override fun onCleared() {
        super.onCleared()
        gpsJob?.cancel()
        timerJob?.cancel()
    }
}
