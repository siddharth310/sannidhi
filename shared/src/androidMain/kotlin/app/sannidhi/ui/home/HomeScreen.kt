package app.sannidhi.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.sannidhi.shared.BuildConfig
import app.sannidhi.shared.R
import app.sannidhi.content.ComingUp
import app.sannidhi.content.ContentRepository
import app.sannidhi.content.Labels
import app.sannidhi.content.Status
import app.sannidhi.practice.PracticeRepository
import app.sannidhi.settings.AppSettings
import app.sannidhi.settings.AppSettingsStore
import app.sannidhi.ui.calendar.daysTouching
import app.sannidhi.ui.common.ComingUpCard
import app.sannidhi.ui.common.ModuleCard
import app.sannidhi.ui.common.ModuleGlyph
import app.sannidhi.ui.common.ModuleKind
import app.sannidhi.ui.theme.Gold
import app.sannidhi.ui.theme.Hill1
import app.sannidhi.ui.theme.Hill2
import app.sannidhi.ui.theme.Hill3
import app.sannidhi.ui.theme.Hill4
import app.sannidhi.ui.theme.Ink
import app.sannidhi.ui.theme.InkSoft
import app.sannidhi.ui.theme.Ivory
import app.sannidhi.ui.theme.Leaf
import app.sannidhi.ui.theme.Maroon
import app.sannidhi.ui.theme.Surface
import app.sannidhi.ui.theme.SkyBottom
import app.sannidhi.ui.theme.SkyTop
import app.sannidhi.ui.theme.TintCalendar
import app.sannidhi.ui.theme.TintPuja
import app.sannidhi.ui.theme.TintSankalpam
import app.sannidhi.ui.calendar.AsideKind
import app.sannidhi.ui.calendar.HomeTimesLine
import app.sannidhi.ui.calendar.NowChoice
import app.sannidhi.ui.calendar.dayClock
import app.sannidhi.ui.calendar.indiaNow
import app.sannidhi.ui.calendar.panchangamDate
import app.sannidhi.ui.calendar.readNow
import app.sannidhi.ui.calendar.showIst
import app.sannidhi.ui.calendar.shownDay
import app.sannidhi.ui.theme.TintShloka
import app.sannidhi.ui.theme.TintStories
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class HomeModel(
    val greeting: Int,
    val infoLine: String,
    val infoLineShort: String,
    val comingKicker: String,
    val comingTitle: String,
    val comingSubtitle: String,
    val comingAction: Int,
    val comingPujaId: String?,
    val comingDraft: Boolean,
    val comingImageId: String?,
    val comingSymbolId: String?,
    val nowLine: String = "",
    val rahuLine: String = "",
    val comingFestivalId: String? = null,
    val comingArt: String? = null,
    val comingTintTop: String? = null,
    val comingTintBottom: String? = null,
    val stageKind: String = "",
    val stageDays: Int = 0,
    val stagePrepare: Boolean = false,
    val stageDayNumber: Int = 0,
    val stageDayCount: Int = 0,
    val stageDate: String = "",
    val dateLine: String = "",
    val goodSpan: String = "",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    store: AppSettingsStore,
    settings: AppSettings,
    repository: ContentRepository,
    practice: PracticeRepository,
    household: app.sannidhi.practice.HouseholdRepository,
    onProfile: () -> Unit,
    onPuja: () -> Unit,
    onCalendar: () -> Unit,
    onSankalpam: () -> Unit,
    onShloka: () -> Unit,
    onStories: () -> Unit,
    onOpenPuja: (String) -> Unit,
    onOpenFestival: (String) -> Unit = {},
    onFamily: () -> Unit = {},
    onGoodDay: () -> Unit = {},
) {
    val settings by store.settings.collectAsState(initial = settings)
    val active by practice.activeJapams().collectAsState(initial = emptyList())
    var sadhanaTitles by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    LaunchedEffect(settings.lang, active) {
        val lang = settings.language()
        sadhanaTitles = active.associate { row ->
            val title = repository.text(row.textId)?.title?.pick(lang)
                ?: repository.mantra(row.textId)?.text?.pick(settings.textViewEnum(), lang)
                ?: row.textId
            row.id to title
        }
    }
    val firstTitle = sadhanaTitles[active.firstOrNull()?.id].orEmpty()
    val todayLabel = stringResource(R.string.today)
    var model by remember { mutableStateOf<HomeModel?>(null) }
    val inDaysPattern = stringResource(R.string.in_n_days)
    val rangePattern = stringResource(R.string.time_range)
    val yearNote = stringResource(R.string.calendar_year_coming)
    val goodNow = stringResource(R.string.good_now)
    val goodNext = stringResource(R.string.good_next)
    val goodOver = stringResource(R.string.good_over)
    val rahuPattern = stringResource(R.string.rahu_kalam)
    LaunchedEffect(settings.cityId, settings.lang, settings.debugToday, settings.name) {
        model = loadHome(
            repository, settings, todayLabel, inDaysPattern,
            rangePattern,
            yearNote,
            goodNow,
            goodNext,
            goodOver,
            rahuPattern,
        )
    }
    val people by household.people().collectAsState(initial = emptyList())
    val familyDays by household.days().collectAsState(initial = emptyList())
    val groups by household.groups().collectAsState(initial = emptyList())
    var shopItems by remember { mutableIntStateOf(0) }
    LaunchedEffect(model?.comingFestivalId) {
        val id = model?.comingFestivalId
        shopItems = if (id == null) 0 else repository.festival(id)?.samagri?.size ?: 0
    }
    val card = model
    val row = active.firstOrNull()
    val sankLive = if (row == null || firstTitle.isBlank()) "" else "$firstTitle · ${row.goal}"
    val familyLive = when {
        people.isEmpty() -> ""
        people.first().name.isBlank() -> stringResource(R.string.home_family_count, familyDays.size)
        else -> stringResource(R.string.home_family_live, people.first().name, familyDays.size)
    }
    val badges = buildList {
        val names = groups.map { it.displayName.ifBlank { it.name }.trim() }.filter { it.isNotEmpty() }
        names.take(3).forEach { add(it.first().toString()) }
        if (names.size > 3) add("+${names.size - 3}")
    }
    val whenWord = when {
        card == null || card.comingTitle.isBlank() -> ""
        card.comingFestivalId != null && card.stageDays <= 0 -> stringResource(R.string.today)
        card.comingFestivalId != null && card.stageDays == 1 -> stringResource(R.string.in_one_day)
        card.comingFestivalId != null -> stringResource(R.string.in_n_days, card.stageDays)
        else -> card.comingKicker
    }
    val eyebrow = if (whenWord.isBlank()) {
        stringResource(R.string.home_next_puja)
    } else {
        stringResource(R.string.home_next_puja) + " · " + whenWord
    }
    val debugChip = if (BuildConfig.DEBUG && !settings.debugToday.isNullOrBlank()) {
        val locale = when (settings.lang) {
            "te" -> java.util.Locale.forLanguageTag("te")
            "hi" -> java.util.Locale.forLanguageTag("hi")
            else -> java.util.Locale.ENGLISH
        }
        val shown = runCatching {
            java.time.LocalDate.parse(settings.debugToday).format(java.time.format.DateTimeFormatter.ofPattern("d MMM", locale))
        }.getOrDefault(settings.debugToday.orEmpty())
        stringResource(R.string.debug_date_chip, shown)
    } else {
        ""
    }
    HomeBoard(
        lang = settings.lang,
        hello = stringResource(R.string.home_namaskaram),
        name = settings.name.ifBlank { stringResource(R.string.your_name) },
        dateLine = card?.dateLine.orEmpty(),
        showHero = card != null && card.comingTitle.isNotBlank(),
        eyebrow = eyebrow,
        heroTitle = card?.comingTitle.orEmpty(),
        heroDate = card?.stageDate.orEmpty(),
        heroAction = when {
            card == null || card.comingTitle.isBlank() -> ""
            card.stageDays <= 0 -> stringResource(R.string.start_puja)
            else -> stringResource(R.string.home_prepare_go)
        },
        lampLabel = stringResource(R.string.home_lamp),
        section = stringResource(R.string.app_name),
        pujaTitle = stringResource(R.string.module_puja_script),
        pujaSub = stringResource(R.string.home_puja_sub),
        calTitle = stringResource(R.string.module_calendar_script),
        calSub = stringResource(R.string.home_cal_sub),
        goodSpan = card?.goodSpan.orEmpty(),
        sankTitle = stringResource(R.string.module_sankalpam_script),
        sankSub = stringResource(R.string.home_sank_sub),
        sankLive = sankLive,
        sankCount = row?.goal?.takeIf { it > 0 }?.toString().orEmpty(),
        badges = badges,
        kathaTitle = stringResource(R.string.module_stories_script),
        kathaSub = stringResource(R.string.home_katha_sub),
        kathaLive = stringResource(R.string.home_katha_live),
        shlokaTitle = stringResource(R.string.home_shloka_title),
        shlokaSub = stringResource(R.string.home_shloka_sub),
        familyTitle = stringResource(R.string.home_family_title),
        familySub = stringResource(R.string.home_family_sub),
        familyLive = familyLive,
        buyTitle = stringResource(R.string.home_buy_title),
        buySub = stringResource(R.string.home_buy_sub),
        showShop = card != null && card.comingFestivalId != null && card.stageDays in 0..7,
        shopTitle = stringResource(R.string.home_shop_title),
        shopSub = if (card == null) "" else stringResource(R.string.home_shop_sub, card.comingTitle, shopItems),
        sadhanaTitle = stringResource(R.string.my_sadhana),
        sadhanaSub = if (active.isEmpty()) stringResource(R.string.begin_sankalpam) else stringResource(R.string.home_sadhana_count, active.size),
        debugChip = debugChip,
        onProfile = onProfile,
        onHero = {
            val festivalId = card?.comingFestivalId
            if (festivalId != null) onOpenFestival(festivalId) else card?.comingPujaId?.let(onOpenPuja)
        },
        onPuja = onPuja,
        onCalendar = onCalendar,
        onSankalpam = onSankalpam,
        onStories = onStories,
        onShloka = onShloka,
        onFamily = onFamily,
        onGoodDay = onGoodDay,
        onShopping = { card?.comingFestivalId?.let(onOpenFestival) },
        onSadhana = onSankalpam,
    )
}

