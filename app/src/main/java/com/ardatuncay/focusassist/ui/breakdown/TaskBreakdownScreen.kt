package com.ardatuncay.focusassist.ui.breakdown

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ardatuncay.focusassist.domain.breakdown.BreakdownSource
import com.ardatuncay.focusassist.domain.breakdown.MicroStep

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskBreakdownScreen(
    taskTitle: String,
    viewModel: TaskBreakdownViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(taskTitle, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        when (val current = state) {
            is BreakdownUiState.Loading -> LoadingState(Modifier.padding(padding))
            is BreakdownUiState.Loaded -> LoadedState(
                steps = current.result.steps,
                source = current.result.source,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun LoadedState(steps: List<MicroStep>, source: BreakdownSource, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        SourceBadge(source, modifier = Modifier.padding(16.dp))
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(steps, key = { it.order }) { step ->
                StepRow(step)
            }
        }
    }
}

@Composable
private fun SourceBadge(source: BreakdownSource, modifier: Modifier = Modifier) {
    // Nötr, yargılamayan dil: bulut çağrısı başarısız olsa bile bu bir "hata" olarak sunulmuyor.
    val label = when (source) {
        BreakdownSource.CLOUD -> "Bulut önerisi"
        BreakdownSource.LOCAL -> "Çevrimdışı öneri"
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun StepRow(step: MicroStep) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "${step.order}",
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(text = step.text, style = MaterialTheme.typography.bodyLarge)
    }
}
