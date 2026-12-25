package app.sannidhi.ui.calendar

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import app.sannidhi.time.LocalDate
import app.sannidhi.time.ZoneOffset

@Composable
actual fun BirthDateDialog(
    initial: LocalDate,
    min: LocalDate,
    max: LocalDate,
    onDismiss: () -> Unit,
    onDate: (LocalDate) -> Unit,
) {
    val context = LocalContext.current
    DisposableEffect(initial, min, max) {
        val activity = context.hostActivity()
        if (activity == null) {
            onDismiss()
            return@DisposableEffect onDispose {}
        }
        val dialog = DatePickerDialog(
            activity,
            { _, year, month, day ->
                runCatching { LocalDate.of(year, month + 1, day) }.getOrNull()?.let(onDate)
                onDismiss()
            },
            initial.year,
            initial.monthValue - 1,
            initial.dayOfMonth,
        )
        dialog.setOnCancelListener { onDismiss() }
        dialog.datePicker.minDate = min.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        dialog.datePicker.maxDate = max.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() + 86_399_000L
        dialog.show()
        onDispose { dialog.dismiss() }
    }
}

@Composable
actual fun BirthTimeDialog(
    hour: Int,
    minute: Int,
    onDismiss: () -> Unit,
    onTime: (Int, Int) -> Unit,
) {
    val context = LocalContext.current
    DisposableEffect(hour, minute) {
        val activity = context.hostActivity()
        if (activity == null) {
            onDismiss()
            return@DisposableEffect onDispose {}
        }
        val dialog = TimePickerDialog(
            activity,
            { _, pickedHour, pickedMinute ->
                onTime(pickedHour, pickedMinute)
                onDismiss()
            },
            hour,
            minute,
            android.text.format.DateFormat.is24HourFormat(activity),
        )
        dialog.setOnCancelListener { onDismiss() }
        dialog.show()
        onDispose { dialog.dismiss() }
    }
}

private fun Context.hostActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
