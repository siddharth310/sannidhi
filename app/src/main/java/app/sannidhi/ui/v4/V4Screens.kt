package app.sannidhi.ui.v4

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.sannidhi.BuildConfig
import app.sannidhi.R
import app.sannidhi.content.CalendarDay
import app.sannidhi.content.ContentRepository
import app.sannidhi.content.FestivalContent
import app.sannidhi.content.GodNames
import app.sannidhi.content.GodProfile
import app.sannidhi.content.JapamSet
import app.sannidhi.content.StorySummary
import app.sannidhi.settings.AppSettings
import app.sannidhi.ui.calendar.panchangamDate
import app.sannidhi.ui.common.TopBar
import app.sannidhi.ui.theme.Ink
import app.sannidhi.ui.theme.InkSoft
import app.sannidhi.ui.theme.Ivory
import app.sannidhi.ui.theme.Maroon
import app.sannidhi.ui.theme.NotoSerifDevanagariFamily
import app.sannidhi.ui.theme.shownNameStyle
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

fun colorOf(hex: String?, fallback: Color): Color {
    val clean = hex?.removePrefix("#")?.trim().orEmpty()
    val value = clean.toLongOrNull(16) ?: return fallback
    return Color(0xFF000000 or value)
}

fun stageLine(facts: StageFacts, todayWord: String, yesterdayWord: String, prepareWord: String, inDays: String, oneDay: String, dayOf: String, dateLabel: String): String {
    val ahead = if (facts.daysUntil == 1) oneDay else java.lang.String.format(Locale.getDefault(), inDays, facts.daysUntil)
    return when (facts.kind) {
        StageKind.During -> if (facts.dayCount > 1) {
            java.lang.String.format(Locale.getDefault(), dayOf, facts.dayNumber, facts.dayCount)
        } else {
            todayWord
        }
        StageKind.Post -> if (facts.daysUntil == -1) yesterdayWord else todayWord
        StageKind.Pre -> when {
            facts.daysUntil < 0 -> ""
            facts.prepareFirst -> ahead + " · " + prepareWord
            else -> ahead + " · " + dateLabel
        }
    }
}

