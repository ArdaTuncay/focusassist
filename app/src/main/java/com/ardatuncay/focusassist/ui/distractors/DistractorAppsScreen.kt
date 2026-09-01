package com.ardatuncay.focusassist.ui.distractors

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Android
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ardatuncay.focusassist.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DistractorAppsScreen(viewModel: DistractorAppsViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.distractor_apps_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        when (val current = state) {
            is DistractorAppsUiState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            is DistractorAppsUiState.Loaded -> LazyColumn(modifier = Modifier.padding(padding)) {
                item {
                    Text(
                        text = stringResource(R.string.distractor_apps_hint),
                        modifier = Modifier.padding(16.dp)
                    )
                }
                items(current.rows, key = { it.app.packageName }) { row ->
                    ListItem(
                        leadingContent = {
                            val bitmap = row.app.icon?.asImageBitmap()
                            if (bitmap != null) {
                                Image(bitmap = bitmap, contentDescription = null, modifier = Modifier.size(40.dp))
                            } else {
                                Icon(Icons.Default.Android, contentDescription = null, modifier = Modifier.size(40.dp))
                            }
                        },
                        headlineContent = { Text(row.app.label) },
                        trailingContent = {
                            Checkbox(
                                checked = row.selected,
                                onCheckedChange = { checked -> viewModel.setSelected(row.app, checked) }
                            )
                        }
                    )
                }
            }
        }
    }
}
