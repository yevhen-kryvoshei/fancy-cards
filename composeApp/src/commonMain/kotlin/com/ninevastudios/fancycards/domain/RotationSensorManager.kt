package com.ninevastudios.fancycards.domain

import com.ninevastudios.fancycards.data.sensor.RotationData
import kotlinx.coroutines.flow.SharedFlow

//TODO add error handling
@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect class RotationSensorManager {
    val rotationData: SharedFlow<RotationData>
    val isAvailable: Boolean
    fun register()
    fun unregister()
}
