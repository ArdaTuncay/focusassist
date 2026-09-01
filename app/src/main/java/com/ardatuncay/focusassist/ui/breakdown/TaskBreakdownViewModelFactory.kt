package com.ardatuncay.focusassist.ui.breakdown

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ardatuncay.focusassist.data.repository.TaskBreakdownRepository
import com.ardatuncay.focusassist.domain.billing.SubscriptionRepository

class TaskBreakdownViewModelFactory(
    private val taskTitle: String,
    private val repository: TaskBreakdownRepository,
    private val subscriptionRepository: SubscriptionRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return TaskBreakdownViewModel(taskTitle, repository, subscriptionRepository) as T
    }
}
