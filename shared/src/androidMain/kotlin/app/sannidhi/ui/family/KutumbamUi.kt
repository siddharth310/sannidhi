package app.sannidhi.ui.family

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.sannidhi.platform.shareText
import app.sannidhi.shared.R
import app.sannidhi.content.CalendarDay
import app.sannidhi.content.City
import app.sannidhi.content.ContentRepository
import app.sannidhi.content.FamilyPack
import app.sannidhi.content.Labels
import app.sannidhi.content.Lang
import app.sannidhi.content.Master
import app.sannidhi.content.TextView
import app.sannidhi.practice.FamilyDay
import app.sannidhi.practice.HouseholdRepository
import app.sannidhi.practice.Person
import app.sannidhi.practice.nextAnniversary
import app.sannidhi.practice.nextFamilyDate
import app.sannidhi.settings.AppSettings
import app.sannidhi.ui.calendar.BIRTH_ENGINE
import app.sannidhi.ui.calendar.BirthChart
import app.sannidhi.ui.calendar.panchangamDate
import app.sannidhi.ui.calendar.readBirth
import app.sannidhi.ui.home.HomeCreeper
import app.sannidhi.ui.theme.CormorantFamily
import app.sannidhi.ui.theme.InterFamily
import app.sannidhi.ui.theme.NotoSerifDevanagariFamily
import app.sannidhi.ui.theme.NotoSerifTeluguFamily
import app.sannidhi.ui.v4.carriedDays
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

private val Base = Color(0xFFEBDCC3)
private val Surface = Color(0xFFFFF9EF)
private val Ink = Color(0xFF26170F)
private val Muted = Color(0xFF5A4636)
private val Hair = Color(0xFFD9C6A6)
private val Gold = Color(0xFFC9993A)
private val Maroon = Color(0xFF7B1F2B)
private val Green = Color(0xFF2F6A48)
private val Cream = Color(0xFFFFF6EA)
private val TintFam = Color(0xFFF5D3DD)
private val TintShloka = Color(0xFFF8E6B5)
private val TintSank = Color(0xFFD6E8CF)
private val India = ZoneId.of("Asia/Kolkata")

private val relations = listOf(
    "amma", "nanna", "wife", "husband", "son", "daughter",
    "grandmother", "grandfather", "brother", "sister", "friend", "other",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KutumbamScreen(
    settings: AppSettings,
    repository: ContentRepository,
    household: HouseholdRepository,
    onBack: () -> Unit,
    onHome: () -> Unit,
    openBirthId: String = "",
) {
    val people by household.people().collectAsState(initial = emptyList())
    val days by household.days().collectAsState(initial = emptyList())
    var master by remember { mutableStateOf<Master?>(null) }
    var pack by remember { mutableStateOf<FamilyPack?>(null) }
    var byDate by remember { mutableStateOf<Map<String, CalendarDay>>(emptyMap()) }
    val today = panchangamDate(settings.debugToday)
    LaunchedEffect(settings.cityId, settings.debugToday) {
        master = repository.master()
        pack = repository.familyPack()
        byDate = carriedDays(repository, settings.cityId, today).associateBy { it.date }
    }
    var page by remember { mutableStateOf<KutPage>(KutPage.List) }
    var sheet by remember { mutableStateOf(SheetKind.None) }
    var birthOpened by remember { mutableStateOf(false) }
    LaunchedEffect(openBirthId, people) {
        if (!birthOpened && openBirthId.isNotBlank() && people.any { it.id == openBirthId }) {
            page = KutPage.Person(openBirthId)
            sheet = SheetKind.Birth
            birthOpened = true
        }
    }
    var saved by remember { mutableStateOf(R.string.kut_person_saved) }
    val scope = rememberCoroutineScope()
    val lang = settings.language()
    val view = settings.infoView()
    val book = master
    Box(Modifier.fillMaxSize().background(Base)) {
        HomeCreeper(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            when (val here = page) {
                KutPage.List -> PeoplePage(people, days, today, byDate, lang, onBack, onHome, { page = KutPage.Person(it) }) {
                    sheet = SheetKind.AddPerson
                }
                is KutPage.Person -> {
                    val person = people.firstOrNull { it.id == here.id }
                    if (person == null) {
                        page = KutPage.List
                    } else {
                        PersonPage(
                            person, days.filter { it.personId == person.id }, book, lang, view, today, byDate,
                            onBack = { page = KutPage.List },
                            onHome = onHome,
                            onDay = { page = KutPage.Occasion(it) },
                            onBirth = { sheet = SheetKind.Birth },
                            onAdd = { sheet = SheetKind.AddOccasion },
                        )
                    }
                }
                is KutPage.Occasion -> {
                    val day = days.firstOrNull { it.id == here.dayId }
                    val person = people.firstOrNull { it.id == day?.personId }
                    if (day == null || person == null) {
                        page = KutPage.List
                    } else {
                        OccasionPage(
                            person, day, book, pack, settings, lang, view, today, byDate,
                            onBack = { page = KutPage.Person(person.id) },
                            onHome = onHome,
                            onRemind = { next ->
                                scope.launch { household.saveDay(day.copy(remind = next)) }
                            },
                        )
                    }
                }
            }
        }
    }
    val open = sheet != SheetKind.None
    if (open && book != null) {
        val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { sheet = SheetKind.None },
            sheetState = state,
            containerColor = Surface,
        ) {
            when (sheet) {
                SheetKind.AddPerson -> AddPersonSheet(book, lang, settings.cityId, onCancel = { sheet = SheetKind.None }) { person ->
                    scope.launch {
                        household.savePerson(person)
                        saved = R.string.kut_person_saved
                        sheet = SheetKind.Saved
                        page = KutPage.Person(person.id)
                    }
                }
                SheetKind.AddOccasion -> {
                    val who = (page as? KutPage.Person)?.id?.let { id -> people.firstOrNull { it.id == id } }
                    if (who == null) {
                        sheet = SheetKind.None
                    } else {
                        AddOccasionSheet(who, book, lang, view, today, byDate, { sheet = SheetKind.None }) { day ->
                            scope.launch {
                                household.saveDay(day)
                                saved = R.string.kut_occ_saved
                                sheet = SheetKind.Saved
                            }
                        }
                    }
                }
                SheetKind.Birth -> {
                    val who = (page as? KutPage.Person)?.id?.let { id -> people.firstOrNull { it.id == id } }
                    if (who == null) {
                        sheet = SheetKind.None
                    } else {
                        BirthSheet(who, book, settings, lang, view, today, { sheet = SheetKind.None }) { updated ->
                            scope.launch {
                                household.savePerson(updated)
                                saved = R.string.kut_birth_done
                                sheet = SheetKind.Saved
                            }
                        }
                    }
                }
                SheetKind.Saved -> {
                    Text(stringResource(saved), color = Ink, fontSize = 26.sp, fontFamily = serif(lang), modifier = Modifier.padding(horizontal = 18.dp))
                    SheetButton(stringResource(R.string.kut_done), filled = true, onClick = { sheet = SheetKind.None }, modifier = Modifier.padding(18.dp))
                }
                SheetKind.None -> Unit
            }
        }
    }
}

