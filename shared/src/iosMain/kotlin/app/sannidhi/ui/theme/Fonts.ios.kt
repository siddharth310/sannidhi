@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package app.sannidhi.ui.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import app.sannidhi.platform.bundledPath
import app.sannidhi.platform.readBytes

private fun face(file: String, weight: FontWeight) = Font(
    file,
    bundledPath(file)?.let { readBytes(it) } ?: ByteArray(0),
    weight,
    FontStyle.Normal,
)

actual val CormorantFamily = FontFamily(face("cormorant_garamond.ttf", FontWeight.SemiBold))

actual val InterFamily = FontFamily(
    face("inter_regular.ttf", FontWeight.Normal),
    face("inter_medium.ttf", FontWeight.Medium),
)

actual val NotoSerifTeluguFamily = FontFamily(
    face("noto_serif_telugu.ttf", FontWeight.Normal),
    face("noto_serif_telugu.ttf", FontWeight.SemiBold),
)

actual val NotoSerifDevanagariFamily = FontFamily(
    face("noto_serif_devanagari.ttf", FontWeight.Normal),
    face("noto_serif_devanagari.ttf", FontWeight.SemiBold),
)
