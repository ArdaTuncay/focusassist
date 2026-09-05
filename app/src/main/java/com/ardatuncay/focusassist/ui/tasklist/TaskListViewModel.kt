package com.ardatuncay.focusassist.ui.tasklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ardatuncay.focusassist.data.repository.TaskBreakdownRepository
import com.ardatuncay.focusassist.data.repository.TaskRepository
import com.ardatuncay.focusassist.domain.breakdown.MicroStep
import com.ardatuncay.focusassist.domain.model.Task
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskListViewModel(
    private val repository: TaskRepository,
    private val taskBreakdownRepository: TaskBreakdownRepository
) : ViewModel() {

    val tasks: StateFlow<List<Task>> = repository.observeTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // design-mockup karşılaştırma turu: Görevlerim'de mockup'taki gibi mikro adımlar inline çip
    // olarak gösteriliyor — SADECE daha önce hesaplanıp önbelleğe yazılmış bir sonuç varsa (yeni bir
    // AI/yerel çağrı burada TETİKLENMEZ). task.id -> önbellekteki adımlar eşlemesi.
    val cachedSteps: StateFlow<Map<Long, List<MicroStep>>> = repository.observeTasks()
        .map { tasks ->
            tasks.mapNotNull { task ->
                taskBreakdownRepository.findCached(task.title)?.steps?.let { task.id to it }
            }.toMap()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    fun addTask(title: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch { repository.addTask(trimmed) }
    }

    fun toggleDone(task: Task) {
        viewModelScope.launch { repository.setDone(task, !task.isDone) }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch { repository.deleteTask(task) }
    }
}
