package app.sannidhi.platform

import kotlinx.cinterop.CPointer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.currentTime
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerItemDidPlayToEndTimeNotification
import platform.AVFoundation.audioTimePitchAlgorithm
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.rate
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.AVFoundation.seekToTime
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMake
import platform.Foundation.NSBundle
import platform.Foundation.NSUUID
import platform.Foundation.NSError
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSURL
import platform.MediaPlayer.MPMediaItemPropertyTitle
import platform.MediaPlayer.MPNowPlayingInfoCenter
import platform.MediaPlayer.MPRemoteCommandCenter
import platform.MediaPlayer.MPRemoteCommandHandlerStatusSuccess
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UIWindowScene
import platform.darwin.NSObjectProtocol

@OptIn(ExperimentalForeignApi::class)
internal class IosChant : ChantAudio {
    private val player = AVPlayer()
    var rate: Float = 1f
        private set
    private var looping = false
    var onEnded: (() -> Unit)? = null
    private var endObserver: NSObjectProtocol? = null
    private var commandsReady = false

    override fun load(file: String, title: String, looping: Boolean) {
        this.looping = looping
        val session = AVAudioSession.sharedInstance()
        val noError: CPointer<ObjCObjectVar<NSError?>>? = null
        session.setCategory(AVAudioSessionCategoryPlayback, error = noError)
        session.setActive(true, error = noError)
        val path = bundledAudio(file) ?: return
        val item = AVPlayerItem(uRL = NSURL.fileURLWithPath(path))
        item.audioTimePitchAlgorithm = platform.AVFoundation.AVAudioTimePitchAlgorithmTimeDomain
        player.replaceCurrentItemWithPlayerItem(item)
        watchEnd(item)
        nowPlaying(title)
        enableRemoteCommands()
        if (player.rate > 0f) player.rate = rate
    }

    override fun play() {
        player.play()
        player.rate = rate
    }

    override fun pause() {
        player.pause()
    }

    override fun setSpeed(speed: Float) {
        this.rate = speed
        if (player.rate > 0f) player.rate = speed
    }

    override fun stop() {
        player.pause()
        player.seekToTime(CMTimeMake(value = 0, timescale = 1))
    }

    override fun positionMs(): Long {
        val seconds = CMTimeGetSeconds(player.currentTime())
        if (seconds.isNaN()) return 0L
        return (seconds * 1000.0).toLong()
    }

    override fun isPlaying(): Boolean = player.rate > 0f

    private fun watchEnd(item: AVPlayerItem) {
        endObserver?.let { NSNotificationCenter.defaultCenter.removeObserver(it) }
        endObserver = NSNotificationCenter.defaultCenter.addObserverForName(
            AVPlayerItemDidPlayToEndTimeNotification,
            item,
            null,
        ) { _ ->
            onEnded?.invoke()
            if (looping) {
                player.seekToTime(CMTimeMake(value = 0, timescale = 1))
                player.rate = rate
            }
        }
    }

    private fun nowPlaying(title: String) {
        MPNowPlayingInfoCenter.defaultCenter().nowPlayingInfo = mapOf(MPMediaItemPropertyTitle to title)
    }

    private fun enableRemoteCommands() {
        if (commandsReady) return
        commandsReady = true
        val center = MPRemoteCommandCenter.sharedCommandCenter()
        center.playCommand.enabled = true
        center.pauseCommand.enabled = true
        center.playCommand.addTargetWithHandler {
            play()
            MPRemoteCommandHandlerStatusSuccess
        }
        center.pauseCommand.addTargetWithHandler {
            pause()
            MPRemoteCommandHandlerStatusSuccess
        }
    }
}

internal val iosChant = IosChant()

actual fun chantAudio(): ChantAudio = iosChant

actual fun setKeepScreenOn(on: Boolean) {
    UIApplication.sharedApplication.idleTimerDisabled = on
}

actual fun hapticTap() {
    UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleLight).impactOccurred()
}

actual fun hapticRound() {
    UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleHeavy).impactOccurred()
}

actual fun shareText(text: String) {
    val activity = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
    val scene = UIApplication.sharedApplication.connectedScenes.firstOrNull() as? UIWindowScene
    val root = scene?.keyWindow?.rootViewController ?: return
    root.presentViewController(activity, animated = true, completion = null)
}

actual fun randomUuid(): String = NSUUID().UUIDString

@OptIn(kotlin.experimental.ExperimentalNativeApi::class)
actual val isDebugBuild: Boolean = kotlin.native.Platform.isDebugBinary

actual val appVersionName: String = "0.3.0-dev"

@OptIn(ExperimentalForeignApi::class)
fun bundledAudio(file: String): String? {
    val relative = if (file.startsWith("content/")) file else "content/audio/$file"
    return bundledPath(relative)
}

@OptIn(ExperimentalForeignApi::class)
fun bundledPath(relative: String): String? {
    val bundle = NSBundle.mainBundle
    val name = relative.substringAfterLast('/')
    val directory = relative.substringBeforeLast('/', "")
    val dot = name.lastIndexOf('.')
    val base = if (dot > 0) name.substring(0, dot) else name
    val ext = if (dot > 0) name.substring(dot + 1) else null
    return if (directory.isEmpty()) bundle.pathForResource(base, ext)
    else bundle.pathForResource(base, ext, directory)
}
