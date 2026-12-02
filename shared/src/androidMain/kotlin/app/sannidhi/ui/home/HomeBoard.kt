package app.sannidhi.ui.home

import android.provider.Settings
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import app.sannidhi.ui.theme.CormorantFamily
import app.sannidhi.ui.theme.InterFamily
import app.sannidhi.ui.theme.NotoSerifDevanagariFamily
import app.sannidhi.ui.theme.NotoSerifTeluguFamily
private val Base = Color(0xFFEBDCC3)
private val Surface = Color(0xFFFFF9EF)
private val Ink = Color(0xFF26170F)
private val Muted = Color(0xFF5A4636)
private val Hair = Color(0xFFD9C6A6)
private val Gold = Color(0xFFC9993A)
private val Maroon = Color(0xFF7B1F2B)
private val Deep = Color(0xFF5A1520)
private val Green = Color(0xFF2F6A48)
private val Cream = Color(0xFFFFF6EA)
private val Sage = Color(0xFF8FB58A)
private val Pink = Color(0xFFB8476A)
private val Teal = Color(0xFF2F6E74)
private val TintPuja = Color(0xFFF6D9CF)
private val TintCal = Color(0xFFF1E0BE)
private val TintSank = Color(0xFFD6E8CF)
private val TintStory = Color(0xFFD9DEF0)
private val TintFam = Color(0xFFF5D3DD)
private val TintShloka = Color(0xFFF8E6B5)
private val TintFind = Color(0xFFE4E9EF)
private val Flame = Color(0xFFFFD27A)
private val Bowl = Color(0xFFE3B25A)
private val ScreenEdge = Color(0xFF8A5A12)
private val Puppet = Color(0xFF3B2415)
private val FamilyInk = Color(0xFF4A2330)
private val Track = Color(0xFFE6D3AE)
private val Good = Color(0xFF5E9A6B)
private val Cell = Color(0xFFE6DCCB)
private val FindInk = Color(0xFF4A5E74)

