package app.sannidhi.ui.v4

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Soft tholu figure. Sways about the feet unless the phone is set to remove animations. */
@Composable
expect fun SoftTholu(
    assetPath: String,
    modifier: Modifier = Modifier,
    phaseOffset: Float = 0f,
    head: Boolean = false,
    mouse: Boolean = false,
)
