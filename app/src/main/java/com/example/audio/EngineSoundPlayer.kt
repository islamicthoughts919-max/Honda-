package com.example.audio

interface EngineSoundPlayer {
    fun setEnabled(enabled: Boolean)
    fun startEngine()
    fun stopEngine()
    fun updateEngineState(rpm: Float, throttleOpen: Boolean, speedKmh: Float)
    fun playHorn()
    fun playStarChime()
    fun playChaiPowerup()
    fun playSpeedBreakerThud()
    fun playGearShiftTick()
    fun playWheelieFanfare()
    fun playIndicatorTick()
    fun release()
}
