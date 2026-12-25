package app.sannidhi.ui.stories

import androidx.compose.runtime.MutableState
import app.sannidhi.content.NarrationClip
import app.sannidhi.platform.AndroidPlatform

actual class StoryAudio actual constructor() {
    private val inner = AndroidStoryAudio(AndroidPlatform.appContext!!)

    actual val playing: MutableState<Boolean> get() = inner.playing
    actual var onNarrationFinished: (() -> Unit)?
        get() = inner.onNarrationFinished
        set(value) { inner.onNarrationFinished = value }

    actual fun switches(read: Boolean, withMusic: Boolean) = inner.switches(read, withMusic)
    actual fun prepareBed(full: String?, low: String?) = inner.prepareBed(full, low)
    actual fun playTitle(clip: NarrationClip?) = inner.playTitle(clip)
    actual fun playBeat(clip: NarrationClip?, low: Boolean) = inner.playBeat(clip, low)
    actual fun pause() = inner.pause()
    actual fun resume() = inner.resume()
    actual fun hold() = inner.hold()
    actual fun positionMs(): Long = inner.positionMs()
    actual fun playTouch(sound: String?) = inner.playTouch(sound)
    actual fun fadeOutBed() = inner.fadeOutBed()
    actual fun release() = inner.release()
}
