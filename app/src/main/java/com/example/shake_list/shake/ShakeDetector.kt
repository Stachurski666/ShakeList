package com.example.shake_list.shake

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import kotlin.math.sqrt

// Detektor potrząśnięcia oparty o akcelerometr - próg pobierany dynamicznie z ustawień +  antyspam.
class ShakeDetector(
    private val thresholdProvider: () -> Float,
    private val cooldownMs: Long = 800L,
    private val onShake: () -> Unit
) : SensorEventListener {

    private var lastAcceleration = 0f
    private var currentAcceleration = 0f
    private var shake = 0f

    // Chroni przed wielokrotnym użyciem przy jednym potrząśnięciu.
    private var lastShakeTime = 0L

    override fun onSensorChanged(event: SensorEvent) {
        // Reagujemy tylko na akcelerometr.
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        // Przybliżona "siła" przyspieszenia (moduł wektora).
        lastAcceleration = currentAcceleration
        currentAcceleration = sqrt((x * x + y * y + z * z).toDouble()).toFloat()

        // Wygładzony sygnał zmiany przyspieszenia - prosta filtracja.
        val delta = currentAcceleration - lastAcceleration
        shake = shake * 0.9f + delta

        // Próg czułości ustawiany w Opcjach.
        val threshold = thresholdProvider().coerceAtLeast(0f)

        // Wyzwolenie shake z blokadą czasową
        if (shake > threshold) {
            val now = System.currentTimeMillis()
            if (now - lastShakeTime > cooldownMs) {
                lastShakeTime = now
                onShake()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }
}