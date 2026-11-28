package app.sannidhi.ui.family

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.sannidhi.R
import app.sannidhi.content.ContentRepository
import app.sannidhi.content.FamilyPack
import app.sannidhi.content.Lang
import app.sannidhi.practice.FamilyDay
import app.sannidhi.practice.HouseholdRepository
import app.sannidhi.practice.Person
import app.sannidhi.practice.daysUntil
import app.sannidhi.practice.nextFamilyDate
import app.sannidhi.settings.AppSettings
import app.sannidhi.ui.calendar.panchangamDate
import app.sannidhi.ui.common.TopBar
import app.sannidhi.ui.theme.Ink
import app.sannidhi.ui.theme.InkSoft
import app.sannidhi.ui.theme.Ivory
import app.sannidhi.ui.theme.Maroon
import app.sannidhi.ui.theme.Surface
import app.sannidhi.ui.theme.TintKamala
import app.sannidhi.ui.v4.carriedDays
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

@Composable
fun FamilyListScreen(
    settings: AppSettings,
    repository: ContentRepository,
    household: HouseholdRepository,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onPerson: (String) -> Unit,
    onWish: (String) -> Unit,
) {
    KutumbamScreen(settings, repository, household, onBack, onHome)
}

@Composable
fun FamilyDayPage(
    dayId: String,
    settings: AppSettings,
    repository: ContentRepository,
    household: HouseholdRepository,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onWish: (String) -> Unit,
) {
    val people by remember(household) { household.people() }.collectAsState(initial = emptyList())
    val days by remember(household) { household.days() }.collectAsState(initial = emptyList())
    var pack by remember { mutableStateOf<FamilyPack?>(null) }
    LaunchedEffect(Unit) { pack = repository.familyPack() }
    val day = days.firstOrNull { it.id == dayId }
    val person = people.firstOrNull { it.id == day?.personId }
    val lang = settings.language()
    Column(Modifier.fillMaxSize().background(Ivory)) {
        TopBar(stringResource(R.string.fam_title), onBack, onHome)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (day == null || person == null) {
                Text(stringResource(R.string.fam_empty), color = Ink, style = MaterialTheme.typography.bodyLarge)
                return@Column
            }
            val who = person.name.ifBlank { relationLabel(person.relation) }
            Text(who, color = Maroon, style = MaterialTheme.typography.headlineMedium)
            Text(kindLabel(day.kind), color = Ink, style = MaterialTheme.typography.titleLarge)
            val wish = pack?.wishes?.firstOrNull { it.occasion == day.kind }
            wish?.let {
                Text(it.line(lang, settings.stateCode), color = Ink, style = MaterialTheme.typography.bodyLarge)
                if (lang == Lang.en && it.meaning_en.isNotBlank()) {
                    Text(it.meaning_en, color = InkSoft, style = MaterialTheme.typography.bodyLarge)
                }
            }
            val dishes = pack?.dishes?.filter { it.state == settings.stateCode && it.occasion == day.kind }.orEmpty()
            dishes.forEach { dish ->
                Text("${dish.dish} · ${dish.why_en}", color = Ink, style = MaterialTheme.typography.bodyLarge)
            }
            pack?.acts?.filter { it.occasion == day.kind }?.forEach { act ->
                Text(act.pick(lang), color = Ink, style = MaterialTheme.typography.bodyLarge)
            }
            if (day.kind == "birthday" || day.kind == "wedding") {
                val context = LocalContext.current
                val line = wish?.line(lang, settings.stateCode).orEmpty()
                Text(
                    stringResource(R.string.share_wishes),
                    color = Maroon,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.heightIn(min = 56.dp).clickable {
                        val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_TEXT, line)
                        }
                        runCatching { context.startActivity(android.content.Intent.createChooser(send, null)) }
                        onWish(day.id)
                    }.padding(vertical = 12.dp),
                )
            }
        }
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
