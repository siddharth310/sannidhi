package app.sannidhi.ui.common

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import app.sannidhi.platform.AndroidPlatform

fun Context.chrome(key: String, vararg args: Any): String {
    val id = resources.getIdentifier(key, "string", packageName)
    if (id == 0) return key
    return if (args.isEmpty()) getString(id) else getString(id, *args)
}

@Composable
actual fun CloseOnBack(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
}

actual fun chromeNow(key: String, vararg args: Any): String {
    val context = AndroidPlatform.appContext ?: return key
    return context.chrome(key, *args)
}

@Composable
actual fun text(key: String): String = text(key, *emptyArray())

@Composable
actual fun text(key: String, vararg args: Any): String {
    val context = LocalContext.current
    val id = context.resources.getIdentifier(key, "string", context.packageName)
    if (id == 0) return key
    return if (args.isEmpty()) context.getString(id) else context.getString(id, *args)
}
