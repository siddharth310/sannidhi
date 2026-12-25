package app.sannidhi.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.sannidhi.content.Lang
import app.sannidhi.content.TextView

expect val CormorantFamily: FontFamily
expect val InterFamily: FontFamily
expect val NotoSerifTeluguFamily: FontFamily
expect val NotoSerifDevanagariFamily: FontFamily

fun SacredStyle(view: TextView, lang: Lang, sizeSp: Int = 24): TextStyle {
    val family = when (view) {
        TextView.Iast -> CormorantFamily
        TextView.Devanagari -> NotoSerifDevanagariFamily
        TextView.Script -> if (lang == Lang.te) NotoSerifTeluguFamily else NotoSerifDevanagariFamily
    }
    val size = sizeSp.sp
    return TextStyle(fontFamily = family, fontSize = size, lineHeight = size * 1.5f)
}

/** A god's name in the chosen text view. Plain English stays in the title face. */
fun shownNameStyle(view: TextView, lang: Lang): TextStyle {
    if (view == TextView.Script && lang == Lang.en) return TitleStyle
    return SacredStyle(view, lang, 22).copy(fontWeight = FontWeight.SemiBold)
}

private val DisplayStyle = TextStyle(fontFamily = CormorantFamily, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 38.sp)
internal val TitleStyle = TextStyle(fontFamily = CormorantFamily, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp)
private val BodyStyle = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Normal, fontSize = 18.sp, lineHeight = 26.sp)
private val BodyMinStyle = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp)
private val LabelStyle = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 20.sp)

val SannidhiTypography = Typography(
    displayLarge = DisplayStyle,
    displayMedium = DisplayStyle,
    displaySmall = DisplayStyle,
    headlineLarge = TitleStyle,
    headlineMedium = TitleStyle,
    headlineSmall = TitleStyle,
    titleLarge = TitleStyle,
    titleMedium = TitleStyle,
    titleSmall = TitleStyle,
    bodyLarge = BodyStyle,
    bodyMedium = BodyMinStyle,
    bodySmall = BodyMinStyle,
    labelLarge = LabelStyle,
    labelMedium = LabelStyle,
    labelSmall = LabelStyle,
)
