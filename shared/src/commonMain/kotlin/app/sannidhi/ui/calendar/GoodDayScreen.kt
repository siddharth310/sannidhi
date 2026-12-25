package app.sannidhi.ui.calendar

import app.sannidhi.platform.isDebugBuild

import app.sannidhi.ui.common.text

import app.sannidhi.time.*

import app.sannidhi.platform.addAllDayEvent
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.sannidhi.content.ContentRepository
import app.sannidhi.content.KeptAsideWeekday
import app.sannidhi.content.Lang
import app.sannidhi.content.MuhurtamPack
import app.sannidhi.content.VarjyamOffset
import app.sannidhi.practice.Person
import app.sannidhi.settings.AppSettings
import app.sannidhi.ui.common.TopBar
import app.sannidhi.ui.home.HomeCreeper
import app.sannidhi.ui.v4.carriedDays

private val Base = Color(0xFFEBDCC3)
private val Surface = Color(0xFFFFF9EF)
private val Ink = Color(0xFF26170F)
private val Muted = Color(0xFF5A4636)
private val Hair = Color(0xFFD9C6A6)
private val Maroon = Color(0xFF7B1F2B)
private val Gold = Color(0xFFC9993A)
private val Green = Color(0xFF2F6A48)
private val Cream = Color(0xFFFFF6EA)
private val Teal = Color(0xFF2F6E74)
private val Blue = Color(0xFF2F5F8A)
private val NotGood = Color(0xFFB3261E)
private val Grey = Color(0xFF8A8178)
private val BuyIds = setOf("vehicles", "gold", "home")
private val BuyPicks = listOf("car", "bike", "bicycle", "gold", "laptop", "land")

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
    var tillUgadi by remember { mutableStateOf(true) }
    var openMonths by remember { mutableStateOf(setOf<YearMonth>()) }
    var hits by remember { mutableStateOf<List<GoodDayHit>>(emptyList()) }
    var buyRows by remember { mutableStateOf<List<BuyDay>>(emptyList()) }
    var kept by remember { mutableStateOf<List<KeptAsideWeekday>>(emptyList()) }
    var varjyam by remember { mutableStateOf<List<VarjyamOffset>>(emptyList()) }
    var nakIds by remember { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var openDay by remember { mutableStateOf<LocalDate?>(null) }
    var reasonDay by remember { mutableStateOf<BuyDay?>(null) }
    val today = panchangamDate(settings.debugToday)
    LaunchedEffect(settings.cityId, settings.debugToday) {
        pack = repository.muhurtam()
        val stars = repository.master().nakshatras
        numbers = stars.associate { it.id to it.n }
        nakIds = stars.associate { it.n to it.id }
        days = carriedDays(repository, settings.cityId, today)
        kept = repository.keptAsideWeekdays()
        varjyam = repository.varjyamOffsets()
    }
    val categories = pack?.categories.orEmpty()
    val shownCategories = categories.filter { if (buyTab) it.id in BuyIds else it.id !in BuyIds }
    val choices = shownCategories.flatMap { category ->
        val items = category.items
        if (items.isEmpty()) listOf(category) else items.map { item -> category.copy(id = category.id, items = listOf(item)) }
    }
    val buyChoice = if (buyTab && itemId.isNotEmpty()) buyItem(categories, itemId) else null
    val picked = choices.firstOrNull { row ->
        val item = row.items.firstOrNull()
        row.id == categoryId && (item?.id ?: "") == itemId
    } ?: choices.firstOrNull { it.id == categoryId && it.items.isEmpty() && itemId.isEmpty() }
    val choice = if (buyTab) buyChoice else picked?.items?.firstOrNull() ?: picked
    val birth = if (forPerson) birthOf(who, settings, people, numbers) else null
    val missingStar = forPerson && birth == null
    val ugadi = nextUgadi(days, today)
    LaunchedEffect(choice, span, tillUgadi, ugadi, forPerson, who, birth, days, buyTab) {
        val pickedChoice = choice
        val until = if (tillUgadi) ugadi else today.plusDays(span.toLong())
        if (pickedChoice == null || until == null) {
            hits = emptyList()
            buyRows = emptyList()
        } else if (buyTab) {
            buyRows = buyDays(
                days = days,
                today = today,
                span = span,
                starIds = pickedChoice.nakshatras.toSet(),
                weekdays = pickedChoice.weekdays.toSet(),
                specials = pickedChoice.special.toSet(),
                nakshatraNumber = numbers,
                birthStar = birth?.first,
                birthRashi = birth?.second,
                until = until,
            )
            hits = emptyList()
        } else {
            hits = findGoodDays(
                days = days,
                today = today,
                span = span,
                starIds = pickedChoice.nakshatras.toSet(),
                weekdays = pickedChoice.weekdays.toSet(),
                specials = pickedChoice.special.toSet(),
                nakshatraNumber = numbers,
                birthStar = birth?.first,
                birthRashi = birth?.second,
                until = until,
            )
            buyRows = emptyList()
        }
        openMonths = emptySet()
        openDay = null
    }
    val personName = personLabel(who, people)
    Box(Modifier.fillMaxSize().background(Base)) {
        HomeCreeper(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
            TopBar(
                "${text("gd_title")}\n${text("gd_bar_sub")}",
                onBack = { if (openDay != null) openDay = null else onBack() },
                onHome,
            )
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (isDebugBuild && pack?.status == "draft") {
                    Text(text("gd_draft"), color = Muted, style = MaterialTheme.typography.labelLarge)
                }
                SegmentTabs(
                    buy = text("gd_buy"),
                    doing = text("gd_do"),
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
                    text(if (buyTab) "gd_buying" else "gd_doing"),
                    color = Ink,
                    style = MaterialTheme.typography.titleLarge,
                )
                if (buyTab) {
                    BuyItemMenu(itemId) { pickedId ->
                        itemId = pickedId
                        categoryId = buyItem(categories, pickedId)?.let { row ->
                            categories.firstOrNull { cat -> cat.items.any { it.id == row.id } || cat.id == row.id }?.id.orEmpty()
                        }.orEmpty()
                    }
                    val reason = buyChoice?.purpose_en.orEmpty()
                    if (itemId == "laptop") {
                        Text(text("gd_laptop_confirm"), color = Muted, style = MaterialTheme.typography.bodyLarge)
                    }
                    if (itemId == "land" && buyChoice == null) {
                        Text(text("gd_land_missing"), color = Muted, style = MaterialTheme.typography.bodyLarge)
                    } else if (reason.isNotBlank()) {
                        Text(reason, color = Muted, style = MaterialTheme.typography.bodyLarge)
                    }
                } else {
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
                }
                ToggleRow(text("gd_for_person"), forPerson) { forPerson = it }
                if (forPerson) {
                    Text(text("gd_for_whom"), color = Ink, style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionChip(text("gd_me"), who == "me") { who = "me" }
                        people.forEach { person ->
                            val label = person.name.ifBlank { person.relation }
                            OptionChip(label, who == person.id) { who = person.id }
                        }
                    }
                    if (missingStar) {
                        Text(
                            text("gd_add_birth"),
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
                Text(text("gd_range"), color = Ink, style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OptionChip(text("gd_days_30"), !tillUgadi && span == 30) {
                        tillUgadi = false
                        span = 30
                    }
                    OptionChip(text("gd_days_60"), !tillUgadi && span == 60) {
                        tillUgadi = false
                        span = 60
                    }
                    OptionChip(text("gd_till_ugadi"), tillUgadi) { tillUgadi = true }
                }
                if (choice != null && buyTab) {
                    val open = openDay
                    if (open != null) {
                        val row = buyRows.firstOrNull { it.date == open }
                        if (row != null) {
                            BuyDayView(
                                row = row,
                                days = days,
                                lang = lang,
                                item = chipLabel(choice.id, categoryId),
                                personName = personName,
                                forPerson = forPerson && birth != null,
                                nature = pack?.natures.orEmpty().firstOrNull { it.id == nakIds[row.nakshatra] }?.line_en.orEmpty(),
                                purpose = choice.purpose_en,
                                times = buyDayTimes(
                                    days, row.date, kept, varjyam,
                                    pack?.wednesdayAbhijitBuyable == true,
                                ),
                                onReason = { reasonDay = row },
                            )
                        }
                    } else {
                        Text(text("gd_results"), color = Ink, style = MaterialTheme.typography.titleLarge)
                        if (buyRows.none { it.grade != BuyGrade.NotGood }) {
                            Text(text("gd_none"), color = Muted, style = MaterialTheme.typography.bodyLarge)
                        }
                        val months = buyRows.map { YearMonth.of(it.date.year, it.date.monthValue) }.distinct()
                        months.forEach { month ->
                            BuyMonthGrid(
                                month = month,
                                lang = lang,
                                rows = buyRows,
                                onDay = { day ->
                                    if (day.grade == BuyGrade.NotGood) reasonDay = day else openDay = day.date
                                },
                            )
                        }
                    }
                } else if (choice != null) {
                    Text(text("gd_results"), color = Ink, style = MaterialTheme.typography.titleLarge)
                    if (hits.isEmpty()) {
                        Text(text("gd_none"), color = Muted, style = MaterialTheme.typography.bodyLarge)
                    }
                    hitsByMonth(hits).forEach { (month, rows) ->
                        Text(
                            civilMonth(month, lang),
                            color = Ink,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        val shown = if (month in openMonths) rows else rows.take(3)
                        shown.forEach { hit ->
                            GoodDayCard(
                                hit = hit,
                                days = days,
                                lang = lang,
                                reason = if (forPerson && birth != null) {
                                    text("gd_aligned", personName)
                                } else {
                                    text("gd_reason_day", chipLabel(choice.id, categoryId))
                                },
                                title = choice.purpose_en.ifBlank { chipLabel(choice.id, categoryId) },
                            )
                        }
                        if (rows.size > 3 && month !in openMonths) {
                            Text(
                                text("gd_see_all"),
                                color = Maroon,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier
                                    .heightIn(min = 56.dp)
                                    .clickable { openMonths = openMonths + month }
                                    .padding(vertical = 16.dp),
                            )
                        }
                    }
                }
                Text(
                    text(if (forPerson) "gd_footer_person" else "gd_footer_general"),
                    color = Muted,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 24.dp),
                )
            }
        }
        val popup = reasonDay
        if (popup != null && choice != null) {
            AlertDialog(
                onDismissRequest = { reasonDay = null },
                confirmButton = {
                    TextButton(onClick = { reasonDay = null }) {
                        Text(text("gd_close"), color = Maroon)
                    }
                },
                title = { Text(text("gd_not_buy"), color = NotGood) },
                text = { Text(buyReason(popup, chipLabel(choice.id, categoryId), personName), color = Ink) },
            )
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
                text(if (best) "gd_best" else "gd_good"),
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
            text("gd_add_calendar"),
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
                    addAllDayEvent(title, start)
                }
                .padding(vertical = 16.dp),
        )
    }
}

@Composable
private fun chipLabel(id: String, categoryId: String): String = when (id) {
    "bicycle" -> text("item_bicycle")
    "bike" -> text("item_bike")
    "scooter" -> text("item_scooter")
    "car" -> text("item_car")
    "laptop" -> text("item_laptop")
    "land" -> text("item_land")
    "tractor" -> text("item_tractor")
    "silver" -> text("item_silver")
    "jewellery" -> text("item_jewellery")
    "electronics" -> text("item_electronics")
    "course" -> text("item_course")
    "exams" -> text("item_exams")
    "job" -> text("item_job")
    "business" -> text("item_business")
    "journey" -> text("item_journey")
    "gold" -> text(if (categoryId == "gold") "item_gold" else "cat_gold")
    "home" -> text(if (categoryId == "home") "item_home" else "cat_home")
    "vehicles" -> text("cat_vehicles")
    "starting" -> text("cat_starting")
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
    if (who == "me") return text("gd_me")
    val person = people.firstOrNull { it.id == who }
    return person?.name?.ifBlank { person.relation } ?: text("gd_me")
}

@Composable
private fun BuyMonthGrid(
    month: YearMonth,
    lang: Lang,
    rows: List<BuyDay>,
    onDay: (BuyDay) -> Unit,
) {
    val start = weekStart(lang)
    val byDate = rows.associateBy { it.date }
    val headers = (0 until 7).map { offset ->
        weekdayShort(DayOfWeek.of(((start.value - 1 + offset) % 7) + 1), lang)
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(civilMonth(month, lang), color = Ink, style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth()) {
            headers.forEach { label ->
                Text(label, color = Muted, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
        val blanks = leadingBlanks(month, start)
        val cells = List(blanks) { null as Int? } + (1..month.lengthOfMonth()).map { it as Int? }
        val padded = cells + List((7 - cells.size % 7) % 7) { null }
        padded.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                week.forEach { number ->
                    if (number == null) {
                        Box(Modifier.weight(1f).heightIn(min = 56.dp))
                    } else {
                        val date = month.atDay(number)
                        val row = byDate[date]
                        Column(
                            Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Surface)
                                .then(if (row != null) Modifier.clickable { onDay(row) } else Modifier)
                                .padding(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                number.toString(),
                                color = if (row?.grade == BuyGrade.NotGood) NotGood else Ink,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            val mark = when (row?.grade) {
                                BuyGrade.Best -> Teal
                                BuyGrade.Good -> Blue
                                BuyGrade.NotGood -> NotGood
                                null -> Color.Transparent
                            }
                            Box(Modifier.size(8.dp).clip(CircleShape).background(mark))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BuyItemMenu(selected: String, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val label = if (selected.isEmpty()) text("gd_pick_item") else chipLabel(selected, selected)
    Box {
        Text(
            label,
            color = Ink,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Surface)
                .border(1.5.dp, Hair, RoundedCornerShape(16.dp))
                .clickable { open = true }
                .padding(16.dp),
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            BuyPicks.forEach { id ->
                DropdownMenuItem(
                    text = { Text(chipLabel(id, id), style = MaterialTheme.typography.bodyLarge) },
                    onClick = {
                        onPick(id)
                        open = false
                    },
                    modifier = Modifier.heightIn(min = 56.dp),
                )
            }
        }
    }
}

private fun buyItem(categories: List<app.sannidhi.content.MuhurtamChoice>, id: String): app.sannidhi.content.MuhurtamChoice? {
    categories.forEach { category ->
        category.items.firstOrNull { it.id == id }?.let { return it }
        if (category.id == id && category.items.isEmpty()) return category
    }
    return null
}

@Composable
private fun BuyDayView(
    row: BuyDay,
    days: List<app.sannidhi.content.CalendarDay>,
    lang: Lang,
    item: String,
    personName: String,
    forPerson: Boolean,
    nature: String,
    purpose: String,
    times: BuyDayTimes,
    onReason: () -> Unit,
) {
    val label = when (row.grade) {
        BuyGrade.Best -> text("gd_best_item", item)
        BuyGrade.Good -> text("gd_good_item", item)
        BuyGrade.NotGood -> text("gd_not_buy")
    }
    val labelColor = if (row.grade == BuyGrade.NotGood) NotGood else Ink
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(civilDate(row.date, lang), color = Ink, style = MaterialTheme.typography.titleLarge)
        Text(
            label,
            color = labelColor,
            style = MaterialTheme.typography.titleMedium,
            modifier = if (row.grade == BuyGrade.NotGood) Modifier.clickable(onClick = onReason).heightIn(min = 56.dp) else Modifier,
        )
        Text(
            dayReason(forPerson, personName, item, nature, purpose),
            color = Ink,
            style = MaterialTheme.typography.bodyLarge,
        )
        val buy = times.buy
        if (buy == null) {
            Text(text("gd_no_shop"), color = Muted, style = MaterialTheme.typography.bodyLarge)
        } else {
            Text(
                text(
                    "gd_time_line",
                    text("gd_nalla"),
                    buyName(buy),
                    showBuyClock(buy.startMs, lang),
                    showBuyClock(buy.endMs, lang),
                ),
                color = Ink,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Text(text("gd_plan"), color = Ink, style = MaterialTheme.typography.titleMedium)
        times.plan.forEach { period ->
            Text(
                "${buyName(period)} · ${showBuyClock(period.startMs, lang)} – ${showBuyClock(period.endMs, lang)}",
                color = Ink,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Text(text("gd_timeline"), color = Ink, style = MaterialTheme.typography.titleMedium)
        val dayStart = row.date.atTime(6, 0)
        val dayEnd = row.date.atTime(22, 0)
        times.timeline.forEach { period ->
            val start = istClock(period.startMs)
            val end = istClock(period.endMs)
            if (end.isAfter(dayStart) && start.isBefore(dayEnd)) {
                val highlight = times.buy != null && period.startMs < times.buy.endMs && period.endMs > times.buy.startMs &&
                    period.kind != BuyPeriodKind.Settled
                val grey = period.kind == BuyPeriodKind.Settled
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (highlight) Gold.copy(alpha = 0.35f) else Surface)
                        .padding(12.dp),
                ) {
                    Text(
                        "${showBuyClock(period.startMs, lang)} – ${showBuyClock(period.endMs, lang)}",
                        color = if (grey) Grey else Ink,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        if (period.kind == BuyPeriodKind.Settled) {
                            "${buyName(period)} · ${text("gd_settled")}"
                        } else {
                            buyName(period)
                        },
                        color = if (grey) Grey else if (period.kind == BuyPeriodKind.Clear) Teal else Blue,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun dayReason(forPerson: Boolean, personName: String, item: String, nature: String, purpose: String): String {
    if (forPerson) return text("gd_aligned", personName)
    if (nature.isNotBlank() && purpose.isNotBlank()) return text("gd_reason_nature", nature, purpose)
    return text("gd_reason_day", item)
}

@Composable
private fun buyName(period: BuyPeriod): String = when (period.kind) {
    BuyPeriodKind.Abhijit -> text("gd_abhijit")
    BuyPeriodKind.Amrita -> text("gd_amrita")
    BuyPeriodKind.Clear -> text("gd_nalla")
    BuyPeriodKind.Settled -> when (period.name) {
        "rahu" -> text("gd_rahu")
        "yamagandam" -> text("gd_yamagandam")
        "gulika" -> text("gd_gulikai")
        "durmuhurtam" -> text("gd_durmuhurtam")
        "varjyam" -> text("gd_varjyam")
        else -> period.name
    }
}

@Composable
private fun buyReason(day: BuyDay, item: String, personName: String): String = when (day.why) {
    BuyWhy.Rikta -> text("gd_why_rikta")
    BuyWhy.Amavasya -> text("gd_why_amavasya")
    BuyWhy.Nakshatra -> text("gd_why_star", item)
    BuyWhy.Tara -> text("gd_why_tara", personName)
    BuyWhy.Chandra -> text("gd_why_chandra", personName)
    else -> text("gd_not_buy")
}

private fun showBuyClock(ms: Long, lang: Lang): String {
    val time = Instant(ms).atZone(INDIA).toLocalTime()
    return clock12(time.toString(), lang).orEmpty()
}
