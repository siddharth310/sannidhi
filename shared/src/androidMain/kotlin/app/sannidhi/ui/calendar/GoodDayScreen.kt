package app.sannidhi.ui.calendar

import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.sannidhi.content.ContentRepository
import app.sannidhi.content.Lang
import app.sannidhi.content.MuhurtamChoice
import app.sannidhi.content.MuhurtamPack
import app.sannidhi.practice.Person
import app.sannidhi.settings.AppSettings
import app.sannidhi.shared.BuildConfig
import app.sannidhi.shared.R
import app.sannidhi.ui.common.TopBar
import app.sannidhi.ui.home.HomeCreeper
import app.sannidhi.ui.v4.carriedDays
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Base = Color(0xFFEBDCC3)
private val Surface = Color(0xFFFFF9EF)
private val Ink = Color(0xFF26170F)
private val Muted = Color(0xFF5A4636)
private val Hair = Color(0xFFD9C6A6)
private val Maroon = Color(0xFF7B1F2B)
private val Gold = Color(0xFFC9993A)
private val Green = Color(0xFF2F6A48)
private val Cream = Color(0xFFFFF6EA)
private val BuyIds = setOf("vehicles", "gold", "home")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoodDayScreen(
    settings: AppSettings,
    repository: ContentRepository,
    people: List<Person>,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onAddStar: () -> Unit,
    onOpenBirth: (String) -> Unit,
) {
    val lang = settings.language()
    var pack by remember { mutableStateOf<MuhurtamPack?>(null) }
    var numbers by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var days by remember { mutableStateOf<List<app.sannidhi.content.CalendarDay>>(emptyList()) }
    var buyTab by remember { mutableStateOf(true) }
    var forPerson by remember { mutableStateOf(false) }
    var who by remember { mutableStateOf("me") }
    var categoryId by remember { mutableStateOf("") }
    var itemId by remember { mutableStateOf("") }
    var span by remember { mutableIntStateOf(30) }
    var hits by remember { mutableStateOf<List<GoodDayHit>>(emptyList()) }
    val today = panchangamDate(settings.debugToday)
    LaunchedEffect(settings.cityId, settings.debugToday) {
        pack = repository.muhurtam()
        numbers = repository.master().nakshatras.associate { it.id to it.n }
        days = carriedDays(repository, settings.cityId, today)
    }
    val categories = pack?.categories.orEmpty()
    val shownCategories = categories.filter { if (buyTab) it.id in BuyIds else it.id !in BuyIds }
    val choices = shownCategories.flatMap { category ->
        val items = category.items
        if (items.isEmpty()) listOf(category) else items.map { item -> category.copy(id = category.id, items = listOf(item)) }
    }
    val picked = choices.firstOrNull { row ->
        val item = row.items.firstOrNull()
        row.id == categoryId && (item?.id ?: "") == itemId
    } ?: choices.firstOrNull { it.id == categoryId && it.items.isEmpty() && itemId.isEmpty() }
    val choice = picked?.items?.firstOrNull() ?: picked
    val birth = if (forPerson) birthOf(who, settings, people, numbers) else null
    val missingStar = forPerson && birth == null
    LaunchedEffect(choice, span, forPerson, who, birth, days) {
        val pickedChoice = choice
        hits = if (pickedChoice == null) {
            emptyList()
        } else {
            findGoodDays(
                days = days,
                today = today,
                span = span,
                starIds = pickedChoice.nakshatras.toSet(),
                weekdays = pickedChoice.weekdays.toSet(),
                specials = pickedChoice.special.toSet(),
                nakshatraNumber = numbers,
                birthStar = birth?.first,
                birthRashi = birth?.second,
            )
        }
    }
    val personName = personLabel(who, people)
    Box(Modifier.fillMaxSize().background(Base)) {
        HomeCreeper(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
            TopBar(
                "${stringResource(R.string.gd_title)}\n${stringResource(R.string.gd_bar_sub)}",
                onBack,
                onHome,
            )
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (BuildConfig.DEBUG && pack?.status == "draft") {
                    Text(stringResource(R.string.gd_draft), color = Muted, style = MaterialTheme.typography.labelLarge)
                }
                SegmentTabs(
                    buy = stringResource(R.string.gd_buy),
                    doing = stringResource(R.string.gd_do),
                    buyOn = buyTab,
                    onBuy = {
                        buyTab = true
                        categoryId = ""
                        itemId = ""
                    },
                    onDo = {
                        buyTab = false
                        categoryId = ""
                        itemId = ""
                    },
                )
                Text(
                    stringResource(if (buyTab) R.string.gd_buying else R.string.gd_doing),
                    color = Ink,
                    style = MaterialTheme.typography.titleLarge,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    shownCategories.forEach { category ->
                        val items = category.items.ifEmpty { listOf(category) }
                        items.forEach { item ->
                            val selected = category.id == categoryId && (if (category.items.isEmpty()) itemId.isEmpty() else item.id == itemId)
                            OptionChip(chipLabel(item.id, category.id), selected) {
                                categoryId = category.id
                                itemId = if (category.items.isEmpty()) "" else item.id
                            }
                        }
                    }
                }
                ToggleRow(stringResource(R.string.gd_for_person), forPerson) { forPerson = it }
                if (forPerson) {
                    Text(stringResource(R.string.gd_for_whom), color = Ink, style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionChip(stringResource(R.string.gd_me), who == "me") { who = "me" }
                        people.forEach { person ->
                            val label = person.name.ifBlank { person.relation }
                            OptionChip(label, who == person.id) { who = person.id }
                        }
                    }
                    if (missingStar) {
                        Text(
                            stringResource(R.string.gd_add_birth),
                            color = Maroon,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .heightIn(min = 56.dp)
                                .clickable {
                                    if (who == "me") onAddStar() else onOpenBirth(who)
                                }
                                .padding(vertical = 12.dp),
                        )
                    }
                }
                Text(stringResource(R.string.gd_range), color = Ink, style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OptionChip(stringResource(R.string.gd_days_30), span == 30) { span = 30 }
                    OptionChip(stringResource(R.string.gd_days_60), span == 60) { span = 60 }
                }
                if (choice != null) {
                    Text(stringResource(R.string.gd_results), color = Ink, style = MaterialTheme.typography.titleLarge)
                    if (hits.isEmpty()) {
                        Text(stringResource(R.string.gd_none), color = Muted, style = MaterialTheme.typography.bodyLarge)
                    }
                    hits.forEach { hit ->
                        GoodDayCard(
                            hit = hit,
                            days = days,
                            lang = lang,
                            reason = if (forPerson && birth != null) {
                                stringResource(R.string.gd_aligned, personName)
                            } else {
                                stringResource(R.string.gd_reason_day, chipLabel(choice.id, categoryId))
                            },
                            title = choice.purpose_en.ifBlank { chipLabel(choice.id, categoryId) },
                        )
                    }
                }
                Text(
                    stringResource(if (forPerson) R.string.gd_footer_person else R.string.gd_footer_general),
                    color = Muted,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 24.dp),
                )
            }
        }
    }
}

