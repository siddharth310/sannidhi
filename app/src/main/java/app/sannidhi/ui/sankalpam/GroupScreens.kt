package app.sannidhi.ui.sankalpam

import android.content.Intent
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import app.sannidhi.BuildConfig
import app.sannidhi.R
import app.sannidhi.content.ContentRepository
import app.sannidhi.content.JapamSet
import app.sannidhi.practice.ChantGroup
import app.sannidhi.practice.HouseholdRepository
import app.sannidhi.practice.sameCode
import app.sannidhi.settings.AppSettings
import app.sannidhi.settings.AppSettingsStore
import app.sannidhi.ui.common.TopBar
import app.sannidhi.ui.theme.Gold
import app.sannidhi.ui.theme.Ink
import app.sannidhi.ui.theme.InkSoft
import app.sannidhi.ui.theme.Ivory
import app.sannidhi.ui.theme.Maroon
import app.sannidhi.ui.theme.Surface
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.launch
import java.time.temporal.ChronoUnit

@Composable
fun WithOthersScreen(
    settings: AppSettings,
    store: AppSettingsStore,
    repository: ContentRepository,
    household: HouseholdRepository,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onReady: (String) -> Unit,
) {
    var sets by remember { mutableStateOf<List<JapamSet>>(emptyList()) }
    var chosen by remember { mutableStateOf<JapamSet?>(null) }
    var groupName by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf(settings.name) }
    var openJoin by remember { mutableStateOf(false) }
    var goal by remember { mutableIntStateOf(108) }
    var days by remember { mutableIntStateOf(41) }
    var note by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val badName = stringResource(R.string.sk_name_bad)
    LaunchedEffect(Unit) {
        sets = repository.japamSets().filter { BuildConfig.DEBUG || it.shownInRelease() }
    }
    Column(Modifier.fillMaxSize().background(Ivory)) {
        TopBar(stringResource(R.string.sk_with_others), onBack, onHome)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            sets.forEach { set ->
                val title = set.title.ui(settings.language())
                Pick(title, chosen?.id == set.id) { chosen = set }
            }
            Field(stringResource(R.string.sk_group_name), groupName) { if (it.length <= 40) groupName = it }
            Field(stringResource(R.string.sk_your_name), displayName) { if (it.length <= 40) displayName = it }
            Pick(stringResource(R.string.sk_code_only), !openJoin) { openJoin = false }
            Pick(stringResource(R.string.sk_open), openJoin) { openJoin = true }
            note?.let { Text(it, color = Maroon, style = MaterialTheme.typography.bodyLarge) }
            Text(
                stringResource(R.string.sk_create),
                color = Ivory,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Maroon)
                    .clickable {
                        val set = chosen
                        val name = groupName.trim()
                        if (set == null || name.length < 3 || displayName.isBlank()) {
                            note = badName
                            return@clickable
                        }
                        if (name.any { it.isDigit() } || "http" in name.lowercase()) {
                            note = badName
                            return@clickable
                        }
                        scope.launch {
                            store.ensureRecoveryCode()
                            val group = household.createGroup(
                                name = name,
                                displayName = displayName.trim(),
                                joinMode = if (openJoin) "open" else "code",
                                textId = set.id,
                                unit = set.unit.ifBlank { "names" },
                                goal = goal,
                                days = days,
                                start = settings.today(),
                            )
                            onReady(group.id)
                        }
                    }
                    .padding(16.dp),
            )
        }
    }
}

@Composable
fun JoinGroupScreen(
    store: AppSettingsStore,
    household: HouseholdRepository,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onOpen: (String) -> Unit,
) {
    var code by remember { mutableStateOf("") }
    var note by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val missing = stringResource(R.string.sk_code_bad)
    val settings by store.settings.collectAsState(initial = null)
    Column(Modifier.fillMaxSize().background(Ivory)) {
        TopBar(stringResource(R.string.sk_join), onBack, onHome)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Field(stringResource(R.string.sk_have_code), code) { code = it.uppercase() }
            note?.let { Text(it, color = Maroon, style = MaterialTheme.typography.bodyLarge) }
            Text(
                stringResource(R.string.sk_join),
                color = Ivory,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Maroon)
                    .clickable {
                        scope.launch {
                            val recovery = settings?.recoveryCode.orEmpty()
                            if (recovery.isNotBlank() && sameCode(code, recovery)) {
                                note = null
                                return@launch
                            }
                            val group = household.joinLocal(code)
                            if (group == null) note = missing else onOpen(group.id)
                        }
                    }
                    .padding(16.dp),
            )
        }
    }
}

@Composable
fun GroupPageScreen(
    groupId: String,
    settings: AppSettings,
    household: HouseholdRepository,
    practice: app.sannidhi.practice.PracticeRepository,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onChant: (String) -> Unit,
) {
    val groups by remember(household) { household.groups() }.collectAsState(initial = emptyList())
    val active by practice.activeJapams().collectAsState(initial = emptyList())
    val group = groups.firstOrNull { it.id == groupId }
    val planDays = active.firstOrNull { it.id == group?.sankalpamId }?.days ?: 1
    val totals by practice.totals().collectAsState(initial = emptyList())
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    Column(Modifier.fillMaxSize().background(Ivory)) {
        TopBar(group?.name ?: stringResource(R.string.sk_with_others), onBack, onHome)
        if (group == null) return@Column
        val start = runCatching { java.time.LocalDate.parse(group.startDate) }.getOrNull()
        val today = settings.today()
        val index = if (start == null) 1 else ChronoUnit.DAYS.between(start, today).toInt().coerceAtLeast(0) + 1
        val total = totals.firstOrNull { it.sankalpamId == group.sankalpamId }?.total ?: 0
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.sk_day_of, index, planDays), color = Maroon, style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.sk_you, total), color = Ink, style = MaterialTheme.typography.titleLarge)
            Text("—", color = Gold, style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(R.string.sk_chant_now),
                color = Ivory,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Maroon)
                    .clickable { onChant(group.sankalpamId) }
                    .padding(16.dp),
            )
            Text(group.code, color = Ink, style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.sk_code_hint), color = InkSoft, style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.sk_copy),
                color = Maroon,
                modifier = Modifier.heightIn(min = 56.dp).clickable {
                    clipboard.setText(AnnotatedString(group.code))
                }.padding(vertical = 12.dp),
            )
            Text(
                stringResource(R.string.sk_share),
                color = Maroon,
                modifier = Modifier.heightIn(min = 56.dp).clickable {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, group.code)
                    }
                    runCatching { context.startActivity(Intent.createChooser(send, null)) }
                }.padding(vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun Field(label: String, value: String, onChange: (String) -> Unit) {
    Text(label, color = Maroon, style = MaterialTheme.typography.titleLarge)
    BasicTextField(
        value = value,
        onValueChange = onChange,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink),
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).background(Surface).padding(12.dp),
    )
}

@Composable
private fun Pick(label: String, on: Boolean, onClick: () -> Unit) {
    Text(
        label,
        color = if (on) Ivory else Ink,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (on) Maroon else Surface)
            .clickable(onClick = onClick)
            .padding(16.dp),
    )
}
