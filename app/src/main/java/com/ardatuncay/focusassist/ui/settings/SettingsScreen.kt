package com.ardatuncay.focusassist.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ardatuncay.focusassist.R
import com.ardatuncay.focusassist.domain.billing.SubscriptionStatus
import com.ardatuncay.focusassist.domain.billing.SubscriptionTier
import com.ardatuncay.focusassist.domain.intervention.InterventionTone
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onManageDistractorsClick: () -> Unit,
    onManageSubscriptionClick: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsState()
    val subscriptionStatus by viewModel.subscriptionStatus.collectAsState()
    val selectedTone = InterventionTone.fromStorageValue(prefs.interventionTone)

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.settings_screen_title)) }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            SubscriptionSection(status = subscriptionStatus, onManageSubscriptionClick = onManageSubscriptionClick)

            HorizontalDivider()

            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_nudges_enabled)) },
                trailingContent = {
                    Switch(
                        checked = prefs.distractionNudgesEnabled,
                        onCheckedChange = { viewModel.setNudgesEnabled(it) }
                    )
                }
            )

            HorizontalDivider()

            Text(
                text = stringResource(R.string.settings_tone_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp)
            )
            InterventionTone.entries.forEach { tone ->
                ToneRow(
                    tone = tone,
                    selected = tone == selectedTone,
                    onSelect = { viewModel.setTone(tone) }
                )
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.settings_cooldown_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp)
            )
            COOLDOWN_OPTIONS_MINUTES.forEach { minutes ->
                CooldownRow(
                    minutes = minutes,
                    selected = minutes == prefs.interventionCooldownMinutes,
                    onSelect = { viewModel.setCooldownMinutes(minutes) }
                )
            }

            HorizontalDivider()

            DurationSlider(
                titleRes = R.string.settings_focus_duration_title,
                minutes = prefs.focusDurationMinutes,
                valueRange = 5f..90f,
                onValueChange = { viewModel.setFocusDurationMinutes(it) }
            )
            DurationSlider(
                titleRes = R.string.settings_break_duration_title,
                minutes = prefs.breakDurationMinutes,
                valueRange = 1f..30f,
                onValueChange = { viewModel.setBreakDurationMinutes(it) }
            )

            HorizontalDivider()

            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_manage_distractors)) },
                modifier = Modifier.selectable(selected = false, onClick = onManageDistractorsClick)
            )
        }
    }
}

@Composable
private fun SubscriptionSection(status: SubscriptionStatus, onManageSubscriptionClick: () -> Unit) {
    val statusLabel = when (status.tier) {
        SubscriptionTier.FREE -> stringResource(R.string.settings_subscription_free)
        SubscriptionTier.PREMIUM -> stringResource(R.string.settings_subscription_premium)
        SubscriptionTier.TRIAL -> {
            val dateLabel = status.trialExpiresAtMillis?.let { DateFormat.getDateInstance().format(Date(it)) }
            if (dateLabel != null) {
                stringResource(R.string.settings_subscription_trial_format, dateLabel)
            } else {
                stringResource(R.string.settings_subscription_premium)
            }
        }
    }
    ListItem(
        headlineContent = { Text(stringResource(R.string.settings_subscription_title)) },
        supportingContent = { Text(statusLabel) },
        trailingContent = {
            if (status.tier == SubscriptionTier.FREE) {
                TextButton(onClick = onManageSubscriptionClick) {
                    Text(stringResource(R.string.settings_subscription_manage))
                }
            }
        }
    )
}

@Composable
private fun ToneRow(tone: InterventionTone, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        Text(tone.displayLabel, modifier = Modifier.padding(start = 8.dp, top = 12.dp))
    }
}

/** Serbestçe ayarlanabilir süre kontrolü — Tiimo'nun "ayarlanamayan mola" şikayetinden kaçınmak için
 *  sabit seçenekler yerine bir kaydırıcı kullanıldı (bkz. research-report.md, roadmap.md Faz 4). */
@Composable
private fun DurationSlider(
    titleRes: Int,
    minutes: Int,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Int) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        Text(
            text = "${stringResource(titleRes)}: ${stringResource(R.string.settings_duration_minutes_format, minutes)}",
            style = MaterialTheme.typography.titleMedium
        )
        Slider(
            value = minutes.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = valueRange
        )
    }
}

@Composable
private fun CooldownRow(minutes: Int, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        Text(
            stringResource(R.string.settings_cooldown_minutes_format, minutes),
            modifier = Modifier.padding(start = 8.dp, top = 12.dp)
        )
    }
}
