package com.ninevastudios.fancycards.domain

import android.content.Context
import android.content.Context.SENSOR_SERVICE
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.ninevastudios.fancycards.data.sensor.RotationData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class RotationSensorManager(
    context: Context
) : SensorEventListener {

    private var scope: CoroutineScope? = null

    private val _rotationData = MutableSharedFlow<RotationData>(1, 1)
    actual val rotationData: SharedFlow<RotationData> = _rotationData

    private val sensorManager by lazy {
        context.getSystemService(SENSOR_SERVICE) as SensorManager
    }
    private val rotationVectorSensor by lazy {
        sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    }
    actual val isAvailable = rotationVectorSensor != null

    actual fun register() {
        scope = CoroutineScope(Dispatchers.Main)
        sensorManager.registerListener(
            this,
            rotationVectorSensor,
            SensorManager.SENSOR_DELAY_UI
        )
    }

    actual fun unregister() {
        sensorManager.unregisterListener(
            this,
            rotationVectorSensor
        )
        scope?.cancel()
        scope = null
    }

    override fun onSensorChanged(event: SensorEvent) {
        val rotationMatrix = FloatArray(9)
        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
        val orientationAngles = FloatArray(3)
        SensorManager.getOrientation(rotationMatrix, orientationAngles)

        val azimuth = Math.toDegrees(orientationAngles[0].toDouble())
        val pitch = Math.toDegrees(orientationAngles[1].toDouble())
        val roll = Math.toDegrees(orientationAngles[2].toDouble())
        println("MY_LOG --- / azimuth: ${azimuth} / pitch: ${pitch} / roll: ${roll} /")

        scope?.launch { _rotationData.emit(RotationData(azimuth, pitch, roll)) }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
