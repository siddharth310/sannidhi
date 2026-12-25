package app.sannidhi.ui.stories

import androidx.compose.runtime.Composable

/** A story film from a bundled file, or from an https address already stored in content. */
@Composable
expect fun StoryFilm(source: String)
