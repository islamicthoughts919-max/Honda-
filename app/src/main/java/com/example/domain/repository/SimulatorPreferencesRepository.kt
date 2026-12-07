package com.example.domain.repository

import com.example.domain.model.BikeColor
import com.example.domain.model.HelmetStyle
import com.example.domain.model.HyderabadEnvironment
import com.example.domain.model.RideMode
import com.example.domain.model.TimeOfDay
import com.example.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface SimulatorPreferencesRepository {
    val preferencesFlow: Flow<UserPreferences>

    suspend fun setEnvironment(environment: HyderabadEnvironment)
    suspend fun setTimeOfDay(timeOfDay: TimeOfDay)
    suspend fun setBikeColor(color: BikeColor)
    suspend fun setHelmetStyle(style: HelmetStyle)
    suspend fun setRideMode(mode: RideMode)
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun recordBestStarsIfHigher(stars: Int)
}
