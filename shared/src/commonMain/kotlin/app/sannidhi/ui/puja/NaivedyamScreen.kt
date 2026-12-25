package app.sannidhi.ui.puja

import app.sannidhi.ui.common.text

import app.sannidhi.platform.openWebSearch
import app.sannidhi.platform.watchOnline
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.sannidhi.content.ContentRepository
import app.sannidhi.content.Lang
import app.sannidhi.content.Naivedyam
import app.sannidhi.content.RegionalForm
import app.sannidhi.settings.AppSettings
import app.sannidhi.ui.common.ImageOrFallback
import app.sannidhi.ui.common.ModuleKind
import app.sannidhi.ui.common.TopBar
import app.sannidhi.ui.theme.Ink
import app.sannidhi.ui.theme.InkSoft
import app.sannidhi.ui.theme.Ivory
import app.sannidhi.ui.theme.Maroon
import app.sannidhi.ui.theme.TintPuja

private data class OfferingLink(val title: String, val open: () -> Unit)

@Composable
fun NaivedyamScreen(
    itemId: String,
    settings: AppSettings,
    repository: ContentRepository,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onObservance: (String) -> Unit,
    onPuja: (String) -> Unit,
) {
    var item by remember { mutableStateOf<Naivedyam?>(null) }
    var symbol by remember { mutableStateOf<String?>(null) }
    var offered by remember { mutableStateOf<List<OfferingLink>>(emptyList()) }
    var regionNames by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    val lang = settings.language()
    val online by produceState(initialValue = false) {
        val stop = watchOnline { value = it }
        awaitDispose { stop() }
    }
    LaunchedEffect(itemId, settings.lang, settings.stateCode) {
        val loaded = repository.naivedyamItem(itemId)
        item = loaded
        val master = repository.master()
        regionNames = master.states.associate { it.code to it.name.pick(lang) }
        symbol = loaded?.offeredTo?.firstOrNull()?.let { repository.deity(it)?.symbols?.firstOrNull()?.image }
        if (loaded == null) return@LaunchedEffect
        val days = repository.observances().filter { obs ->
            obs.id in loaded.occasions || itemId in obs.links["naivedyam"].orEmpty()
        }
        val rites = repository.pujaIndex().mapNotNull { summary ->
            val puja = repository.puja(summary.id) ?: return@mapNotNull null
            val used = puja.stages.any { stage -> stage.steps.any { itemId in it.naivedyam } }
            if (used) summary else null
        }
        offered = days.map { obs ->
            OfferingLink(obs.title?.pick(lang) ?: obs.id) { onObservance(obs.id) }
        } + rites.map { puja ->
            OfferingLink(puja.title?.pick(lang) ?: puja.id) { onPuja(puja.id) }
        }
    }
    val loaded = item
    val forms = loaded?.regionalForms?.sortedBy { form -> if (settings.stateCode in form.region) 0 else 1 }.orEmpty()
    val lead = forms.firstOrNull()?.name?.pick(lang)?.takeIf { it.isNotBlank() } ?: itemId
    Column(Modifier.fillMaxSize().background(Ivory)) {
        TopBar(lead, onBack, onHome)
        if (loaded == null) return@Column
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ImageOrFallback(
                imageId = loaded.image,
                fallbackSymbolId = symbol,
                tint = TintPuja,
                repository = repository,
                modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp),
                corner = 24.dp,
                module = ModuleKind.Puja,
            )
            forms.forEach { form -> FormCard(form, regionNames, lang) }
            Text(text("why_offering"), color = Maroon, style = MaterialTheme.typography.labelLarge)
            loaded.why?.pick(lang)?.takeIf { it.isNotBlank() }?.let {
                Text(it, color = Ink, style = MaterialTheme.typography.bodyLarge)
            }
            if (offered.isNotEmpty()) {
                Text(text("offered_on"), color = Maroon, style = MaterialTheme.typography.labelLarge)
                offered.forEach { link ->
                    Text(
                        link.title,
                        color = Maroon,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(onClick = link.open).padding(vertical = 16.dp),
                    )
                }
            }
            Text(text("recipes_differ", lead), color = InkSoft, style = MaterialTheme.typography.bodyLarge)
            if (online) {
                Text(
                    text("search_offering"),
                    color = Ivory,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Maroon)
                        .clickable { openWebSearch(lead) }
                        .padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun FormCard(form: RegionalForm, regionNames: Map<String, String>, lang: Lang) {
    val name = form.name?.pick(lang).orEmpty()
    if (name.isBlank()) return
    val region = form.region.map { regionNames[it] ?: it }.joinToString(", ")
    val note = form.note?.pick(lang).orEmpty()
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(TintPuja).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(name, color = Ink, style = MaterialTheme.typography.headlineMedium)
        if (region.isNotBlank()) Text(region, color = Maroon, style = MaterialTheme.typography.labelLarge)
        if (note.isNotBlank()) Text(note, color = Ink, style = MaterialTheme.typography.bodyLarge)
    }
}