@Composable
fun V4GodCard(god: GodProfile, settings: AppSettings, onClick: () -> Unit) {
    val lang = settings.language()
    val top = colorOf(god.tint.getOrNull(0), Ivory)
    val bottom = colorOf(god.tint.getOrNull(1), Ivory)
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
    Box(
        Modifier
            .width(169.dp)
            .height(196.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
    ) {
    SceneBackdrop(god.scene, top, bottom, Modifier.matchParentSize())
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(Modifier.fillMaxWidth().height(136.dp)) {
            SoftTholu(
                "content/${god.art}",
                Modifier.fillMaxSize(),
                phaseOffset = (god.order % 8) / 8f,
            )
            if ("mushika" in god.companions) {
                SoftTholu(
                    "content/art/gods/mushika.svg",
                    Modifier.align(Alignment.BottomStart).width(52.dp).height(28.dp),
                    phaseOffset = 0.4f,
                    mouse = true,
                )
            }
        }
        Text(
            god.names.shown(lang, settings.textViewEnum()),
            color = Ink,
            style = shownNameStyle(settings.textViewEnum(), lang),
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
    }
    }
}

@Composable
fun V4GodPage(
    god: GodProfile,
    settings: AppSettings,
    repository: ContentRepository,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onFestival: (String) -> Unit,
    onStory: (String) -> Unit,
    onChant: (String) -> Unit,
    onListen: () -> Unit,
) {
    val lang = settings.language()
    var festivals by remember { mutableStateOf<List<FestivalContent>>(emptyList()) }
    var sets by remember { mutableStateOf<List<JapamSet>>(emptyList()) }
    var stories by remember { mutableStateOf<List<StorySummary>>(emptyList()) }
    var films by remember { mutableStateOf<List<app.sannidhi.content.StoryFilm>>(emptyList()) }
    var nextDate by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var hasShloka by remember { mutableStateOf(false) }
    LaunchedEffect(god.id, settings.cityId, settings.debugToday, settings.lang) {
        val all = repository.festivals().associateBy { it.id }
        festivals = god.festivals.mapNotNull { all[it] }
        val chant = repository.japamSets().filter { it.id in god.japam }
        sets = if (BuildConfig.DEBUG) chant else chant.filter { it.shownInRelease() }
        val scripted = repository.storyIndex().filter { it.status != app.sannidhi.content.Status.retired }
        val byId = scripted.associateBy { it.id }
        val listed = god.stories.mapNotNull { byId[it] }
        val rest = scripted.filter { it.deity == god.id && listed.none { listedStory -> listedStory.id == it.id } }
        stories = listed + rest
        val shown = (listed + rest).map { it.id }.toSet()
        films = repository.films().filter { it.god == god.id && it.id !in shown }.sortedBy { it.order }
        hasShloka = repository.textsFor(god.id).isNotEmpty()
        val today = panchangamDate(settings.debugToday)
        val days = carriedDays(repository, settings.cityId, today)
        val locale = localeOf(settings.lang)
        nextDate = festivals.associate { festival ->
            val upcoming = festivalSpans(days, festival.id).flatten().firstOrNull { !it.isBefore(today) }
            festival.id to (upcoming?.format(DateTimeFormatter.ofPattern("EEE d MMM", locale)) ?: "")
        }
    }
    val top = colorOf(god.tint.getOrNull(0), Ivory)
    val bottom = colorOf(god.tint.getOrNull(1), Ivory)
    Column(Modifier.fillMaxSize().background(Ivory)) {
        TopBar(god.names.ui(lang), onBack, onHome)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Box(
                Modifier.fillMaxWidth().aspectRatio(16f / 9f),
                contentAlignment = Alignment.BottomCenter,
            ) {
                SceneBackdrop(god.scene, top, bottom, Modifier.matchParentSize())
                SoftTholu(
                    "content/${god.art}",
                    Modifier.fillMaxHeight(0.6f).fillMaxWidth(0.46f),
                    phaseOffset = (god.order % 8) / 8f,
                )
                if ("mushika" in god.companions) {
                    SoftTholu(
                        "content/art/gods/mushika.svg",
                        Modifier.align(Alignment.BottomStart).padding(start = 24.dp).fillMaxHeight(0.16f).fillMaxWidth(0.22f),
                        phaseOffset = 0.4f,
                        mouse = true,
                    )
                }
            }
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(god.names.shown(lang, settings.textViewEnum()), color = Ink, style = shownNameStyle(settings.textViewEnum(), lang))
                val also = god.also.pick(lang)
                if (also.isNotBlank()) Text(also, color = InkSoft, style = MaterialTheme.typography.bodyLarge)
                if (festivals.isNotEmpty()) {
                    Text(stringResource(R.string.festivals_heading), color = Maroon, style = MaterialTheme.typography.headlineMedium)
                    festivals.forEach { festival ->
                        ListLine(festival.title.ui(lang), nextDate[festival.id].orEmpty()) { onFestival(festival.id) }
                    }
                }
                if (sets.isNotEmpty()) {
                    Text(stringResource(R.string.chant_heading), color = Maroon, style = MaterialTheme.typography.headlineMedium)
                    sets.forEach { set ->
                        val unit = stringResource(if (set.unit == "count") R.string.chant_count else R.string.chant_reading)
                        ListLine(set.title.ui(lang), unit) { onChant(set.id) }
                    }
                }
                if (stories.isNotEmpty() || films.isNotEmpty()) {
                    Text(stringResource(R.string.stories_heading), color = Maroon, style = MaterialTheme.typography.headlineMedium)
                    films.forEach { film ->
                        ListLine(film.title.pick(lang).ifBlank { film.id }, "") { onStory(film.id) }
                    }
                    stories.forEach { story ->
                        ListLine(story.title?.pick(lang) ?: story.id, "") { onStory(story.id) }
                    }
                }
                if (hasShloka) {
                    ListLine(stringResource(R.string.listen_heading), "") { onListen() }
                }
            }
        }
    }
}

