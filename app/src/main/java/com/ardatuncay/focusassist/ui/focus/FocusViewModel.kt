package com.ardatuncay.focusassist.ui.focus

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.ardatuncay.focusassist.service.FocusMonitorService
import com.ardatuncay.focusassist.service.UsageAccessPermission
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FocusViewModel(application: Application) : AndroidViewModel(application) {

    private val _isMonitoring = MutableStateFlow(false)
    val isMonitoring: StateFlow<Boolean> = _isMonitoring.asStateFlow()

    fun hasUsageAccess(): Boolean = UsageAccessPermission.isGranted(getApplication())

    fun startMonitoring() {
        if (!hasUsageAccess()) return
        FocusMonitorService.start(getApplication())
        _isMonitoring.value = true
    }

    fun stopMonitoring() {
        FocusMonitorService.stop(getApplication())
        _isMonitoring.value = false
    }
}
