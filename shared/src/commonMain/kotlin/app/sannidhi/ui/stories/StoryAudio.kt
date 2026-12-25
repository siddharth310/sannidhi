package app.sannidhi.ui.stories

import androidx.compose.runtime.MutableState
import app.sannidhi.content.NarrationClip

/**
 * Narration, a looping music bed, and touch sounds for one story.
 * Pausing for a lock, a phone call, or leaving the screen stays paused until Play.
 */
expect class StoryAudio() {
    val playing: MutableState<Boolean>
    var onNarrationFinished: (() -> Unit)?
    fun switches(read: Boolean, withMusic: Boolean)
    fun prepareBed(full: String?, low: String?)
    fun playTitle(clip: NarrationClip?)
    fun playBeat(clip: NarrationClip?, low: Boolean)
    fun pause()
    fun resume()
    fun hold()
    fun positionMs(): Long
    fun playTouch(sound: String?)
    fun fadeOutBed()
    fun release()
}
