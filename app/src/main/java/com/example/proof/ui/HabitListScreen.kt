package com.example.proof.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proof.R
import com.example.proof.data.Habit
import com.example.proof.data.ReminderMode
import com.example.proof.viewmodel.HabitListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitListScreen(
    onOpenHabit: (String) -> Unit,
    onOpenPaywall: () -> Unit,
    vm: HabitListViewModel = viewModel()
) {
    val habits by vm.habits.collectAsState()
    val isPro by vm.isPro.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var habitToEdit by remember { mutableStateOf<Habit?>(null) }
    var showLimitDialog by remember { mutableStateOf(false) }
    var habitToDelete by remember { mutableStateOf<Habit?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.habit_list_title)) },
                actions = {
                    if (!isPro) {
                        TextButton(onClick = onOpenPaywall) {
                            Text(stringResource(R.string.habit_list_pro))
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                if (isPro || habits.size < 2) {
                    showCreateDialog = true
                } else {
                    showLimitDialog = true
                }
            }) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = stringResource(R.string.habit_list_create)
                )
            }
        }
    ) { padding ->
        if (habits.isEmpty()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        stringResource(R.string.habit_list_empty_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.habit_list_empty_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(Modifier.padding(padding)) {
                items(habits, key = { it.id }) { habit ->
                    HabitRow(
                        habit = habit,
                        onClick = { onOpenHabit(habit.id) },
                        onEdit = { habitToEdit = habit },
                        onDelete = { habitToDelete = habit }
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateHabitDialog(
            onDismiss = { showCreateDialog = false },
            onSave = { name, mode, times, intervalHours, activeFrom, activeTo ->
                vm.createHabit(name, mode, times, intervalHours, activeFrom, activeTo)
                showCreateDialog = false
            }
        )
    }

    habitToEdit?.let { editing ->
        CreateHabitDialog(
            initial = editing,
            onDismiss = { habitToEdit = null },
            onSave = { name, mode, times, intervalHours, activeFrom, activeTo ->
                vm.updateHabit(
                    editing.copy(
                        name = name,
                        reminderMode = mode,
                        reminderTimesRaw = times.joinToString(",") { "%02d:%02d".format(it.first, it.second) },
                        intervalHours = intervalHours,
                        activeFromHour = activeFrom,
                        activeToHour = activeTo
                    )
                )
                habitToEdit = null
            }
        )
    }

    if (showLimitDialog) {
        AlertDialog(
            onDismissRequest = { showLimitDialog = false },
            title = { Text(stringResource(R.string.limit_title)) },
            text = { Text(stringResource(R.string.limit_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showLimitDialog = false
                    onOpenPaywall()
                }) {
                    Text(stringResource(R.string.limit_go_pro))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLimitDialog = false }) {
                    Text(stringResource(R.string.limit_later))
                }
            }
        )
    }

    habitToDelete?.let { deleting ->
        AlertDialog(
            onDismissRequest = { habitToDelete = null },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_message, deleting.name)) },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteHabit(deleting)
                    habitToDelete = null
                }) {
                    Text(stringResource(R.string.delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { habitToDelete = null }) {
                    Text(stringResource(R.string.delete_cancel))
                }
            }
        )
    }
}

@Composable
private fun HabitRow(
    habit: Habit,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(habit.name, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(2.dp))
            Text(
                scheduleSummary(habit),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onEdit) {
            Icon(
                Icons.Default.Edit,
                contentDescription = stringResource(R.string.habit_list_edit)
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Default.Delete,
                contentDescription = stringResource(R.string.habit_list_delete)
            )
        }
    }
}

@Composable
private fun scheduleSummary(habit: Habit): String = when (habit.reminderMode) {
    ReminderMode.OFF -> stringResource(R.string.schedule_off)
    ReminderMode.DAILY_TIMES -> {
        val times = habit.reminderTimes
        if (times.isEmpty()) stringResource(R.string.schedule_off)
        else times.joinToString(", ") { "%02d:%02d".format(it.first, it.second) }
    }
    ReminderMode.INTERVAL -> stringResource(
        R.string.schedule_interval,
        habit.intervalHours,
        habit.activeFromHour,
        habit.activeToHour
    )
}