package com.ardatuncay.focusassist.ui.focus

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ardatuncay.focusassist.R
import com.ardatuncay.focusassist.domain.timer.TimerPhase
import com.ardatuncay.focusassist.ui.theme.breakBadgeTextColor
import com.ardatuncay.focusassist.ui.theme.focusBadgeTextColor
import com.ardatuncay.focusassist.ui.theme.mascotDrawable

private const val NO_TASK_SELECTED = "" // dropdown'da "Genel odaklanma" seçeneğini temsil eder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(viewModel: FocusViewModel) {
    val context = LocalContext.current
    val incompleteTasks by viewModel.incompleteTaskTitles.collectAsState()
    val hasDistractorApps by viewModel.hasDistractorApps.collectAsState()
    val focusDurationMinutes by viewModel.focusDurationMinutes.collectAsState()
    val timerState by viewModel.timerState.collectAsState()
    val sessionSummary by viewModel.sessionSummary.collectAsState()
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
            val currentTimerState = timerState
            if (!hasUsageAccess) {
                Text(stringResource(R.string.focus_usage_access_needed))
                Button(onClick = {
                    context.startActivity(com.ardatuncay.focusassist.service.UsageAccessPermission.buildSettingsIntent())
                }) {
                    Text(stringResource(R.string.focus_grant_usage_access))
                }
            } else if (currentTimerState != null) {
                val focusLabel = stringResource(R.string.focus_phase_focus_label)
                val breakLabel = stringResource(R.string.focus_phase_break_label)
                val phaseLabel = if (currentTimerState.phase == TimerPhase.FOCUS) focusLabel else breakLabel
                // GÖREV 7: halkanın içindeki ikinci satır artık GEÇERLİ fazı tekrarlamıyor (zaten
                // rozette var) — SIRADAKİ fazı gösteriyor (mockup: "Sıradaki: Mola").
                val nextPhaseLabel = if (currentTimerState.phase == TimerPhase.FOCUS) breakLabel else focusLabel
                val nextPhaseText = stringResource(R.string.focus_next_phase_format, nextPhaseLabel)
                PhaseBadge(phase = currentTimerState.phase, label = phaseLabel)
                PhaseMascot(phase = currentTimerState.phase)
                CircularTimerView(state = currentTimerState, secondaryLabel = nextPhaseText)
                if (currentTimerState.phase == TimerPhase.FOCUS) {
                    val isPaused by viewModel.isPaused.collectAsState()
                    FocusControlsRow(
                        isPaused = isPaused,
                        onStop = { viewModel.stopMonitoring() },
                        onPauseResume = { if (isPaused) viewModel.resumeTimer() else viewModel.pauseTimer() },
                        onSkip = { viewModel.skipToBreak() }
                    )
                } else {
                    Button(
                        onClick = { viewModel.stopMonitoring() },
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        Text(stringResource(R.string.focus_skip_break))
                    }
                }
            } else {
                // IDLE: henüz bir odak/mola oturumu başlamamış — ne ODAK'ın uyanık ne MOLA'nın
                // uykulu pozu, ikisi arası sakin bir bekleyiş hâli (bkz. ic_mascot_idle.xml).
                Image(
                    painter = painterResource(
                        mascotDrawable(light = R.drawable.ic_mascot_idle, dark = R.drawable.ic_mascot_idle_dark)
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp)
                )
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
                Text(
                    text = stringResource(R.string.focus_planned_duration_format, focusDurationMinutes),
                    style = MaterialTheme.typography.bodySmall
                )
                Button(
                    onClick = { viewModel.startMonitoring(selectedTask.ifEmpty { null }) },
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Text(stringResource(R.string.focus_start))
                }
            }
        }
    }

    sessionSummary?.let { summary ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissSessionSummary() },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissSessionSummary() }) {
                    Text(stringResource(R.string.session_summary_dismiss))
                }
            },
            title = { Text(stringResource(R.string.session_summary_title)) },
            text = { Text(stringResource(R.string.session_summary_text_format, summary.elapsedMinutes)) }
        )
    }
}

