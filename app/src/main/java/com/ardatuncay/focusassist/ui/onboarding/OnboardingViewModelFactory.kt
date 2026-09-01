package com.ardatuncay.focusassist.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ardatuncay.focusassist.data.repository.TaskBreakdownRepository
import com.ardatuncay.focusassist.data.repository.TaskRepository
import com.ardatuncay.focusassist.data.repository.UserPreferencesRepository

class OnboardingViewModelFactory(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val taskBreakdownRepository: TaskBreakdownRepository,
    private val taskRepository: TaskRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return OnboardingViewModel(userPreferencesRepository, taskBreakdownRepository, taskRepository) as T
    }
}