private sealed interface KutPage {
    data object List : KutPage
    data class Person(val id: String) : KutPage
    data class Occasion(val dayId: String) : KutPage
}

private enum class SheetKind { None, AddPerson, AddOccasion, Birth, Saved }

@Composable
private fun PeoplePage(
    people: List<Person>,
    days: List<FamilyDay>,
    today: LocalDate,
    byDate: Map<String, CalendarDay>,
    lang: Lang,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onPerson: (String) -> Unit,
    onAdd: () -> Unit,
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        KutBar(stringResource(R.string.kut_title), stringResource(R.string.kut_sub), lang, onBack, onHome)
        people.forEach { person ->
            val mine = days.filter { it.personId == person.id }
            val next = mine.mapNotNull { day ->
                val stars = if (day.byStar) byDate.values.filter { it.nakshatra == person.nakshatra }.mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() } else emptyList()
                nextFamilyDate(day, today, stars)?.let { it to day }
            }.minByOrNull { it.first }
            PersonRow(person, mine.size, next?.second, next?.first, lang, onClick = { onPerson(person.id) })
        }
        Text(
            stringResource(R.string.kut_add),
            color = Maroon,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
                .heightIn(min = 56.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(2.dp, Gold, RoundedCornerShape(20.dp))
                .background(Surface.copy(alpha = 0.6f))
                .clickable(onClick = onAdd)
                .padding(16.dp),
        )
        Text(stringResource(R.string.kut_note), color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 14.dp, bottom = 28.dp))
    }
}