private suspend fun loadHome(
    repository: ContentRepository,
    settings: AppSettings,
    todayWord: String,
    inDaysPattern: String,
    rangePattern: String,
    yearNote: String,
    goodNow: String,
    goodNext: String,
    goodOver: String,
    rahuPattern: String,
): HomeModel? {
    if (settings.cityId.isBlank()) return null
    val today = panchangamDate(settings.debugToday)
    val master = repository.master()
    val shown = shownDay(repository, settings.cityId, today)
    val day = shown.day
    val hour = LocalTime.now().hour
    val greeting = when {
        hour in 4..11 -> R.string.good_morning
        hour in 12..16 -> R.string.good_afternoon
        hour in 17..20 -> R.string.good_evening
        else -> R.string.good_night
    }
    if (day == null) {
        return HomeModel(
            greeting = greeting,
            infoLine = yearNote,
            infoLineShort = yearNote,
            comingKicker = "",
            comingTitle = "",
            comingSubtitle = "",
            comingAction = R.string.prepare_puja,
            comingPujaId = null,
            comingDraft = false,
            comingImageId = null,
            comingSymbolId = null,
        )
    }
    val lang = settings.language()
    val view = settings.infoView()
    val city = master.cities.firstOrNull { it.id == settings.cityId }?.name?.pick(lang).orEmpty()
    val locale = when (settings.lang) {
        "te" -> Locale.forLanguageTag("te")
        "hi" -> Locale.forLanguageTag("hi")
        else -> Locale.ENGLISH
    }
    val shownDate = runCatching { LocalDate.parse(day.date) }.getOrDefault(today)
    val date = shownDate.format(DateTimeFormatter.ofPattern("EEE d MMM", locale))
    val yearLine = if (shown.substituted) "\n$yearNote" else ""
    val tithi = Labels.tithi(master, day, view, lang)
    val masa = Labels.masa(master, day, view, lang).replaceFirstChar { it.titlecase(locale) }
    val festivalCard = festivalComing(repository, settings, today)
    val coming = if (festivalCard != null) null else repository.comingUp(settings.cityId, today)
    val touching = daysTouching(repository, settings.cityId, today)
    val varjyam = repository.varjyamOffsets()
    val clock = if (shown.substituted) null else dayClock(touching, today, varjyam)
    val moment = indiaNow(today)
    val read = clock?.let { readNow(it.good, dayClock(touching, today.plusDays(1), varjyam)?.good.orEmpty(), moment) }
    val localePattern = java.util.Locale.forLanguageTag(settings.lang)
    val nowLine = when (read?.choice) {
        NowChoice.Now -> java.lang.String.format(localePattern, goodNow, showIst(read.time, lang))
        NowChoice.Next -> java.lang.String.format(localePattern, goodNext, showIst(read.time, lang))
        NowChoice.Over -> java.lang.String.format(localePattern, goodOver, showIst(read.time, lang))
        null -> ""
    }
    val rahu = clock?.aside?.firstOrNull { it.kind == AsideKind.Rahu }
    val rahuLine = rahu?.let {
        val range = java.lang.String.format(localePattern, rangePattern, showIst(it.start, lang), showIst(it.end, lang))
        java.lang.String.format(localePattern, rahuPattern, range)
    }.orEmpty()
    val masaLine = coming?.let { "${Labels.masa(master, it.day, view, lang).replaceFirstChar { c -> c.titlecase(locale) }} · ${Labels.tithi(master, it.day, view, lang)}" }.orEmpty()
    return HomeModel(
        greeting = greeting,
        infoLine = "$date · $tithi · $masa · $city$yearLine",
        infoLineShort = "$date · $tithi · $city$yearLine",
        comingKicker = comingKicker(coming, todayWord, inDaysPattern, locale),
        comingPujaId = coming?.observance?.links?.get("pujas")?.firstOrNull(),
        comingDraft = coming?.observance?.status == Status.draft,
        comingImageId = comingImage(repository, coming),
        comingSymbolId = coming?.observance?.deity?.let { repository.deity(it) }?.symbols?.firstOrNull()?.image,
        nowLine = nowLine,
        rahuLine = rahuLine,
        comingFestivalId = festivalCard?.id,
        comingArt = festivalCard?.art,
        comingTintTop = festivalCard?.tintTop,
        comingTintBottom = festivalCard?.tintBottom,
        stageKind = festivalCard?.kind.orEmpty(),
        stageDays = festivalCard?.daysUntil ?: 0,
        stagePrepare = festivalCard?.prepareFirst == true,
        stageDayNumber = festivalCard?.dayNumber ?: 0,
        stageDayCount = festivalCard?.dayCount ?: 0,
        stageDate = festivalCard?.dateLabel.orEmpty(),
        dateLine = "$date · $masa",
        goodSpan = clock?.good?.firstOrNull()?.let { window ->
            "${showIst(window.start, lang)} – ${showIst(window.end, lang)}"
        }.orEmpty(),
        comingTitle = festivalCard?.title ?: coming?.observance?.title?.pick(lang).orEmpty(),
        comingSubtitle = if (festivalCard != null) festivalCard.rule else masaLine,
        comingAction = if ((festivalCard?.daysUntil ?: coming?.daysAway ?: 1) == 0) R.string.start_puja else R.string.prepare_puja,
    )
}

