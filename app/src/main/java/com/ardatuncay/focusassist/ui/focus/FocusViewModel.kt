package com.ardatuncay.focusassist.ui.focus

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ardatuncay.focusassist.data.repository.DistractorAppRepository
import com.ardatuncay.focusassist.data.repository.FocusSessionRepository
import com.ardatuncay.focusassist.data.repository.TaskRepository
import com.ardatuncay.focusassist.data.repository.UserPreferencesRepository
import com.ardatuncay.focusassist.domain.timer.FocusTimerEngine
import com.ardatuncay.focusassist.domain.timer.TimerPhase
import com.ardatuncay.focusassist.domain.timer.TimerState
import com.ardatuncay.focusassist.service.FocusMonitorService
import com.ardatuncay.focusassist.service.NotificationHelper
import com.ardatuncay.focusassist.service.UsageAccessPermission
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Bir odak oturumu (erken durdurulmuş veya doğal tamamlanmış) bittiğinde gösterilecek nötr özet — bkz. FocusScreen. */
data class SessionSummary(val elapsedMinutes: Long)

class FocusViewModel(
    application: Application,
    private val focusSessionRepository: FocusSessionRepository,
    taskRepository: TaskRepository,
    distractorAppRepository: DistractorAppRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : AndroidViewModel(application) {

    // "İzleniyor mu" göstergesi bilinçli olarak Room'daki açık FocusSession satırına bakıyor,
    // gerçek FocusMonitorService durumuna değil (bkz. CLAUDE.md "Bekleyen Kararlar" — Faz 4'te
    // KASITLI OLARAK dokunulmadı, manuel test turunda değerlendirilecek).
    private val _isMonitoring = MutableStateFlow(false)
    val isMonitoring: StateFlow<Boolean> = _isMonitoring.asStateFlow()

    // Görev seçtirme opsiyonel — tamamlanmamış görevler arasından seçilir (bkz. FocusScreen).
    val incompleteTaskTitles: StateFlow<List<String>> = taskRepository.observeTasks()
        .map { tasks -> tasks.filter { !it.isDone }.map { it.title } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val hasDistractorApps: StateFlow<Boolean> = distractorAppRepository.observeAll()
        .map { it.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val focusDurationMinutes: StateFlow<Int> = userPreferencesRepository.observe()
        .map { it.focusDurationMinutes }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 25)

    val breakDurationMinutes: StateFlow<Int> = userPreferencesRepository.observe()
        .map { it.breakDurationMinutes }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 5)

    // Faz 4: görsel zamanlayıcı durumu. null = zamanlayıcı aktif değil (idle).
    private val _timerState = MutableStateFlow<TimerState?>(null)
    val timerState: StateFlow<TimerState?> = _timerState.asStateFlow()

    private val _sessionSummary = MutableStateFlow<SessionSummary?>(null)
    val sessionSummary: StateFlow<SessionSummary?> = _sessionSummary.asStateFlow()

    private var timerEngine: FocusTimerEngine? = null
    private var tickerJob: Job? = null

    init {
        viewModelScope.launch {
            _isMonitoring.value = focusSessionRepository.getActiveSession() != null
        }
    }

    fun hasUsageAccess(): Boolean = UsageAccessPermission.isGranted(getApplication())

    fun startMonitoring(taskTitle: String?) {
        if (!hasUsageAccess()) return
        viewModelScope.launch {
            val prefs = userPreferencesRepository.getCurrentOrDefault()
            val focusMinutes = prefs.focusDurationMinutes
            val breakMinutes = prefs.breakDurationMinutes
            focusSessionRepository.startSession(taskTitle, focusMinutes)
            FocusMonitorService.start(getApplication())
            _isMonitoring.value = true
            startTimer(focusMinutes, breakMinutes)
        }
    }

    fun stopMonitoring() {
        viewModelScope.launch {
            val activeBeforeEnd = focusSessionRepository.getActiveSession()
            focusSessionRepository.endActiveSession()
            FocusMonitorService.stop(getApplication())
            _isMonitoring.value = false

            tickerJob?.cancel()
            tickerJob = null
            timerEngine = null
            _timerState.value = null

            // Aktif bir oturum vardıysa (mola sırasında zaten yoktur, çünkü FOCUS fazı bitince
            // otomatik kapatılıyor) nötr bir özet göster — "kaçırdın/başarısız" değil, sadece
            // ne kadar odaklandığı (guilt-free ilkesi, roadmap.md Faz 4).
            activeBeforeEnd?.let {
                val elapsedMinutes = (System.currentTimeMillis() - it.startedAtMillis) / 60_000
                _sessionSummary.value = SessionSummary(elapsedMinutes = elapsedMinutes)
            }
        }
    }

    fun dismissSessionSummary() {
        _sessionSummary.value = null
    }

    private fun startTimer(focusMinutes: Int, breakMinutes: Int) {
        val engine = FocusTimerEngine(
            focusDurationMillis = focusMinutes * 60_000L,
            breakDurationMillis = breakMinutes * 60_000L
        )
        timerEngine = engine
        _timerState.value = engine.start()

        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (isActive) {
                delay(1_000)
                val now = System.currentTimeMillis()
                val elapsedSinceLastTick = now - lastTick
                lastTick = now

                val current = _timerState.value ?: break
                val ticked = engine.tick(current, elapsedSinceLastTick)

                if (ticked.isFinished) {
                    when (ticked.phase) {
                        TimerPhase.FOCUS -> {
                            onFocusPhaseCompleted()
                            _timerState.value = engine.advancePhaseIfFinished(ticked)
                        }
                        TimerPhase.BREAK -> {
                            onBreakPhaseCompleted()
                            _timerState.value = null
                            return@launch
                        }
                    }
                } else {
                    _timerState.value = ticked
                }
            }
        }
    }

    /** Odak süresi doğal olarak (kullanıcı erken durdurmadan) bittiğinde çağrılır — mola başlıyor. */
    private suspend fun onFocusPhaseCompleted() {
        focusSessionRepository.endActiveSession()
        FocusMonitorService.stop(getApplication())
        _isMonitoring.value = false
    }

    private fun onBreakPhaseCompleted() {
        NotificationHelper.showBreakOverNotification(getApplication())
    }

    override fun onCleared() {
        tickerJob?.cancel()
        super.onCleared()
    }
}