@Composable
private fun PersonRow(person: Person, count: Int, next: FamilyDay?, whenDate: LocalDate?, lang: Lang, onClick: () -> Unit) {
    val label = person.name.ifBlank { relationLabel(person.relation) }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .heightIn(min = 88.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Surface)
            .border(1.dp, Ink.copy(alpha = 0.07f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FamilyMark(markKind(person), Modifier.size(56.dp).clip(CircleShape).background(Cream).border(1.5.dp, Hair, CircleShape))
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(label, color = Ink, fontFamily = serif(lang), fontSize = 21.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val nextLine = if (next == null || whenDate == null) {
                stringResource(R.string.kut_no_days)
            } else {
                kindLabel(next.kind) + " · " + whenDate.format(DateTimeFormatter.ofPattern("EEE d MMM", locale(lang)))
            }
            Text(nextLine, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
        }
        Text(
            if (count == 1) stringResource(R.string.kut_days_one, count) else stringResource(R.string.kut_days_many, count),
            color = Muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun PersonPage(
    person: Person,
    days: List<FamilyDay>,
    master: Master?,
    lang: Lang,
    view: TextView,
    today: LocalDate,
    byDate: Map<String, CalendarDay>,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onDay: (String) -> Unit,
    onBirth: () -> Unit,
    onAdd: () -> Unit,
) {
    val name = person.name.ifBlank { relationLabel(person.relation) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        KutBar(name, null, lang, onBack, onHome, backWord = stringResource(R.string.kut_title))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Surface).border(1.dp, Ink.copy(alpha = 0.07f), RoundedCornerShape(20.dp)).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FamilyMark(markKind(person), Modifier.size(72.dp).clip(CircleShape).background(Cream).border(1.5.dp, Hair, CircleShape))
            Column(Modifier.padding(start = 14.dp)) {
                Text(name, color = Ink, fontFamily = serif(lang), fontSize = 26.sp)
                Text(relationLabel(person.relation) + " · " + birthLine(person, lang), color = Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    starLine(person, master, lang, view),
                    color = Ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp).clip(RoundedCornerShape(999.dp)).background(Cream).border(1.dp, Hair, RoundedCornerShape(999.dp)).padding(horizontal = 10.dp, vertical = 6.dp),
                )
                Text(
                    if (person.birthDate.isBlank()) stringResource(R.string.kut_birth_add) else stringResource(R.string.kut_birth_edit),
                    color = Maroon,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp).heightIn(min = 48.dp).clickable(onClick = onBirth),
                )
            }
        }
        Text(stringResource(R.string.kut_days), color = Ink, fontFamily = serif(lang), fontSize = 20.sp, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
        if (days.isEmpty()) {
            Text(stringResource(R.string.kut_add_first), color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
        days.forEach { day ->
            OccasionCard(person, day, master, lang, view, today, byDate) { onDay(day.id) }
        }
        Text(
            stringResource(R.string.kut_add_occ),
            color = Maroon,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 28.dp).heightIn(min = 56.dp).clip(RoundedCornerShape(20.dp)).border(2.dp, Gold, RoundedCornerShape(20.dp)).clickable(onClick = onAdd).padding(16.dp),
        )
    }
}

@Composable
private fun OccasionCard(
    person: Person,
    day: FamilyDay,
    master: Master?,
    lang: Lang,
    view: TextView,
    today: LocalDate,
    byDate: Map<String, CalendarDay>,
    onClick: () -> Unit,
) {
    val tint = when (day.kind) {
        "wedding" -> TintShloka
        "remembrance" -> TintSank
        else -> TintFam
    }
    val whenDate = nextDate(person, day, today, byDate)
    val tithi = tithiLine(master, day, person, byDate, lang, view, today, stringResource(R.string.kut_verify))
    Column(
        Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(RoundedCornerShape(20.dp)).background(tint).clickable(onClick = onClick).padding(14.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(kindLabel(day.kind), color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(kindLabel(day.kind), color = Ink, fontFamily = serif(lang), fontSize = 22.sp)
            }
            Text(
                if (day.byStar) stringResource(R.string.kut_chip_tithi) else stringResource(R.string.kut_chip_date),
                modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Cream).border(1.dp, Hair, RoundedCornerShape(999.dp)).padding(horizontal = 10.dp, vertical = 4.dp),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            )
        }
        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Fact(stringResource(R.string.kut_tithi), tithi, Modifier.weight(1f))
            Fact(stringResource(R.string.kut_english), whenDate?.format(DateTimeFormatter.ofPattern("EEE d MMM", locale(lang))).orEmpty(), Modifier.weight(1f))
        }
        Text(stringResource(R.string.kut_reminds, joinedRemind(day.remind)), color = Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))
    }
}

@Composable
private fun OccasionPage(
    person: Person,
    day: FamilyDay,
    master: Master?,
    pack: FamilyPack?,
    settings: AppSettings,
    lang: Lang,
    view: TextView,
    today: LocalDate,
    byDate: Map<String, CalendarDay>,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onRemind: (String) -> Unit,
) {
    var ideas by remember { mutableStateOf(false) }
    val name = person.name.ifBlank { relationLabel(person.relation) }
    val whenDate = nextDate(person, day, today, byDate)
    val wish = pack?.wishes?.firstOrNull { it.occasion == day.kind }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        KutBar(kindLabel(day.kind), whenDate?.format(DateTimeFormatter.ofPattern("EEE d MMM", locale(lang))), lang, onBack, onHome, backWord = name)
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(if (day.kind == "wedding") TintShloka else if (day.kind == "remembrance") TintSank else TintFam).padding(14.dp)) {
            Text(kindLabel(day.kind) + " · " + name, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            wish?.let {
                Text(it.line(lang, settings.stateCode), color = Color(0xFF5A1520), fontSize = 19.sp, modifier = Modifier.padding(top = 6.dp))
            }
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Fact(stringResource(R.string.kut_tithi), tithiLine(master, day, person, byDate, lang, view, today, stringResource(R.string.kut_verify)), Modifier.weight(1f))
                Fact(stringResource(R.string.kut_english), whenDate?.format(DateTimeFormatter.ofPattern("EEE d MMM yyyy", locale(lang))).orEmpty(), Modifier.weight(1f))
            }
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Fact(stringResource(R.string.kut_star), if (person.timeKnown && person.nakshatra > 0) starOnly(person, master, lang, view) else stringResource(R.string.kut_birth_add), Modifier.weight(1f))
                Fact(stringResource(R.string.kut_rashi), if (person.rashi > 0 && master != null) Labels.rashi(master, person.rashi, view, lang) else "—", Modifier.weight(1f))
            }
            if (day.kind == "birthday" || day.kind == "wedding") {
                Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SheetButton(stringResource(R.string.kut_ideas), filled = false, onClick = { ideas = !ideas }, modifier = Modifier.weight(1f))
                    SheetButton(stringResource(R.string.share_wishes), filled = true, onClick = {
                        shareText(wish?.line(lang, settings.stateCode).orEmpty())
                    }, modifier = Modifier.weight(1f))
                }
            }
            if (ideas) {
                pack?.acts?.filter { it.occasion == day.kind }?.forEach { act ->
                    Text(act.pick(lang), color = Ink, fontSize = 15.sp, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
        Text(stringResource(R.string.kut_reminder), color = Ink, fontFamily = serif(lang), fontSize = 20.sp, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Surface).padding(horizontal = 14.dp)) {
            listOf("week", "day", "three", "on").forEach { id ->
                val on = day.remind.split(',').map { it.trim() }.contains(id) || (id == "three" && day.remind == "three")
                Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(remindLabel(id), color = Ink, fontWeight = FontWeight.SemiBold)
                    Switch(checked = on, onCheckedChange = {
                        val set = day.remind.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toMutableSet()
                        if (it) set += id else set -= id
                        onRemind(set.joinToString(",").ifBlank { "on" })
                    })
                }
            }
        }
        Text(stringResource(R.string.kut_remind_note), color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 14.dp))
    }
}

