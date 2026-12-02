package app.sannidhi

import android.app.Application
import app.sannidhi.di.AppContainer
import app.sannidhi.platform.AndroidPlatform
import app.sannidhi.practice.PracticeAccess

class SannidhiApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        AndroidPlatform.appContext = this
        PracticeAccess.repository = { container.practiceRepository }
    }
}
