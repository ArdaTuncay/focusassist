package com.ardatuncay.focusassist.ui.tasklist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ardatuncay.focusassist.R
import com.ardatuncay.focusassist.domain.model.Task
import com.ardatuncay.focusassist.domain.model.TaskStatusEvaluator
import com.ardatuncay.focusassist.domain.model.TaskUiStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(viewModel: TaskListViewModel, onBreakdownClick: (Task) -> Unit = {}) {
    val tasks by viewModel.tasks.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    // Kısa, sık olmayan bir "iyi iş" anı (design-reference "Hafif Oyunlaştırma Kuralları") — SADECE
    // bir görev tamamlanırken (false->true), geri açılırken DEĞİL. Streak/ceza YOK, mevcut
    // TaskListViewModel.toggleDone çağrısına DOKUNULMADI, sadece bunun ÇEVRESİNE eklendi.
    var celebratingTask by remember { mutableStateOf<Task?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.task_list_title)) }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = stringResource(R.string.task_add_cd)) },
                text = { Text(stringResource(R.string.task_add_cd)) },
                modifier = Modifier.testTag("add_task_fab")
            )
        }
    ) { padding ->
        if (tasks.isEmpty()) {
            EmptyState(padding)
        } else {
            LazyColumn(contentPadding = padding, modifier = Modifier.fillMaxSize()) {
                items(tasks, key = { it.id }) { task ->
                    TaskRow(
                        task = task,
                        onToggle = {
                            if (!task.isDone) celebratingTask = task
                            viewModel.toggleDone(task)
                        },
                        onDelete = { viewModel.deleteTask(task) },
                        onBreakdown = { onBreakdownClick(task) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title ->
                viewModel.addTask(title)
                showAddDialog = false
            }
        )
    }

    celebratingTask?.let { task ->
        TaskCompletionCelebration(taskTitle = task.title, onDismiss = { celebratingTask = null })
    }
}

@Composable
private fun EmptyState(padding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.task_list_empty),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun TaskRow(task: Task, onToggle: () -> Unit, onDelete: () -> Unit, onBreakdown: () -> Unit) {
    // Guilt-free ilkesi (roadmap.md Faz 4): uzun süredir tamamlanmamış görevler için kırmızı/ünlem/
    // "kaçırdın" YOK — sadece hafif bir arka plan tonu ve nötr bir "bekliyor" metni. Nötr ton
    // colorScheme.outline'a eşlenen marka paletindeki özel "bekleyen durum" rengi (design-reference).
    val status = TaskStatusEvaluator.evaluate(task)
    val cardShape = MaterialTheme.shapes.medium
    val rowModifier = if (status == TaskUiStatus.WAITING) {
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
    } else {
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    }

    Column(modifier = rowModifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = task.isDone, onCheckedChange = { onToggle() })
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyLarge.let {
                    if (task.isDone) it.copy(textDecoration = TextDecoration.LineThrough) else it
                },
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onBreakdown,
                // task.id'ye göre benzersiz: Compose UI testlerinin listede birden fazla görev
                // varken (ör. cihazda önceki testlerden kalan görevler) doğru satırı hedefleyebilmesi
                // için — bkz. TaskBreakdownFlowRealApiUiTest.
                modifier = Modifier.testTag("breakdown_button_${task.id}")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = stringResource(R.string.task_breakdown_cd))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.task_delete_cd))
            }
        }
        if (status == TaskUiStatus.WAITING) {
            Text(
                text = stringResource(R.string.task_status_waiting),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 56.dp, bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun AddTaskDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(text) }) { Text("Ekle") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Vazgeç") }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text(stringResource(R.string.task_add_hint)) },
                    singleLine = true,
                    modifier = Modifier.testTag("add_task_text_field")
                )
            }
        }
    )
}

/**
 * "Görev Tamamlama" — design-reference'teki 5. ekran: kısa, sık olmayan bir kutlama anı (maskot
 * "Kütük"ün Kutlama pozu + sabit/statik konfeti noktaları + "Harika iş!"). Maskotun üzgün/suçlayıcı
 * bir versiyonu YOK, streak sayacı YOK — sadece görevi TAMAMLARKEN (geri açarken DEĞİL) görünür,
 * "Kapat" ile veya dışına dokunarak kolayca kapatılır.
 */
@Composable
private fun TaskCompletionCelebration(taskTitle: String, onDismiss: () -> Unit) {
    val focusDot = MaterialTheme.colorScheme.primary
    val breakDot = MaterialTheme.colorScheme.tertiary

    Dialog(onDismissRequest = onDismiss) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 30.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_mascot_celebration),
                        contentDescription = null,
                        modifier = Modifier.size(84.dp)
                    )
                    Text(
                        text = stringResource(R.string.task_celebration_title),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    Text(
                        text = stringResource(R.string.task_celebration_body_format, taskTitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Button(
                        onClick = onDismiss,
                        shape = MaterialTheme.shapes.extraLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp)
                    ) {
                        Text(stringResource(R.string.task_celebration_dismiss))
                    }
                }
            }
            // Konfeti kartın ÜSTÜNDE render edilsin diye Surface'tan SONRA çağrılıyor (Box z-order'ı
            // child sırasına göre) — kartın köşelerine hizalanıp küçük bir ofsetle dışına taşırılıyor,
            // bu yüzden kartın gerçek (dinamik, içeriğe göre değişen) boyutundan bağımsız çalışıyor.
            // Sabit/statik noktalar — parçacık animasyon sistemi DEĞİL (brief: "sık olmayan bir an").
            ConfettiDot(focusDot, 9.dp, Alignment.TopStart, x = 4.dp, y = 10.dp)
            ConfettiDot(breakDot, 7.dp, Alignment.TopEnd, x = (-10).dp, y = 30.dp)
            ConfettiDot(focusDot, 6.dp, Alignment.BottomStart, x = 18.dp, y = (-22).dp)
            ConfettiDot(breakDot, 6.dp, Alignment.BottomEnd, x = (-14).dp, y = (-44).dp)
            ConfettiDot(focusDot, 8.dp, Alignment.TopEnd, x = (-26).dp, y = (-6).dp)
        }
    }
}

@Composable
private fun BoxScope.ConfettiDot(color: Color, size: Dp, alignment: Alignment, x: Dp, y: Dp) {
    Box(
        modifier = Modifier
            .align(alignment)
            .offset(x = x, y = y)
            .size(size)
            .background(color, shape = CircleShape)
    )
}