@Composable
private fun AddPersonSheet(master: Master, lang: Lang, cityId: String, onCancel: () -> Unit, onSave: (Person) -> Unit) {
    var step by remember { mutableStateOf(1) }
    var relation by remember { mutableStateOf("other") }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("adult") }
    Text(stringResource(R.string.kut_add_title), color = Ink, fontFamily = serif(lang), fontSize = 26.sp, modifier = Modifier.padding(horizontal = 18.dp))
    Text(if (step == 1) stringResource(R.string.kut_who, 1) else stringResource(R.string.kut_age_step, 2), color = Muted, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
    if (step == 1) {
        Text(stringResource(R.string.kut_relation), color = Muted, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 18.dp))
        ChipWrap(labeled(relations) { relationLabel(it) }, relation) { relation = it }
        Text(stringResource(R.string.kut_name_optional), color = Muted, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
        Field(name, stringResource(R.string.kut_name_hint)) { if (it.length <= 30) name = it }
        Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SheetButton(stringResource(R.string.kut_cancel), false, onCancel, Modifier.weight(1f))
            SheetButton(stringResource(R.string.kut_next), true, { step = 2 }, Modifier.weight(1f))
        }
    } else {
        ChipWrap(labeled(listOf("child", "adult", "elder")) { ageWord(it) }, age) { age = it }
        Text(stringResource(R.string.kut_age_hint), color = Muted, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
        Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SheetButton(stringResource(R.string.back), false, { step = 1 }, Modifier.weight(1f))
            SheetButton(stringResource(R.string.fam_save), true, {
                val city = master.cities.firstOrNull { it.id == cityId }
                    ?: master.cities.firstOrNull { it.id == "hyderabad" }
                    ?: master.cities.firstOrNull()
                onSave(
                    Person(
                        id = UUID.randomUUID().toString(),
                        name = name.trim(),
                        relation = relation,
                        age = age,
                        placeId = city?.id.orEmpty(),
                        placeName = city?.name?.pick(lang).orEmpty(),
                        lat = city?.lat ?: 0.0,
                        lon = city?.lon ?: 0.0,
                        tz = India.id,
                    ),
                )
            }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun AddOccasionSheet(
    person: Person,
    master: Master,
    lang: Lang,
    view: TextView,
    today: LocalDate,
    byDate: Map<String, CalendarDay>,
    onCancel: () -> Unit,
    onSave: (FamilyDay) -> Unit,
) {
    var step by remember { mutableStateOf(1) }
    var kind by remember { mutableStateOf("birthday") }
    var year by remember { mutableStateOf(today.year) }
    var month by remember { mutableStateOf(today.monthValue) }
    var day by remember { mutableStateOf(today.dayOfMonth.coerceAtMost(YearMonth.of(today.year, today.monthValue).lengthOfMonth())) }
    var hourText by remember { mutableStateOf("") }
    var minuteText by remember { mutableStateOf("") }
    var pm by remember { mutableStateOf(false) }
    var reminds by remember { mutableStateOf(setOf("three", "on")) }
    val date = runCatching { LocalDate.of(year, month, day.coerceIn(1, YearMonth.of(year, month).lengthOfMonth())) }.getOrNull()
    val time = parseTime(hourText, minuteText, pm)
    Text(stringResource(R.string.kut_occ_title), color = Ink, fontFamily = serif(lang), fontSize = 26.sp, modifier = Modifier.padding(horizontal = 18.dp))
    Text(
        when (step) { 1 -> stringResource(R.string.kut_occ_1); 2 -> stringResource(R.string.kut_occ_2); else -> stringResource(R.string.kut_occ_3) },
        color = Muted, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
    )
    when (step) {
        1 -> {
            ChipWrap(labeled(listOf("birthday", "wedding", "remembrance", "other")) { kindLabel(it) }, kind) { kind = it }
            Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SheetButton(stringResource(R.string.kut_cancel), false, onCancel, Modifier.weight(1f))
                SheetButton(stringResource(R.string.kut_next), true, { step = 2 }, Modifier.weight(1f))
            }
        }
        2 -> {
            DateMenus(year, month, day, 1900, today.year + 5, lang, { year = it }, { month = it }, { day = it })
            Text(stringResource(R.string.kut_time), color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
            TimeRow(hourText, minuteText, pm, { hourText = it }, { minuteText = it }, { pm = it })
            if (date != null) {
                val line = tithiFor(master, date, time, byDate, lang, view, person, stringResource(R.string.kut_verify))
                Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).border(1.5.dp, Gold, RoundedCornerShape(16.dp)).padding(12.dp)) {
                    Text(stringResource(R.string.kut_tithi), color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(line, color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                    Text(stringResource(R.string.kut_tithi_hint), color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                }
            }
            Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SheetButton(stringResource(R.string.back), false, { step = 1 }, Modifier.weight(1f))
                SheetButton(stringResource(R.string.kut_next), true, { if (date != null) step = 3 }, Modifier.weight(1f))
            }
        }
        else -> {
            Text(stringResource(R.string.kut_remind), color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp))
            ChipMulti(labeled(listOf("week", "day", "three", "on")) { remindLabel(it) }, reminds) { id ->
                reminds = if (id in reminds) reminds - id else reminds + id
            }
            Column(Modifier.padding(18.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(1.5.dp, Hair, RoundedCornerShape(18.dp)).padding(14.dp)) {
                Text(kindLabel(kind) + " · " + person.name.ifBlank { relationLabel(person.relation) }, color = Ink, fontFamily = serif(lang), fontSize = 20.sp)
                PreviewRow(stringResource(R.string.kut_tithi), if (date == null) "" else tithiFor(master, date, time, byDate, lang, view, person, stringResource(R.string.kut_verify)))
                PreviewRow(stringResource(R.string.kut_english), date?.format(DateTimeFormatter.ofPattern("EEE d MMM", locale(lang))).orEmpty())
                PreviewRow(stringResource(R.string.kut_reminder), joinedRemind(reminds.joinToString(",")))
            }
            Row(Modifier.padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SheetButton(stringResource(R.string.back), false, { step = 2 }, Modifier.weight(1f))
                SheetButton(stringResource(R.string.fam_save), true, {
                    val chosen = date ?: return@SheetButton
                    onSave(
                        FamilyDay(
                            id = UUID.randomUUID().toString(),
                            personId = person.id,
                            kind = kind,
                            date = chosen.toString(),
                            byStar = kind != "wedding",
                            remind = reminds.joinToString(",").ifBlank { "on" },
                            time = time?.toString().orEmpty(),
                        ),
                    )
                }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun BirthSheet(
    person: Person,
    master: Master,
    settings: AppSettings,
    lang: Lang,
    view: TextView,
    today: LocalDate,
    onCancel: () -> Unit,
    onSave: (Person) -> Unit,
) {
    val existing = runCatching { LocalDate.parse(person.birthDate) }.getOrNull()
    var year by remember { mutableStateOf(existing?.year ?: 1960.coerceAtMost(today.year)) }
    var month by remember { mutableStateOf(existing?.monthValue ?: 1) }
    var day by remember { mutableStateOf(existing?.dayOfMonth ?: 1) }
    var hourText by remember { mutableStateOf(person.birthTime.take(2).toIntOrNull()?.let { from24(it).first.toString() }.orEmpty()) }
    var minuteText by remember { mutableStateOf(person.birthTime.drop(3).take(2)) }
    var pm by remember { mutableStateOf(person.birthTime.take(2).toIntOrNull()?.let { from24(it).second } ?: false) }
    var unknown by remember { mutableStateOf(person.birthDate.isNotBlank() && !person.timeKnown) }
    var query by remember { mutableStateOf("") }
    var place by remember {
        mutableStateOf(
            master.cities.firstOrNull { it.id == person.placeId }
                ?: master.cities.firstOrNull { it.id == settings.cityId }
                ?: master.cities.firstOrNull { it.id == "hyderabad" },
        )
    }
    val date = runCatching { LocalDate.of(year, month, day.coerceIn(1, YearMonth.of(year, month).lengthOfMonth())) }.getOrNull()
    val time = if (unknown) null else parseTime(hourText, minuteText, pm)
    val block = when {
        date == null -> null
        date.isBefore(LocalDate.of(1900, 1, 1)) -> stringResource(R.string.kut_too_early)
        date.isAfter(today) -> stringResource(R.string.kut_future)
        unknown -> stringResource(R.string.kut_need_time)
        time == null -> stringResource(R.string.kut_need_time)
        else -> null
    }
    val chart = if (block == null && date != null && time != null) readBirth(date.atTime(time), India) else null
    Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 18.dp)) {
        Text(stringResource(R.string.kut_birth_title), color = Ink, fontFamily = serif(lang), fontSize = 26.sp, modifier = Modifier.padding(horizontal = 18.dp))
        Text(stringResource(R.string.kut_birth_hint), color = Muted, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp))
        Text(stringResource(R.string.kut_date), color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp))
        DateMenus(year, month, day, 1900, today.year, lang, { year = it }, { month = it }, { day = it })
        Text(stringResource(R.string.kut_time), color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
        if (!unknown) TimeRow(hourText, minuteText, pm, { hourText = it }, { minuteText = it }, { pm = it })
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp).heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.kut_dont_know), color = Ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Switch(checked = unknown, onCheckedChange = { unknown = it })
        }
        Text(stringResource(R.string.kut_place), color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp))
        Field(query, place?.name?.pick(lang) ?: stringResource(R.string.kut_change_place)) { query = it }
        val matches = if (query.isBlank()) emptyList() else master.cities.filter { city ->
            val n = city.name
            listOf(n.en, n.te, n.hi).any { it?.contains(query, ignoreCase = true) == true }
        }.take(6)
        matches.forEach { city ->
            Text(
                city.name.pick(lang),
                color = Ink,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { place = city; query = "" }.padding(horizontal = 18.dp, vertical = 12.dp),
            )
        }
        Text(stringResource(R.string.kut_change_place), color = Maroon, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp))
        Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).border(1.5.dp, Gold, RoundedCornerShape(16.dp)).padding(12.dp)) {
            Text(stringResource(R.string.kut_star) + " · " + stringResource(R.string.kut_tithi), color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(
                block ?: chartLine(chart, master, lang, view),
                color = Ink,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp),
            )
            Text(stringResource(R.string.kut_engine_note), color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
        }
        Row(Modifier.padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SheetButton(stringResource(R.string.kut_cancel), false, onCancel, Modifier.weight(1f))
            SheetButton(stringResource(R.string.fam_save), true, {
                val chosen = date ?: return@SheetButton
                if (chosen.year < 1900 || chosen.isAfter(today)) return@SheetButton
                val city = place ?: master.cities.firstOrNull { it.id == "hyderabad" }
                val clock = if (unknown) null else time
                val read = if (clock == null) null else readBirth(chosen.atTime(clock), India)
                onSave(
                    person.copy(
                        birthDate = chosen.toString(),
                        birthTime = clock?.toString().orEmpty(),
                        timeKnown = clock != null,
                        placeId = city?.id ?: person.placeId,
                        placeName = city?.name?.pick(lang) ?: person.placeName,
                        lat = city?.lat ?: person.lat,
                        lon = city?.lon ?: person.lon,
                        tz = India.id,
                        nakshatra = read?.nakshatra ?: 0,
                        pada = read?.pada ?: 0,
                        rashi = read?.rashiMoon ?: 0,
                        sunRashi = read?.rashiSun ?: 0,
                        tithiNo = read?.tithiNo ?: 0,
                        engineVersion = if (read == null) "" else BIRTH_ENGINE,
                        nearEdge = read?.nearEdge == true,
                    ),
                )
            }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun KutBar(title: String, sub: String?, lang: Lang, onBack: () -> Unit, onHome: () -> Unit, backWord: String = stringResource(R.string.back)) {
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("‹ $backWord", color = Maroon, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(110.dp).heightIn(min = 56.dp).clip(RoundedCornerShape(14.dp)).background(Surface.copy(alpha = 0.85f)).clickable(onClick = onBack).padding(10.dp))
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, color = Ink, fontFamily = serif(lang), fontSize = 22.sp, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!sub.isNullOrBlank()) Text(sub, color = Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Row(Modifier.heightIn(min = 56.dp).clip(RoundedCornerShape(14.dp)).background(Surface.copy(alpha = 0.85f)).clickable(onClick = onHome).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Home, contentDescription = stringResource(R.string.home), tint = Maroon)
        }
    }
}

@Composable
private fun DateMenus(year: Int, month: Int, day: Int, firstYear: Int, lastYear: Int, lang: Lang, onYear: (Int) -> Unit, onMonth: (Int) -> Unit, onDay: (Int) -> Unit) {
    val loc = locale(lang)
    val months = java.time.Month.values().map { it.value.toString() to it.getDisplayName(java.time.format.TextStyle.SHORT, loc) }
    val length = YearMonth.of(year, month).lengthOfMonth()
    Row(Modifier.padding(horizontal = 18.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MenuField(year.toString(), (lastYear downTo firstYear).map { it.toString() to it.toString() }, { onYear(it.toInt()) }, Modifier.weight(1.2f))
        MenuField(months.first { it.first == month.toString() }.second, months, { onMonth(it.toInt()) }, Modifier.weight(1f))
        MenuField(day.coerceAtMost(length).toString(), (1..length).map { it.toString() to it.toString() }, { onDay(it.toInt()) }, Modifier.weight(0.8f))
    }
}

@Composable
private fun labeled(ids: List<String>, label: @Composable (String) -> String): List<Pair<String, String>> {
    val out = ArrayList<Pair<String, String>>(ids.size)
    for (id in ids) out += id to label(id)
    return out
}

@Composable
private fun joinedRemind(remind: String): String {
    val ids = remind.split(',').map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("on") }
    val labels = ArrayList<String>(ids.size)
    for (id in ids) labels += remindLabel(id)
    return labels.joinToString(", ")
}

@Composable
private fun MenuField(value: String, options: List<Pair<String, String>>, onPick: (String) -> Unit, modifier: Modifier) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        Text(value, color = Ink, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFFFFFDF8)).border(1.5.dp, Hair, RoundedCornerShape(16.dp)).clickable { open = true }.padding(14.dp))
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { (id, label) ->
                DropdownMenuItem(text = { Text(label) }, onClick = { onPick(id); open = false })
            }
        }
    }
}

