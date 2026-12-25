package app.sannidhi.ui.common

import androidx.compose.runtime.Composable

/** A chrome string for the open language. The words stay in the Android string files. */
@Composable
expect fun text(key: String): String

@Composable
expect fun text(key: String, vararg args: Any): String

/** The same chrome string, for a player notification that is not drawn on screen. */
expect fun chromeNow(key: String, vararg args: Any): String

/** Android's back key. The iPhone has no back key; its screens use the visible Back control. */
@Composable
expect fun CloseOnBack(onBack: () -> Unit)
