package com.ardatuncay.focusassist.ui.distractors

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ardatuncay.focusassist.data.repository.DistractorAppRepository

class DistractorAppsViewModelFactory(
    private val application: Application,
    private val repository: DistractorAppRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return DistractorAppsViewModel(application, repository) as T
    }
}
