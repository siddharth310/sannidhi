package app.sannidhi.settings

import app.sannidhi.time.*

import app.sannidhi.content.Lang
import app.sannidhi.content.TextView
import kotlinx.serialization.Serializable

@Serializable
data class AppSettings(
    val lang: String = "en",
    val textView: String = TextView.Iast.name,
    val stateCode: String = "",
    val cityId: String = "",
    val name: String = "",
    val rashi: Int? = null,
    val nakshatra: String = "",
    val pada: Int? = null,
    val findNakshatraDismissed: Boolean = false,
    val gotra: String = "",
    val onboarded: Boolean = false,
    val debugToday: String? = null,
    val readToMe: Boolean = true,
    val storyMusic: Boolean = true,
    val debugStorySearch: Boolean = false,
    val handsFree: Boolean = true,
    val birthDate: String = "",
    val birthTime: String = "",
    val birthTimeKnown: Boolean = false,
    val birthPlaceId: String = "",
    val recoveryCode: String = "",
    val familyReminders: Boolean = true,
) {
    fun language(): Lang = when (lang) {
        "te" -> Lang.te
        "hi" -> Lang.hi
        else -> Lang.en
    }

    /** Home info line: Telugu script in te, Devanagari in hi, IAST in en. */
    fun infoView(): TextView = when (lang) {
        "te" -> TextView.Script
        "hi" -> TextView.Devanagari
        else -> TextView.Iast
    }

    companion object {
        const val TELUGU_SCRIPT = "Telugu"

        /** Sacred-text script that matches an app language. */
        fun textViewFor(lang: String): String = when (lang) {
            "te" -> TextView.Script.name
            "hi" -> TextView.Devanagari.name
            else -> TextView.Iast.name
        }
    }

    fun textViewEnum(): TextView = when (textView) {
        TextView.Devanagari.name -> TextView.Devanagari
        TextView.Script.name, TELUGU_SCRIPT -> TextView.Script
        else -> TextView.Iast
    }

    fun today(): LocalDate = debugToday?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: LocalDate.now()
}

data class GuidedPlace(val index: Int, val at: Long)

data class KathaPlace(val part: Int, val beat: Int, val at: Long)