@Composable
private fun TimeRow(hour: String, minute: String, pm: Boolean, onHour: (String) -> Unit, onMinute: (String) -> Unit, onPm: (Boolean) -> Unit) {
    Row(Modifier.padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Field(hour, stringResource(R.string.kut_hour), Modifier.weight(1f)) { if (it.length <= 2 && it.all(Char::isDigit)) onHour(it) }
        Field(minute, stringResource(R.string.kut_minute), Modifier.weight(1f)) { if (it.length <= 2 && it.all(Char::isDigit)) onMinute(it) }
        ChipWrap(listOf("am" to stringResource(R.string.kut_am), "pm" to stringResource(R.string.kut_pm)), if (pm) "pm" else "am") { onPm(it == "pm") }
    }
}

@Composable
private fun Field(value: String, hint: String, modifier: Modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp), onChange: (String) -> Unit) {
    BasicTextField(
        value = value,
        onValueChange = onChange,
        textStyle = androidx.compose.ui.text.TextStyle(color = Ink, fontSize = 16.sp, fontFamily = InterFamily),
        modifier = modifier.heightIn(min = 56.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFFFFFDF8)).border(1.5.dp, Hair, RoundedCornerShape(16.dp)).padding(14.dp),
        decorationBox = { inner ->
            if (value.isEmpty()) Text(hint, color = Muted, fontSize = 15.sp)
            inner()
        },
    )
}

