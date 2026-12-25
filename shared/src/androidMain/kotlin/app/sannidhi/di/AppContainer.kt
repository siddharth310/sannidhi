package app.sannidhi.di

import android.content.Context
import app.sannidhi.content.AndroidContentSource
import app.sannidhi.content.ContentRepository
import app.sannidhi.practice.AndroidPracticeBundle
import app.sannidhi.practice.HouseholdRepository
import app.sannidhi.practice.PracticeRepository
import app.sannidhi.settings.AppSettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppContainer(context: Context) : AppServices {
    private val appContext = context.applicationContext
    private val practiceBundle = AndroidPracticeBundle(appContext)

    override val settingsStore = AppSettingsStore(appContext)
    override val contentRepository: ContentRepository = ContentRepository(AndroidContentSource(appContext))
    override val practiceRepository: PracticeRepository = practiceBundle.practice
    override val household: HouseholdRepository = practiceBundle.household

    override suspend fun clearPersonalData() {
        settingsStore.clear()
        withContext(Dispatchers.IO) {
            practiceBundle.clearAll()
            appContext.cacheDir.deleteRecursively()
        }
    }
}
