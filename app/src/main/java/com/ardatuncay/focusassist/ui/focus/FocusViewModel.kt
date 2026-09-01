package com.ardatuncay.focusassist.ui.focus

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ardatuncay.focusassist.data.repository.DistractorAppRepository
import com.ardatuncay.focusassist.data.repository.FocusSessionRepository
import com.ardatuncay.focusassist.data.repository.TaskRepository
import com.ardatuncay.focusassist.service.FocusMonitorService
import com.ardatuncay.focusassist.service.UsageAccessPermission
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FocusViewModel(
    application: Application,
    private val focusSessionRepository: FocusSessionRepository,
    taskRepository: TaskRepository,
    distractorAppRepository: DistractorAppRepository
) : AndroidViewModel(application) {

    private val _isMonitoring = MutableStateFlow(false)
    val isMonitoring: StateFlow<Boolean> = _isMonitoring.asStateFlow()

    // Görev seçtirme opsiyonel — tamamlanmamış görevler arasından seçilir (bkz. FocusScreen).
    val incompleteTaskTitles: StateFlow<List<String>> = taskRepository.observeTasks()
        .map { tasks -> tasks.filter { !it.isDone }.map { it.title } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val hasDistractorApps: StateFlow<Boolean> = distractorAppRepository.observeAll()
        .map { it.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    init {
        viewModelScope.launch {
            _isMonitoring.value = focusSessionRepository.getActiveSession() != null
        }
    }

    fun hasUsageAccess(): Boolean = UsageAccessPermission.isGranted(getApplication())

    fun startMonitoring(taskTitle: String?) {
        if (!hasUsageAccess()) return
        viewModelScope.launch {
            focusSessionRepository.startSession(taskTitle)
            FocusMonitorService.start(getApplication())
            _isMonitoring.value = true
        }
    }

    fun stopMonitoring() {
        viewModelScope.launch {
            focusSessionRepository.endActiveSession()
            FocusMonitorService.stop(getApplication())
            _isMonitoring.value = false
        }
    }
}
