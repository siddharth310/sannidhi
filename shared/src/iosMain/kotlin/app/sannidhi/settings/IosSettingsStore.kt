package app.sannidhi.settings

import app.sannidhi.practice.recoveryCode
import app.sannidhi.time.wallClockMillis
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import platform.Foundation.NSUserDefaults

class IosSettingsStore : SettingsStore {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val bag = MutableStateFlow(load())

    override val settings: Flow<AppSettings> = bag.map { it.settings }

    override suspend fun setLang(lang: String) = update {
        it.copy(settings = it.settings.copy(lang = lang, textView = AppSettings.textViewFor(lang)))
    }

    override suspend fun setTextView(view: String) = update {
        it.copy(settings = it.settings.copy(textView = view))
    }

    override suspend fun setPlace(stateCode: String, cityId: String) = update {
        it.copy(settings = it.settings.copy(stateCode = stateCode, cityId = cityId))
    }

    override suspend fun setName(name: String) = update {
        it.copy(settings = it.settings.copy(name = name))
    }

    override suspend fun setRashi(rashi: Int?) = update {
        it.copy(settings = it.settings.copy(rashi = rashi))
    }

    override suspend fun setNakshatra(value: String) = update {
        it.copy(settings = it.settings.copy(nakshatra = value, pada = null))
    }

    override suspend fun setFoundStar(
        nakshatraId: String,
        pada: Int,
        rashi: Int,
        birthDate: String?,
        birthTime: String?,
        birthTimeKnown: Boolean?,
        birthPlaceId: String?,
    ) = update {
        val current = it.settings
        it.copy(
            settings = current.copy(
                nakshatra = nakshatraId,
                pada = pada,
                rashi = rashi,
                birthDate = birthDate ?: current.birthDate,
                birthTime = birthTime ?: current.birthTime,
                birthTimeKnown = birthTimeKnown ?: current.birthTimeKnown,
                birthPlaceId = birthPlaceId ?: current.birthPlaceId,
            ),
        )
    }

    override suspend fun ensureRecoveryCode(): String {
        val existing = bag.value.settings.recoveryCode
        if (existing.isNotBlank()) return existing
        val code = recoveryCode()
        update { it.copy(settings = it.settings.copy(recoveryCode = code)) }
        return code
    }

    override suspend fun setFindNakshatraDismissed(value: Boolean) = update {
        it.copy(settings = it.settings.copy(findNakshatraDismissed = value))
    }

    override suspend fun setGotra(value: String) = update {
        it.copy(settings = it.settings.copy(gotra = value))
    }

    override suspend fun setOnboarded(onboarded: Boolean) = update {
        it.copy(settings = it.settings.copy(onboarded = onboarded))
    }

    override suspend fun setDebugToday(isoDate: String?) = update {
        it.copy(settings = it.settings.copy(debugToday = isoDate?.takeIf { value -> value.isNotBlank() }))
    }

    override fun storyAudience(storyId: String): Flow<String?> = bag.map { stored ->
        stored.audience.firstOrNull { it.startsWith("$storyId=") }
            ?.substringAfter("=")
            ?.takeIf { it == LITTLE || it == OLDER }
    }

    override suspend fun setStoryAudience(storyId: String, audience: String) = update {
        val kept = it.audience.filterNot { row -> row.startsWith("$storyId=") }.toMutableList()
        kept.add("$storyId=$audience")
        it.copy(audience = kept)
    }

    override fun sankalpamTab(): Flow<String> = bag.map { it.tab }

    override suspend fun setSankalpamTab(tab: String) = update { it.copy(tab = tab) }

    override suspend fun setReadToMe(on: Boolean) = update {
        it.copy(settings = it.settings.copy(readToMe = on))
    }

    override suspend fun setStoryMusic(on: Boolean) = update {
        it.copy(settings = it.settings.copy(storyMusic = on))
    }