@Composable
fun HomeBoard(
    lang: String,
    hello: String,
    name: String,
    dateLine: String,
    showHero: Boolean,
    eyebrow: String,
    heroTitle: String,
    heroDate: String,
    heroAction: String,
    lampLabel: String,
    section: String,
    pujaTitle: String,
    pujaSub: String,
    calTitle: String,
    calSub: String,
    goodSpan: String,
    sankTitle: String,
    sankSub: String,
    sankLive: String,
    sankCount: String,
    badges: List<String>,
    kathaTitle: String,
    kathaSub: String,
    kathaLive: String,
    shlokaTitle: String,
    shlokaSub: String,
    familyTitle: String,
    familySub: String,
    familyLive: String,
    buyTitle: String,
    buySub: String,
    showShop: Boolean,
    shopTitle: String,
    shopSub: String,
    sadhanaTitle: String,
    sadhanaSub: String,
    debugChip: String,
    onProfile: () -> Unit,
    onHero: () -> Unit,
    onPuja: () -> Unit,
    onCalendar: () -> Unit,
    onSankalpam: () -> Unit,
    onStories: () -> Unit,
    onShloka: () -> Unit,
    onFamily: () -> Unit,
    onGoodDay: () -> Unit,
    onShopping: () -> Unit,
    onSadhana: () -> Unit,
) {
    val running = motionRunning()
    val flick = loop(1800, running)
    val glow = loop(3600, running)
    val garland = loop(3200, running)
    val steps = loop(4500, running)
    val marker = loop(4000, running)
    val sun = loop(3000, running)
    val arc = loop(6000, running)
    val beads = loop(6000, running)
    val moon = loop(6000, running)
    val ripple = loop(3600, running)
    val kolam = loop(40000, running)
    val sway = loop(4500, running)
    val twinkle = loop(3200, running)
    val ticks = loop(5000, running)
    val dots = loop(6000, running)
    val serif = homeSerif(lang)
    val measurer = rememberTextMeasurer()
    Box(Modifier.fillMaxSize().background(Base)) {
        HomeCreeper(Modifier.fillMaxSize())
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 40.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(hello, color = Ink, style = serif.copy(fontSize = 28.sp, lineHeight = 28.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (dateLine.isNotBlank()) {
                        Text(dateLine, color = Muted, style = sans(13, FontWeight.Medium), modifier = Modifier.padding(top = 3.dp))
                    }
                }
                Box(
                    Modifier
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Surface)
                        .border(1.dp, Hair, RoundedCornerShape(999.dp))
                        .clickable(onClick = onProfile)
                        .padding(horizontal = 16.dp)
                        .semantics { role = Role.Button },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(name, color = Ink, style = sans(14, FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (debugChip.isNotBlank()) {
                Text(
                    debugChip,
                    color = Maroon,
                    style = sans(13, FontWeight.Medium),
                    modifier = Modifier
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Surface)
                        .border(1.dp, Gold, RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
            if (showHero) {
                HeroCard(
                    eyebrow, heroTitle, heroDate, heroAction, lampLabel, serif, flick, glow, steps, onHero,
                )
            }
            Text(
                section,
                color = Ink,
                style = serif.copy(fontSize = 20.sp, lineHeight = 22.sp),
                modifier = Modifier.padding(start = 2.dp, top = 16.dp, bottom = 8.dp),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ModuleCard(
                    TintPuja, pujaTitle, pujaSub, "", serif, onPuja, Modifier.weight(1f),
                ) { PujaScene(flick, glow, garland) }
                ModuleCard(
                    TintCal, calTitle, calSub, "", serif, onCalendar, Modifier.weight(1f),
                ) { CalendarScene(measurer, goodSpan, marker, sun) }
            }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ModuleCard(
                    TintSank, sankTitle, sankSub, sankLive, serif, onSankalpam, Modifier.weight(1f), badges,
                ) { SankScene(measurer, sankCount, arc, beads) }
                ModuleCard(
                    TintStory, kathaTitle, kathaSub, kathaLive, serif, onStories, Modifier.weight(1f),
                ) { KathaScene(moon) }
            }
            HomeRow(TintShloka, shlokaTitle, shlokaSub, "", serif, onShloka) { ShlokaScene(ripple, kolam) }
            HomeRow(TintFam, familyTitle, familySub, familyLive, serif, onFamily, sceneWash = Brush.radialGradient(listOf(Color(0xFFFBE3D0), Color(0xFFF5C9B8)))) {
                FamilyScene(sway)
            }
            HomeRow(Surface, buyTitle, buySub, "", serif, onGoodDay, sceneColor = TintFind) { FindScene(twinkle) }
            if (showShop) {
                HomeRow(Surface, shopTitle, shopSub, "", serif, onShopping, sceneColor = TintShloka) { ShopScene(ticks) }
            }
            SadhanaBar(sadhanaTitle, sadhanaSub, serif, dots, onSadhana)
        }
    }
}

@Composable
private fun HeroCard(
    eyebrow: String,
    title: String,
    date: String,
    action: String,
    lampLabel: String,
    serif: TextStyle,
    flick: Float,
    glow: Float,
    steps: Float,
    onClick: () -> Unit,
) {
    val spoken = listOf(lampLabel, eyebrow, title, date, action).filter { it.isNotBlank() }.joinToString(". ")
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 104.dp)
            .cardPress(onClick, spoken)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF8E2B38), Maroon, Deep)))
            .padding(start = 16.dp, top = 14.dp, end = 14.dp, bottom = 14.dp),
    ) {
        Canvas(Modifier.align(Alignment.BottomEnd).size(84.dp).graphicsLayer { alpha = 0.16f; translationX = 48f; translationY = 48f }.clearAndSetSemantics { }) {
            scene(40f, 40f) { lotus(Color.White) }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Canvas(
                Modifier.size(64.dp).clearAndSetSemantics { },
            ) {
                scene(64f, 64f) { lamp(flick, glow, steps, large = false) }
            }
            Column(Modifier.weight(1f)) {
                if (eyebrow.isNotBlank()) Text(eyebrow, color = Cream.copy(alpha = 0.9f), style = sans(12, FontWeight.SemiBold))
                Text(title, color = Cream, style = serif.copy(fontSize = 22.sp, lineHeight = 24.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (date.isNotBlank()) Text(date, color = Cream.copy(alpha = 0.92f), style = sans(13, FontWeight.Medium), modifier = Modifier.padding(top = 4.dp))
                if (action.isNotBlank()) {
                    Text(
                        action,
                        color = Cream,
                        style = sans(13, FontWeight.SemiBold),
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Cream.copy(alpha = 0.18f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ModuleCard(
    tint: Color,
    title: String,
    subtitle: String,
    live: String,
    serif: TextStyle,
    onClick: () -> Unit,
    modifier: Modifier,
    badges: List<String> = emptyList(),
    scene: @Composable () -> Unit,
) {
    val spoken = listOf(title, subtitle, live).filter { it.isNotBlank() }.joinToString(". ")
    Column(
        modifier
            .heightIn(min = 168.dp)
            .cardPress(onClick, spoken)
            .clip(RoundedCornerShape(20.dp))
            .background(tint)
            .border(1.dp, Ink.copy(alpha = 0.07f), RoundedCornerShape(20.dp))
            .padding(start = 12.dp, top = 12.dp, end = 12.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(title, color = Ink, style = serif.copy(fontSize = 20.sp, lineHeight = 22.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = Muted, style = sans(13, FontWeight.Medium), modifier = Modifier.padding(top = 3.dp), maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (live.isNotBlank()) {
                Text(live, color = Ink, style = sans(13, FontWeight.SemiBold), modifier = Modifier.padding(top = 5.dp), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (badges.isNotEmpty()) {
                Row(Modifier.padding(top = 5.dp)) {
                    badges.forEachIndexed { index, label ->
                        val color = listOf(Green, Pink, Gold, Teal)[index % 4]
                        Box(
                            Modifier
                                .padding(start = if (index == 0) 0.dp else (-5).dp)
                                .size(20.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(color)
                                .border(1.5.dp, Surface, RoundedCornerShape(999.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(label, color = Cream, style = sans(10, FontWeight.Bold), maxLines = 1)
                        }
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(64.dp).padding(top = 6.dp).clearAndSetSemantics { }) { scene() }
    }
}

@Composable
private fun HomeRow(
    tint: Color,
    title: String,
    subtitle: String,
    live: String,
    serif: TextStyle,
    onClick: () -> Unit,
    sceneColor: Color = Color.Transparent,
    sceneWash: Brush? = null,
    scene: @Composable () -> Unit,
) {
    val spoken = listOf(title, subtitle, live).filter { it.isNotBlank() }.joinToString(". ")
    Row(
        Modifier
            .padding(top = 10.dp)
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .cardPress(onClick, spoken)
            .clip(RoundedCornerShape(20.dp))
            .background(tint)
            .border(1.dp, Ink.copy(alpha = 0.07f), RoundedCornerShape(20.dp))
            .padding(start = 8.dp, top = 8.dp, end = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier
                .size(width = 84.dp, height = 58.dp)
                .clip(RoundedCornerShape(14.dp))
                .then(if (sceneWash != null) Modifier.background(sceneWash) else Modifier.background(sceneColor))
                .clearAndSetSemantics { },
        ) { scene() }
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, style = serif.copy(fontSize = 18.sp, lineHeight = 20.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = Muted, style = sans(13, FontWeight.Medium), modifier = Modifier.padding(top = 2.dp), maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (live.isNotBlank()) {
                Text(live, color = Ink, style = sans(13, FontWeight.SemiBold), modifier = Modifier.padding(top = 4.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Text("›", color = Maroon, style = serif.copy(fontSize = 20.sp))
    }
}

@Composable
private fun SadhanaBar(title: String, subtitle: String, serif: TextStyle, dots: Float, onClick: () -> Unit) {
    val spoken = listOf(title, subtitle).filter { it.isNotBlank() }.joinToString(". ")
    Row(
        Modifier
            .padding(top = 12.dp)
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .cardPress(onClick, spoken)
            .clip(RoundedCornerShape(20.dp))
            .background(TintSank)
            .border(1.dp, Ink.copy(alpha = 0.07f), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, style = serif.copy(fontSize = 18.sp, lineHeight = 20.sp))
            Text(subtitle, color = Muted, style = sans(13, FontWeight.Medium))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(5) { index ->
                val shift = index * 0.2f
                val t = ((dots - shift) + 1f) % 1f
                val alpha = if (dots < 0f) 0.22f else if (t < 0.08f) 0.22f else 1f
                Box(Modifier.size(10.dp).clip(RoundedCornerShape(999.dp)).background(Green.copy(alpha = alpha)))
            }
        }
    }
}

@Composable
private fun PujaScene(flick: Float, glow: Float, garland: Float) {
    Canvas(Modifier.fillMaxSize()) {
        scene(150f, 64f) {
            clipRect(0f, 0f, 150f, 14f) {
                val shift = if (garland < 0f) 0f else garland * 14f
                var x = -shift
                while (x < 164f) {
                    drawCircle(Color(0xFFE0A03A), 4.6f, Offset(x + 7f, 7f))
                    drawCircle(Color(0xFFB8601E), 1.6f, Offset(x + 7f, 7f))
                    x += 14f
                }
            }
            val stem = Path().apply {
                moveTo(0f, 8f)
                quadraticTo(75f, 2f, 150f, 8f)
            }
            drawPath(stem, Green.copy(alpha = 0.7f), style = Stroke(1.4f, cap = StrokeCap.Round))
            leafAt(20f, 14f, -30f)
            leafAt(60f, 13f, 20f)
            leafAt(100f, 13f, -20f)
            leafAt(136f, 14f, 25f)
            lamp(flick, glow, 0f, large = true)
            translate(16f, 44f) { scale(14f / 40f, 14f / 40f, Offset.Zero) { lotus(Pink) } }
            translate(120f, 44f) { scale(14f / 40f, 14f / 40f, Offset.Zero) { lotus(Pink) } }
            translate(34f, 46f) { scale(14f / 40f, 14f / 40f, Offset.Zero) { leaf(Green) } }
            translate(116f, 46f) { scale(-14f / 40f, 14f / 40f, Offset(20f, 20f)) { leaf(Green) } }
        }
    }
}

@Composable
private fun CalendarScene(
    measurer: androidx.compose.ui.text.TextMeasurer,
    label: String,
    marker: Float,
    sun: Float,
) {
    Canvas(Modifier.fillMaxSize()) {
        val sx = size.width / 150f
        val sy = size.height / 64f
        scale(sx, sy, Offset.Zero) {
            drawRoundRect(Track, Offset(6f, 28f), Size(138f, 8f), androidx.compose.ui.geometry.CornerRadius(4f, 4f))
            drawRoundRect(Good, Offset(30f, 28f), Size(46f, 8f), androidx.compose.ui.geometry.CornerRadius(4f, 4f))
            val slide = yoyo(marker) * 38f
            drawRoundRect(Ink, Offset(34f + slide, 20f), Size(3f, 24f), androidx.compose.ui.geometry.CornerRadius(1.5f, 1.5f))
            listOf(20f, 44f, 68f, 92f, 116f).forEach { x ->
                drawCircle(Color(0xFFB8A07A), 2f, Offset(x, 50f))
            }
            drawCircle(Gold.copy(alpha = 0.5f + 0.5f * yoyo(sun)), 6f, Offset(128f, 12f))
        }
        if (label.isNotBlank()) {
            val layout = measurer.measure(label, style = sans(10, FontWeight.SemiBold).copy(color = Muted))
            drawText(layout, topLeft = Offset(6f * sx, 4f * sy))
        }
    }
}

@Composable
private fun SankScene(
    measurer: androidx.compose.ui.text.TextMeasurer,
    count: String,
    arc: Float,
    beads: Float,
) {
    Canvas(Modifier.fillMaxSize()) {
        scene(150f, 64f) {
            drawCircle(Color(0xFFCFE0C6), 22f, Offset(75f, 32f), style = Stroke(5f))
            val sweep = arcSweep(arc)
            drawArc(
                Green,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(53f, 10f),
                size = Size(44f, 44f),
                style = Stroke(5f, cap = StrokeCap.Round),
            )
            val beadAlpha = 0.35f + 0.65f * beadPulse(beads)
            listOf(Offset(75f, 10f), Offset(93f, 16f), Offset(97f, 32f), Offset(90f, 48f), Offset(75f, 54f), Offset(57f, 48f)).forEach { at ->
                drawCircle(Green.copy(alpha = beadAlpha), 2.2f, at)
            }
        }
        if (count.isNotBlank()) {
            val layout = measurer.measure(count, style = sans(13, FontWeight.Bold).copy(color = Ink))
            drawText(layout, topLeft = Offset((size.width - layout.size.width) / 2f, (size.height - layout.size.height) / 2f))
        }
    }
}

@Composable
private fun KathaScene(moon: Float) {
    Canvas(Modifier.fillMaxSize()) {
        scene(150f, 64f) {
            drawRoundRect(
                Brush.radialGradient(listOf(Color(0xFFFFE7B0), Color(0xFFE9B96A)), center = Offset(75f, 28f), radius = 50f),
                topLeft = Offset(34f, 4f),
                size = Size(82f, 56f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f),
            )
            drawRoundRect(
                ScreenEdge,
                topLeft = Offset(34f, 4f),
                size = Size(82f, 56f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f),
                style = Stroke(2f),
            )
            val bob = 3f + yoyo(moon) * -5f
            val moonAlpha = 0.7f + 0.3f * yoyo(moon)
            translate(0f, bob) {
                val crescent = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(108f, 14f, 122f, 28f))
                }
                drawPath(crescent, Cream.copy(alpha = moonAlpha))
                drawCircle(Color(0xFFE9B96A), 5.5f, Offset(116f, 22f))
            }
            drawOval(Puppet, Offset(59f, 27f), Size(26f, 30f))
            drawCircle(Puppet, 10f, Offset(72f, 24f))
            val crown = Path().apply {
                moveTo(64f, 20f)
                lineTo(66f, 10f)
                lineTo(70f, 16f)
                lineTo(72f, 8f)
                lineTo(74f, 16f)
                lineTo(78f, 10f)
                lineTo(80f, 20f)
                close()
            }
            drawPath(crown, Puppet)
            drawCircle(Cream.copy(alpha = 0.55f), 15f, Offset(72f, 24f), style = Stroke(1.2f))
            drawRoundRect(Puppet, Offset(62f, 54f), Size(20f, 4f), androidx.compose.ui.geometry.CornerRadius(2f, 2f))
        }
    }
}

@Composable
private fun ShlokaScene(ripple: Float, kolam: Float) {
    Canvas(Modifier.fillMaxSize()) {
        scene(84f, 58f) {
            val origin = Offset(42f, 29f)
            repeat(3) { index ->
                if (ripple < 0f) return@repeat
                val local = ((ripple - index * (1.2f / 3.6f)) + 1f) % 1f
                val grown = local
                val radius = 14f * (0.4f + 1.2f * grown)
                val alpha = 0.7f * (1f - grown)
                drawCircle(Gold.copy(alpha = alpha), radius, origin, style = Stroke(1.4f))
            }
            rotate(if (kolam < 0f) 0f else kolam * 360f, origin) {
                listOf(
                    Offset(42f, 6f), Offset(58f, 10f), Offset(68f, 25f), Offset(66f, 42f), Offset(52f, 54f),
                    Offset(32f, 54f), Offset(16f, 42f), Offset(14f, 25f), Offset(26f, 10f),
                ).forEach { drawCircle(Gold, 1.4f, it) }
            }
            translate(26f, 13f) { scale(32f / 40f, 32f / 40f, Offset.Zero) { lotus(ScreenEdge) } }
        }
    }
}

@Composable
private fun FamilyScene(sway: Float) {
    Canvas(Modifier.fillMaxSize()) {
        scene(84f, 58f) {
            figure(24f, 18f, 6f, 10f, swayAngle(sway, 0f), bun = true)
            figure(45f, 15f, 6.5f, 0f, swayAngle(sway, 0.5f / 4.5f), bun = false)
            figure(66f, 27f, 5f, 0f, swayAngle(sway, 1f / 4.5f), bun = false, child = true)
        }
    }
}

@Composable
private fun FindScene(twinkle: Float) {
    Canvas(Modifier.fillMaxSize()) {
        scene(84f, 58f) {
            translate(2f, 2f) { scale(14f / 40f, 14f / 40f, Offset.Zero) { lotus(Pink) } }
            translate(68f, 2f) { scale(14f / 40f, 14f / 40f, Offset.Zero) { marigold(Color(0xFFE0A03A)) } }
            translate(2f, 42f) { scale(14f / 40f, 14f / 40f, Offset.Zero) { leaf(Green) } }
            translate(68f, 42f) { scale(14f / 40f, 14f / 40f, Offset.Zero) { lotus(Pink) } }
            drawRoundRect(Surface, Offset(24f, 12f), Size(36f, 32f), androidx.compose.ui.geometry.CornerRadius(6f, 6f))
            drawRoundRect(FindInk, Offset(24f, 12f), Size(36f, 32f), androidx.compose.ui.geometry.CornerRadius(6f, 6f), style = Stroke(1.4f))
            drawRoundRect(FindInk, Offset(24f, 12f), Size(36f, 8f), androidx.compose.ui.geometry.CornerRadius(6f, 6f))
            drawRoundRect(Cell, Offset(30f, 25f), Size(7f, 5f), androidx.compose.ui.geometry.CornerRadius(1.5f, 1.5f))
            drawRoundRect(Cell, Offset(40f, 25f), Size(7f, 5f), androidx.compose.ui.geometry.CornerRadius(1.5f, 1.5f))
            val spin = yoyo(twinkle) * 8f
            val grow = 1f + 0.15f * yoyo(twinkle)
            rotate(spin, Offset(53.5f, 27.5f)) {
                scale(grow, grow, Offset(53.5f, 27.5f)) {
                    drawRoundRect(Gold, Offset(50f, 25f), Size(7f, 5f), androidx.compose.ui.geometry.CornerRadius(1.5f, 1.5f))
                }
            }
            drawRoundRect(Cell, Offset(30f, 34f), Size(7f, 5f), androidx.compose.ui.geometry.CornerRadius(1.5f, 1.5f))
        }
    }
}

@Composable
private fun ShopScene(ticks: Float) {
    Canvas(Modifier.fillMaxSize()) {
        scene(84f, 58f) {
            translate(-4f, -4f) { scale(16f / 40f, 16f / 40f, Offset.Zero) { marigold(Color(0xFFE0A03A)) } }
            translate(-2f, 40f) { scale(14f / 40f, 14f / 40f, Offset.Zero) { leaf(Green) } }
            translate(68f, 44f) { scale(14f / 40f, 14f / 40f, Offset.Zero) { marigold(Color(0xFFE0A03A)) } }
            listOf(16f to 30f, 27f to 26f, 38f to 22f).forEach { (y, w) ->
                drawLine(ScreenEdge, Offset(18f, y), Offset(18f + w, y), strokeWidth = 1.6f, cap = StrokeCap.Round)
            }
            listOf(0f, 0.8f / 5f, 1.6f / 5f).forEachIndexed { index, delay ->
                val alpha = tickAlpha(ticks, delay)
                val y = listOf(16f, 27f, 38f)[index]
                val tick = Path().apply {
                    moveTo(56f, y)
                    lineTo(59f, y + 3f)
                    lineTo(65f, y - 3f)
                }
                drawPath(tick, Green.copy(alpha = alpha), style = Stroke(2f, cap = StrokeCap.Round))
            }
        }
    }
}

@Composable
internal fun HomeCreeper(modifier: Modifier) {
    Canvas(modifier.clearAndSetSemantics { }) {
        val sx = size.width / 390f
        val sy = size.height / 844f
        val s = maxOf(sx, sy)
        val ox = (size.width - 390f * s) / 2f
        val oy = (size.height - 844f * s) / 2f
        translate(ox, oy) {
            scale(s, s, Offset.Zero) {
                drawPath(mainVine(), Cream.copy(alpha = 0.85f), style = Stroke(4f, cap = StrokeCap.Round))
                drawPath(sideVine(), Cream.copy(alpha = 0.7f), style = Stroke(3f, cap = StrokeCap.Round))
                listOf(
                    Triple(128f, 78f, -30f), Triple(254f, 60f, 20f), Triple(318f, 150f, -20f),
                    Triple(300f, 270f, 35f), Triple(170f, 318f, -15f), Triple(96f, 430f, 40f),
                    Triple(282f, 500f, -35f), Triple(140f, 640f, 25f), Triple(330f, 740f, -25f),
                ).forEach { (x, y, deg) ->
                    rotate(deg, Offset(x, y)) {
                        drawOval(Sage.copy(alpha = 0.85f), Offset(x - 16f, y - 7f), Size(32f, 14f))
                    }
                }
                listOf(
                    Triple(40f, 120f, Pink) to 6f, Triple(210f, 40f, Gold) to 5f, Triple(370f, 110f, Teal) to 6f,
                    Triple(90f, 200f, Maroon) to 5f, Triple(240f, 200f, Gold) to 6f, Triple(360f, 330f, Pink) to 5f,
                    Triple(30f, 380f, Teal) to 6f, Triple(200f, 400f, Green) to 5f, Triple(250f, 440f, Maroon) to 6f,
                    Triple(60f, 560f, Gold) to 5f, Triple(170f, 580f, Pink) to 6f, Triple(330f, 600f, Teal) to 5f,
                    Triple(120f, 730f, Gold) to 6f, Triple(260f, 770f, Green) to 5f,
                ).forEach { (spot, radius) ->
                    drawCircle(spot.third, radius, Offset(spot.first, spot.second))
                }
                listOf(Offset(170f, 70f), Offset(250f, 320f), Offset(200f, 470f)).forEach { at ->
                    val loop = Path().apply {
                        moveTo(at.x, at.y)
                        quadraticTo(at.x + 14f, at.y - 14f, at.x + 26f, at.y)
                        quadraticTo(at.x + 14f, at.y + 14f, at.x, at.y)
                    }
                    drawPath(loop, Cream.copy(alpha = 0.8f), style = Stroke(2.5f, cap = StrokeCap.Round))
                }
            }
        }
    }
}

private fun mainVine(): Path = Path().apply {
    moveTo(-10f, 60f)
    cubicTo(60f, 20f, 110f, 110f, 170f, 70f)
    cubicTo(230f, 30f, 280f, 20f, 330f, 90f)
    cubicTo(380f, 160f, 420f, 160f, 400f, 230f)
    cubicTo(360f, 300f, 300f, 270f, 250f, 320f)
    cubicTo(200f, 370f, 120f, 360f, 90f, 420f)
    cubicTo(60f, 480f, 140f, 500f, 200f, 470f)
    cubicTo(260f, 440f, 330f, 440f, 340f, 520f)
    cubicTo(350f, 600f, 260f, 630f, 220f, 680f)
    cubicTo(180f, 730f, 110f, 760f, 150f, 800f)
    cubicTo(190f, 840f, 260f, 860f, 410f, 820f)
}

private fun sideVine(): Path = Path().apply {
    moveTo(400f, 40f)
    cubicTo(330f, 80f, 300f, 140f, 260f, 150f)
    cubicTo(220f, 160f, 190f, 210f, 200f, 280f)
    cubicTo(210f, 350f, 150f, 330f, 60f, 300f)
}

private fun DrawScope.scene(vw: Float, vh: Float, block: DrawScope.() -> Unit) {
    scale(size.width / vw, size.height / vh, Offset.Zero, block)
}

private fun DrawScope.lamp(flick: Float, glow: Float, steps: Float, large: Boolean) {
    if (large) {
        val pulse = yoyo(glow)
        val glowAlpha = 0.35f + 0.45f * pulse
        val glowScale = 0.95f + 0.13f * pulse
        scale(glowScale, glowScale, Offset(75f, 36f)) {
            drawCircle(Flame.copy(alpha = glowAlpha), 22f, Offset(75f, 36f))
        }
        val flameScaleX = 1f + 0.08f * yoyo(flick)
        val flameScaleY = 1f - 0.06f * yoyo(flick)
        scale(flameScaleX, flameScaleY, Offset(75f, 38f)) {
            val flame = Path().apply {
                moveTo(75f, 22f)
                cubicTo(79f, 29f, 81f, 33f, 75f, 38f)
                cubicTo(69f, 33f, 71f, 29f, 75f, 22f)
                close()
            }
            drawPath(flame, Color(0xFFE0A03A))
        }
        val bowl = Path().apply {
            moveTo(60f, 40f)
            lineTo(90f, 40f)
            cubicTo(90f, 52f, 84f, 56f, 75f, 56f)
            cubicTo(66f, 56f, 60f, 52f, 60f, 40f)
            close()
        }
        drawPath(bowl, Gold)
        drawPath(bowl, Maroon, style = Stroke(1.6f))
        return
    }
    val pulse = yoyo(glow)
    val glowAlpha = 0.35f + 0.45f * pulse
    val glowScale = 0.95f + 0.13f * pulse
    scale(glowScale, glowScale, Offset(32f, 32f)) {
        drawCircle(Flame.copy(alpha = glowAlpha), 30f, Offset(32f, 32f))
    }
    val flameScaleX = 1f + 0.08f * yoyo(flick)
    val flameScaleY = 1f - 0.06f * yoyo(flick)
    scale(flameScaleX, flameScaleY, Offset(32f, 24f)) {
        val flame = Path().apply {
            moveTo(32f, 6f)
            cubicTo(36f, 14f, 38f, 18f, 32f, 24f)
            cubicTo(26f, 18f, 28f, 14f, 32f, 6f)
            close()
        }
        drawPath(flame, Flame)
    }
    val bowl = Path().apply {
        moveTo(18f, 30f)
        lineTo(46f, 30f)
        cubicTo(46f, 44f, 40f, 50f, 32f, 50f)
        cubicTo(24f, 50f, 18f, 44f, 18f, 30f)
        close()
    }
    drawPath(bowl, Bowl)
    drawPath(bowl, Cream, style = Stroke(1.4f))
    drawRoundRect(Cream, Offset(27f, 50f), Size(10f, 4f), androidx.compose.ui.geometry.CornerRadius(2f, 2f))
    listOf(10f to 0f, 32f to 1.5f / 4.5f, 54f to 3f / 4.5f).forEach { (x, delay) ->
        val alpha = stepAlpha(steps, delay)
        drawCircle(Cream.copy(alpha = alpha), 2.4f, Offset(x, if (x == 32f) 60f else 58f))
    }
}

private fun DrawScope.lotus(color: Color) {
    val petal = Path().apply {
        moveTo(20f, 4f)
        cubicTo(24f, 12f, 30f, 14f, 34f, 20f)
        cubicTo(30f, 26f, 24f, 28f, 20f, 36f)
        cubicTo(16f, 28f, 10f, 26f, 6f, 20f)
        cubicTo(10f, 14f, 16f, 12f, 20f, 4f)
        close()
    }
    drawPath(petal, color)
    drawCircle(Gold, 3f, Offset(20f, 20f))
}

private fun DrawScope.leaf(color: Color) {
    val shape = Path().apply {
        moveTo(6f, 34f)
        cubicTo(10f, 14f, 24f, 6f, 34f, 6f)
        cubicTo(34f, 18f, 26f, 32f, 6f, 34f)
        close()
    }
    drawPath(shape, color)
    val vein = Path().apply {
        moveTo(8f, 32f)
        cubicTo(16f, 24f, 22f, 18f, 30f, 10f)
    }
    drawPath(vein, Cream.copy(alpha = 0.7f), style = Stroke(1.4f))
}

private fun DrawScope.marigold(color: Color) {
    listOf(Offset(20f, 9f), Offset(31f, 20f), Offset(20f, 31f), Offset(9f, 20f)).forEach { drawCircle(color, 6f, it) }
    listOf(Offset(27f, 13f), Offset(27f, 27f), Offset(13f, 27f), Offset(13f, 13f)).forEach { drawCircle(color, 5f, it) }
    drawCircle(Gold, 4f, Offset(20f, 20f))
}

private fun DrawScope.leafAt(x: Float, y: Float, degrees: Float) {
    rotate(degrees, Offset(x, y)) {
        drawOval(Sage, Offset(x - 5f, y - 2.2f), Size(10f, 4.4f))
    }
}

private fun DrawScope.figure(x: Float, headY: Float, headR: Float, bunY: Float, degrees: Float, bun: Boolean, child: Boolean = false) {
    val base = if (child) 56f else 56f
    rotate(degrees, Offset(x, base)) {
        if (bun) drawCircle(FamilyInk, 2.6f, Offset(x, bunY))
        drawCircle(FamilyInk, headR, Offset(x, headY))
        val body = Path().apply {
            val top = if (child) headY + 9f else headY + 9f
            val half = if (child) 7f else 11f
            moveTo(x - half, 56f)
            quadraticTo(x - half + 2f, top + 4f, x, top)
            quadraticTo(x + half - 2f, top + 4f, x + half, 56f)
            close()
        }
        drawPath(body, FamilyInk)
    }
}

@Composable
private fun Modifier.cardPress(onClick: () -> Unit, spoken: String): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, tween(120), label = "press")
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .semantics(mergeDescendants = true) {
            role = Role.Button
            contentDescription = spoken
        }
        .clickable(interactionSource = interaction, indication = null, onClick = onClick)
}

@Composable
private fun motionRunning(): Boolean {
    val owner = LocalLifecycleOwner.current
    var resumed by remember { mutableStateOf(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> resumed = true
                Lifecycle.Event.ON_PAUSE -> resumed = false
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    val context = LocalContext.current
    val reduced = Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    return resumed && !reduced
}

@Composable
private fun loop(periodMs: Int, running: Boolean): Float {
    val transition = rememberInfiniteTransition(label = "home-$periodMs")
    val value by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(periodMs, easing = LinearEasing)),
        label = "phase-$periodMs",
    )
    return if (running) value else -1f
}

private fun yoyo(phase: Float): Float {
    if (phase < 0f) return 0f
    val t = if (phase <= 0.5f) phase * 2f else (1f - phase) * 2f
    return t * t * (3f - 2f * t)
}

private fun arcSweep(phase: Float): Float {
    if (phase < 0f) return 0.6f * 360f
    val offset = when {
        phase < 0.55f -> 100f - 60f * yoyo(phase / 0.55f)
        phase < 0.80f -> 40f
        else -> 40f + 60f * yoyo((phase - 0.80f) / 0.20f)
    }
    return ((100f - offset) / 100f) * 360f
}

private fun beadPulse(phase: Float): Float {
    if (phase < 0f) return 1f
    return if (phase < 0.3f) phase / 0.3f else (1f - phase) / 0.7f
}

private fun stepAlpha(phase: Float, delay: Float): Float {
    if (phase < 0f) return 1f
    val t = ((phase - delay) + 1f) % 1f
    return when {
        t < 0.10f -> 0.25f
        t < 0.20f -> 0.25f + 0.75f * ((t - 0.10f) / 0.10f)
        t < 0.70f -> 1f
        t < 0.80f -> 1f - 0.75f * ((t - 0.70f) / 0.10f)
        else -> 0.25f
    }
}

private fun tickAlpha(phase: Float, delay: Float): Float {
    if (phase < 0f) return 1f
    val t = ((phase - delay) + 1f) % 1f
    return when {
        t < 0.15f -> 0f
        t < 0.25f -> (t - 0.15f) / 0.10f
        t < 0.85f -> 1f
        t < 0.95f -> 1f - (t - 0.85f) / 0.10f
        else -> 0f
    }
}

private fun swayAngle(phase: Float, delay: Float): Float {
    if (phase < 0f) return 0f
    val t = ((phase - delay) + 1f) % 1f
    return yoyo(t) * 2f
}

private fun homeSerif(lang: String): TextStyle {
    val family = when (lang) {
        "te" -> NotoSerifTeluguFamily
        "hi" -> NotoSerifDevanagariFamily
        else -> CormorantFamily
    }
    return TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, color = Ink)
}

private fun sans(size: Int, weight: FontWeight) = TextStyle(
    fontFamily = InterFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (size + 4).sp,
    color = Ink,
)
