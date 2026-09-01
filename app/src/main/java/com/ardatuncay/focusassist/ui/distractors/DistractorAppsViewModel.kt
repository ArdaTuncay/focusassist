package com.ardatuncay.focusassist.ui.distractors

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ardatuncay.focusassist.data.repository.DistractorAppRepository
import com.ardatuncay.focusassist.service.InstalledApp
import com.ardatuncay.focusassist.service.InstalledAppsProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DistractorAppRow(val app: InstalledApp, val selected: Boolean)

sealed interface DistractorAppsUiState {
    data object Loading : DistractorAppsUiState
    data class Loaded(val rows: List<DistractorAppRow>) : DistractorAppsUiState
}

class DistractorAppsViewModel(
    application: Application,
    private val repository: DistractorAppRepository
) : AndroidViewModel(application) {

    private val installedApps = MutableStateFlow<List<InstalledApp>?>(null)

    val uiState: StateFlow<DistractorAppsUiState> = combine(
        installedApps,
        repository.observeAll()
    ) { installed, selected ->
        if (installed == null) {
            DistractorAppsUiState.Loading
        } else {
            val selectedPackages = selected.map { it.packageName }.toSet()
            DistractorAppsUiState.Loaded(
                installed.map { app -> DistractorAppRow(app, app.packageName in selectedPackages) }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DistractorAppsUiState.Loading)

    init {
        viewModelScope.launch {
            installedApps.value = InstalledAppsProvider.listLaunchableApps(getApplication())
        }
    }

    fun setSelected(app: InstalledApp, selected: Boolean) {
        viewModelScope.launch {
            repository.setSelected(app.packageName, app.label, selected)
        }
    }
}
