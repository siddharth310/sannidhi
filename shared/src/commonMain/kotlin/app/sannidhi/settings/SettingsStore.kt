package app.sannidhi.settings

import kotlinx.coroutines.flow.Flow

/** Language, place, name and practice choices kept on this phone. */
interface SettingsStore {
    val settings: Flow<AppSettings>

    suspend fun setLang(lang: String)
    suspend fun setTextView(view: String)
    suspend fun setPlace(stateCode: String, cityId: String)
    suspend fun setName(name: String)
    suspend fun setRashi(rashi: Int?)
    suspend fun setNakshatra(value: String)
    suspend fun setFoundStar(
        nakshatraId: String,
        pada: Int,
        rashi: Int,
        birthDate: String? = null,
        birthTime: String? = null,
        birthTimeKnown: Boolean? = null,
        birthPlaceId: String? = null,
    )
    suspend fun ensureRecoveryCode(): String
    suspend fun setFindNakshatraDismissed(value: Boolean)
    suspend fun setGotra(value: String)
    suspend fun setOnboarded(onboarded: Boolean)
    suspend fun setDebugToday(isoDate: String?)
    fun storyAudience(storyId: String): Flow<String?>
    suspend fun setStoryAudience(storyId: String, audience: String)
    fun sankalpamTab(): Flow<String>
    suspend fun setSankalpamTab(tab: String)
    suspend fun setReadToMe(on: Boolean)
    suspend fun setStoryMusic(on: Boolean)
    suspend fun setDebugStorySearch(on: Boolean)
    fun kathaPlace(): Flow<KathaPlace?>
    suspend fun setKathaPlace(part: Int, beat: Int)
    suspend fun clearKathaPlace()
    suspend fun clear()
    fun samagriTicks(pujaId: String, date: String): Flow<Set<String>>
    suspend fun clearSamagriTicks(pujaId: String, date: String)
    suspend fun setSamagriTick(pujaId: String, date: String, itemId: String, ticked: Boolean)
    fun guidedPlace(pujaId: String): Flow<GuidedPlace?>
    suspend fun setHandsFree(on: Boolean)
    suspend fun setGuidedPlace(pujaId: String, index: Int)
}
