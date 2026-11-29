package com.example.proof.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.proof.R
import com.example.proof.data.Habit
import com.example.proof.data.ReminderMode

@Composable
fun CreateHabitDialog(
    initial: Habit? = null,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        mode: ReminderMode,
        times: List<Pair<Int, Int>>,
        intervalHours: Int,
        activeFrom: Int,
        activeTo: Int
    ) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var mode by remember { mutableStateOf(initial?.reminderMode ?: ReminderMode.DAILY_TIMES) }
    var times by remember {
        mutableStateOf(
            initial?.reminderTimes?.takeIf { it.isNotEmpty() }
                ?: listOf(9 to 0)
        )
    }
    var intervalHours by remember { mutableIntStateOf(initial?.intervalHours ?: 2) }
    var activeFrom by remember { mutableIntStateOf(initial?.activeFromHour ?: 8) }
    var activeTo by remember { mutableIntStateOf(initial?.activeToHour ?: 22) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(if (initial == null) R.string.dialog_new_habit else R.string.dialog_edit_habit))
        },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.dialog_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    stringResource(R.string.dialog_reminders_label),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = mode == ReminderMode.DAILY_TIMES,
                        onClick = { mode = ReminderMode.DAILY_TIMES },
                        label = { Text(stringResource(R.string.dialog_mode_times)) }
                    )
                    FilterChip(
                        selected = mode == ReminderMode.INTERVAL,
                        onClick = { mode = ReminderMode.INTERVAL },
                        label = { Text(stringResource(R.string.dialog_mode_interval)) }
                    )
                    FilterChip(
                        selected = mode == ReminderMode.OFF,
                        onClick = { mode = ReminderMode.OFF },
                        label = { Text(stringResource(R.string.dialog_mode_off)) }
                    )
                }

                when (mode) {
                    ReminderMode.DAILY_TIMES -> {
                        Text(
                            stringResource(R.string.dialog_times_hint),
                            style = MaterialTheme.typography.bodySmall
                        )
                        times.forEachIndexed { index, (h, m) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TimeField(
                                    hour = h, minute = m,
                                    onChange = { nh, nm ->
                                        times = times.toMutableList().also { it[index] = nh to nm }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = {
                                    if (times.size > 1) {
                                        times = times.toMutableList().also { it.removeAt(index) }
                                    }
                                }) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = stringResource(R.string.dialog_delete_time)
                                    )
                                }
                            }
                        }
                        TextButton(onClick = { times = times + (12 to 0) }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.dialog_add_time))
                        }
                    }

                    ReminderMode.INTERVAL -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.dialog_interval_every))
                            Spacer(Modifier.width(8.dp))
                            OutlinedTextField(
                                value = intervalHours.toString(),
                                onValueChange = {
                                    it.toIntOrNull()?.let { v -> if (v in 1..12) intervalHours = v }
                                },
                                label = { Text(stringResource(R.string.dialog_interval_hours)) },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier.width(100.dp),
                                singleLine = true
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.dialog_active_from))
                            Spacer(Modifier.width(8.dp))
                            OutlinedTextField(
                                value = activeFrom.toString(),
                                onValueChange = {
                                    it.toIntOrNull()?.let { v -> if (v in 0..23) activeFrom = v }
                                },
                                label = { Text(stringResource(R.string.dialog_hour_label)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(90.dp),
                                singleLine = true
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.dialog_active_to))
                            Spacer(Modifier.width(8.dp))
                            OutlinedTextField(
                                value = activeTo.toString(),
                                onValueChange = {
                                    it.toIntOrNull()?.let { v -> if (v in 0..23) activeTo = v }
                                },
                                label = { Text(stringResource(R.string.dialog_hour_label)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(90.dp),
                                singleLine = true
                            )
                        }
                    }

                    ReminderMode.OFF -> {
                        Text(
                            stringResource(R.string.dialog_off_hint),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            name.trim(),
                            mode,
                            times.sortedBy { it.first * 60 + it.second },
                            intervalHours,
                            activeFrom,
                            activeTo
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text(stringResource(R.string.dialog_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        }
    )
}

@Composable
private fun TimeField(
    hour: Int,
    minute: Int,
    onChange: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = hour.toString().padStart(2, '0'),
            onValueChange = { it.toIntOrNull()?.let { v -> if (v in 0..23) onChange(v, minute) } },
            label = { Text("HH") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.width(80.dp),
            singleLine = true
        )
        Text(" : ", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = minute.toString().padStart(2, '0'),
            onValueChange = { it.toIntOrNull()?.let { v -> if (v in 0..59) onChange(hour, v) } },
            label = { Text("MM") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.width(80.dp),
            singleLine = true
        )
    }
}