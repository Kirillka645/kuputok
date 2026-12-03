package com.kuputok.data.preferences.models

data class VideoSettings(
    val speed: Float = 1.0f,
    val defaultSpeed: Float = 1.0f,
    val autoRepeat: Boolean = false,
    val pictureInPicture: Boolean = true,
    val quality: String = "auto",
    val brightnessGesture: Boolean = true,
    val volumeGesture: Boolean = true,
    val rememberSpeed: Boolean = true,
    val subtitleTranslation: Boolean = false,
    val focusMode: Boolean = false,
    val resumePosition: Boolean = true
) {
    companion object {
        val SPEEDS = listOf(0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 2.5f, 3.0f)

        fun clampSpeed(speed: Float): Float = when {
            speed < 0.25f -> 0.25f
            speed > 3.0f -> 3.0f
            else -> speed
        }

        fun speedLabel(speed: Float): String = when (speed) {
            0.25f -> "0.25×"
            0.5f -> "0.5×"
            0.75f -> "0.75×"
            1.0f -> "1×"
            1.25f -> "1.25×"
            1.5f -> "1.5×"
            1.75f -> "1.75×"
            2.0f -> "2×"
            2.5f -> "2.5×"
            3.0f -> "3×"
            else -> "${speed}×"
        }
    }
}