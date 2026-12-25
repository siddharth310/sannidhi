package app.sannidhi.ui.family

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
import app.sannidhi.platform.shareText
import androidx.compose.ui.unit.dp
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

@Composable
fun FamilyListScreen(
    settings: AppSettings,
    repository: ContentRepository,
    household: HouseholdRepository,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onPerson: (String) -> Unit,
    onWish: (String) -> Unit,
    birthPersonId: String = "",
) {
    KutumbamScreen(settings, repository, household, onBack, onHome, birthPersonId)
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
        TopBar(text("fam_title"), onBack, onHome)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (day == null || person == null) {
                Text(text("fam_empty"), color = Ink, style = MaterialTheme.typography.bodyLarge)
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
                val line = wish?.line(lang, settings.stateCode).orEmpty()
                Text(
                    text("share_wishes"),
                    color = Maroon,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.heightIn(min = 56.dp).clickable {
                        shareText(line)
                        onWish(day.id)
                    }.padding(vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun relationLabel(id: String): String = when (id) {
    "amma" -> text("rel_amma")
    "nanna" -> text("rel_nanna")
    "wife" -> text("rel_wife")
    "husband" -> text("rel_husband")
    "son" -> text("rel_son")
    "daughter" -> text("rel_daughter")
    "brother" -> text("rel_brother")
    "sister" -> text("rel_sister")
    "grandmother" -> text("rel_grandmother")
    "grandfather" -> text("rel_grandfather")
    "friend" -> text("rel_friend")
    else -> text("rel_other")
}

@Composable
private fun kindLabel(id: String): String = when (id) {
    "birthday" -> text("kind_birthday")
    "wedding" -> text("kind_wedding")
    "remembrance" -> text("kind_remembrance")
    else -> text("kind_other")
}