@Composable
fun FestivalPage(
    festivalId: String,
    settings: AppSettings,
    repository: ContentRepository,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onStory: (String) -> Unit,
    onStartPuja: (String) -> Unit = {},
) {
    val lang = settings.language()
    var festival by remember { mutableStateOf<FestivalContent?>(null) }
    var facts by remember { mutableStateOf(StageFacts(StageKind.Pre, -1, false, 0, 0)) }
    var whenDate by remember { mutableStateOf("") }
    var texts by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var guidedPujaId by remember { mutableStateOf<String?>(null) }
    var picked by remember { mutableStateOf(StageKind.Pre) }
    val todayWord = stringResource(R.string.today)
    val yesterdayWord = stringResource(R.string.yesterday)
    val prepareWord = stringResource(R.string.prepare_word)
    val inDays = stringResource(R.string.in_n_days)
    val oneDay = stringResource(R.string.in_one_day)
    val dayOf = stringResource(R.string.day_n_of_m)
    LaunchedEffect(festivalId, settings.cityId, settings.debugToday, settings.lang) {
        val loaded = repository.festival(festivalId) ?: return@LaunchedEffect
        festival = loaded
        val today = panchangamDate(settings.debugToday)
        val days = carriedDays(repository, settings.cityId, today)
        val spans = festivalSpans(days, festivalId)
        facts = stageFacts(today, spans, loaded.pre_days, loaded.post_days)
        picked = facts.kind
        val locale = localeOf(settings.lang)
        val next = spans.flatten().firstOrNull { !it.isBefore(today) } ?: spans.lastOrNull()?.lastOrNull()
        whenDate = next?.format(DateTimeFormatter.ofPattern("EEE d MMM", locale)).orEmpty()
        val sets = repository.japamSets().associateBy { it.id }
        val refs = repository.pujaTexts().associateBy { it.id }
        guidedPujaId = repository.pujaIndex().firstOrNull { summary ->
            summary.observance?.removePrefix("obs.") == festivalId
        }?.id
        texts = loaded.steps.mapNotNull { step ->
            val id = step.text ?: return@mapNotNull null
            val line = sets[id]?.sa ?: refs[id]?.title?.ui(lang)
            if (line.isNullOrBlank() || (sets[id]?.text == "to-import" && !BuildConfig.DEBUG)) null
            else id to line
        }.toMap()
    }
    val page = festival
    val top = colorOf(page?.tint?.getOrNull(0), Ivory)
    val bottom = colorOf(page?.tint?.getOrNull(1), Maroon)
    val godArt = remember(page?.gods) { page?.gods?.firstOrNull() }
    var art by remember { mutableStateOf<String?>(null) }
    var scene by remember { mutableStateOf("hill_shrine") }
    LaunchedEffect(godArt) {
        val profile = godArt?.let { repository.god(it) }
        art = profile?.art
        scene = profile?.scene?.ifBlank { "hill_shrine" } ?: "hill_shrine"
    }
    val headline = stageLine(facts, todayWord, yesterdayWord, prepareWord, inDays, oneDay, dayOf, whenDate)
    Column(Modifier.fillMaxSize().background(Ivory)) {
        TopBar(page?.title?.ui(lang) ?: "", onBack, onHome)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Box(
                Modifier.fillMaxWidth().height(200.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                SceneBackdrop(scene, top, bottom, Modifier.matchParentSize())
                if (art != null) SoftTholu("content/$art", Modifier.fillMaxHeight(0.5f).fillMaxWidth(0.4f))
            }
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(page?.title?.ui(lang) ?: festivalId, color = Ink, style = MaterialTheme.typography.headlineMedium)
                if (headline.isNotBlank()) Text(headline, color = Maroon, style = MaterialTheme.typography.titleLarge)
                if (page?.rule?.isNotBlank() == true) Text(page.rule, color = InkSoft, style = MaterialTheme.typography.bodyLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StageChip(stringResource(R.string.stage_pre), picked == StageKind.Pre) { picked = StageKind.Pre }
                    StageChip(stringResource(R.string.stage_during), picked == StageKind.During) { picked = StageKind.During }
                    StageChip(stringResource(R.string.stage_post), picked == StageKind.Post) { picked = StageKind.Post }
                }
                if (page != null && picked == StageKind.Pre) {
                    PreBlock(page, facts.prepareFirst, settings)
                }
                if (page != null && picked == StageKind.During) {
                    page.steps.forEach { step ->
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${step.n}. ${step.title}", color = Ink, style = MaterialTheme.typography.titleLarge)
                            Text(step.what, color = Ink, style = MaterialTheme.typography.bodyLarge)
                            val line = step.text?.let { texts[it] }
                            if (!line.isNullOrBlank()) {
                                Text(line, color = Ink, fontFamily = NotoSerifDevanagariFamily, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                    page.katha.forEach { storyId ->
                        ListLine(stringResource(R.string.open_story), storyId) { onStory(storyId) }
                    }
                }
                if (page != null && picked == StageKind.Post) {
                    PostBlock(page, settings.stateCode)
                }
            }
        }
        val pujaId = guidedPujaId
        if (page != null && picked == StageKind.During && pujaId != null) {
            Text(
                stringResource(R.string.start_guided_puja),
                color = Ivory,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Maroon)
                    .clickable { onStartPuja(pujaId) }
                    .padding(16.dp),
            )
        }
    }
}

@Composable
private fun StageChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label,
        color = if (selected) Ivory else Maroon,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Maroon else Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    )
}

