package com.toddler.musicplayroom.audio

enum class AnimalType {
    LION, FROG, DUCK, COW, MONKEY, BIRD
}

interface SoundEngine {
    /**
     * Plays a harmonic note from the C Major Pentatonic scale.
     * @param noteIndex 0..5 corresponding to C4, D4, E4, G4, A4, C5
     * @param isPiano true for warm piano-pluck timbre, false for bright xylophone bell
     */
    fun playPentatonicNote(noteIndex: Int, isPiano: Boolean = false)

    /**
     * Plays a distinct, playful synthesized vocal/percussion sound for each animal.
     */
    fun playAnimalSound(animal: AnimalType)

    /**
     * Starts or updates a continuous multi-touch finger-paint synth voice.
     * @param pointerId Unique finger ID (supports 5+ simultaneous fingers)
     * @param normalizedY 0.0 (top/high pitch) to 1.0 (bottom/low pitch)
     * @param normalizedX 0.0 (left/pure sine) to 1.0 (right/rich vibrato & shimmer)
     */
    fun updateSynthVoice(pointerId: Int, normalizedY: Float, normalizedX: Float)

    /**
     * Releases a single finger's synth voice on touch up/cancel.
     */
    fun stopSynthVoice(pointerId: Int)

    /**
     * Stops all active synth voices immediately (e.g., when leaving the screen).
     */
    fun stopAllSynthVoices()

    /**
     * Frees native AudioTrack buffers on Activity destroy.
     */
    fun release()
}
