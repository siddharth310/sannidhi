@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package app.sannidhi.platform

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import app.sannidhi.practice.PracticeAccess
import app.sannidhi.time.LocalDate
import kotlin.time.TimeSource
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.jetbrains.skia.Image
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerItemDidPlayToEndTimeNotification
import platform.AVFoundation.audioTimePitchAlgorithm
import platform.AVFoundation.currentTime
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.rate
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.AVFoundation.seekToTime
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMake
import platform.EventKit.EKEntityType
import platform.EventKit.EKEvent
import platform.EventKit.EKEventStore
import platform.EventKit.EKSpan
import platform.Network.nw_path_get_status
import platform.Network.nw_path_monitor_cancel
import platform.Network.nw_path_monitor_create
import platform.Network.nw_path_monitor_set_queue
import platform.Network.nw_path_monitor_set_update_handler
import platform.Network.nw_path_monitor_start
import platform.Network.nw_path_status_satisfied
import platform.darwin.dispatch_get_main_queue
import platform.Foundation.NSData
import platform.Foundation.NSDate
import platform.Foundation.NSFileManager
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.dataWithContentsOfFile
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.stringWithContentsOfFile
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled
import platform.UIKit.UIApplication
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class)
internal fun readBytes(path: String): ByteArray? {
    val data = NSData.dataWithContentsOfFile(path) ?: return null
    val size = data.length.toInt()
    if (size == 0) return ByteArray(0)
    val out = ByteArray(size)
    out.usePinned { pinned -> memcpy(pinned.addressOf(0), data.bytes, data.length) }
    return out
}

actual fun animationsRemoved(): Boolean = UIAccessibilityIsReduceMotionEnabled()

@OptIn(ExperimentalForeignApi::class)
actual fun bundledText(path: String): String {
    val file = bundledPath(path) ?: return ""
    return NSString.stringWithContentsOfFile(file, encoding = NSUTF8StringEncoding, error = null)?.toString().orEmpty()
}

actual fun bundledBytes(path: String): ByteArray? {
    val file = bundledPath(path) ?: return null
    return readBytes(file)
}

@OptIn(ExperimentalForeignApi::class)
actual fun bundledList(path: String): List<String> {
    val dir = bundledPath(path) ?: return emptyList()
    val names = NSFileManager.defaultManager.contentsOfDirectoryAtPath(dir, error = null) ?: return emptyList()
    return names.map { it.toString() }
}

actual fun decodeImage(bytes: ByteArray): ImageBitmap? =
    runCatching { Image.makeFromEncoded(bytes).toComposeImageBitmap() }.getOrNull()

actual fun openWebSearch(query: String) {
    val url = platform.Foundation.NSURL.URLWithString("https://www.google.com/search?q=${encodeQuery(query)}") ?: return
    UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
}

actual fun watchOnline(onChange: (Boolean) -> Unit): () -> Unit {
    val monitor = nw_path_monitor_create()
    nw_path_monitor_set_update_handler(monitor) { path ->
        onChange(nw_path_get_status(path) == nw_path_status_satisfied)
    }
    nw_path_monitor_set_queue(monitor, dispatch_get_main_queue())
    nw_path_monitor_start(monitor)
    return { nw_path_monitor_cancel(monitor) }
}

@OptIn(ExperimentalForeignApi::class)
actual fun addAllDayEvent(title: String, startMillis: Long) {
    val store = EKEventStore()
    store.requestAccessToEntityType(EKEntityType.EKEntityTypeEvent) { granted, _ ->
        if (granted != true) return@requestAccessToEntityType
        val event = EKEvent.eventWithEventStore(store)
        event.title = title
        event.allDay = true
        event.startDate = NSDate.dateWithTimeIntervalSince1970(startMillis / 1000.0)
        event.endDate = NSDate.dateWithTimeIntervalSince1970(startMillis / 1000.0 + 86_400.0)
        event.calendar = store.defaultCalendarForNewEvents
        store.saveEvent(event, span = EKSpan.EKSpanThisEvent, commit = true, error = null)
    }
}

private fun encodeQuery(raw: String): String = buildString {
    raw.encodeToByteArray().forEach { byte ->
        val value = byte.toInt() and 0xFF
        val ch = value.toChar()
        if (ch.isLetterOrDigit() || ch == '-' || ch == '_' || ch == '.') append(ch)
        else append("%${value.toString(16).uppercase().padStart(2, '0')}")
    }
}

