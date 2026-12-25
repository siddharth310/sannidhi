package app.sannidhi.ui.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.sannidhi.time.Instant
import app.sannidhi.time.LocalDate
import app.sannidhi.time.ZoneOffset
import app.sannidhi.ui.common.text

@OptIn(ExperimentalMaterial3Api::class)
@Composable
actual fun BirthDateDialog(
    initial: LocalDate,
    min: LocalDate,
    max: LocalDate,
    onDismiss: () -> Unit,
    onDate: (LocalDate) -> Unit,
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val millis = state.selectedDateMillis
                if (millis != null) {
                    val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    if (!picked.isBefore(min) && !picked.isAfter(max)) onDate(picked)
                }
                onDismiss()
            }) { Text(text("save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(text("cancel")) } },
    ) { DatePicker(state) }
}

@Composable
actual fun BirthTimeDialog(
    hour: Int,
    minute: Int,
    onDismiss: () -> Unit,
    onTime: (Int, Int) -> Unit,
) {
    var chosenHour by androidx.compose.runtime.remember { mutableIntStateOf(hour) }
    var chosenMinute by androidx.compose.runtime.remember { mutableIntStateOf(minute) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onTime(chosenHour, chosenMinute)
                onDismiss()
            }) { Text(text("save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(text("cancel")) } },
        title = { Text(text("birth_time")) },
        text = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Stepper(chosenHour.toString().padStart(2, '0')) { chosenHour = (chosenHour + it).mod(24) }
                Stepper(chosenMinute.toString().padStart(2, '0')) { chosenMinute = (chosenMinute + it).mod(60) }
            }
        },
    )
}

@Composable
private fun Stepper(label: String, change: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("+", modifier = Modifier.heightIn(min = 56.dp).clickable { change(1) }.padding(16.dp))
        Text(label)
        Text("–", modifier = Modifier.heightIn(min = 56.dp).clickable { change(-1) }.padding(16.dp))
    }
}
