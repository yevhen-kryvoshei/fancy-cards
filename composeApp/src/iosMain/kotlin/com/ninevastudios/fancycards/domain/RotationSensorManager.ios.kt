package com.ninevastudios.fancycards.domain

import androidx.compose.runtime.MutableState
import com.ninevastudios.fancycards.data.sensor.RotationData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import platform.CoreMotion.CMMotionManager
import platform.Foundation.NSOperationQueue
import kotlin.math.PI

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class RotationSensorManager() {

    private var scope: CoroutineScope? = null

    private val _rotationData = MutableSharedFlow<RotationData>(1, 1)
    actual val rotationData: SharedFlow<RotationData> = _rotationData

    private val motionManager by lazy { CMMotionManager() }
    actual val isAvailable = motionManager.isDeviceMotionAvailable()

    actual fun register() {
        scope = CoroutineScope(Dispatchers.Main)
        if (motionManager.isDeviceMotionAvailable()) {
            motionManager.deviceMotionUpdateInterval = 1.0 / 60.0
            motionManager.startDeviceMotionUpdatesToQueue(NSOperationQueue.mainQueue) { motion, error ->
                motion?.let {
                    val attitude = it.attitude
                    val azimuth = convertLongToDegrees(attitude.yaw)
                    val pitch = convertLongToDegrees(attitude.pitch)
                    val roll = convertLongToDegrees(attitude.roll)
                    scope?.launch {
                        _rotationData.emit(RotationData(azimuth, pitch, roll))
                    }
                } ?: run {
                    //TODO add error handling
                }
            }
        } else {
            //TODO add error handling
        }
    }

    actual fun unregister() {
        motionManager.stopDeviceMotionUpdates()
        scope?.cancel()
        scope = null
    }

    internal fun convertLongToDegrees(radians: Double): Double {
        return radians * (180.0 / PI)
    }
}
