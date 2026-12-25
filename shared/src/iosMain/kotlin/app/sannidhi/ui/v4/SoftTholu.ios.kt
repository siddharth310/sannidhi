package app.sannidhi.ui.v4

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import app.sannidhi.platform.animationsRemoved
import app.sannidhi.platform.bundledBytes
import app.sannidhi.platform.decodeImage
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.jetbrains.skia.Data
import org.jetbrains.skia.Surface
import org.jetbrains.skia.svg.SVGDOM
import androidx.compose.ui.graphics.toComposeImageBitmap

@Composable
actual fun SoftTholu(
    assetPath: String,
    modifier: Modifier,
    phaseOffset: Float,
    head: Boolean,
    mouse: Boolean,
) {
    val picture = remember(assetPath) { renderSvg(assetPath) }
    val still = animationsRemoved()
    val transition = rememberInfiniteTransition(label = "tholu")
    val phase = if (still) {
        phaseOffset
    } else {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(if (mouse) 1900 else 3800, easing = LinearEasing), RepeatMode.Restart),
            label = "sway",
        ).value
    }
    val turn = ((phase + phaseOffset) % 1f) * PI.toFloat() * 2f
    val wave = if (still) 0f else (1f - cos(turn))
    val sway = if (still) 0f else if (mouse) -wave else sin(turn) * 1.6f
    Canvas(modifier.graphicsLayer { rotationZ = if (head) 0f else sway }) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFF4D6), Color.Transparent),
                center = Offset(size.width / 2f, size.height * 0.42f),
                radius = size.minDimension * 0.55f,
            ),
            radius = size.minDimension * 0.55f,
            center = Offset(size.width / 2f, size.height * 0.42f),
        )
    }
    val drawn = picture
    if (drawn != null) {
        Image(drawn, contentDescription = null, modifier = modifier)
    }
}

private fun renderSvg(assetPath: String): ImageBitmap? {
    val bytes = bundledBytes(assetPath) ?: return null
    if (!assetPath.endsWith(".svg")) return decodeImage(bytes)
    return runCatching {
        val data = Data.makeFromBytes(bytes)
        val dom = SVGDOM(data)
        val surface = Surface.makeRasterN32Premul(512, 512)
        dom.setContainerSize(512f, 512f)
        dom.render(surface.canvas)
        surface.makeImageSnapshot().toComposeImageBitmap()
    }.getOrNull()
}
