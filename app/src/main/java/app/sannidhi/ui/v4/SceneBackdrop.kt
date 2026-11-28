package app.sannidhi.ui.v4

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import app.sannidhi.ui.theme.Gold
import app.sannidhi.ui.theme.Hill1
import app.sannidhi.ui.theme.Hill2
import app.sannidhi.ui.theme.Hill3

/** Soft hills, water, or a sunrise behind a card. The scene name comes from content. */
@Composable
fun SceneBackdrop(scene: String, top: Color, bottom: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawRect(Brush.verticalGradient(listOf(top, lerp(top, bottom, 0.55f), bottom)))
        val water = scene.contains("river") || scene.contains("yamuna") || scene.contains("lotus") || scene.contains("pond")
        val sun = scene.contains("sunrise") || scene.contains("mountain")
        val peak = scene.contains("kailasa") || scene.contains("seven") || scene.contains("mountain")
        if (sun) {
            drawCircle(
                color = Color(0xFFFFF4D6),
                radius = size.minDimension * 0.16f,
                center = Offset(size.width * 0.74f, size.height * 0.28f),
            )
        }
        hill(lerp(Hill1, bottom, 0.25f), if (peak) 0.58f else 0.64f, if (peak) 0.16f else 0.09f)
        hill(lerp(Hill2, bottom, 0.35f), 0.74f, 0.07f)
        hill(lerp(Hill3, bottom, 0.2f), 0.86f, 0.04f)
        if (water) {
            drawOval(
                color = lerp(top, Color.White, 0.45f).copy(alpha = 0.85f),
                topLeft = Offset(size.width * 0.18f, size.height * 0.72f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.64f, size.height * 0.1f),
            )
        }
        if (scene.contains("lamp")) {
            listOf(0.22f to 0.7f, 0.5f to 0.64f, 0.78f to 0.7f).forEach { (x, y) ->
                drawCircle(Gold, radius = size.minDimension * 0.025f, center = Offset(size.width * x, size.height * y))
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.hill(color: Color, base: Float, lift: Float) {
    val path = Path().apply {
        moveTo(0f, size.height)
        lineTo(0f, size.height * base)
        quadraticTo(size.width * 0.28f, size.height * (base - lift), size.width * 0.52f, size.height * base)
        quadraticTo(size.width * 0.78f, size.height * (base + lift * 0.35f), size.width, size.height * (base - lift * 0.25f))
        lineTo(size.width, size.height)
        close()
    }
    drawPath(path, color)
}
