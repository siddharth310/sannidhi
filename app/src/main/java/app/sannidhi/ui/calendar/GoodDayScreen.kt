package app.sannidhi.ui.calendar

import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.sannidhi.BuildConfig
import app.sannidhi.R
import app.sannidhi.content.ContentRepository
import app.sannidhi.content.MuhurtamChoice
import app.sannidhi.content.MuhurtamPack
import app.sannidhi.practice.Person
import app.sannidhi.settings.AppSettings
import app.sannidhi.ui.common.TopBar
import app.sannidhi.ui.theme.Ink
import app.sannidhi.ui.theme.InkSoft
import app.sannidhi.ui.theme.Ivory
import app.sannidhi.ui.theme.Maroon
import app.sannidhi.ui.theme.Surface
import app.sannidhi.ui.v4.carriedDays
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun GoodDayScreen(
    settings: AppSettings,
    repository: ContentRepository,
    people: List<Person>,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onAddStar: () -> Unit,
) {
    val lang = settings.language()
    var pack by remember { mutableStateOf<MuhurtamPack?>(null) }
    var numbers by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var days by remember { mutableStateOf<List<app.sannidhi.content.CalendarDay>>(emptyList()) }
    var who by remember { mutableStateOf("me") }
    var categoryId by remember { mutableStateOf("vehicles") }
    var itemId by remember { mutableStateOf("") }
    var span by remember { mutableIntStateOf(30) }
    var shown by remember { mutableIntStateOf(5) }
    var hits by remember { mutableStateOf<List<GoodDayHit>>(emptyList()) }
    var why by remember { mutableStateOf<GoodDayHit?>(null) }
    val today = panchangamDate(settings.debugToday)
    LaunchedEffect(settings.cityId, settings.debugToday) {
        pack = repository.muhurtam()
        numbers = repository.master().nakshatras.associate { it.id to it.n }
        days = carriedDays(repository, settings.cityId, today)
    }
    val categories = pack?.categories.orEmpty()
    Box(Modifier.fillMaxSize()) {
    val category = categories.firstOrNull { it.id == categoryId } ?: categories.firstOrNull()
    val choice = category?.items?.firstOrNull { it.id == itemId } ?: category
    Column(Modifier.fillMaxSize().background(Ivory)) {
        TopBar(stringResource(R.string.gd_title), onBack, onHome)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (BuildConfig.DEBUG && pack?.status == "draft") {
                Text(stringResource(R.string.gd_draft), color = InkSoft, style = MaterialTheme.typography.labelLarge)
            }
            Text(stringResource(R.string.gd_for_whom), color = Maroon, style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip(stringResource(R.string.gd_me), who == "me") { who = "me" }
                people.forEach { person ->
                    val label = person.name.ifBlank { person.relation }
                    ChoiceChip(label, who == person.id) { who = person.id }
                }
            }
            categories.forEach { row ->
                ChoiceChip(categoryLabel(row.id), category?.id == row.id) {
                    categoryId = row.id
                    itemId = ""
                }
            }
            category?.items.orEmpty().forEach { item ->
                ChoiceChip(itemLabel(item.id), itemId == item.id) { itemId = item.id }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip(stringResource(R.string.gd_days_30), span == 30) { span = 30 }
                ChoiceChip(stringResource(R.string.gd_days_60), span == 60) { span = 60 }
            }
            Text(
                stringResource(R.string.gd_show),
                color = Ivory,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Maroon)
                    .clickable {
                        val birth = birthOf(who, settings, people, numbers)
                        if (birth == null && who != "me") return@clickable
                        val picked = choice
                        hits = if (picked == null) emptyList() else findGoodDays(
                            days = days,
                            today = today,
                            span = span,
                            starIds = picked.nakshatras.toSet(),
                            weekdays = picked.weekdays.toSet(),
                            specials = picked.special.toSet(),
                            nakshatraNumber = numbers,
                            birthStar = birth?.first,
                            birthRashi = birth?.second,
                        )
                        shown = 5
                    }
                    .padding(16.dp),
            )
            if (who == "me" && settings.nakshatra.isBlank()) {
                Text(
                    stringResource(R.string.gd_need_star),
                    color = Maroon,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.heightIn(min = 56.dp).clickable(onClick = onAddStar).padding(vertical = 12.dp),
                )
            }
            if (hits.isEmpty()) {
                Text(stringResource(R.string.gd_none), color = InkSoft, style = MaterialTheme.typography.bodyLarge)
            }
            hits.take(shown).forEach { hit ->
                val label = hit.date.format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault()))
                Text(
                    label,
                    color = Ink,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Surface)
                        .clickable { why = hit }
                        .padding(16.dp),
                )
            }
            if (hits.size > shown) {
                Text(
                    stringResource(R.string.gd_more),
                    color = Maroon,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.heightIn(min = 56.dp).clickable { shown = hits.size }.padding(vertical = 12.dp),
                )
            }
        }
    }
        val open = why
        if (open != null && choice != null) {
            WhySheet(
                open,
                pack,
                choice,
                onDismiss = { why = null },
                modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter),
            )
        }
    }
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
private fun categoryLabel(id: String): String = when (id) {
    "vehicles" -> stringResource(R.string.cat_vehicles)
    "gold" -> stringResource(R.string.cat_gold)
    "home" -> stringResource(R.string.cat_home)
    else -> stringResource(R.string.cat_starting)
}

