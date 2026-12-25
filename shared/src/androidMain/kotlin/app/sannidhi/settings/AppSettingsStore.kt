package app.sannidhi.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.sannidhi.content.TextView
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore("sannidhi_settings")

class AppSettingsStore(private val context: Context) : SettingsStore {
    private val dataStore = context.settingsDataStore

    override val settings: Flow<AppSettings> = dataStore.data.map { it.toSettings() }

    override suspend fun setLang(lang: String) {
        dataStore.edit {
            it[Keys.lang] = lang
            it[Keys.textView] = AppSettings.textViewFor(lang)
        }
    }

    override suspend fun setTextView(view: String) {
        dataStore.edit { it[Keys.textView] = view }
    }

    override suspend fun setPlace(stateCode: String, cityId: String) {
        dataStore.edit {
            it[Keys.state] = stateCode
            it[Keys.city] = cityId
        }
    }

    override suspend fun setName(name: String) {
        dataStore.edit { it[Keys.name] = name }
    }

    override suspend fun setRashi(rashi: Int?) {
        dataStore.edit {
            if (rashi == null) it.remove(Keys.rashi) else it[Keys.rashi] = rashi
        }
    }

    override suspend fun setNakshatra(value: String) {
        dataStore.edit {
            it[Keys.nakshatra] = value
            it.remove(Keys.pada)
        }
    }

    override suspend fun setFoundStar(
        nakshatraId: String,
        pada: Int,
        rashi: Int,
        birthDate: String?,
        birthTime: String?,
        birthTimeKnown: Boolean?,
        birthPlaceId: String?,
    ) {
        dataStore.edit {
            it[Keys.nakshatra] = nakshatraId
            it[Keys.pada] = pada
            it[Keys.rashi] = rashi
            if (birthDate != null) it[Keys.birthDate] = birthDate
            if (birthTime != null) it[Keys.birthTime] = birthTime
            if (birthTimeKnown != null) it[Keys.birthTimeKnown] = birthTimeKnown
            if (birthPlaceId != null) it[Keys.birthPlaceId] = birthPlaceId
        }
    }

    override suspend fun ensureRecoveryCode(): String {
    val existing = settings.map { it.recoveryCode }.first()
        if (existing.isNotBlank()) return existing
    val code = app.sannidhi.practice.recoveryCode()
        dataStore.edit { it[Keys.recoveryCode] = code }
        return code
    }

    override suspend fun setFindNakshatraDismissed(value: Boolean) {
        dataStore.edit { it[Keys.findNakshatraDismissed] = value }
    }

    override suspend fun setGotra(value: String) {
        dataStore.edit { it[Keys.gotra] = value }
    }

    override suspend fun setOnboarded(onboarded: Boolean) {
        dataStore.edit { it[Keys.onboarded] = onboarded }
    }

    override suspend fun setDebugToday(isoDate: String?) {
        dataStore.edit {
            if (isoDate.isNullOrBlank()) it.remove(Keys.debugToday) else it[Keys.debugToday] = isoDate
        }
    }

    /** Little ones or older children, remembered per story. */
    override fun storyAudience(storyId: String): Flow<String?> = dataStore.data.map { prefs ->
        prefs[Keys.storyAudience].orEmpty()
            .firstOrNull { it.startsWith("$storyId=") }
            ?.substringAfter("=")
            ?.takeIf { it == AUDIENCE_LITTLE || it == AUDIENCE_OLDER }
    }

    override suspend fun setStoryAudience(storyId: String, audience: String) {
        dataStore.edit { prefs ->
    val kept = prefs[Keys.storyAudience].orEmpty()
                .filterNot { it.startsWith("$storyId=") }
                .toMutableSet()
            kept.add("$storyId=$audience")
            prefs[Keys.storyAudience] = kept
        }
    }

    override fun sankalpamTab(): Flow<String> = dataStore.data.map { it[Keys.sankalpamTab] ?: "japam" }

    override suspend fun setSankalpamTab(tab: String) {
        dataStore.edit { it[Keys.sankalpamTab] = tab }
    }

    override suspend fun setReadToMe(on: Boolean) {
        dataStore.edit { it[Keys.readToMe] = on }
    }

    override suspend fun setStoryMusic(on: Boolean) {
        dataStore.edit { it[Keys.storyMusic] = on }
    }

    override suspend fun setDebugStorySearch(on: Boolean) {
        dataStore.edit { it[Keys.debugStorySearch] = on }
    }

    override fun kathaPlace(): Flow<KathaPlace?> = dataStore.data.map { prefs ->
    val raw = prefs[Keys.kathaPlace] ?: return@map null
    val parts = raw.split("|")
        if (parts.size != 3) return@map null
    val part = parts[0].toIntOrNull()
    val beat = parts[1].toIntOrNull()
    val at = parts[2].toLongOrNull()
        if (part == null || beat == null || at == null) null else KathaPlace(part, beat, at)
    }

    override suspend fun setKathaPlace(part: Int, beat: Int) {
        dataStore.edit { it[Keys.kathaPlace] = "$part|$beat|${System.currentTimeMillis()}" }
    }

    override suspend fun clearKathaPlace() {
        dataStore.edit { it.remove(Keys.kathaPlace) }
    }

    override suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    /** Samagri ticks for this puja on this day. Older days are dropped. */
    override fun samagriTicks(pujaId: String, date: String): Flow<Set<String>> = dataStore.data.map { prefs ->
        prefs[Keys.samagriTicks].orEmpty().mapNotNull { raw ->
    val parts = raw.split("|", limit = 3)
            if (parts.size == 3 && parts[0] == pujaId && parts[1] == date) parts[2] else null
        }.toSet()
    }

