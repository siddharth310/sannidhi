package app.sannidhi.ui.v4

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import com.caverock.androidsvg.SVG
import kotlin.math.sin

/** Soft tholu figure. Sways about the feet unless the phone is set to remove animations. */
@Composable
fun SoftTholu(
    assetPath: String,
    modifier: Modifier = Modifier,
    phaseOffset: Float = 0f,
    head: Boolean = false,
    mouse: Boolean = false,
) {
    val context = LocalContext.current
    val picture = remember(assetPath) {
        runCatching {
            context.assets.open(assetPath).use { stream ->
                val svg = SVG.getFromInputStream(stream)
                svg.renderToPicture()
            }
        }.getOrNull()
    }
    val still = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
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
    Canvas(modifier) {
        val turn = ((phase + phaseOffset) % 1f) * Math.PI.toFloat() * 2f
        val wave = if (still) 0f else (1f - kotlin.math.cos(turn))
        val sway = if (still) 0f else if (mouse) -wave else sin(turn) * 1.6f
        val rise = if (still) 0f else wave * (if (mouse) 0.75f else 1f).dpToPx()
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFF4D6), Color.Transparent),
                center = Offset(size.width / 2f, size.height * 0.42f),
                radius = size.minDimension * 0.55f,
            ),
            radius = size.minDimension * 0.55f,
            center = Offset(size.width / 2f, size.height * 0.42f),
        )
        val drawn = picture ?: return@Canvas
        if (drawn.height <= 0) return@Canvas
        val visible = if (head) drawn.height * 0.42f else drawn.height.toFloat()
        val scale = size.height / visible
        val dx = (size.width - drawn.width * scale) / 2f
        drawContext.canvas.nativeCanvas.apply {
            save()
            if (head) {
                translate(dx, rise * -0.5f)
                scale(scale, scale)
                drawPicture(drawn)
            } else {
                translate(size.width / 2f, size.height + rise)
                rotate(sway)
                translate(-size.width / 2f, -size.height)
                translate(dx, 0f)
                scale(scale, scale)
                drawPicture(drawn)
            }
            restore()
        }
    }
}

private fun Float.dpToPx(): Float = this * android.content.res.Resources.getSystem().displayMetrics.density