actual object PracticePlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val nowPlaying = MutableStateFlow<NowPlaying?>(null)
    private var sankalpamId = ""
    private var titleShown = ""
    private var today: LocalDate = LocalDate.now()
    private var looping = false
    private var sessionId: String? = null
    private var sessionCount = 0
    private var textSaved = false
    private var lastFinish = TimeSource.Monotonic.markNow()

    init {
        iosChant.onEnded = { finished() }
    }

    actual val now: StateFlow<NowPlaying?> = nowPlaying
    actual val speed: Float get() = iosChant.rate

    actual fun preparedFor(id: String): Boolean = sankalpamId == id && iosChant.positionMs() >= 0 && titleShown.isNotBlank()

    actual fun prepare(
        file: String,
        title: String,
        countLine: String,
        forSankalpam: String,
        date: LocalDate,
        looping: Boolean,
    ) {
        this.looping = looping
        sankalpamId = forSankalpam
        titleShown = title
        today = date
        textSaved = false
        sessionId = null
        sessionCount = 0
        iosChant.load(file, title, looping)
        iosChant.pause()
        publish(false)
    }

    actual fun position(): Long = iosChant.positionMs()
    actual fun playing(): Boolean = iosChant.isPlaying()

    actual fun play() {
        textSaved = false
        iosChant.play()
        publish(true)
    }

    actual fun pause() {
        iosChant.pause()
        publish(false)
    }

    private fun publish(playing: Boolean) {
        val id = sankalpamId
        nowPlaying.value = if (id.isBlank()) null else NowPlaying(id, titleShown, playing)
    }

    private fun finished() {
        if (looping) {
            if (lastFinish.elapsedNow().inWholeMilliseconds < 400) return
            lastFinish = TimeSource.Monotonic.markNow()
            val id = sessionId ?: randomUuid().also { sessionId = it }
            sessionCount += 1
            val count = sessionCount
            val sankalpam = sankalpamId
            val date = today
            scope.launch { PracticeAccess.repository?.invoke()?.upsertSession(id, sankalpam, count, date) }
        } else if (!textSaved) {
            textSaved = true
            iosChant.pause()
            val sankalpam = sankalpamId
            val date = today
            scope.launch { PracticeAccess.repository?.invoke()?.add(sankalpam, 1, "play", date) }
        }
    }
}

actual object StepPlayer {
    private val player = AVPlayer()
    private var clip = 0
    private var endedClip = -1
    private var speedValue = 1f
    actual var onNext: (() -> Unit)? = null
    actual var onInterrupted: (() -> Unit)? = null
    actual val speed: Float get() = speedValue

    init {
        platform.Foundation.NSNotificationCenter.defaultCenter.addObserverForName(
            AVPlayerItemDidPlayToEndTimeNotification,
            null,
            null,
        ) { _ -> endedClip = clip }
    }

    actual suspend fun start(file: String, title: String, rate: Float): Boolean {
        val path = bundledAudio(file) ?: return false
        speedValue = rate
        clip += 1
        endedClip = -1
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryPlayback, error = null)
        session.setActive(true, error = null)
        val item = AVPlayerItem(uRL = platform.Foundation.NSURL.fileURLWithPath(path))
        item.audioTimePitchAlgorithm = platform.AVFoundation.AVAudioTimePitchAlgorithmTimeDomain
        player.replaceCurrentItemWithPlayerItem(item)
        player.play()
        player.rate = rate
        return true
    }

    actual fun ended(): Boolean = clip > 0 && endedClip == clip
    actual fun position(): Long {
        val seconds = CMTimeGetSeconds(player.currentTime())
        if (seconds.isNaN()) return 0L
        return (seconds * 1000.0).toLong()
    }
    actual fun pause() { player.pause() }
    actual fun resume() {
        player.play()
        player.rate = speedValue
    }
    actual fun setSpeed(value: Float) {
        speedValue = value
        if (player.rate > 0f) player.rate = value
    }
    actual fun stop() {
        onInterrupted = null
        player.pause()
        player.seekToTime(CMTimeMake(value = 0, timescale = 1))
    }
}
