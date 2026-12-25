@file:OptIn(
    androidx.compose.runtime.ExperimentalComposeApi::class,
    androidx.compose.ui.ExperimentalComposeUiApi::class,
)

package app.sannidhi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.AccessibilitySyncOptions
import androidx.compose.ui.window.ComposeUIViewController
import app.sannidhi.di.IosAppServices
import app.sannidhi.settings.AppSettings
import app.sannidhi.ui.common.LocalChromeLang
import app.sannidhi.ui.common.iosChromeLang
import app.sannidhi.ui.navigation.SannidhiNavHost
import app.sannidhi.ui.theme.SannidhiTheme
import platform.UIKit.UIScreen
import platform.UIKit.UIUserInterfaceStyle

@OptIn(ExperimentalComposeUiApi::class)
fun MainViewController() = ComposeUIViewController(configure = {
    accessibilitySyncOptions = AccessibilitySyncOptions.Always(debugLogger = null)
}) {
    IosRoot()
}

@Composable
private fun IosRoot() {
    val graph = remember { IosAppServices() }
    val settings by graph.settingsStore.settings.collectAsState(initial = AppSettings())
    val dark = UIScreen.mainScreen.traitCollection.userInterfaceStyle == UIUserInterfaceStyle.UIUserInterfaceStyleDark
    SideEffect { iosChromeLang = settings.lang }
    CompositionLocalProvider(LocalChromeLang provides settings.lang) {
        SannidhiTheme(darkTheme = dark) {
            SannidhiNavHost(graph)
        }
    }
}
