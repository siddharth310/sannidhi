package app.sannidhi.content

import android.content.Context

class AndroidContentSource(context: Context) : ContentSource {
    private val assets = context.applicationContext.assets

    override fun readText(path: String): String =
        assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }

    override fun exists(path: String): Boolean = runCatching {
        assets.open(path).close()
        true
    }.getOrDefault(false)
}