@Composable
private fun PreBlock(page: FestivalContent, prepareFirst: Boolean, settings: AppSettings) {
    val context = LocalContext.current
    val lang = settings.language()
    if (prepareFirst && page.prepare.isNotEmpty()) {
        Text(stringResource(R.string.prepare_word), color = Maroon, style = MaterialTheme.typography.titleLarge)
        page.prepare.forEach { Text(it, color = Ink, style = MaterialTheme.typography.bodyLarge) }
    }
    if (page.why.isNotEmpty()) {
        Text(stringResource(R.string.why_this_day), color = Maroon, style = MaterialTheme.typography.titleLarge)
        page.why.forEach { Text(it, color = Ink, style = MaterialTheme.typography.bodyLarge) }
    }
    if (!prepareFirst && page.prepare.isNotEmpty()) {
        Text(stringResource(R.string.prepare_word), color = Maroon, style = MaterialTheme.typography.titleLarge)
        page.prepare.forEach { Text(it, color = Ink, style = MaterialTheme.typography.bodyLarge) }
    }
    if (page.setup.isNotEmpty()) {
        Text(stringResource(R.string.setup_heading), color = Maroon, style = MaterialTheme.typography.titleLarge)
        page.setup.forEach { Text(it, color = Ink, style = MaterialTheme.typography.bodyLarge) }
    }
    if (page.samagri.isNotEmpty()) {
        Text(stringResource(R.string.samagri_heading), color = Maroon, style = MaterialTheme.typography.titleLarge)
        var ticked by remember(page.id) { mutableStateOf(setOf<String>()) }
        page.samagri.forEach { item ->
            val instead = if (item.instead.isBlank()) "" else " · ${item.instead}"
            val on = item.item in ticked
            Text(
                (if (on) "✓  " else "○  ") + "${item.item} — ${item.how_much}$instead",
                color = Ink,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .clickable {
                        ticked = if (on) ticked - item.item else ticked + item.item
                    }
                    .padding(16.dp),
            )
        }
    }
    if (page.share_samagri && page.samagri.isNotEmpty()) {
        val list = page.samagri.joinToString("\n") { "• ${it.item} — ${it.how_much}" }
        ShareLine(stringResource(R.string.share_list)) { shareText(context, list) }
    }
    val wish = page.wish?.ui(lang).orEmpty()
    if (page.share_wish && wish.isNotBlank()) {
        ShareLine(stringResource(R.string.send_wishes)) { shareText(context, wish) }
    }
}

