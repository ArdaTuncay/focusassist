package com.ardatuncay.focusassist.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ardatuncay.focusassist.R
import com.ardatuncay.focusassist.domain.billing.SubscriptionStatus
import com.ardatuncay.focusassist.domain.billing.SubscriptionTier
import com.ardatuncay.focusassist.domain.intervention.InterventionTone
import com.ardatuncay.focusassist.domain.theme.ThemePreference
import com.ardatuncay.focusassist.ui.theme.focusAssistSwitchColors
import com.ardatuncay.focusassist.ui.theme.selectableRowHighlight
import java.text.DateFormat
import java.util.Date

/**
 * design-reference/claude-design-prompt.md "Ayarlar" yönlendirmesi: jenerik Material switch/radio
 * yerine amber/periwinkle paletine uyan gruplu kartlar. Switch/RadioButton'ın kendisi zaten
 * MaterialTheme.colorScheme.primary'yi kullanıyor (Material3 varsayılanı) — bu yüzden Theme.kt'deki
 * palet değişikliğiyle KOD DEĞİŞTİRİLMEDEN otomatik amber'a döndüler; burada sadece bölümler
 * design-reference'teki gibi 14dp'lik gruplu kartlara sarmalandı (mevcut işlevselliğe DOKUNULMADI —
 * aynı callback'ler, aynı state). Maskot bu ekranda KASITLI OLARAK yok (brief: yoğun bilgi ekranları
 * sade kalmalı).
 */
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
    val selectedTheme = ThemePreference.fromStorageValue(prefs.themePreference)

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.settings_screen_title)) }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            SettingsGroup {
                SubscriptionSection(status = subscriptionStatus, onManageSubscriptionClick = onManageSubscriptionClick)
            }

            SettingsGroup {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.settings_nudges_enabled)) },
                    trailingContent = {
                        Switch(
                            checked = prefs.distractionNudgesEnabled,
                            onCheckedChange = { viewModel.setNudgesEnabled(it) },
                            colors = focusAssistSwitchColors()
                        )
                    }
                )
            }

            Column {
                SectionLabel(stringResource(R.string.settings_tone_title))
                SettingsGroup {
                    InterventionTone.entries.forEach { tone ->
                        ToneRow(
                            tone = tone,
                            selected = tone == selectedTone,
                            onSelect = { viewModel.setTone(tone) }
                        )
                    }
                }
            }

            Column {
                SectionLabel(stringResource(R.string.settings_cooldown_title))
                SettingsGroup {
                    COOLDOWN_OPTIONS_MINUTES.forEach { minutes ->
                        CooldownRow(
                            minutes = minutes,
                            selected = minutes == prefs.interventionCooldownMinutes,
                            onSelect = { viewModel.setCooldownMinutes(minutes) }
                        )
                    }
                }
            }

            Column {
                SectionLabel(stringResource(R.string.settings_timer_section_title))
                SettingsGroup {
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
                }
            }

            Column {
                SectionLabel(stringResource(R.string.settings_appearance_title))
                SettingsGroup {
                    ThemePreference.entries.forEach { theme ->
                        ThemeRow(
                            theme = theme,
                            selected = theme == selectedTheme,
                            onSelect = { viewModel.setThemePreference(theme) }
                        )
                    }
                }
            }

            SettingsGroup {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.settings_manage_distractors)) },
                    modifier = Modifier.selectable(selected = false, onClick = onManageDistractorsClick)
                )
            }
        }
    }
}

/** design-reference'teki 14dp'lik gruplu kart konteyneri — bir ayar bölümünün tüm satırlarını sarar. */
@Composable
private fun SettingsGroup(content: @Composable () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column { content() }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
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

/**
 * GÖREV 3: Ayarlar'daki tüm seçim satırlarının (Ton/Bildirim sıklığı/Görünüm) ortak deseni —
 * mockup'ta seçili satırın etrafında amber/toprak tonlu bir vurgu arka planı vardı, önceden sadece
 * dolu radio buton vardı. Şekil `MaterialTheme.shapes.extraSmall` (10dp) — Shape.kt'de tam bu amaç
 * için tanımlanmış ama daha önce hiç kullanılmamıştı ("Nested seçilebilir satır").
 */
@Composable
private fun SelectableSettingsRow(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .clip(MaterialTheme.shapes.extraSmall)
            .background(if (selected) selectableRowHighlight() else Color.Transparent)
            .selectable(selected = selected, onClick = onSelect)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        Text(label, modifier = Modifier.padding(start = 8.dp, top = 12.dp))
    }
}

@Composable
private fun ToneRow(tone: InterventionTone, selected: Boolean, onSelect: () -> Unit) {
    SelectableSettingsRow(label = tone.displayLabel, selected = selected, onSelect = onSelect)
}

@Composable
private fun ThemeRow(theme: ThemePreference, selected: Boolean, onSelect: () -> Unit) {
    SelectableSettingsRow(label = theme.displayLabel, selected = selected, onSelect = onSelect)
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
    SelectableSettingsRow(
        label = stringResource(R.string.settings_cooldown_minutes_format, minutes),
        selected = selected,
        onSelect = onSelect
    )
}
