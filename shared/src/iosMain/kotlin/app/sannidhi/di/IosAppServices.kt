package app.sannidhi.di

import app.sannidhi.content.ContentRepository
import app.sannidhi.content.IosContentSource
import app.sannidhi.practice.HouseholdRepository
import app.sannidhi.practice.IosPracticeBundle
import app.sannidhi.practice.PracticeAccess
import app.sannidhi.practice.PracticeRepository
import app.sannidhi.settings.IosSettingsStore
import app.sannidhi.settings.SettingsStore

class IosAppServices : AppServices {
    private val practiceBundle = IosPracticeBundle()
    override val settingsStore: SettingsStore = IosSettingsStore()
    override val contentRepository: ContentRepository = ContentRepository(IosContentSource())
    override val practiceRepository: PracticeRepository = practiceBundle.practice
    override val household: HouseholdRepository = practiceBundle.household

    init {
        PracticeAccess.repository = { practiceRepository }
    }

    override suspend fun clearPersonalData() {
        settingsStore.clear()
        practiceBundle.clear()
    }
}
