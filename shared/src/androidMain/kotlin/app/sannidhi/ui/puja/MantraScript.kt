package app.sannidhi.ui.puja

import app.sannidhi.content.TextView
import app.sannidhi.settings.AppSettings

/** Absolute mantra script chosen by the puja chips. Telugu is stored apart from "my script". */
enum class MantraScript { Telugu, Devanagari, Iast }

fun mantraScript(settings: AppSettings): MantraScript = when (settings.textView) {
    AppSettings.TELUGU_SCRIPT -> MantraScript.Telugu
    TextView.Devanagari.name -> MantraScript.Devanagari
    TextView.Iast.name -> MantraScript.Iast
    else -> when (settings.lang) {
        "te" -> MantraScript.Telugu
        "hi" -> MantraScript.Devanagari
        else -> MantraScript.Iast
    }
}

fun mantraStorage(script: MantraScript): String = when (script) {
    MantraScript.Telugu -> AppSettings.TELUGU_SCRIPT
    MantraScript.Devanagari -> TextView.Devanagari.name
    MantraScript.Iast -> TextView.Iast.name
}

fun mantraView(script: MantraScript): TextView = when (script) {
    MantraScript.Telugu -> TextView.Script
    MantraScript.Devanagari -> TextView.Devanagari
    MantraScript.Iast -> TextView.Iast
}

