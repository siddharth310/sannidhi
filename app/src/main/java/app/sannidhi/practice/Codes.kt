package app.sannidhi.practice

private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

fun groupCode(): String = build(6)

fun recoveryCode(): String = listOf(build(4), build(4), build(4)).joinToString("-")

fun sameCode(left: String, right: String): Boolean =
    left.filter { it.isLetterOrDigit() }.equals(right.filter { it.isLetterOrDigit() }, ignoreCase = true)

/** A name that can be printed on a wish. Blank is allowed. Digits and links are not. */
fun senderLine(raw: String): String? {
    val name = raw.trim()
    if (name.isEmpty()) return ""
    if (name.length > 40) return null
    if (name.any { it.isDigit() }) return null
    val lower = name.lowercase()
    if ("http" in lower || "www." in lower) return null
    return name
}

private fun build(length: Int): String = buildString(length) {
    repeat(length) { append(ALPHABET[kotlin.random.Random.nextInt(ALPHABET.length)]) }
}