@Composable
private fun SegmentTabs(
    buy: String,
    doing: String,
    buyOn: Boolean,
    onBuy: () -> Unit,
    onDo: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(999.dp))
            .background(Surface)
            .border(1.dp, Hair, RoundedCornerShape(999.dp))
            .padding(4.dp),
    ) {
        Segment(buy, buyOn, Modifier.weight(1f), onBuy)
        Segment(doing, !buyOn, Modifier.weight(1f), onDo)
    }
}

@Composable
private fun Segment(label: String, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Text(
        label,
        color = if (on) Cream else Ink,
        style = MaterialTheme.typography.labelLarge,
        textAlign = TextAlign.Center,
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (on) Maroon else Color.Transparent)
            .clickable(onClick = onClick)
            .semantics {
                role = Role.Tab
                selected = on
            }
            .padding(horizontal = 12.dp, vertical = 16.dp),
    )
}

@Composable
private fun OptionChip(label: String, on: Boolean, onClick: () -> Unit) {
    Text(
        label,
        color = if (on) Cream else Ink,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (on) Maroon else Surface)
            .border(1.dp, if (on) Maroon else Hair, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .semantics { selected = on }
            .padding(horizontal = 16.dp, vertical = 16.dp),
    )
}

@Composable
private fun ToggleRow(label: String, on: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = Ink, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f).padding(end = 12.dp))
        Switch(
            checked = on,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = Maroon,
                checkedThumbColor = Cream,
                uncheckedTrackColor = Hair,
                uncheckedThumbColor = Surface,
            ),
        )
    }
}

