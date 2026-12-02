package app.sannidhi.content

import app.sannidhi.platform.bundledPath
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.stringWithContentsOfFile

/** Reads the copy of content bundled in the app. Nothing is fetched over the network. */
class IosContentSource : ContentSource {
    @OptIn(ExperimentalForeignApi::class)
    override fun readText(path: String): String {
        val file = bundledPath(path) ?: error("Missing bundled content: $path")
        val text = NSString.stringWithContentsOfFile(file, encoding = NSUTF8StringEncoding, error = null)
            ?: error("Missing bundled content: $path")
        return text.toString()
    }

    override fun exists(path: String): Boolean = bundledPath(path) != null
}
