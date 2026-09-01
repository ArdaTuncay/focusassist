package com.ardatuncay.focusassist.ui.breakdown

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ardatuncay.focusassist.data.repository.TaskBreakdownRepository

class TaskBreakdownViewModelFactory(
    private val taskTitle: String,
    private val repository: TaskBreakdownRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return TaskBreakdownViewModel(taskTitle, repository) as T
    }
}
