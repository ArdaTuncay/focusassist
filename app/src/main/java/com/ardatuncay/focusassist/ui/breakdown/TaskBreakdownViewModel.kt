package com.ardatuncay.focusassist.ui.breakdown

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ardatuncay.focusassist.data.repository.TaskBreakdownRepository
import com.ardatuncay.focusassist.domain.billing.SubscriptionRepository
import com.ardatuncay.focusassist.domain.breakdown.TaskBreakdownResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface BreakdownUiState {
    data object Loading : BreakdownUiState
    data class Loaded(val result: TaskBreakdownResult) : BreakdownUiState
}

class TaskBreakdownViewModel(
    private val taskTitle: String,
    private val repository: TaskBreakdownRepository,
    private val subscriptionRepository: SubscriptionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<BreakdownUiState>(BreakdownUiState.Loading)
    val uiState: StateFlow<BreakdownUiState> = _uiState.asStateFlow()

    val subscriptionStatus = subscriptionRepository.status

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.value = BreakdownUiState.Loading
            // Faz 5: bulut görev parçalama premium — sadece premium/deneme kullanıcılar için deneniyor,
            // ücretsiz kullanıcılar doğrudan (her zaman ücretsiz kalan) yerel kural motorunu görür.
            val allowCloud = subscriptionRepository.status.value.isPremium
            // LocalRuleBreakdownProvider hiçbir zaman exception fırlatmaz, bu yüzden Loaded her zaman
            // ulaşılır — kullanıcının göreceği tek "hata benzeri" durum yoktur (guilt-free tasarım).
            val result = repository.getBreakdown(taskTitle, allowCloud = allowCloud)
            _uiState.value = BreakdownUiState.Loaded(result)
        }
    }
}
