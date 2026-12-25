@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package app.sannidhi.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import app.sannidhi.shared.R

private fun variable(res: Int, weight: Int) = Font(
    res,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

actual val CormorantFamily = FontFamily(variable(R.font.cormorant_garamond, 600))

actual val InterFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
)

actual val NotoSerifTeluguFamily = FontFamily(
    variable(R.font.noto_serif_telugu, 400),
    variable(R.font.noto_serif_telugu, 600),
)

actual val NotoSerifDevanagariFamily = FontFamily(
    variable(R.font.noto_serif_devanagari, 400),
    variable(R.font.noto_serif_devanagari, 600),
)
