package app.sannidhi.di

import app.sannidhi.content.ContentRepository
import app.sannidhi.practice.HouseholdRepository
import app.sannidhi.practice.PracticeRepository
import app.sannidhi.settings.SettingsStore

/** What every screen can ask the phone for. Android and iPhone each supply one. */
interface AppServices {
    val settingsStore: SettingsStore
    val contentRepository: ContentRepository
    val practiceRepository: PracticeRepository
    val household: HouseholdRepository
    suspend fun clearPersonalData()
}
