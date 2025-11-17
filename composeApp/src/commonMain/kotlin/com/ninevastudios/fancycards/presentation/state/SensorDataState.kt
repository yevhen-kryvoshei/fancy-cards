package com.ninevastudios.fancycards.presentation.state

import com.ninevastudios.fancycards.data.sensor.RotationData

data class SensorDataState(
    val rotationData: RotationData = RotationData()
)
