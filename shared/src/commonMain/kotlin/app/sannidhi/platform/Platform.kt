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

/** A new id for a practice row. The value is not shown. */
expect fun randomUuid(): String

/** Debug builds may show a draft chip. Release builds do not. */
expect val isDebugBuild: Boolean

/** The version line on the about screen. */
expect val appVersionName: String

/** Shown on the home player while a sankalpam recording is open. */
data class NowPlaying(val sankalpamId: String, val title: String, val playing: Boolean)

/**
 * The sankalpam recording. Counting stays with this player, including when the screen is locked.
 * A recitation that does not reach its end is never added.
 */
expect object PracticePlayer {
    val now: kotlinx.coroutines.flow.StateFlow<NowPlaying?>
    val speed: Float
    fun preparedFor(id: String): Boolean
    fun prepare(
        file: String,
        title: String,
        countLine: String,
        forSankalpam: String,
        date: app.sannidhi.time.LocalDate,
        looping: Boolean,
    )
    fun position(): Long
    fun playing(): Boolean
    fun play()
    fun pause()
}

/**
 * One puja step. It does not write a practice entry.
 * A call or unplugged headphones pause it. It does not start again by itself.
 */
expect object StepPlayer {
    val speed: Float
    var onNext: (() -> Unit)?
    var onInterrupted: (() -> Unit)?
    suspend fun start(file: String, title: String, rate: Float): Boolean
    fun ended(): Boolean
    fun position(): Long
    fun pause()
    fun resume()
    fun setSpeed(value: Float)
    fun stop()
}

/** True when the phone is set to remove motion. */
expect fun animationsRemoved(): Boolean

/** A file shipped inside the app. */
expect fun bundledText(path: String): String
expect fun bundledBytes(path: String): ByteArray?
expect fun bundledList(path: String): List<String>

/** A bundled picture, or null when the file cannot be read. */
expect fun decodeImage(bytes: ByteArray): androidx.compose.ui.graphics.ImageBitmap?

/** Opens the phone's browser on a search for this offering name. */
expect fun openWebSearch(query: String)

/** Reports whether the phone can reach the network. The returned function stops listening. */
expect fun watchOnline(onChange: (Boolean) -> Unit): () -> Unit

/** Opens the calendar so a good day can be saved. Nothing is written if the person dismisses it. */
expect fun addAllDayEvent(title: String, startMillis: Long)