/**
 * Faz rozeti: "Odak"/"Mola" pili, amber/periwinkle tint zemin üstünde kontrast metin rengiyle
 * (design-reference'teki rgba tint + koyu ton metin deseni birebir).
 */
@Composable
private fun PhaseBadge(phase: TimerPhase, label: String) {
    val (tint, textColor) = if (phase == TimerPhase.FOCUS) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) to (focusBadgeTextColor() ?: MaterialTheme.colorScheme.primary)
    } else {
        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f) to (breakBadgeTextColor() ?: MaterialTheme.colorScheme.tertiary)
    }
    Surface(shape = MaterialTheme.shapes.extraLarge, color = tint) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
        )
    }
}

/**
 * Maskot "Kütük" — FocusTimerEngine'in gerçek fazına (TimerPhase) doğrudan bağlı: ODAK'ta dik/uyanık
 * poz, MOLA'da kıvrılmış/gözleri kapalı poz (bkz. res/drawable/ic_mascot_focus.xml ve
 * ic_mascot_break.xml — design-reference/claude-design-prompt.md "Maskot ve İllüstrasyon Sistemi").
 */
@Composable
private fun PhaseMascot(phase: TimerPhase) {
    val mascotRes = if (phase == TimerPhase.FOCUS) {
        mascotDrawable(light = R.drawable.ic_mascot_focus, dark = R.drawable.ic_mascot_focus_dark)
    } else {
        mascotDrawable(light = R.drawable.ic_mascot_break, dark = R.drawable.ic_mascot_break_dark)
    }
    Image(
        painter = painterResource(mascotRes),
        contentDescription = null,
        modifier = Modifier.size(64.dp)
    )
}

/**
 * GÖREV (design-mockup karşılaştırma turu, 2026-09-05): mockup'ta Odak fazında üç kontrol vardı
 * ([duraklat ikonu — daire] [Duraklat pili] [oynat ikonu — daire]). İlk versiyonda bu üç yuvaya
 * "hiçbiri dekoratif olmasın" diye Durdur/Duraklat/Skip gibi üç FARKLI işlev dağıtılmıştı — ama
 * kullanıcı "görevlerden ziyade görünüşün aynı olmasını istiyorum" dedi, yani görsel birebirlik
 * işlev-atama endişesinden önce geliyor. Düzeltme: sol daire artık GERÇEKTEN mockup'taki gibi
 * duraklat/oynat ikonunu gösteriyor (ikon durum değiştikçe bars↔triangle arasında geçiyor) ve orta
 * pille AYNI gerçek işlevi (pause/resume) tetikliyor — iki farklı görünümde tek, dürüst bir eylem,
 * "sahte buton" değil. Sağ daire mockup'ın üçgenine en yakın anlamlı ikonla (SkipNext) molaya atlama
 * işlevini koruyor. "Durdur" (erken bitirme) mockup'ta bu satırda hiç yoktu — satırın ALTINA, küçük
 * bir metin bağlantısı olarak taşındı ki üç-öğeli satır görsel olarak mockup'la birebir kalsın.
 */
@Composable
private fun FocusControlsRow(
    isPaused: Boolean,
    onStop: () -> Unit,
    onPauseResume: () -> Unit,
    onSkip: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoundIconButton(onClick = onPauseResume) {
                Icon(
                    if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    contentDescription = stringResource(if (isPaused) R.string.focus_resume_cd else R.string.focus_pause_cd)
                )
            }
            Button(onClick = onPauseResume, shape = MaterialTheme.shapes.extraLarge) {
                Text(stringResource(if (isPaused) R.string.focus_resume else R.string.focus_pause))
            }
            RoundIconButton(onClick = onSkip) {
                Icon(Icons.Filled.SkipNext, contentDescription = stringResource(R.string.focus_skip_to_break_cd))
            }
        }
        TextButton(onClick = onStop, modifier = Modifier.padding(top = 4.dp)) {
            Text(stringResource(R.string.focus_stop_cd))
        }
    }
}

@Composable
private fun RoundIconButton(onClick: () -> Unit, icon: @Composable () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(50.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
        colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
    ) {
        icon()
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