internal data class FestivalComing(
    val id: String,
    val title: String,
    val rule: String,
    val art: String?,
    val tintTop: String?,
    val tintBottom: String?,
    val kind: String,
    val daysUntil: Int,
    val prepareFirst: Boolean,
    val dayNumber: Int,
    val dayCount: Int,
    val dateLabel: String,
)

internal suspend fun festivalComing(repository: ContentRepository, settings: AppSettings, today: java.time.LocalDate): FestivalComing? {
    if (settings.cityId.isBlank()) return null
    val festivals = repository.festivals()
    if (festivals.isEmpty()) return null
    val days = app.sannidhi.ui.v4.carriedDays(repository, settings.cityId, today)
    val hit = app.sannidhi.ui.v4.nextFestival(days, festivals.map { it.id }.toSet(), today) ?: return null
    val festival = festivals.firstOrNull { it.id == hit.first } ?: return null
    val facts = app.sannidhi.ui.v4.stageFacts(
        today,
        app.sannidhi.ui.v4.festivalSpans(days, festival.id),
        festival.pre_days,
        festival.post_days,
    )
    val god = festival.gods.firstOrNull()?.let { repository.god(it) }
    val locale = when (settings.lang) {
        "te" -> java.util.Locale.forLanguageTag("te")
        "hi" -> java.util.Locale.forLanguageTag("hi")
        else -> java.util.Locale.ENGLISH
    }
    return FestivalComing(
        id = festival.id,
        title = festival.title.ui(settings.language()),
        rule = festival.rule,
        art = god?.art,
        tintTop = festival.tint.getOrNull(0),
        tintBottom = festival.tint.getOrNull(1),
        kind = facts.kind.name.lowercase(),
        daysUntil = facts.daysUntil,
        prepareFirst = facts.prepareFirst,
        dayNumber = facts.dayNumber,
        dayCount = facts.dayCount,
        dateLabel = hit.second.format(java.time.format.DateTimeFormatter.ofPattern("EEE d MMM", locale)),
    )
}

private suspend fun comingImage(repository: ContentRepository, coming: ComingUp?): String? {
    val observance = coming?.observance ?: return null
    if (repository.imagePath(observance.image) != null) return observance.image
    val deity = observance.deity?.let { repository.deity(it) } ?: return null
    return deity.images.card
}

private fun comingKicker(coming: ComingUp?, todayWord: String, inDaysPattern: String, locale: Locale): String {
    if (coming == null) return ""
    if (coming.daysAway == 0) return todayWord
    val whenDate = LocalDate.parse(coming.day.date).format(DateTimeFormatter.ofPattern("EEE d MMM", locale))
    return "${java.lang.String.format(locale, inDaysPattern, coming.daysAway)} · $whenDate"
}
