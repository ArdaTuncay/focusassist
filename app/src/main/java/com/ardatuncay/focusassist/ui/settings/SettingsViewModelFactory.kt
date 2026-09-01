package com.ardatuncay.focusassist.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ardatuncay.focusassist.data.repository.UserPreferencesRepository
import com.ardatuncay.focusassist.domain.billing.SubscriptionRepository

class SettingsViewModelFactory(
    private val repository: UserPreferencesRepository,
    private val subscriptionRepository: SubscriptionRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return SettingsViewModel(repository, subscriptionRepository) as T
    }
}
