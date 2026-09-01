package com.ardatuncay.focusassist.ui.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ardatuncay.focusassist.R

private const val NO_TASK_SELECTED = "" // dropdown'da "Genel odaklanma" seçeneğini temsil eder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(viewModel: FocusViewModel) {
    val context = LocalContext.current
    val isMonitoring by viewModel.isMonitoring.collectAsState()
    val incompleteTasks by viewModel.incompleteTaskTitles.collectAsState()
    val hasDistractorApps by viewModel.hasDistractorApps.collectAsState()
    var hasUsageAccess by remember { mutableStateOf(viewModel.hasUsageAccess()) }
    var selectedTask by remember { mutableStateOf(NO_TASK_SELECTED) }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.focus_screen_title)) }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!hasUsageAccess) {
                Text(stringResource(R.string.focus_usage_access_needed))
                Button(onClick = {
                    context.startActivity(com.ardatuncay.focusassist.service.UsageAccessPermission.buildSettingsIntent())
                }) {
                    Text(stringResource(R.string.focus_grant_usage_access))
                }
            } else if (isMonitoring) {
                Button(onClick = { viewModel.stopMonitoring() }) {
                    Text(stringResource(R.string.focus_stop))
                }
            } else {
                if (!hasDistractorApps) {
                    Text(
                        text = stringResource(R.string.focus_no_distractors_warning),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                TaskPicker(
                    incompleteTasks = incompleteTasks,
                    selectedTask = selectedTask,
                    onTaskSelected = { selectedTask = it }
                )
                Button(onClick = {
                    viewModel.startMonitoring(selectedTask.ifEmpty { null })
                }) {
                    Text(stringResource(R.string.focus_start))
                }
            }
        }
    }
}

// menuAnchor() no-arg overload deprecated lehine (MenuAnchorType, enabled) alan overload'a; bu
// compose-bom (2025.01.01) sürümünde o overload'un tam import yolu belirsizdi, güvenli olan seçildi.
@Suppress("DEPRECATION")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskPicker(
    incompleteTasks: List<String>,
    selectedTask: String,
    onTaskSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val noneLabel = stringResource(R.string.focus_task_picker_none)
    val displayValue = selectedTask.ifEmpty { noneLabel }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = displayValue,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.focus_task_picker_label)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(noneLabel) },
                onClick = {
                    onTaskSelected(NO_TASK_SELECTED)
                    expanded = false
                }
            )
            incompleteTasks.forEach { title ->
                DropdownMenuItem(
                    text = { Text(title) },
                    onClick = {
                        onTaskSelected(title)
                        expanded = false
                    }
                )
            }
        }
    }
}
