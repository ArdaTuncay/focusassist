package com.ardatuncay.focusassist.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ardatuncay.focusassist.data.repository.TaskBreakdownRepository
import com.ardatuncay.focusassist.data.repository.TaskRepository
import com.ardatuncay.focusassist.ui.tasklist.TaskListViewModel

class TaskListViewModelFactory(
    private val repository: TaskRepository,
    private val taskBreakdownRepository: TaskBreakdownRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return TaskListViewModel(repository, taskBreakdownRepository) as T
    }
}