@Composable
private fun GoodDayCard(
    hit: GoodDayHit,
    days: List<app.sannidhi.content.CalendarDay>,
    lang: Lang,
    reason: String,
    title: String,
) {
    val context = LocalContext.current
    val locale = when (lang) {
        Lang.te -> Locale.forLanguageTag("te-IN")
        Lang.hi -> Locale.forLanguageTag("hi-IN")
        Lang.en -> Locale.ENGLISH
    }
    val window = goodTimes(days, hit.date).firstOrNull()
    val windowLine = window?.let { "${showIst(it.start, lang)} – ${showIst(it.end, lang)}" }.orEmpty()
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Surface)
            .border(1.dp, Hair, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(hit.date.format(DateTimeFormatter.ofPattern("EEE", locale)), color = Muted, fontSize = 15.sp)
                Text(hit.date.dayOfMonth.toString(), color = Ink, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                Text(hit.date.format(DateTimeFormatter.ofPattern("MMM", locale)), color = Muted, fontSize = 15.sp)
            }
            val best = hit.preferredWeekday
            Text(
                stringResource(if (best) R.string.gd_best else R.string.gd_good),
                color = if (best) Ink else Cream,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (best) Gold else Green)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
        Text(reason, color = Ink, style = MaterialTheme.typography.bodyLarge)
        if (windowLine.isNotBlank()) {
            Text(windowLine, color = Muted, fontSize = 15.sp)
        }
        Text(
            stringResource(R.string.gd_add_calendar),
            color = Cream,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Maroon)
                .clickable {
                    val start = hit.date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    val insert = Intent(Intent.ACTION_INSERT).apply {
                        data = CalendarContract.Events.CONTENT_URI
                        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, start)
                        putExtra(CalendarContract.Events.TITLE, title)
                        putExtra(CalendarContract.Events.ALL_DAY, true)
                    }
                    runCatching { context.startActivity(insert) }
                }
                .padding(vertical = 16.dp),
        )
    }
}

@Composable
private fun chipLabel(id: String, categoryId: String): String = when (id) {
    "bicycle" -> stringResource(R.string.item_bicycle)
    "bike" -> stringResource(R.string.item_bike)
    "scooter" -> stringResource(R.string.item_scooter)
    "car" -> stringResource(R.string.item_car)
    "tractor" -> stringResource(R.string.item_tractor)
    "silver" -> stringResource(R.string.item_silver)
    "jewellery" -> stringResource(R.string.item_jewellery)
    "electronics" -> stringResource(R.string.item_electronics)
    "course" -> stringResource(R.string.item_course)
    "exams" -> stringResource(R.string.item_exams)
    "job" -> stringResource(R.string.item_job)
    "business" -> stringResource(R.string.item_business)
    "journey" -> stringResource(R.string.item_journey)
    "gold" -> stringResource(if (categoryId == "gold") R.string.item_gold else R.string.cat_gold)
    "home" -> stringResource(if (categoryId == "home") R.string.item_home else R.string.cat_home)
    "vehicles" -> stringResource(R.string.cat_vehicles)
    "starting" -> stringResource(R.string.cat_starting)
    else -> id
}

private fun birthOf(
    who: String,
    settings: AppSettings,
    people: List<Person>,
    numbers: Map<String, Int>,
): Pair<Int, Int?>? {
    if (who == "me") {
        val star = numbers[settings.nakshatra] ?: return null
        return star to settings.rashi
    }
    val person = people.firstOrNull { it.id == who } ?: return null
    if (person.nakshatra <= 0) return null
    return person.nakshatra to person.rashi.takeIf { it in 1..12 }
}

@Composable
private fun personLabel(who: String, people: List<Person>): String {
    if (who == "me") return stringResource(R.string.gd_me)
    val person = people.firstOrNull { it.id == who }
    return person?.name?.ifBlank { person.relation } ?: stringResource(R.string.gd_me)
}
