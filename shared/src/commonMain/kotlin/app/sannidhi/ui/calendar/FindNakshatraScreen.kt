package app.sannidhi.ui.calendar

import app.sannidhi.ui.common.text

import app.sannidhi.time.*

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.sannidhi.content.City
import app.sannidhi.content.ContentRepository
import app.sannidhi.content.Master
import app.sannidhi.settings.AppSettings
import app.sannidhi.settings.SettingsStore
import app.sannidhi.ui.common.TopBar
import app.sannidhi.ui.puja.mantraScript
import app.sannidhi.ui.theme.Ink
import app.sannidhi.ui.theme.InkSoft
import app.sannidhi.ui.theme.Ivory
import app.sannidhi.ui.theme.Leaf
import app.sannidhi.ui.theme.Maroon
import app.sannidhi.ui.theme.Peacock
import kotlinx.coroutines.launch

@Composable
fun FindNakshatraScreen(
    settings: AppSettings,
    store: SettingsStore,
    repository: ContentRepository,
    fromMasam: Boolean,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSaved: (Int) -> Unit,
) {
    val lang = settings.language()
    val script = mantraScript(settings)
    val scope = rememberCoroutineScope()
    var pickingDate by remember { mutableStateOf(false) }
    var pickingTime by remember { mutableStateOf(false) }
    var master by remember { mutableStateOf<Master?>(null) }
    var date by remember { mutableStateOf<LocalDate?>(null) }
    var time by remember { mutableStateOf<LocalTime?>(null) }
    var timeUnknown by remember { mutableStateOf(false) }
    var place by remember { mutableStateOf<City?>(null) }
    var dateNote by remember { mutableStateOf<String?>(null) }
    var timeNote by remember { mutableStateOf<String?>(null) }
    var placeNote by remember { mutableStateOf<String?>(null) }
    var reading by remember { mutableStateOf<StarReading?>(null) }
    var usedUnknown by remember { mutableStateOf(false) }
    val passed = text("date_has_passed")
    val tooEarly = text("date_too_early")
    val needTime = text("enter_birth_time")
    val needPlace = text("choose_birth_place")
    val couldNot = text("could_not_read_star")
    LaunchedEffect(Unit) { master = repository.master() }
    val names = master
    Column(Modifier.fillMaxSize().background(Ivory)) {
        TopBar(text("find_my_nakshatra"), onBack, onHome)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text("birth_date"), color = Ink, style = MaterialTheme.typography.bodyLarge)
            ChoiceLine(date?.format(app.sannidhi.time.DateTimeFormatter.ofPattern("d MMM yyyy")) ?: text("pick_a_date")) {
                pickingDate = true
            }
            dateNote?.let { Text(it, color = Maroon, style = MaterialTheme.typography.bodyLarge) }
            Text(text("birth_time"), color = Ink, style = MaterialTheme.typography.bodyLarge)
            ChoiceLine(
                when {
                    timeUnknown -> text("time_unknown")
                    time != null -> clock12(time.toString(), lang) ?: text("pick_a_time")
                    else -> text("pick_a_time")
                },
            ) { pickingTime = true }
            Text(
                text("time_unknown"),
                color = Peacock,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.heightIn(min = 56.dp).clickable {
                    timeUnknown = true
                    time = null
                    timeNote = null
                    reading = null
                }.padding(vertical = 16.dp),
            )
            timeNote?.let { Text(it, color = Maroon, style = MaterialTheme.typography.bodyLarge) }
            Text(text("birth_place"), color = Ink, style = MaterialTheme.typography.bodyLarge)
            names?.cities?.forEach { city ->
                val on = place?.id == city.id
                Text(
                    city.name.pick(lang).ifBlank { city.id },
                    color = if (on) Ivory else Ink,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (on) Maroon else Ivory)
                        .clickable {
                            place = city
                            placeNote = null
                            reading = null
                        }
                        .padding(16.dp),
                )
            }
            placeNote?.let { Text(it, color = Maroon, style = MaterialTheme.typography.bodyLarge) }
            Text(
                text("show_result"),
                color = Ivory,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Leaf)
                    .clickable {
                        val chosenDate = date
                        val chosenTime = time
                        val chosenUnknown = timeUnknown
                        val chosenPlace = place
                        dateNote = null
                        timeNote = null
                        placeNote = null
                        when (val block = finderBlock(chosenDate, chosenTime, chosenUnknown, chosenPlace != null, LocalDate.now())) {
                            FinderBlock.NeedDate, FinderBlock.FutureDate -> {
                                dateNote = passed
                                reading = null
                            }
                            FinderBlock.TooEarly -> {
                                dateNote = tooEarly
                                reading = null
                            }
                            FinderBlock.NeedTime -> {
                                timeNote = needTime
                                reading = null
                            }
                            FinderBlock.NeedPlace -> {
                                placeNote = needPlace
                                reading = null
                            }
                            null -> {
                                val moment = birthMoment(chosenDate!!, chosenTime, chosenUnknown)
                                val found = runCatching {
                                    if (chosenUnknown) likelyStar(chosenDate, BIRTH_ZONE) else readStar(moment, BIRTH_ZONE)
                                }.getOrNull()
                                if (found == null) {
                                    dateNote = couldNot
                                    reading = null
                                } else {
                                    reading = found
                                    usedUnknown = chosenUnknown
                                    date = null
                                    time = null
                                    timeUnknown = false
                                    place = null
                                }
                            }
                        }
                    }
                    .padding(16.dp),
            )
            val found = reading
            if (found != null && names != null) {
                if (usedUnknown) {
                    Text(text("star_without_time"), color = Maroon, style = MaterialTheme.typography.bodyLarge)
                }
                StarLine(names, found.primary, script, lang)
                found.also?.let { other ->
                    if (usedUnknown) {
                        val otherName = names.nakshatras.firstOrNull { it.n == other.nakshatra }
                            ?.let { sacredName(it.name, script, lang) }
                            ?: other.nakshatra.toString()
                        Text(text("second_possible_star", otherName), color = Ink, style = MaterialTheme.typography.bodyLarge)
                    } else {
                        StarLine(names, other, script, lang)
                        Text(text("close_to_change"), color = InkSoft, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Text(
                    text("save_to_profile"),
                    color = Ivory,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Leaf)
                        .clickable {
                            val star = names.nakshatras.firstOrNull { it.n == found.primary.nakshatra } ?: return@clickable
                            scope.launch {
                                store.setFoundStar(
                                    star.id,
                                    found.primary.pada,
                                    found.primary.rashi,
                                    date?.toString(),
                                    time?.toString(),
                                    !timeUnknown,
                                    place?.id,
                                )
                                onSaved(found.primary.rashi)
                            }
                        }
                        .padding(16.dp),
                )
            }
            Text(
                text("leave_without_saving"),
                color = Maroon,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.heightIn(min = 56.dp).clickable(onClick = onBack).padding(vertical = 16.dp),
            )
            if (fromMasam) {
                Text(
                    text("not_now"),
                    color = InkSoft,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.heightIn(min = 56.dp).clickable {
                        scope.launch {
                            store.setFindNakshatraDismissed(true)
                            onBack()
                        }
                    }.padding(vertical = 16.dp),
                )
            }
        }
    }
    if (pickingDate) {
        val seed = date ?: LocalDate.now().minusYears(30)
        BirthDateDialog(
            initial = LocalDate.of(seed.year.coerceIn(1900, LocalDate.now().year), seed.monthValue, seed.dayOfMonth),
            min = LocalDate.of(1900, 1, 1),
            max = LocalDate.now(),
            onDismiss = { pickingDate = false },
            onDate = { picked ->
                date = picked
                dateNote = when {
                    picked.isBefore(LocalDate.of(1900, 1, 1)) -> tooEarly
                    picked.isAfter(LocalDate.now()) -> passed
                    else -> null
                }
                reading = null
            },
        )
    }
    if (pickingTime) {
        val seed = time ?: LocalTime.of(6, 0)
        BirthTimeDialog(
            hour = seed.hour,
            minute = seed.minute,
            onDismiss = { pickingTime = false },
            onTime = { hour, minute ->
                time = LocalTime.of(hour, minute)
                timeUnknown = false
                timeNote = null
                reading = null
            },
        )
    }
}

@Composable
private fun StarLine(master: Master, result: StarResult, script: app.sannidhi.ui.puja.MantraScript, lang: app.sannidhi.content.Lang) {
    val star = master.nakshatras.firstOrNull { it.n == result.nakshatra }
    val starName = star?.let { sacredName(it.name, script, lang) } ?: result.nakshatra.toString()
    val sign = rashiName(master, result.rashi, script, lang)
    Text(
        "$starName · $sign · " + text("pada_label", result.pada),
        color = Ink,
        style = MaterialTheme.typography.headlineMedium,
    )
}

@Composable
private fun ChoiceLine(label: String, onClick: () -> Unit) {
    Text(
        label,
        color = Ink,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(app.sannidhi.ui.theme.TintCalendar)
            .clickable(onClick = onClick)
            .padding(16.dp),
    )
}
