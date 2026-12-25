package app.sannidhi.ui.stories

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import app.sannidhi.platform.bundledPath
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.AVFoundation.AVLayerVideoGravityResizeAspect
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerLayer
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSURL
import platform.UIKit.UIColor
import platform.UIKit.UIScreen
import platform.UIKit.UIView
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun StoryFilm(source: String) {
    val player = remember(source) {
        val url = if (source.startsWith("https://")) {
            NSURL.URLWithString(source)
        } else {
            bundledPath(source)?.let { NSURL.fileURLWithPath(it) }
        }
        if (url == null) AVPlayer() else AVPlayer(uRL = url)
    }
    DisposableEffect(player) {
        player.play()
        onDispose { player.pause() }
    }
    UIKitView(
        factory = {
            val view = UIView(frame = CGRectMake(0.0, 0.0, 320.0, 180.0))
            view.backgroundColor = UIColor.blackColor
            val layer = AVPlayerLayer.playerLayerWithPlayer(player)
            layer.videoGravity = AVLayerVideoGravityResizeAspect
            view.layer.addSublayer(layer)
            dispatch_async(dispatch_get_main_queue()) {
                fit(layer, view)
            }
            view
        },
        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
        update = { view ->
            (view.layer.sublayers?.firstOrNull() as? AVPlayerLayer)?.let { fit(it, view) }
        },
        properties = UIKitInteropProperties(isInteractive = true, isNativeAccessibilityEnabled = true),
    )
}

@OptIn(ExperimentalForeignApi::class)
private fun fit(layer: AVPlayerLayer, view: UIView) {
    val width = view.bounds.useContents { size.width }
    val height = view.bounds.useContents { size.height }
    if (width > 2.0 && height > 2.0) {
        layer.frame = view.bounds
        return
    }
    val screen = UIScreen.mainScreen.bounds.useContents { size.width }
    if (screen > 2.0) {
        layer.frame = CGRectMake(0.0, 0.0, screen, screen * 9.0 / 16.0)
    }
}