@Composable
private fun itemLabel(id: String): String = when (id) {
    "bicycle" -> stringResource(R.string.item_bicycle)
    "bike" -> stringResource(R.string.item_bike)
    "scooter" -> stringResource(R.string.item_scooter)
    "car" -> stringResource(R.string.item_car)
    "tractor" -> stringResource(R.string.item_tractor)
    "gold" -> stringResource(R.string.item_gold)
    "silver" -> stringResource(R.string.item_silver)
    "jewellery" -> stringResource(R.string.item_jewellery)
    "home" -> stringResource(R.string.item_home)
    "electronics" -> stringResource(R.string.item_electronics)
    "course" -> stringResource(R.string.item_course)
    "exams" -> stringResource(R.string.item_exams)
    "job" -> stringResource(R.string.item_job)
    "business" -> stringResource(R.string.item_business)
    "journey" -> stringResource(R.string.item_journey)
    else -> id
}

@Composable
private fun ChoiceChip(label: String, on: Boolean, onClick: () -> Unit) {
    Text(
        label,
        color = if (on) Ivory else Ink,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (on) Maroon else Surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
    )
}

@Composable
private fun WhySheet(
    hit: GoodDayHit,
    pack: MuhurtamPack?,
    choice: MuhurtamChoice,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val tara = hit.tara?.let { n -> pack?.tara?.firstOrNull { it.n == n } }
    val nature = pack?.natures?.firstOrNull { nature ->
        choice.nakshatras.contains(nature.id)
    }
    Column(
        modifier.fillMaxWidth().background(Ivory).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.gd_why), color = Maroon, style = MaterialTheme.typography.titleLarge)
        if (hit.special) Text(stringResource(R.string.gd_special), color = Ink, style = MaterialTheme.typography.bodyLarge)
        tara?.let { Text("${it.name_en} · ${it.meaning_en}", color = Ink, style = MaterialTheme.typography.bodyLarge) }
        nature?.let { Text(it.line_en, color = Ink, style = MaterialTheme.typography.bodyLarge) }
        if (hit.preferredWeekday) {
            Text(stringResource(R.string.gd_weekday), color = InkSoft, style = MaterialTheme.typography.bodyLarge)
        }
        Text(
            stringResource(R.string.gd_add_calendar),
            color = Maroon,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.heightIn(min = 56.dp).clickable {
                val start = hit.date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                val insert = Intent(Intent.ACTION_INSERT).apply {
                    data = CalendarContract.Events.CONTENT_URI
                    putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, start)
                    putExtra(CalendarContract.Events.TITLE, choice.purpose_en.ifBlank { choice.id })
                    putExtra(CalendarContract.Events.ALL_DAY, true)
                }
                runCatching { context.startActivity(insert) }
            }.padding(vertical = 12.dp),
        )
        Text(
            stringResource(R.string.close),
            color = InkSoft,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.heightIn(min = 56.dp).clickable(onClick = onDismiss).padding(vertical = 12.dp),
        )
    }
}
