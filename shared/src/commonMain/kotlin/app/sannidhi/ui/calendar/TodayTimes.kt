package app.sannidhi.ui.calendar

import app.sannidhi.ui.common.text

import app.sannidhi.time.*

import app.sannidhi.platform.animationsRemoved
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import app.sannidhi.content.Lang
import app.sannidhi.ui.theme.Gold
import app.sannidhi.ui.theme.Ink
import app.sannidhi.ui.theme.InkSoft
import app.sannidhi.ui.theme.Quiet
import app.sannidhi.ui.theme.QuietRibbon
import app.sannidhi.ui.theme.Surface

@Composable
fun TodayTimesPanel(
    clock: DayClock,
    tomorrow: List<GoodWindow>,
    now: LocalDateTime,
    lang: Lang,
) {
    val nowRead = readNow(clock.good, tomorrow, now)
    val nowLine = when (nowRead?.choice) {
        NowChoice.Now -> text("good_now", showIst(nowRead.time, lang))
        NowChoice.Next -> text("good_next", showIst(nowRead.time, lang))
        NowChoice.Over -> text("good_over", showIst(nowRead.time, lang))
        null -> text("good_over_quiet")
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(nowLine, color = Ink, style = MaterialTheme.typography.labelLarge)
        DayRibbon(
            slices = ribbonSlices(clock),
            nowAt = nowFraction(clock.sunrise, clock.sunset, now),
            sunrise = showIst(clock.sunrise, lang),
            sunset = showIst(clock.sunset, lang),
        )
        Text(text("ribbon_legend"), color = InkSoft, style = MaterialTheme.typography.bodyLarge)
        clock.good.forEach { window ->
            GoodTimeRow(window, lang)
        }
        Box(Modifier.fillMaxWidth().padding(vertical = 4.dp).height(1.dp).background(Gold))
        clock.aside.forEach { window ->
            val range = text("time_range", showIst(window.start, lang), showIst(window.end, lang))
            when (window.kind) {
                AsideKind.Rahu -> KeptAsideRow(text("rahu_kalam", range), text("rahu_note"))
                AsideKind.Varjyam -> KeptAsideRow(text("varjyam_time", range), text("varjyam_note"))
            }
        }
    }
}

@Composable
fun HomeTimesLine(nowLine: String, rahuLine: String?, onFullDay: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Quiet)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text("today"), color = InkSoft, style = MaterialTheme.typography.labelLarge)
        Text(nowLine, color = Ink, style = MaterialTheme.typography.labelLarge)
        if (!rahuLine.isNullOrBlank()) {
            Text(rahuLine, color = Ink, style = MaterialTheme.typography.bodyLarge)
        }
        Text(
            text("full_day"),
            color = Ink,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Surface)
                .clickable(onClick = onFullDay)
                .padding(vertical = 16.dp),
        )
    }
}

@Composable
private fun DayRibbon(
    slices: List<RibbonSlice>,
    nowAt: Float?,
    sunrise: String,
    sunset: String,
) {
    val reduce = animationsRemoved()
    val marker = remember { Animatable(if (reduce || nowAt == null) nowAt ?: 0f else 0f) }
    LaunchedEffect(nowAt) {
        if (nowAt == null) return@LaunchedEffect
        if (reduce) marker.snapTo(nowAt) else marker.animateTo(nowAt, tween(400))
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(12.dp)),
        ) {
            drawRoundRect(Surface, cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()))
            drawRoundRect(
                Ink.copy(alpha = 0.15f),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                style = Stroke(width = 1.dp.toPx()),
            )
            slices.forEach { slice ->
                val left = size.width * slice.start
                val width = size.width * (slice.end - slice.start)
                if (width <= 0f) return@forEach
                if (slice.good) {
                    drawRect(Gold.copy(alpha = 0.22f), Offset(left, 0f), Size(width, size.height))
                    drawRect(Gold, Offset(left, 0f), Size(width, 2.dp.toPx()))
                } else {
                    drawRect(QuietRibbon, Offset(left, 0f), Size(width, size.height))
                    drawLine(
                        Ink.copy(alpha = 0.25f),
                        Offset(left, 0f),
                        Offset(left + width, size.height),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
                    )
                }
            }
            if (nowAt != null) {
                val x = size.width * marker.value
                drawLine(Ink, Offset(x, 0f), Offset(x, size.height), strokeWidth = 2.dp.toPx())
                drawCircle(Ink, radius = 4.dp.toPx(), center = Offset(x, 6.dp.toPx()))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(sunrise, color = InkSoft, style = MaterialTheme.typography.labelLarge)
            Text(text("ribbon_noon"), color = InkSoft, style = MaterialTheme.typography.labelLarge)
            Text(sunset, color = InkSoft, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun GoodTimeRow(window: GoodWindow, lang: Lang) {
    val (name, why) = when (window.kind) {
        GoodKind.Early -> "name_brahma" to "why_brahma"
        GoodKind.Begin -> "name_abhijit" to "why_abhijit"
        GoodKind.Today -> "name_amrita" to "why_amrita"
        GoodKind.Lamp -> "name_sandhya" to "why_sandhya"
    }
    val range = text("time_range", showIst(window.start, lang), showIst(window.end, lang))
    Column {
        Text(text(name) + " · " + range, color = Ink, style = MaterialTheme.typography.bodyLarge)
        Text(text(why), color = InkSoft, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun KeptAsideRow(title: String, note: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Quiet)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(title, color = Ink, style = MaterialTheme.typography.labelLarge)
        Text(note, color = InkSoft, style = MaterialTheme.typography.bodyLarge)
    }
}
