package com.ardatuncay.focusassist.ui.tasklist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ardatuncay.focusassist.R
import com.ardatuncay.focusassist.domain.breakdown.MicroStep
import com.ardatuncay.focusassist.domain.model.Task
import com.ardatuncay.focusassist.domain.model.TaskStatusEvaluator
import com.ardatuncay.focusassist.domain.model.TaskUiStatus
import com.ardatuncay.focusassist.ui.theme.inverseButtonContainerColor
import com.ardatuncay.focusassist.ui.theme.inverseButtonContentColor
import com.ardatuncay.focusassist.ui.theme.mascotDrawable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(viewModel: TaskListViewModel, onBreakdownClick: (Task) -> Unit = {}) {
    val tasks by viewModel.tasks.collectAsState()
    val cachedSteps by viewModel.cachedSteps.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    // Kısa, sık olmayan bir "iyi iş" anı (design-reference "Hafif Oyunlaştırma Kuralları") — SADECE
    // bir görev tamamlanırken (false->true), geri açılırken DEĞİL. Streak/ceza YOK, mevcut
    // TaskListViewModel.toggleDone çağrısına DOKUNULMADI, sadece bunun ÇEVRESİNE eklendi.
    var celebratingTask by remember { mutableStateOf<Task?>(null) }

    // design-mockup karşılaştırma turu: mockup'ta "+ Görev ekle" köşede yüzen bir FAB değil,
    // listenin ALTINDA ortalanmış sabit bir pill buton — Scaffold'ın floatingActionButton'ı yerine
    // gövde içine, LazyColumn'un ALTINA yerleştirildi.
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.task_list_title)) }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (tasks.isEmpty()) {
                    EmptyState()
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(tasks, key = { it.id }) { task ->
                            TaskRow(
                                task = task,
                                cachedSteps = cachedSteps[task.id].orEmpty(),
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = { showAddDialog = true },
                    shape = MaterialTheme.shapes.extraLarge,
                    modifier = Modifier.testTag("add_task_fab")
                ) {
                    Text("+ " + stringResource(R.string.task_add_cd))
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
private fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.task_list_empty),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

/**
 * design-mockup karşılaştırma turu: checkbox artık Material'ın kare/checkmark'lı bileşeni değil,
 * mockup'taki gibi dolu (tamamlandı) / halka (tamamlanmadı) bir daire; mikro adımlar önbellekte
 * varsa (bkz. TaskListViewModel.cachedSteps — yeni bir AI çağrısı TETİKLEMEZ, sadece daha önce
 * hesaplanmış bir sonuç varsa) başlığın altında sabit, her zaman görünen çipler olarak gösteriliyor
 * (mockup'ta "Belgeleri topla"/"Formu doldur"/"Gönder" gibi). Silme artık ayrı bir ikon değil, sağa
 * kaydırma (swipe) ile yapılıyor — mockup'ta hiç silme ikonu yok, kart sade kalıyor.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TaskRow(
    task: Task,
    cachedSteps: List<MicroStep>,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onBreakdown: () -> Unit
) {
    // Guilt-free ilkesi (roadmap.md Faz 4): uzun süredir tamamlanmamış görevler için kırmızı/ünlem/
    // "kaçırdın" YOK — sadece hafif bir arka plan tonu ve nötr bir "bekliyor" metni. Nötr ton
    // colorScheme.outline'a eşlenen marka paletindeki özel "bekleyen durum" rengi (design-reference).
    val status = TaskStatusEvaluator.evaluate(task)
    val cardShape = MaterialTheme.shapes.medium
    val cardBackgroundModifier = if (status == TaskUiStatus.WAITING) {
        Modifier
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
    } else {
        Modifier
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(cardShape)
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(R.string.task_delete_cd),
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    ) {
        Column(modifier = cardBackgroundModifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                TaskCheckbox(checked = task.isDone, onToggle = onToggle, modifier = Modifier.padding(top = 2.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                        // GÖREV (kullanıcı: "sadece görevlerden ziyade görünüş olarak aynı durmasını
                        // istiyorum"): mockup'ta karttaki HİÇBİR yerde ikon yok (ne sparkle ne silme).
                        // Bölme adımı artık ayrı bir IconButton yerine görev metnine dokunularak
                        // tetikleniyor — kart tamamen ikonsuz kalıyor. testTag aynı isimle buraya
                        // taşındı (TaskBreakdownFlowRealApiUiTest bozulmasın diye).
                        .clickable(onClick = onBreakdown)
                        .testTag("breakdown_button_${task.id}")
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyLarge.let {
                            if (task.isDone) it.copy(textDecoration = TextDecoration.LineThrough) else it
                        }
                    )
                    if (cachedSteps.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 10.dp)
                        ) {
                            cachedSteps.forEach { step -> StepChip(text = step.text) }
                        }
                    }
                }
            }
            if (status == TaskUiStatus.WAITING) {
                Text(
                    text = stringResource(R.string.task_status_waiting),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 50.dp, bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun TaskCheckbox(checked: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val ringColor = MaterialTheme.colorScheme.outline
    val filledColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .size(22.dp)
            .toggleable(value = checked, onValueChange = { onToggle() }, role = Role.Checkbox)
            .clip(CircleShape)
            .then(
                if (checked) {
                    Modifier.background(filledColor)
                } else {
                    Modifier.border(2.dp, ringColor, CircleShape)
                }
            )
    )
}

/** design-reference'teki mikro adım çipi: dolgu yok, sadece marka amber/periwinkle çerçeve. */
@Composable
private fun StepChip(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.extraLarge)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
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

    // GÖREV 4: mockup'ta konfeti kartın köşelerine iğnelenmiş değil, kartın ÜSTÜNDEKİ dimmed
    // arka plana ekranın geneline yayılmış şekilde serpiştirilmiş. Bunu elde etmek için Dialog artık
    // `usePlatformDefaultWidth = false` ile TAM EKRAN boyutunu alıyor (varsayılan davranışta Dialog
    // içeriğe sarılır, ekranın tamamını kaplamaz) — konfeti bu tam ekran Box'a göre `BiasAlignment`
    // ile konumlanıyor, kartın kendi (dinamik) boyutundan TAMAMEN bağımsız.
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            // Sabit/statik noktalar — parçacık animasyon sistemi DEĞİL (brief: "sık olmayan bir an").
            // Kartın üstünde kalsınlar diye Surface'tan ÖNCE çağrılıyor (z-order kartın altına düşer,
            // üst bölgede zaten kartla çakışmıyorlar).
            ConfettiDot(focusDot, 9.dp, BiasAlignment(-0.55f, -0.85f))
            ConfettiDot(breakDot, 7.dp, BiasAlignment(0.4f, -0.92f))
            ConfettiDot(breakDot, 6.dp, BiasAlignment(0.8f, -0.55f))
            ConfettiDot(focusDot, 6.dp, BiasAlignment(-0.15f, -0.62f))
            ConfettiDot(focusDot, 8.dp, BiasAlignment(0.65f, -0.8f))

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 30.dp)
                ) {
                    Image(
                        painter = painterResource(
                            mascotDrawable(
                                light = R.drawable.ic_mascot_celebration,
                                dark = R.drawable.ic_mascot_celebration_dark
                            )
                        ),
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
                    // GÖREV 5: mockup'ta bu buton diğer amber CTA'lardan (Başla/Duraklat) KASITLI
                    // OLARAK farklı — ters kontrast (açık temada siyah zemin + beyaz metin, koyu
                    // temada beyaz/krem zemin + koyu metin).
                    Button(
                        onClick = onDismiss,
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = inverseButtonContainerColor(),
                            contentColor = inverseButtonContentColor()
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp)
                    ) {
                        Text(stringResource(R.string.task_celebration_dismiss))
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfettiDot(color: Color, size: Dp, alignment: Alignment) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .wrapContentSize(alignment)
            .size(size)
            .background(color, shape = CircleShape)
    )
}
