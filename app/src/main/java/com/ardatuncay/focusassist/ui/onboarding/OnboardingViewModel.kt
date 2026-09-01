package com.ardatuncay.focusassist.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ardatuncay.focusassist.data.repository.TaskBreakdownRepository
import com.ardatuncay.focusassist.data.repository.TaskRepository
import com.ardatuncay.focusassist.data.repository.UserPreferencesRepository
import com.ardatuncay.focusassist.domain.breakdown.TaskBreakdownResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface OnboardingDemoState {
    data object Idle : OnboardingDemoState
    data object Loading : OnboardingDemoState
    data class Loaded(val result: TaskBreakdownResult) : OnboardingDemoState
}

class OnboardingViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val taskBreakdownRepository: TaskBreakdownRepository,
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _demoState = MutableStateFlow<OnboardingDemoState>(OnboardingDemoState.Idle)
    val demoState: StateFlow<OnboardingDemoState> = _demoState.asStateFlow()

    /**
     * "Aha momenti" ilk 2 dakikada (roadmap.md Faz 5): onboarding demo'su kullanıcının abonelik
     * durumundan BAĞIMSIZ olarak `allowCloud = true` ile çağrılıyor — deneme boyunca bulut kalitesi
     * kısıtlama olmadan gösterilsin diye. Gerçek bir bulut anahtarı yoksa zaten yerel motora düşer,
     * bu sadece entitlement kontrolünü atlıyor.
     */
    fun runDemo(taskTitle: String) {
        val trimmed = taskTitle.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            _demoState.value = OnboardingDemoState.Loading
            val result = taskBreakdownRepository.getBreakdown(trimmed, allowCloud = true)
            taskRepository.addTask(trimmed)
            _demoState.value = OnboardingDemoState.Loaded(result)
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            userPreferencesRepository.update { it.copy(hasCompletedOnboarding = true) }
        }
    }
}
