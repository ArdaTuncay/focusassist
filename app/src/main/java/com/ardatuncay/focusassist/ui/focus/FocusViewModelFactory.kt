package com.ardatuncay.focusassist.ui.focus

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ardatuncay.focusassist.data.repository.DistractorAppRepository
import com.ardatuncay.focusassist.data.repository.FocusSessionRepository
import com.ardatuncay.focusassist.data.repository.TaskRepository
import com.ardatuncay.focusassist.data.repository.TimerStateRepository
import com.ardatuncay.focusassist.data.repository.UserPreferencesRepository

class FocusViewModelFactory(
    private val application: Application,
    private val focusSessionRepository: FocusSessionRepository,
    private val taskRepository: TaskRepository,
    private val distractorAppRepository: DistractorAppRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val timerStateRepository: TimerStateRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return FocusViewModel(
            application,
            focusSessionRepository,
            taskRepository,
            distractorAppRepository,
            userPreferencesRepository,
            timerStateRepository
        ) as T
    }
}
