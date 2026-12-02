package app.sannidhi.content

/** Reads a bundled content file. Android uses assets. The iPhone bundle is wired later. */
interface ContentSource {
    fun readText(path: String): String
    fun exists(path: String): Boolean
}
