package app.sannidhi.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import app.sannidhi.platform.bundledPath
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.stringWithContentsOfFile

val LocalChromeLang = staticCompositionLocalOf { "en" }

var iosChromeLang: String = "en"

@Composable
actual fun CloseOnBack(onBack: () -> Unit) = Unit

actual fun chromeNow(key: String, vararg args: Any): String {
    val value = table(iosChromeLang)[key] ?: table("en")[key] ?: key
    if (args.isEmpty()) return value
    return formatString(iosChromeLang, value, args.toList())
}

private val tables = mutableMapOf<String, Map<String, String>>()

@Composable
actual fun text(key: String): String = text(key, *emptyArray())

@Composable
actual fun text(key: String, vararg args: Any): String {
    val lang = LocalChromeLang.current
    val value = table(lang)[key] ?: table("en")[key] ?: key
    if (args.isEmpty()) return value
    return formatString(lang, value, args.toList())
}

private fun formatString(localeTag: String, pattern: String, args: List<Any?>): String =
    app.sannidhi.time.formatString(localeTag, pattern, args)

@OptIn(ExperimentalForeignApi::class)
private fun table(lang: String): Map<String, String> = tables.getOrPut(lang) {
    val english = readXml("strings-en.xml")
    if (lang == "en") english else english + readXml("strings-$lang.xml")
}

@OptIn(ExperimentalForeignApi::class)
private fun readXml(name: String): Map<String, String> {
    val path = bundledPath(name) ?: return emptyMap()
    val raw = NSString.stringWithContentsOfFile(path, encoding = NSUTF8StringEncoding, error = null)?.toString()
        ?: return emptyMap()
    val out = linkedMapOf<String, String>()
    val pattern = Regex("<string name=\"([^\"]+)\"[^>]*>([\\s\\S]*?)</string>")
    pattern.findAll(raw).forEach { match ->
        out[match.groupValues[1]] = unescape(match.groupValues[2])
    }
    return out
}

private fun unescape(value: String): String = value
    .replace("\\'", "'")
    .replace("\\\"", "\"")
    .replace("\\n", "\n")
    .replace("&amp;", "&")
    .replace("&lt;", "<")
    .replace("&gt;", ">")
    .replace("&quot;", "\"")
    .replace("&#39;", "'")
    .replace("\\u0020", " ")
