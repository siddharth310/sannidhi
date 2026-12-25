package app.sannidhi.platform

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.CalendarContract
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import app.sannidhi.practice.Playback
import app.sannidhi.time.LocalDate
import app.sannidhi.ui.puja.PujaPlayback
import kotlinx.coroutines.flow.StateFlow

object AndroidPlatform {
    var activity: Activity? = null
    var appContext: Context? = null
}

private object AndroidChant : ChantAudio {
    override fun load(file: String, title: String, looping: Boolean) {
        val context = AndroidPlatform.appContext ?: return
        Playback.loadClip(context, file, title, looping)
    }

    override fun play() {
        val context = AndroidPlatform.appContext ?: return
        Playback.play(context)
    }

    override fun pause() = Playback.pause()

    override fun setSpeed(speed: Float) = Playback.setSpeed(speed)

    override fun stop() = Playback.stop()

    override fun positionMs(): Long = Playback.position()

    override fun isPlaying(): Boolean = Playback.playing()
}

actual fun chantAudio(): ChantAudio = AndroidChant

actual fun setKeepScreenOn(on: Boolean) {
    AndroidPlatform.activity?.window?.decorView?.keepScreenOn = on
}

actual fun hapticTap() {
    AndroidPlatform.activity?.window?.decorView?.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
}

actual fun hapticRound() {
    AndroidPlatform.activity?.window?.decorView?.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
}

actual fun shareText(text: String) {
    val activity = AndroidPlatform.activity ?: return
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching { activity.startActivity(Intent.createChooser(send, null)) }
}

actual fun randomUuid(): String = java.util.UUID.randomUUID().toString()

actual val isDebugBuild: Boolean = app.sannidhi.shared.BuildConfig.DEBUG

actual val appVersionName: String = app.sannidhi.shared.BuildConfig.VERSION_NAME

actual object PracticePlayer {
    actual val now: StateFlow<NowPlaying?> get() = Playback.now
    actual val speed: Float get() = Playback.speed
    actual fun preparedFor(id: String): Boolean = Playback.preparedFor(id)
    actual fun prepare(
        file: String,
        title: String,
        countLine: String,
        forSankalpam: String,
        date: LocalDate,
        looping: Boolean,
    ) {
        val context = AndroidPlatform.appContext ?: return
        Playback.prepare(context, file, title, countLine, forSankalpam, date, looping)
    }
    actual fun position(): Long = Playback.position()
    actual fun playing(): Boolean = Playback.playing()
    actual fun play() {
        val context = AndroidPlatform.appContext ?: return
        Playback.play(context)
    }
    actual fun pause() = Playback.pause()
}

actual object StepPlayer {
    actual val speed: Float get() = PujaPlayback.speed
    actual var onNext: (() -> Unit)?
        get() = PujaPlayback.onNext
        set(value) { PujaPlayback.onNext = value }
    actual var onInterrupted: (() -> Unit)?
        get() = PujaPlayback.onInterrupted
        set(value) { PujaPlayback.onInterrupted = value }
    actual suspend fun start(file: String, title: String, rate: Float): Boolean {
        val context = AndroidPlatform.appContext ?: return false
        return PujaPlayback.start(context, file, title, rate)
    }
    actual fun ended(): Boolean = PujaPlayback.ended()
    actual fun position(): Long = PujaPlayback.position()
    actual fun pause() = PujaPlayback.pause()
    actual fun resume() {
        val context = AndroidPlatform.appContext ?: return
        PujaPlayback.resume(context)
    }
    actual fun setSpeed(value: Float) = PujaPlayback.setSpeed(value)
    actual fun stop() = PujaPlayback.stop()
}

actual fun animationsRemoved(): Boolean {
    val context = AndroidPlatform.appContext ?: return false
    return Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
}

actual fun bundledText(path: String): String {
    val context = AndroidPlatform.appContext ?: return ""
    return context.assets.open(path).bufferedReader().use { it.readText() }
}

actual fun bundledBytes(path: String): ByteArray? {
    val context = AndroidPlatform.appContext ?: return null
    return runCatching { context.assets.open(path).use { it.readBytes() } }.getOrNull()
}

actual fun bundledList(path: String): List<String> {
    val context = AndroidPlatform.appContext ?: return emptyList()
    return context.assets.list(path)?.toList().orEmpty()
}

actual fun decodeImage(bytes: ByteArray): ImageBitmap? =
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()

actual fun openWebSearch(query: String) {
    val activity = AndroidPlatform.activity ?: return
    val uri = Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}")
    runCatching { activity.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
}

actual fun watchOnline(onChange: (Boolean) -> Unit): () -> Unit {
    val context = AndroidPlatform.appContext ?: return {}
    val manager = context.getSystemService(ConnectivityManager::class.java)
    fun online(): Boolean {
        val network = manager.activeNetwork ?: return false
        val caps = manager.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
    onChange(online())
    val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) { onChange(online()) }
        override fun onLost(network: Network) { onChange(online()) }
    }
    manager.registerDefaultNetworkCallback(callback)
    return { runCatching { manager.unregisterNetworkCallback(callback) } }
}

actual fun addAllDayEvent(title: String, startMillis: Long) {
    val activity = AndroidPlatform.activity ?: return
    val insert = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
        putExtra(CalendarContract.Events.TITLE, title)
        putExtra(CalendarContract.Events.ALL_DAY, true)
    }
    runCatching { activity.startActivity(insert) }
}
