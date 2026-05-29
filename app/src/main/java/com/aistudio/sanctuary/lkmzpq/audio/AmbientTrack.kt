package com.aistudio.sanctuary.lkmzpq.audio

/**
 * Enum of available ambient audio tracks.
 * The name (lowercase) is used to look up res/raw/<name> audio files.
 */
enum class AmbientTrack(val displayName: String) {
    NONE("None"),
    RAIN("Rain on Tin"),
    BINAURAL("Cosmic Hum"),
    FOREST("Ancient Pines"),
    OCEAN("Ocean Waves"),
    FIRE("Crackling Fire"),
    TIBETAN("Tibetan Bowls"),
    WHITENOISE("White Noise"),
    CREEK("Mountain Creek")
}