@Composable
private fun PostBlock(page: FestivalContent, stateCode: String) {
    if (page.naivedyam.isNotEmpty()) {
        Text(stringResource(R.string.naivedyam_heading), color = Maroon, style = MaterialTheme.typography.titleLarge)
        page.naivedyam.forEach { dish ->
            Text(dishNameFor(dish.names, stateCode), color = Ink, style = MaterialTheme.typography.titleLarge)
            if (dish.why.isNotBlank()) Text(dish.why, color = InkSoft, style = MaterialTheme.typography.bodyLarge)
        }
    }
    if (page.after.isNotEmpty()) {
        Text(stringResource(R.string.after_the_puja), color = Maroon, style = MaterialTheme.typography.titleLarge)
        page.after.forEach { Text(it, color = Ink, style = MaterialTheme.typography.bodyLarge) }
    }
    if (page.other_homes.isNotEmpty()) {
        Text(stringResource(R.string.in_other_homes), color = Maroon, style = MaterialTheme.typography.titleLarge)
        page.other_homes.forEach { Text(it, color = Ink, style = MaterialTheme.typography.bodyLarge) }
    }
}

@Composable
private fun ListLine(title: String, meta: String, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).clickable(onClick = onClick).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(title, color = Ink, style = MaterialTheme.typography.titleLarge)
        if (meta.isNotBlank()) Text(meta, color = InkSoft, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ShareLine(label: String, onClick: () -> Unit) {
    Text(
        label,
        color = Maroon,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(vertical = 12.dp),
    )
}

@Composable
fun FestivalHero(title: String, line: String, art: String?, top: String?, bottom: String?, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(168.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
    ) {
        SceneBackdrop(scene = "hill_shrine", colorOf(top, Ivory), colorOf(bottom, Maroon), Modifier.matchParentSize())
        if (art != null) {
            SoftTholu(
                "content/$art",
                Modifier.align(Alignment.BottomEnd).padding(12.dp).height(84.dp).fillMaxWidth(0.34f),
            )
        }
        Column(
            Modifier.align(Alignment.CenterStart).padding(12.dp).fillMaxWidth(0.52f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(line, color = Maroon, style = MaterialTheme.typography.labelLarge)
            Text(title, color = Ink, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

private fun shareText(context: android.content.Context, text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, null))
}

private fun dishNameFor(names: String, stateCode: String): String {
    val parts = names.split(" · ").map { it.trim() }.filter { it.isNotEmpty() }
    if (parts.size < 2) return names
    val preferred = when (stateCode) {
        "AP", "TS" -> parts.firstOrNull { "Telugu" in it }
        "KA" -> parts.firstOrNull { "Kannada" in it }
        "TN", "KL" -> parts.firstOrNull { "Tamil" in it }
        "MH" -> parts.firstOrNull { "Marathi" in it }
        else -> parts.firstOrNull { "Hindi" in it || "North" in it }
    }
    return listOfNotNull(preferred, *parts.filter { it != preferred }.toTypedArray()).joinToString(" · ")
}

private fun localeOf(lang: String): Locale = when (lang) {
    "te" -> Locale.forLanguageTag("te")
    "hi" -> Locale.forLanguageTag("hi")
    else -> Locale.ENGLISH
}

fun nextFestival(days: List<CalendarDay>, festivalIds: Set<String>, today: LocalDate): Pair<String, LocalDate>? {
    var best: Pair<String, LocalDate>? = null
    for (day in days) {
        val date = runCatching { LocalDate.parse(day.date) }.getOrNull() ?: continue
        if (date.isBefore(today)) continue
        val id = day.observances.firstOrNull { it in festivalIds } ?: continue
        if (best == null || date.isBefore(best.second)) best = id to date
    }
    return best
}
