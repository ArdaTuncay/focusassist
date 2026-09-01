package com.ardatuncay.focusassist.ui.paywall

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ardatuncay.focusassist.billing.FakeSubscriptionRepository
import com.ardatuncay.focusassist.domain.billing.PurchaseResult
import com.ardatuncay.focusassist.domain.billing.SubscriptionRepository
import com.ardatuncay.focusassist.domain.billing.SubscriptionStatus
import com.ardatuncay.focusassist.domain.billing.SubscriptionTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PurchaseUiState {
    data object Idle : PurchaseUiState
    data object InProgress : PurchaseUiState
    data object Success : PurchaseUiState
    data class Error(val message: String) : PurchaseUiState
}

class PaywallViewModel(
    application: Application,
    private val subscriptionRepository: SubscriptionRepository
) : AndroidViewModel(application) {

    val status: StateFlow<SubscriptionStatus> = subscriptionRepository.status

    private val _purchaseState = MutableStateFlow<PurchaseUiState>(PurchaseUiState.Idle)
    val purchaseState: StateFlow<PurchaseUiState> = _purchaseState.asStateFlow()

    /** Gerçek RevenueCat anahtarı yokken Ayarlar/Paywall'da bir "Test modu" anahtarı göstermek için. */
    val isUsingFakeRepository: Boolean get() = subscriptionRepository is FakeSubscriptionRepository

    fun purchaseAnnual(activity: Activity) = purchase { subscriptionRepository.purchaseAnnual(activity) }

    fun purchaseLifetime(activity: Activity) = purchase { subscriptionRepository.purchaseLifetime(activity) }

    fun restore() = purchase { subscriptionRepository.restorePurchases() }

    /** Sadece test modunda (bkz. [isUsingFakeRepository]) kullanılabilir — gerçek kullanıcıya asla gösterilmez. */
    fun debugSimulatePremium(enabled: Boolean) {
        (subscriptionRepository as? FakeSubscriptionRepository)?.simulatePurchase(
            if (enabled) SubscriptionTier.PREMIUM else SubscriptionTier.FREE
        )
    }

    private fun purchase(action: suspend () -> PurchaseResult) {
        viewModelScope.launch {
            _purchaseState.value = PurchaseUiState.InProgress
            _purchaseState.value = when (val result = action()) {
                PurchaseResult.Success -> PurchaseUiState.Success
                // Kullanıcı kendi isteğiyle vazgeçti — bir hata değil, sessizce Idle'a dön (guilt-free).
                PurchaseResult.Cancelled -> PurchaseUiState.Idle
                is PurchaseResult.Failed -> PurchaseUiState.Error(result.message)
            }
        }
    }

    fun dismissMessage() {
        _purchaseState.value = PurchaseUiState.Idle
    }
}
