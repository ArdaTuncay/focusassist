package com.ardatuncay.focusassist.ui.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(viewModel: FocusViewModel) {
    val context = LocalContext.current
    val isMonitoring by viewModel.isMonitoring.collectAsState()
    var hasUsageAccess by remember { mutableStateOf(viewModel.hasUsageAccess()) }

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
            } else {
                Button(
                    onClick = {
                        if (isMonitoring) viewModel.stopMonitoring() else viewModel.startMonitoring()
                        hasUsageAccess = viewModel.hasUsageAccess()
                    }
                ) {
                    Text(
                        stringResource(
                            if (isMonitoring) R.string.focus_stop else R.string.focus_start
                        )
                    )
                }
            }
        }
    }
}