    override suspend fun setDebugStorySearch(on: Boolean) = update {
        it.copy(settings = it.settings.copy(debugStorySearch = on))
    }

    override fun kathaPlace(): Flow<KathaPlace?> = bag.map { stored ->
        val raw = stored.katha ?: return@map null
        val parts = raw.split("|")
        if (parts.size != 3) return@map null
        val part = parts[0].toIntOrNull() ?: return@map null
        val beat = parts[1].toIntOrNull() ?: return@map null
        val at = parts[2].toLongOrNull() ?: return@map null
        KathaPlace(part, beat, at)
    }

    override suspend fun setKathaPlace(part: Int, beat: Int) = update {
        it.copy(katha = "$part|$beat|${wallClockMillis()}")
    }

    override suspend fun clearKathaPlace() = update { it.copy(katha = null) }

    override suspend fun clear() {
        bag.value = Bag()
        save(bag.value)
    }

    override fun samagriTicks(pujaId: String, date: String): Flow<Set<String>> = bag.map { stored ->
        stored.samagri.mapNotNull { raw ->
            val parts = raw.split("|", limit = 3)
            if (parts.size == 3 && parts[0] == pujaId && parts[1] == date) parts[2] else null
        }.toSet()
    }

    override suspend fun clearSamagriTicks(pujaId: String, date: String) = update { stored ->
        stored.copy(
            samagri = stored.samagri.filter { raw ->
                val parts = raw.split("|", limit = 3)
                !(parts.size == 3 && parts[0] == pujaId && parts[1] == date)
            },
        )
    }

    override suspend fun setSamagriTick(pujaId: String, date: String, itemId: String, ticked: Boolean) = update { stored ->
        val kept = stored.samagri.filter { raw ->
            val parts = raw.split("|", limit = 3)
            parts.size == 3 && parts[1] == date
        }.toMutableList()
        val key = "$pujaId|$date|$itemId"
        if (ticked) {
            if (key !in kept) kept.add(key)
        } else {
            kept.remove(key)
        }
        stored.copy(samagri = kept)
    }

    override fun guidedPlace(pujaId: String): Flow<GuidedPlace?> = bag.map { stored ->
        stored.guided.firstNotNullOfOrNull { raw ->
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

    override suspend fun setHandsFree(on: Boolean) = update {
        it.copy(settings = it.settings.copy(handsFree = on))
    }

    override suspend fun setGuidedPlace(pujaId: String, index: Int) = update { stored ->
        val kept = stored.guided.filterNot { it.startsWith("$pujaId|") }.toMutableList()
        kept.add("$pujaId|$index|${wallClockMillis()}")
        stored.copy(guided = kept)
    }

    private suspend fun update(change: (Bag) -> Bag) {
        val next = change(bag.value).normalized()
        bag.value = next
        save(next)
    }

    private fun load(): Bag {
        val raw = NSUserDefaults.standardUserDefaults.stringForKey(KEY) ?: return Bag()
        return runCatching { json.decodeFromString<Bag>(raw) }.getOrDefault(Bag()).normalized()
    }

    private fun save(value: Bag) {
        NSUserDefaults.standardUserDefaults.setObject(json.encodeToString(value), forKey = KEY)
    }

    private fun Bag.normalized(): Bag {
        val rashi = settings.rashi?.takeIf { it in 1..12 }
        val pada = settings.pada?.takeIf { it in 1..4 }
        return copy(settings = settings.copy(rashi = rashi, pada = pada))
    }

    @Serializable
    private data class Bag(
        val settings: AppSettings = AppSettings(),
        val audience: List<String> = emptyList(),
        val samagri: List<String> = emptyList(),
        val guided: List<String> = emptyList(),
        val katha: String? = null,
        val tab: String = "japam",
    )

    private companion object {
        const val KEY = "sannidhi_bag"
        const val LITTLE = "little"
        const val OLDER = "older"
    }
}