@Composable
private fun ChipWrap(options: List<Pair<String, String>>, selected: String, onPick: (String) -> Unit) {
    Row(Modifier.padding(horizontal = 18.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // wrap by flowing into a column of rows of chips via a simple flow-like column
    }
    Column(Modifier.padding(horizontal = 18.dp)) {
        options.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                row.forEach { (id, label) ->
                    val on = id == selected
                    Text(
                        label,
                        color = if (on) Cream else Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(999.dp)).background(if (on) Maroon else Surface).border(1.5.dp, if (on) Maroon else Hair, RoundedCornerShape(999.dp)).clickable { onPick(id) }.padding(horizontal = 14.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ChipMulti(options: List<Pair<String, String>>, selected: Set<String>, onToggle: (String) -> Unit) {
    Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
        options.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                row.forEach { (id, label) ->
                    val on = id in selected
                    Text(
                        label,
                        color = if (on) Cream else Ink,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(999.dp)).background(if (on) Maroon else Surface).border(1.5.dp, if (on) Maroon else Hair, RoundedCornerShape(999.dp)).clickable { onToggle(id) }.padding(horizontal = 14.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetButton(label: String, filled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        label,
        color = if (filled) Cream else Maroon,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = modifier.heightIn(min = 56.dp).clip(RoundedCornerShape(18.dp)).background(if (filled) Maroon else Color.Transparent).border(if (filled) 0.dp else 2.dp, Maroon, RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(14.dp),
    )
}

@Composable
private fun Fact(label: String, value: String, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(Cream.copy(alpha = 0.85f)).border(1.dp, Hair, RoundedCornerShape(14.dp)).padding(8.dp)) {
        Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun PreviewRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Muted, fontWeight = FontWeight.SemiBold)
        Text(value, color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun FamilyMark(kind: String, modifier: Modifier) {
    val skin = Color(0xFFE8B98A)
    val hair = if (kind.startsWith("elder")) Color(0xFFBFB6AA) else Color(0xFF2A1A12)
    val body = when {
        kind == "child" -> Gold
        kind.endsWith("f") -> Color(0xFFB8476A)
        kind == "elder-f" -> Maroon
        else -> Color(0xFF2F6E74)
    }
    Canvas(modifier) {
        val cx = size.width / 2f
        val r = size.minDimension * if (kind == "child") 0.16f else 0.18f
        val hy = size.height * if (kind == "child") 0.42f else 0.38f
        val path = Path().apply {
            moveTo(cx - r * 1.6f, size.height * 0.92f)
            quadraticTo(cx, hy + r * 2.2f, cx + r * 1.6f, size.height * 0.92f)
            close()
        }
        drawPath(path, body)
        drawPath(path, Ink, style = Stroke(1.4f))
        drawCircle(skin, r, Offset(cx, hy))
        drawCircle(Ink, r, Offset(cx, hy), style = Stroke(1.4f))
        drawCircle(hair, r * 0.95f, Offset(cx, hy - r * 0.55f))
        if (kind.endsWith("f") || kind == "elder-f") drawCircle(hair, r * 0.35f, Offset(cx, hy - r * 1.25f))
        drawCircle(Ink, r * 0.12f, Offset(cx - r * 0.32f, hy))
        drawCircle(Ink, r * 0.12f, Offset(cx + r * 0.32f, hy))
    }
}

@Composable
private fun relationLabel(id: String): String = when (id) {
    "amma" -> stringResource(R.string.rel_amma)
    "nanna" -> stringResource(R.string.rel_nanna)
    "wife" -> stringResource(R.string.rel_wife)
    "husband" -> stringResource(R.string.rel_husband)
    "son" -> stringResource(R.string.rel_son)
    "daughter" -> stringResource(R.string.rel_daughter)
    "brother" -> stringResource(R.string.rel_brother)
    "sister" -> stringResource(R.string.rel_sister)
    "grandmother" -> stringResource(R.string.rel_grandmother)
    "grandfather" -> stringResource(R.string.rel_grandfather)
    "friend" -> stringResource(R.string.rel_friend)
    else -> stringResource(R.string.rel_other)
}

@Composable
private fun kindLabel(id: String): String = when (id) {
    "birthday" -> stringResource(R.string.kind_birthday)
    "wedding" -> stringResource(R.string.kind_wedding)
    "remembrance" -> stringResource(R.string.kind_remembrance)
    else -> stringResource(R.string.kind_other)
}

@Composable
private fun remindLabel(id: String): String = when (id) {
    "week" -> stringResource(R.string.remind_week)
    "day" -> stringResource(R.string.remind_day)
    "on" -> stringResource(R.string.remind_on)
    else -> stringResource(R.string.remind_three)
}

@Composable
private fun ageWord(id: String): String = when (id) {
    "child" -> stringResource(R.string.kut_child)
    "elder" -> stringResource(R.string.kut_elder)
    else -> stringResource(R.string.kut_adult)
}

@Composable
private fun birthLine(person: Person, lang: Lang): String {
    val date = runCatching { LocalDate.parse(person.birthDate) }.getOrNull() ?: return stringResource(R.string.kut_birth_missing)
    val shown = date.format(DateTimeFormatter.ofPattern("d MMM yyyy", locale(lang)))
    val time = if (person.timeKnown && person.birthTime.isNotBlank()) person.birthTime else ""
    val place = person.placeName
    return listOf(shown, time, place).filter { it.isNotBlank() }.joinToString(", ")
}

@Composable
private fun starLine(person: Person, master: Master?, lang: Lang, view: TextView): String {
    if (person.birthDate.isBlank()) return stringResource(R.string.kut_need_time)
    if (!person.timeKnown || person.nakshatra <= 0 || master == null) return stringResource(R.string.kut_need_time)
    val line = chartLine(
        BirthChart(person.tithiNo, person.nakshatra, person.pada, person.rashi, person.sunRashi, 0.0, person.nearEdge),
        master, lang, view,
    )
    return line
}

@Composable
private fun starOnly(person: Person, master: Master?, lang: Lang, view: TextView): String {
    if (master == null || person.nakshatra <= 0) return ""
    val name = master.nakshatras.firstOrNull { it.n == person.nakshatra }?.name?.pick(view, lang).orEmpty()
    return "$name · ${person.pada}"
}

@Composable
private fun chartLine(chart: BirthChart?, master: Master, lang: Lang, view: TextView): String {
    if (chart == null) return ""
    val star = master.nakshatras.firstOrNull { it.n == chart.nakshatra }?.name?.pick(view, lang).orEmpty()
    val rashi = Labels.rashi(master, chart.rashiMoon, view, lang)
    val tithi = tithiName(master, chart.tithiNo, view, lang)
    val line = stringResource(R.string.kut_star_line, star, chart.pada, rashi, tithi)
    return if (chart.nearEdge) "$line · ${stringResource(R.string.kut_verify)}" else line
}

private fun tithiName(master: Master, no: Int, view: TextView, lang: Lang): String {
    if (no !in 1..30) return ""
    val day = CalendarDay("", "", "", no, nakshatra = 1, masa = 1, adhika = false, moonRashi = 1, moonPct = 0)
    return Labels.tithi(master, day, view, lang)
}

private fun tithiLine(master: Master?, day: FamilyDay, person: Person, byDate: Map<String, CalendarDay>, lang: Lang, view: TextView, today: LocalDate, verify: String): String {
    if (master == null) return ""
    val date = runCatching { LocalDate.parse(day.date) }.getOrNull() ?: return ""
    val next = nextAnniversary(date, today)
    val cal = byDate[next.toString()] ?: byDate[date.toString()]
    val time = runCatching { LocalTime.parse(day.time) }.getOrNull()
    if (cal != null && time == null) {
        val masa = Labels.masa(master, cal, view, lang)
        val tithi = Labels.tithi(master, cal, view, lang)
        return if (masa.isBlank()) tithi else "$masa · $tithi"
    }
    return tithiFor(master, date, time, byDate, lang, view, person, verify)
}

private fun tithiFor(master: Master, date: LocalDate, time: LocalTime?, byDate: Map<String, CalendarDay>, lang: Lang, view: TextView, person: Person, verify: String): String {
    val cal = byDate[date.toString()]
    if (cal != null && time == null) {
        val masa = Labels.masa(master, cal, view, lang)
        val tithi = Labels.tithi(master, cal, view, lang)
        return if (masa.isBlank()) tithi else "$masa · $tithi"
    }
    val zone = runCatching { ZoneId.of(person.tz) }.getOrDefault(India)
    val chart = readBirth(date.atTime(time ?: LocalTime.NOON), zone)
    val name = tithiName(master, chart.tithiNo, view, lang)
    return if (chart.nearEdge && verify.isNotBlank()) "$name · $verify" else name
}

private fun nextDate(person: Person, day: FamilyDay, today: LocalDate, byDate: Map<String, CalendarDay>): LocalDate? {
    val stars = byDate.values.filter { it.nakshatra == person.nakshatra }.mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }
    return nextFamilyDate(day, today, stars)
}

private fun parseTime(hour: String, minute: String, pm: Boolean): LocalTime? {
    val h12 = hour.toIntOrNull() ?: return null
    val m = minute.toIntOrNull() ?: return null
    if (h12 !in 1..12 || m !in 0..59) return null
    val h24 = when {
        h12 == 12 && !pm -> 0
        h12 == 12 && pm -> 12
        pm -> h12 + 12
        else -> h12
    }
    return LocalTime.of(h24, m)
}

private fun from24(hour: Int): Pair<Int, Boolean> = when {
    hour == 0 -> 12 to false
    hour == 12 -> 12 to true
    hour > 12 -> (hour - 12) to true
    else -> hour to false
}

private fun markKind(person: Person): String {
    if (person.age == "child") return "child"
    val female = person.relation in setOf("amma", "wife", "daughter", "sister", "grandmother")
    val stage = if (person.age == "elder") "elder" else "adult"
    return if (female) "$stage-f" else "$stage-m"
}

private fun serif(lang: Lang) = when (lang) {
    Lang.te -> NotoSerifTeluguFamily
    Lang.hi -> NotoSerifDevanagariFamily
    Lang.en -> CormorantFamily
}

@Composable
private fun locale(lang: Lang): Locale = when (lang) {
    Lang.te -> Locale.forLanguageTag("te")
    Lang.hi -> Locale.forLanguageTag("hi")
    Lang.en -> Locale.ENGLISH
}