    override suspend fun clearSamagriTicks(pujaId: String, date: String) {
        dataStore.edit { prefs ->
            prefs[Keys.samagriTicks] = prefs[Keys.samagriTicks].orEmpty().filter { raw ->
    val parts = raw.split("|", limit = 3)
                !(parts.size == 3 && parts[0] == pujaId && parts[1] == date)
            }.toSet()
        }
    }

    override suspend fun setSamagriTick(pujaId: String, date: String, itemId: String, ticked: Boolean) {
        dataStore.edit { prefs ->
    val kept = prefs[Keys.samagriTicks].orEmpty().filter { raw ->
    val parts = raw.split("|", limit = 3)
                parts.size == 3 && parts[1] == date
            }.toMutableSet()
    val key = "$pujaId|$date|$itemId"
            if (ticked) kept.add(key) else kept.remove(key)
            prefs[Keys.samagriTicks] = kept
        }
    }

    override fun guidedPlace(pujaId: String): Flow<GuidedPlace?> = dataStore.data.map { prefs ->
        prefs[Keys.guidedPlaces].orEmpty().firstNotNullOfOrNull { raw ->
    val parts = raw.split("|")
            if (parts.size == 3 && parts[0] == pujaId) {
    val index = parts[1].toIntOrNull()
    val at = parts[2].toLongOrNull()
                if (index != null && at != null) GuidedPlace(index, at) else null
            } else {
                null
            }
        }
    }

    override suspend fun setHandsFree(on: Boolean) {
        dataStore.edit { it[Keys.handsFree] = on }
    }

    override suspend fun setGuidedPlace(pujaId: String, index: Int) {
        dataStore.edit { prefs ->
    val kept = prefs[Keys.guidedPlaces].orEmpty().filter { !it.startsWith("$pujaId|") }.toMutableSet()
            kept.add("$pujaId|$index|${System.currentTimeMillis()}")
            prefs[Keys.guidedPlaces] = kept
        }
    }

    private fun Preferences.toSettings(): AppSettings {
    val rashi = this[Keys.rashi]
        return AppSettings(
            lang = this[Keys.lang] ?: "en",
            textView = this[Keys.textView] ?: TextView.Iast.name,
            stateCode = this[Keys.state] ?: "",
            cityId = this[Keys.city] ?: "",
            name = this[Keys.name] ?: "",
            rashi = rashi?.takeIf { it in 1..12 },
            nakshatra = this[Keys.nakshatra] ?: "",
            pada = this[Keys.pada]?.takeIf { it in 1..4 },
            findNakshatraDismissed = this[Keys.findNakshatraDismissed] ?: false,
            gotra = this[Keys.gotra] ?: "",
            onboarded = this[Keys.onboarded] ?: false,
            debugToday = this[Keys.debugToday],
            readToMe = this[Keys.readToMe] ?: true,
            storyMusic = this[Keys.storyMusic] ?: true,
            debugStorySearch = this[Keys.debugStorySearch] ?: false,
            handsFree = this[Keys.handsFree] ?: true,
            birthDate = this[Keys.birthDate] ?: "",
            birthTime = this[Keys.birthTime] ?: "",
            birthTimeKnown = this[Keys.birthTimeKnown] ?: false,
            birthPlaceId = this[Keys.birthPlaceId] ?: "",
            recoveryCode = this[Keys.recoveryCode] ?: "",
            familyReminders = this[Keys.familyReminders] ?: true,
        )
    }

    private object Keys {
    val lang = stringPreferencesKey("lang")
    val textView = stringPreferencesKey("text_view")
    val state = stringPreferencesKey("state_code")
    val city = stringPreferencesKey("city_id")
    val name = stringPreferencesKey("name")
    val rashi = intPreferencesKey("rashi")
    val nakshatra = stringPreferencesKey("nakshatra")
    val pada = intPreferencesKey("pada")
    val findNakshatraDismissed = booleanPreferencesKey("find_nakshatra_dismissed")
    val gotra = stringPreferencesKey("gotra")
    val onboarded = booleanPreferencesKey("onboarded")
    val debugToday = stringPreferencesKey("debug_today")
    val samagriTicks = stringSetPreferencesKey("samagri_ticks")
    val storyAudience = stringSetPreferencesKey("story_audience")
    val sankalpamTab = stringPreferencesKey("sankalpam_tab")
    val readToMe = booleanPreferencesKey("read_to_me")
    val storyMusic = booleanPreferencesKey("story_music")
    val debugStorySearch = booleanPreferencesKey("debug_story_search")
    val kathaPlace = stringPreferencesKey("katha_place")
    val guidedPlaces = stringSetPreferencesKey("guided_places")
    val handsFree = booleanPreferencesKey("hands_free")
    val birthDate = stringPreferencesKey("birth_date")
    val birthTime = stringPreferencesKey("birth_time")
    val birthTimeKnown = booleanPreferencesKey("birth_time_known")
    val birthPlaceId = stringPreferencesKey("birth_place")
    val recoveryCode = stringPreferencesKey("recovery_code")
    val familyReminders = booleanPreferencesKey("family_reminders")
    }

    companion object {
        const val AUDIENCE_LITTLE = "little"
        const val AUDIENCE_OLDER = "older"
    }
}
