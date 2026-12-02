package app.sannidhi.ui.shloka

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.sannidhi.shared.BuildConfig
import app.sannidhi.shared.R
import app.sannidhi.content.ContentRepository
import app.sannidhi.content.NaamaluTextSummary
import app.sannidhi.content.Status
import app.sannidhi.settings.AppSettings
import app.sannidhi.ui.common.TopBar
import app.sannidhi.ui.puja.deityScriptName
import app.sannidhi.ui.theme.Ink
import app.sannidhi.ui.theme.InkSoft
import app.sannidhi.ui.theme.Ivory
import app.sannidhi.ui.theme.Maroon

private data class ShlokaRow(val text: NaamaluTextSummary, val deity: String)

@Composable
fun ShlokaHomeScreen(
    settings: AppSettings,
    repository: ContentRepository,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onText: (String) -> Unit,
) {
    var rows by remember { mutableStateOf<List<ShlokaRow>>(emptyList()) }
    LaunchedEffect(settings.lang) {
        val lang = settings.language()
        val deities = repository.deities().associateBy { it.id }
        rows = repository.textIndex()
            .filter { it.status != Status.retired }
            .filter { BuildConfig.DEBUG || it.status != Status.draft }
            .map { text ->
                val deity = deities[text.deity]?.let { deityScriptName(it, lang) }.orEmpty()
                ShlokaRow(text, deity)
            }
            .sortedBy { it.text.title?.pick(lang).orEmpty() }
    }
    Column(Modifier.fillMaxSize().background(Ivory)) {
        TopBar(stringResource(R.string.module_shloka), onBack, onHome)
        if (rows.isEmpty()) {
            Text(
                stringResource(R.string.shloka_empty),
                color = Ink,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(16.dp),
            )
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(rows, key = { it.text.id }) { row ->
                    val title = row.text.title?.pick(settings.language()).orEmpty().ifBlank { row.text.id }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable { onText(row.text.id) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(title, color = Ink, style = MaterialTheme.typography.bodyLarge)
                            if (row.deity.isNotBlank()) {
                                Text(row.deity, color = InkSoft, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        if (row.text.status == Status.draft && BuildConfig.DEBUG) {
                            Text(stringResource(R.string.draft), color = Maroon, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
