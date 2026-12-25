@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package app.sannidhi.ui.stories

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import app.sannidhi.content.NarrationClip
import app.sannidhi.platform.bundledPath
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerItemDidPlayToEndTimeNotification
import platform.AVFoundation.currentItem
import platform.AVFoundation.currentTime
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.rate
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.AVFoundation.volume
import platform.CoreMedia.CMTimeGetSeconds
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSURL

actual class StoryAudio actual constructor() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val voice = AVPlayer()
    private val music = AVPlayer()
    private var bedJob: Job? = null
    private var fadeJob: Job? = null
    private var held = false
    private var readOn = true
    private var musicOn = true
    private var bedFile: String? = null
    private var fullFile: String? = null
    private var lowFile: String? = null
    private val touches = mutableMapOf<String, AVAudioPlayer>()

    actual val playing: MutableState<Boolean> = mutableStateOf(false)
    actual var onNarrationFinished: (() -> Unit)? = null

    init {
        music.volume = BED
        NSNotificationCenter.defaultCenter.addObserverForName(
            AVPlayerItemDidPlayToEndTimeNotification,
            null,
            null,
        ) { note ->
            if (note?.`object` != voice.currentItem) return@addObserverForName
            music.volume = BED
            onNarrationFinished?.invoke()
            sync()
        }
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryPlayback, error = null)
        session.setActive(true, error = null)
    }

    actual fun switches(read: Boolean, withMusic: Boolean) {
        readOn = read
        musicOn = withMusic
        if (!withMusic) {
            music.pause()
            music.volume = 0f
        } else if (music.currentItem != null && !held) {
            music.volume = if (voice.rate > 0f) DUCKED else BED
            music.play()
        }
        if (!read) voice.pause()
        sync()
    }

    actual fun prepareBed(full: String?, low: String?) {
        fullFile = full
        lowFile = low
    }

    actual fun playTitle(clip: NarrationClip?) = playClip(clip?.file, low = false)

    actual fun playBeat(clip: NarrationClip?, low: Boolean) {
        held = false
        playClip(clip?.file, low)
    }

    actual fun pause() {
        held = true
        voice.pause()
        music.pause()
        sync()
    }

    actual fun resume() {
        held = false
        if (musicOn && music.currentItem != null) music.play()
        if (readOn && voice.currentItem != null) voice.play()
        sync()
    }

    actual fun hold() = pause()

    actual fun positionMs(): Long {
        val seconds = CMTimeGetSeconds(voice.currentTime())
        if (seconds.isNaN()) return 0L
        return (seconds * 1000.0).toLong()
    }

    actual fun playTouch(sound: String?) {
        if (sound.isNullOrBlank()) return
        val ready = touches[sound]
        if (ready != null) {
            ready.play()
            return
        }
        val path = bundledPath("content/sfx/$sound.m4a") ?: return
        val player = AVAudioPlayer(contentsOfURL = NSURL.fileURLWithPath(path), error = null) ?: return
        touches[sound] = player
        player.play()
    }

    actual fun fadeOutBed() {
        fadeJob?.cancel()
        fadeJob = scope.launch {
            val from = music.volume
            repeat(30) {
                music.volume = from * (1f - (it + 1) / 30f)
                delay(100)
            }
            music.pause()
            sync()
        }
    }

    actual fun release() {
        bedJob?.cancel()
        fadeJob?.cancel()
        voice.pause()
        music.pause()
    }

    private fun playClip(file: String?, low: Boolean) {
        fadeJob?.cancel()
        setBed(low)
        if (!readOn || file == null) {
            voice.pause()
            sync()
            return
        }
        val path = bundledPath("content/$file") ?: return
        voice.replaceCurrentItemWithPlayerItem(AVPlayerItem(uRL = NSURL.fileURLWithPath(path)))
        if (!held) voice.play()
        sync()
    }

    private fun setBed(low: Boolean) {
        if (!musicOn) {
            music.pause()
            return
        }
        val file = (if (low) lowFile else fullFile) ?: return
        if (file == bedFile && music.currentItem != null) {
            if (!held) music.play()
            return
        }
        bedJob?.cancel()
        bedJob = scope.launch {
            val path = bundledPath("content/$file") ?: return@launch
            bedFile = file
            music.replaceCurrentItemWithPlayerItem(AVPlayerItem(uRL = NSURL.fileURLWithPath(path)))
            music.volume = if (voice.rate > 0f) DUCKED else BED
            if (!held) music.play()
            sync()
        }
    }

    private fun sync() {
        playing.value = voice.rate > 0f || music.rate > 0f
    }

    companion object {
        private const val BED = 0.40f
        private const val DUCKED = 0.22f
    }
}
