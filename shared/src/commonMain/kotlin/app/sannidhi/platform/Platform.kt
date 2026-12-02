package app.sannidhi.platform

/**
 * Play, pause, and speed for a bundled recording.
 * Speed keeps the original pitch. 1, 1.25, and 1.5 are the speeds the screens offer.
 * Sankalpam and shloka keep playing when the app is in the background.
 */
interface ChantAudio {
    fun load(file: String, title: String, looping: Boolean)
    fun play()
    fun pause()
    fun setSpeed(speed: Float)
    fun stop()
    fun positionMs(): Long
    fun isPlaying(): Boolean
}

expect fun chantAudio(): ChantAudio

/** The screen stays awake while this is true, and sleeps again when it is false. */
expect fun setKeepScreenOn(on: Boolean)

/** A light tap, and a stronger tap on a completed round. */
expect fun hapticTap()
expect fun hapticRound()

/** The system share sheet, with the text already filled in. */
expect fun shareText(text: String)
