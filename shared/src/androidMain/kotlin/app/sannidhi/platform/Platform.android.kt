package app.sannidhi.platform

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.HapticFeedbackConstants
import app.sannidhi.practice.Playback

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
