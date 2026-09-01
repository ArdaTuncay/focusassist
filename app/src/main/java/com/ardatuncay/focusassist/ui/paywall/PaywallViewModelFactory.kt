package com.ardatuncay.focusassist.ui.paywall

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ardatuncay.focusassist.domain.billing.SubscriptionRepository

class PaywallViewModelFactory(
    private val application: Application,
    private val subscriptionRepository: SubscriptionRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return PaywallViewModel(application, subscriptionRepository) as T
    }
}
