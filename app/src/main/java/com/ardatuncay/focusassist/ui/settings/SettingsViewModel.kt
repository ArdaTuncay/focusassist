package com.ardatuncay.focusassist.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ardatuncay.focusassist.data.local.entity.UserPreferencesEntity
import com.ardatuncay.focusassist.data.repository.UserPreferencesRepository
import com.ardatuncay.focusassist.domain.billing.SubscriptionRepository
import com.ardatuncay.focusassist.domain.billing.SubscriptionStatus
import com.ardatuncay.focusassist.domain.intervention.InterventionTone
import com.ardatuncay.focusassist.domain.theme.ThemePreference
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Ayarlar ekranında seçilebilen sabit cooldown seçenekleri (dakika). Agresif olmayan varsayılan: 5dk. */
val COOLDOWN_OPTIONS_MINUTES = listOf(1, 5, 10, 15)

class SettingsViewModel(
    private val repository: UserPreferencesRepository,
    subscriptionRepository: SubscriptionRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferencesEntity> = repository.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferencesEntity())

    val subscriptionStatus: StateFlow<SubscriptionStatus> = subscriptionRepository.status

    fun setNudgesEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.update { it.copy(distractionNudgesEnabled = enabled) } }
    }

    fun setTone(tone: InterventionTone) {
        viewModelScope.launch { repository.update { it.copy(interventionTone = tone.name) } }
    }

    fun setCooldownMinutes(minutes: Int) {
        viewModelScope.launch { repository.update { it.copy(interventionCooldownMinutes = minutes) } }
    }

    fun setFocusDurationMinutes(minutes: Int) {
        viewModelScope.launch { repository.update { it.copy(focusDurationMinutes = minutes) } }
    }

    fun setBreakDurationMinutes(minutes: Int) {
        viewModelScope.launch { repository.update { it.copy(breakDurationMinutes = minutes) } }
    }

    fun setThemePreference(preference: ThemePreference) {
        viewModelScope.launch { repository.update { it.copy(themePreference = preference.name) } }
    }
}
