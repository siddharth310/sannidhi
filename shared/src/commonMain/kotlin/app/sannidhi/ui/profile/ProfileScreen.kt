package app.sannidhi.ui.profile

import app.sannidhi.platform.isDebugBuild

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import app.sannidhi.content.ContentRepository
import app.sannidhi.content.Lang
import app.sannidhi.content.Master
import app.sannidhi.content.TextView
import app.sannidhi.settings.AppSettings
import app.sannidhi.settings.SettingsStore
import app.sannidhi.ui.common.TopBar
import app.sannidhi.ui.theme.Ink
import app.sannidhi.ui.theme.InkSoft
import app.sannidhi.ui.theme.Ivory
import app.sannidhi.ui.theme.Maroon
import app.sannidhi.ui.theme.TintPuja
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    settings: AppSettings,
    repository: ContentRepository,
    store: SettingsStore,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onDeleted: () -> Unit,
    onFindNakshatra: () -> Unit,
    onAbout: () -> Unit,
    onLicences: () -> Unit,
    onPrivacy: () -> Unit,
    onFamily: () -> Unit = {},
) {
    val settings by store.settings.collectAsState(initial = settings)
    var master by remember { mutableStateOf<Master?>(null) }
    var confirm by remember { mutableStateOf(false) }
    var debugDate by remember(settings.debugToday) { mutableStateOf(settings.debugToday.orEmpty()) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { master = repository.master() }
    val lang = settings.language()
    val view = settings.infoView()
    Column(Modifier.fillMaxSize().background(Ivory)) {
        TopBar(text("profile"), onBack, onHome)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Section(text("name"))
            Field(settings.name) { scope.launch { store.setName(it) } }
            SelectRow(text("cal_my_family"), false, onFamily)
            if (settings.birthDate.isNotBlank()) {
                Text(settings.birthDate, color = InkSoft, style = MaterialTheme.typography.bodyLarge)
            }
            if (settings.recoveryCode.isNotBlank()) {
                Text(text("sk_recovery"), color = Maroon, style = MaterialTheme.typography.titleLarge)
                Text(settings.recoveryCode, color = Ink, style = MaterialTheme.typography.headlineMedium)
                Text(text("sk_recovery_note"), color = InkSoft, style = MaterialTheme.typography.bodyLarge)
            }
            Section(text("language"))
            listOf("te" to "lang_te", "hi" to "lang_hi", "en" to "lang_en").forEach { (code, label) ->
                SelectRow(text(label), settings.lang == code) {
                    scope.launch { store.setLang(code) }
                }
            }
            Section(text("state_city"))
            master?.states?.forEach { state ->
                SelectRow(state.name?.pick(lang) ?: state.code, settings.stateCode == state.code) {
                    scope.launch { store.setPlace(state.code, "") }
                }
            }
            master?.cities?.filter { it.state == settings.stateCode }?.forEach { city ->
                SelectRow(city.name?.pick(lang) ?: city.id, settings.cityId == city.id) {
                    scope.launch { store.setPlace(city.state, city.id) }
                }
            }
            Section(text("rashi"))
            SelectRow(text("i_dont_know"), settings.rashi == null) {
                scope.launch { store.setRashi(null) }
            }
            master?.rashis?.forEach { rashi ->
                SelectRow(rashi.name.pick(view, lang).ifBlank { rashi.en }, settings.rashi == rashi.n) {
                    scope.launch { store.setRashi(rashi.n) }
                }
            }
            Section(text("nakshatra"))
            SelectRow(text("find_my_nakshatra"), false, onFindNakshatra)
            master?.nakshatras?.forEach { star ->
                val base = star.name.pick(view, lang)
                val pada = settings.pada
                val label = if (settings.nakshatra == star.id && pada != null) {
                    "$base · " + text("pada_label", pada)
                } else {
                    base
                }
                SelectRow(label, settings.nakshatra == star.id) {
                    scope.launch { store.setNakshatra(star.id) }
                }
            }
            Section(text("gotra"))
            Field(settings.gotra) { scope.launch { store.setGotra(it) } }
            Section(text("show_mantras_in"))
            listOf(
                TextView.Script to "view_telugu",
                TextView.Devanagari to "view_devanagari",
                TextView.Iast to "view_iast",
            ).forEach { (value, label) ->
                SelectRow(text(label), settings.textViewEnum() == value) {
                    scope.launch { store.setTextView(value.name) }
                }
            }
            if (isDebugBuild) {
                Section(text("debug_today"))
                Field(debugDate) { debugDate = it }
                SelectRow(text("save"), false) {
                    val parsed = runCatching { LocalDate.parse(debugDate) }.getOrNull()
                    scope.launch { store.setDebugToday(parsed?.toString()) }
                }
                SelectRow(text("show_story_search"), settings.debugStorySearch) {
                    scope.launch { store.setDebugStorySearch(!settings.debugStorySearch) }
                }
                SelectRow(text("debug_clear"), settings.debugToday == null) {
                    scope.launch { store.setDebugToday(null) }
                }
            }
            Text(text("stays_on_phone"), color = InkSoft, style = MaterialTheme.typography.bodyLarge)
            SelectRow(text("about"), false, onAbout)
            SelectRow(text("licences"), false, onLicences)
            SelectRow(text("privacy"), false, onPrivacy)
            Text(
                text = text("delete_data"),
                color = Maroon,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable { confirm = true }.padding(vertical = 16.dp),
            )
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(text("delete_data_title")) },
            text = { Text(text("delete_data_body")) },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    onDeleted()
                }) { Text(text("delete_confirm")) }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text(text("cancel")) }
            },
        )
    }
}

@Composable
private fun Section(text: String) {
    Text(text, color = Maroon, style = MaterialTheme.typography.labelLarge)
}

@Composable
private fun SelectRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        color = if (selected) Ivory else Ink,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Maroon else TintPuja)
            .clickable(onClick = onClick)
            .padding(16.dp),
    )
}

@Composable
private fun Field(value: String, onValue: (String) -> Unit) {
    var text by remember { mutableStateOf(value) }
    BasicTextField(
        value = text,
        onValueChange = {
            text = it
            onValue(it)
        },
        textStyle = TextStyle(color = Ink, fontSize = MaterialTheme.typography.bodyLarge.fontSize),
        cursorBrush = SolidColor(Maroon),
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(16.dp)).background(TintPuja).padding(16.dp),
        decorationBox = { inner ->
            if (text.isEmpty()) Text(text("name"), color = InkSoft)
            inner()
        },
    )
}
