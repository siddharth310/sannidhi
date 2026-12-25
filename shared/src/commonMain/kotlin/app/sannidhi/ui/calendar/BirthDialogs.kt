package app.sannidhi.ui.calendar

import androidx.compose.runtime.Composable
import app.sannidhi.time.LocalDate

@Composable
expect fun BirthDateDialog(
    initial: LocalDate,
    min: LocalDate,
    max: LocalDate,
    onDismiss: () -> Unit,
    onDate: (LocalDate) -> Unit,
)

@Composable
expect fun BirthTimeDialog(
    hour: Int,
    minute: Int,
    onDismiss: () -> Unit,
    onTime: (Int, Int) -> Unit,
)
