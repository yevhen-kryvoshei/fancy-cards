package com.ninevastudios.fancycards.domain

import com.ninevastudios.fancycards.data.sensor.RotationData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import platform.CoreMotion.CMMotionManager
import platform.Foundation.NSOperationQueue
import kotlin.math.PI

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class RotationSensorManager() {

    private val scope by lazy {
        CoroutineScope(Dispatchers.Main)
    }

    private val _rotationData = MutableSharedFlow<RotationData>()
    actual val rotationData: Flow<RotationData> = _rotationData

    private val motionManager by lazy { CMMotionManager() }
    actual val isAvailable = motionManager.isDeviceMotionAvailable()

    actual fun register() {
        if (motionManager.isDeviceMotionAvailable()) {
            motionManager.deviceMotionUpdateInterval = 1.0 / 60.0
            motionManager.startDeviceMotionUpdatesToQueue(NSOperationQueue.mainQueue) { motion, error ->
                motion?.let {
                    val attitude = it.attitude
                    val azimuth = convertLongToDegrees(attitude.yaw)
                    val pitch = convertLongToDegrees(attitude.pitch)
                    val roll = convertLongToDegrees(attitude.roll)

                    scope.launch {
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
        scope.cancel()
    }

    internal fun convertLongToDegrees(radians: Double): Double {
        return radians * (180.0 / PI)
    }
}
