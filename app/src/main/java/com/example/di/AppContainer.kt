package com.example.di

import android.content.Context
import com.example.audio.EngineSoundPlayer
import com.example.audio.UnicornAudioEngine
import com.example.data.preferences.DataStorePreferencesRepository
import com.example.domain.engine.BikePhysicsEngine
import com.example.domain.engine.HyderabadRoadGenerator
import com.example.domain.repository.SimulatorPreferencesRepository

/**
 * Lightweight Clean Architecture dependency container using simple constructor injection.
 */
class AppContainer(context: Context) {
    val preferencesRepository: SimulatorPreferencesRepository =
        DataStorePreferencesRepository(context.applicationContext)

    val roadGenerator: HyderabadRoadGenerator = HyderabadRoadGenerator()

    val physicsEngine: BikePhysicsEngine = BikePhysicsEngine(roadGenerator)

    val audioEngine: EngineSoundPlayer = UnicornAudioEngine()

    fun release() {
        audioEngine.release()
    }
}
