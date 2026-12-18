package com.example.budgetreceipttracker.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import kotlin.math.sqrt
import android.util.Log

class SensorController(
    context: Context,
    private val onShake: () -> Unit,
    private val onLightChanged: (Float) -> Unit
) : SensorEventListener {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE)
                as SensorManager

    private val accelerometer =
        sensorManager.getDefaultSensor(
            Sensor.TYPE_ACCELEROMETER
        )

    private val lightSensor =
        sensorManager.getDefaultSensor(
            Sensor.TYPE_LIGHT
        )

    val hasAccelerometer: Boolean
        get() = accelerometer != null

    val hasLightSensor: Boolean
        get() = lightSensor != null

    private var lastShakeTime = 0L

    fun start(
        shakeEnabled: Boolean,
        lightEnabled: Boolean
    ) {
        stop()

        if (shakeEnabled) {
            accelerometer?.let {
                sensorManager.registerListener(
                    this,
                    it,
                    SensorManager.SENSOR_DELAY_UI
                )
            }
        }

        if (lightEnabled) {
            lightSensor?.let {
                sensorManager.registerListener(
                    this,
                    it,
                    SensorManager.SENSOR_DELAY_NORMAL
                )
            }
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {

        when (event.sensor.type) {

            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]

                val acceleration =
                    sqrt(x * x + y * y + z * z) /
                            SensorManager.GRAVITY_EARTH
                Log.d("ShakeSensor", "Acceleration: $acceleration g")

                val now = SystemClock.elapsedRealtime()

                if (
                    acceleration > 1.5f &&
                    now - lastShakeTime > 1500
                ) {
                    lastShakeTime = now
                    onShake()
                }
            }

            Sensor.TYPE_LIGHT -> {
                onLightChanged(event.values[0])
            }
        }
    }

    override fun onAccuracyChanged(
        sensor: Sensor?,
        accuracy: Int
    ) {
        // No additional processing required.
    }
}