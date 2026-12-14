package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.DriverProfile
import com.example.model.FareRates
import com.example.model.VehiclePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "a_droving_settings")

data class UserPreferences(
    val rates: FareRates = FareRates(),
    val driverProfile: DriverProfile = DriverProfile(),
    val isDarkMode: Boolean = true,
    val language: AppLanguage = AppLanguage.EN
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val STARTING_FARE = doublePreferencesKey("starting_fare")
        val BASE_DISTANCE_KM = doublePreferencesKey("base_distance_km")
        val PER_KM_RATE = doublePreferencesKey("per_km_rate")
        val WAITING_RATE_PER_MIN = doublePreferencesKey("waiting_rate_per_min")
        val NIGHT_MODE_ENABLED = booleanPreferencesKey("night_mode_enabled")
        val NIGHT_MULTIPLIER = doublePreferencesKey("night_multiplier")
        val SELECTED_PRESET = stringPreferencesKey("selected_preset")

        val DRIVER_NAME = stringPreferencesKey("driver_name")
        val VEHICLE_NUMBER = stringPreferencesKey("vehicle_number")
        val VEHICLE_MODEL = stringPreferencesKey("vehicle_model")
        val LICENSE_NUMBER = stringPreferencesKey("license_number")
        val PHONE_NUMBER = stringPreferencesKey("phone_number")

        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LANGUAGE = stringPreferencesKey("language")
    }

    val userPreferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val rates = FareRates(
            startingFareLkr = prefs[Keys.STARTING_FARE] ?: 100.0,
            baseDistanceKm = prefs[Keys.BASE_DISTANCE_KM] ?: 1.0,
            perKmRateLkr = prefs[Keys.PER_KM_RATE] ?: 90.0,
            waitingChargePerMinLkr = prefs[Keys.WAITING_RATE_PER_MIN] ?: 5.0,
            nightModeEnabled = prefs[Keys.NIGHT_MODE_ENABLED] ?: false,
            nightMultiplier = prefs[Keys.NIGHT_MULTIPLIER] ?: 1.2,
            selectedPresetId = prefs[Keys.SELECTED_PRESET] ?: VehiclePreset.TUK_TUK.id
        )
        val profile = DriverProfile(
            driverName = prefs[Keys.DRIVER_NAME] ?: "Kasun Perera",
            vehicleNumber = prefs[Keys.VEHICLE_NUMBER] ?: "WP CAB-4829",
            vehicleModel = prefs[Keys.VEHICLE_MODEL] ?: "Bajaj RE / Taxi",
            licenseNumber = prefs[Keys.LICENSE_NUMBER] ?: "DL-LK-904821",
            phoneNumber = prefs[Keys.PHONE_NUMBER] ?: "+94 77 452 8910"
        )
        val lang = if (prefs[Keys.LANGUAGE] == AppLanguage.SI.code) AppLanguage.SI else AppLanguage.EN
        UserPreferences(
            rates = rates,
            driverProfile = profile,
            isDarkMode = prefs[Keys.DARK_MODE] ?: true,
            language = lang
        )
    }

    suspend fun saveFareRates(rates: FareRates) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STARTING_FARE] = rates.startingFareLkr
            prefs[Keys.BASE_DISTANCE_KM] = rates.baseDistanceKm
            prefs[Keys.PER_KM_RATE] = rates.perKmRateLkr
            prefs[Keys.WAITING_RATE_PER_MIN] = rates.waitingChargePerMinLkr
            prefs[Keys.NIGHT_MODE_ENABLED] = rates.nightModeEnabled
            prefs[Keys.NIGHT_MULTIPLIER] = rates.nightMultiplier
            prefs[Keys.SELECTED_PRESET] = rates.selectedPresetId
        }
    }

    suspend fun saveDriverProfile(profile: DriverProfile) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DRIVER_NAME] = profile.driverName
            prefs[Keys.VEHICLE_NUMBER] = profile.vehicleNumber
            prefs[Keys.VEHICLE_MODEL] = profile.vehicleModel
            prefs[Keys.LICENSE_NUMBER] = profile.licenseNumber
            prefs[Keys.PHONE_NUMBER] = profile.phoneNumber
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }
}
