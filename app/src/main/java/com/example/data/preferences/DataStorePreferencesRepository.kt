package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.BikeColor
import com.example.domain.model.HelmetStyle
import com.example.domain.model.HyderabadEnvironment
import com.example.domain.model.RideMode
import com.example.domain.model.TimeOfDay
import com.example.domain.model.UserPreferences
import com.example.domain.repository.SimulatorPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.simulatorDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "unicorn_simulator_prefs"
)

class DataStorePreferencesRepository(
    private val context: Context
) : SimulatorPreferencesRepository {

    private object Keys {
        val ENVIRONMENT = stringPreferencesKey("environment")
        val TIME_OF_DAY = stringPreferencesKey("time_of_day")
        val BIKE_COLOR = stringPreferencesKey("bike_color")
        val HELMET_STYLE = stringPreferencesKey("helmet_style")
        val RIDE_MODE = stringPreferencesKey("ride_mode")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val BEST_STARS = intPreferencesKey("best_stars")
    }

    override val preferencesFlow: Flow<UserPreferences> = context.simulatorDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                environment = HyderabadEnvironment.fromId(prefs[Keys.ENVIRONMENT]),
                timeOfDay = TimeOfDay.fromId(prefs[Keys.TIME_OF_DAY]),
                bikeColor = BikeColor.fromId(prefs[Keys.BIKE_COLOR]),
                helmetStyle = HelmetStyle.fromId(prefs[Keys.HELMET_STYLE]),
                rideMode = RideMode.fromId(prefs[Keys.RIDE_MODE]),
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                bestStars = prefs[Keys.BEST_STARS] ?: 0
            )
        }

    override suspend fun setEnvironment(environment: HyderabadEnvironment) {
        context.simulatorDataStore.edit { it[Keys.ENVIRONMENT] = environment.id }
    }

    override suspend fun setTimeOfDay(timeOfDay: TimeOfDay) {
        context.simulatorDataStore.edit { it[Keys.TIME_OF_DAY] = timeOfDay.id }
    }

    override suspend fun setBikeColor(color: BikeColor) {
        context.simulatorDataStore.edit { it[Keys.BIKE_COLOR] = color.id }
    }

    override suspend fun setHelmetStyle(style: HelmetStyle) {
        context.simulatorDataStore.edit { it[Keys.HELMET_STYLE] = style.id }
    }

    override suspend fun setRideMode(mode: RideMode) {
        context.simulatorDataStore.edit { it[Keys.RIDE_MODE] = mode.id }
    }

    override suspend fun setSoundEnabled(enabled: Boolean) {
        context.simulatorDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    override suspend fun recordBestStarsIfHigher(stars: Int) {
        context.simulatorDataStore.edit { prefs ->
            val current = prefs[Keys.BEST_STARS] ?: 0
            if (stars > current) {
                prefs[Keys.BEST_STARS] = stars
            }
        }
    }
}
