package com.ardatuncay.focusassist.ui.focus

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ardatuncay.focusassist.data.repository.DistractorAppRepository
import com.ardatuncay.focusassist.data.repository.FocusSessionRepository
import com.ardatuncay.focusassist.data.repository.TaskRepository
import com.ardatuncay.focusassist.data.repository.TimerStateRepository
import com.ardatuncay.focusassist.data.repository.UserPreferencesRepository
import com.ardatuncay.focusassist.domain.timer.FocusTimerEngine
import com.ardatuncay.focusassist.domain.timer.QuickTestMode
import com.ardatuncay.focusassist.domain.timer.TimerPhase
import com.ardatuncay.focusassist.domain.timer.TimerState
import com.ardatuncay.focusassist.service.BreakOverWorker
import com.ardatuncay.focusassist.service.FocusMonitorService
import com.ardatuncay.focusassist.service.UsageAccessPermission
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Bir odak oturumu (erken durdurulmuş veya doğal tamamlanmış) bittiğinde gösterilecek nötr özet — bkz. FocusScreen. */
data class SessionSummary(val elapsedMinutes: Long)

class FocusViewModel(
    application: Application,
    private val focusSessionRepository: FocusSessionRepository,
    taskRepository: TaskRepository,
    distractorAppRepository: DistractorAppRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val timerStateRepository: TimerStateRepository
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

    // design-mockup karşılaştırma turu (2026-09-05): gerçek pause/resume. SADECE FOCUS fazında
    // anlamlı (bir molayı "duraklatmak" ürün olarak bir şey ifade etmiyor) — bkz. pauseTimer().
    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    // pause/resume ve skip'in WorkManager'ı doğru şekilde yeniden zamanlayabilmesi için oturumun
    // sabit toplam sürelerini saklıyoruz (startTimer/restoreTimerIfNeeded'de set edilir).
    private var currentFocusMillis: Long = 0L
    private var currentBreakMillis: Long = 0L

    init {
        // DEĞİŞTİRİLMEDİ — bkz. CLAUDE.md "Bekleyen Kararlar".
        viewModelScope.launch {
            _isMonitoring.value = focusSessionRepository.getActiveSession() != null
        }
        // Güvenilirlik düzeltmesi: uygulama process death sonrası (veya sadece arka plandan) yeniden
        // açıldığında, kalıcı zamanlayıcı state'inden kaldığı yerden devam et.
        viewModelScope.launch {
            restoreTimerIfNeeded()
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
            _isPaused.value = false

            // Güvenilirlik düzeltmesi: kullanıcı odağı/molayı erken bitirdi — hayalet bir "mola bitti"
            // bildirimi gitmesin diye hem kalıcı state'i hem bekleyen WorkManager işini temizle.
            timerStateRepository.clear()
            BreakOverWorker.cancel(getApplication())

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

    /**
     * design-mockup karşılaştırma turu (2026-09-05): gerçek pause. SADECE FOCUS fazında anlamlı —
     * bir molayı "duraklatmak" ürün olarak bir şey ifade etmiyor (bkz. FocusScreen'in buton satırı).
     * Duraklatınca dikkat dağınıklığı izleme servisi de DURDURULUYOR (kullanıcı zaten gerçek bir
     * mola veriyor, bildirim almamalı) ve bekleyen "Mola bitti" WorkManager işi iptal ediliyor —
     * resume'da, kalan gerçek süreye göre YENİDEN kuyruğa alınacak (aksi halde bildirim, duraklatılan
     * süre kadar ERKEN gelirdi).
     */
    fun pauseTimer() {
        val current = _timerState.value ?: return
        if (current.phase != TimerPhase.FOCUS || _isPaused.value) return
        _isPaused.value = true
        FocusMonitorService.stop(getApplication())
        _isMonitoring.value = false
        BreakOverWorker.cancel(getApplication())
        viewModelScope.launch {
            timerStateRepository.save(
                phase = current.phase,
                phaseStartedAtMillis = System.currentTimeMillis(), // paused iken kullanılmıyor
                focusDurationMillis = currentFocusMillis,
                breakDurationMillis = currentBreakMillis,
                isPaused = true,
                pausedRemainingMillis = current.remainingMillis
            )
        }
    }

    fun resumeTimer() {
        val current = _timerState.value ?: return
        if (!_isPaused.value) return
        _isPaused.value = false
        FocusMonitorService.start(getApplication())
        _isMonitoring.value = true
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val elapsedSoFar = current.totalDurationMillis - current.remainingMillis
            // Kalıcı anchor'ı ŞİMDİYE göre YENİDEN yaz — reconstruct() "şimdi - başlangıç" hesabını
            // yapacağı için bu yeni anchor, duraklatılan süreyi tamamen dışarıda bırakıyor.
            timerStateRepository.save(
                phase = current.phase,
                phaseStartedAtMillis = now - elapsedSoFar,
                focusDurationMillis = currentFocusMillis,
                breakDurationMillis = currentBreakMillis,
                isPaused = false,
                pausedRemainingMillis = null
            )
            // "Mola bitti" bildirimi, ŞİMDİDEN itibaren kalan gerçek süreye göre yeniden kuyruğa alınıyor.
            BreakOverWorker.schedule(getApplication(), current.remainingMillis + currentBreakMillis)
        }
    }

    /**
     * design-mockup karşılaştırma turu: kullanıcı odak fazını erken bitirip molaya geçmek istediğinde
     * (mockup'taki "skip" ikonu). Doğal tamamlanmayla AYNI yolu izliyor (`onFocusPhaseCompleted` +
     * `advancePhaseIfFinished`) — sadece kalan süreyi beklemeden tetikleniyor. Sadece FOCUS fazında
     * anlamlı; molayı manuel bitirmek zaten mevcut "Molayı bitir" butonuyla yapılıyor.
     */
    fun skipToBreak() {
        val engine = timerEngine ?: return
        val current = _timerState.value ?: return
        if (current.phase != TimerPhase.FOCUS) return
        viewModelScope.launch {
            onFocusPhaseCompleted()
            val nextState = engine.advancePhaseIfFinished(current.copy(remainingMillis = 0))
            _timerState.value = nextState
            _isPaused.value = false
            val now = System.currentTimeMillis()
            timerStateRepository.save(
                phase = nextState.phase,
                phaseStartedAtMillis = now,
                focusDurationMillis = currentFocusMillis,
                breakDurationMillis = currentBreakMillis
            )
            // Erken atlandığı için orijinal oturum-başı zamanlanan iş artık yanlış zamanda ateşlerdi —
            // yeni BREAK'in tam süresine göre YENİDEN kuyruğa alınıyor (ExistingWorkPolicy.REPLACE
            // zaten eskisinin yerini alıyor, ayrı bir cancel'a gerek yok).
            BreakOverWorker.schedule(getApplication(), nextState.remainingMillis)
        }
    }

    private suspend fun startTimer(focusMinutes: Int, breakMinutes: Int) {
        // QuickTestMode SADECE debug build'de dolu olabilir (bkz. QuickTestMode.kt) — normalde
        // (release'de veya debug'da devre dışıyken) bu her zaman null döner ve davranış değişmez.
        val focusMillis = QuickTestMode.overrideFocusDurationMillis ?: (focusMinutes * 60_000L)
        val breakMillis = QuickTestMode.overrideBreakDurationMillis ?: (breakMinutes * 60_000L)
        currentFocusMillis = focusMillis
        currentBreakMillis = breakMillis
        val engine = FocusTimerEngine(focusDurationMillis = focusMillis, breakDurationMillis = breakMillis)
        timerEngine = engine
        _timerState.value = engine.start()
        _isPaused.value = false

        // Güvenilirlik düzeltmesi: kalıcı state'i faz başlangıcında yaz (her tick'te DEĞİL — kalan
        // süre her zaman "şimdi - başlangıç" hesabından türetilebiliyor, bkz. TimerStateReconstructor).
        timerStateRepository.save(
            phase = TimerPhase.FOCUS,
            phaseStartedAtMillis = System.currentTimeMillis(),
            focusDurationMillis = focusMillis,
            breakDurationMillis = breakMillis
        )
        // "Mola bitti" bildirimi mola BAŞLADIĞINDA değil, oturum başladığı anda (gecikme = odak + mola
        // süresi) kuyruğa alınıyor — uygulama odak fazının ortasında kapatılıp bir daha hiç açılmasa
        // bile bildirim WorkManager tarafından güvenceli şekilde gösterilsin diye.
        BreakOverWorker.schedule(getApplication(), focusMillis + breakMillis)

        runTicker(engine)
    }

    private fun runTicker(engine: FocusTimerEngine) {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (isActive) {
                delay(1_000)
                val now = System.currentTimeMillis()
                val elapsedSinceLastTick = now - lastTick
                lastTick = now

                // Duraklatılmışken engine hiç ilerletilmiyor — `lastTick` yine de güncellendiği için
                // resume'dan sonraki ilk tick normal ~1sn'lik bir fark görecek, duraklatılan sürenin
                // tamamı birden düşülmeyecek.
                if (_isPaused.value) continue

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

    /**
     * Uygulama açılışında kalıcı zamanlayıcı state'ini okuyup kaldığı yerden devam ettirir.
     * Hem odak hem mola bitmişse (ör. uygulama ertesi gün açıldı) hiçbir şey göstermez — sanki hâlâ
     * mola sürüyormuş gibi bir izlenim vermez.
     */
    private suspend fun restoreTimerIfNeeded() {
        val restored = timerStateRepository.restore()
        if (restored == null) {
            timerStateRepository.clear() // olası tutarsız/eski bir satır varsa temizle, no-op'sa zararsız
            return
        }

        _isPaused.value = restored.isPaused
        currentFocusMillis = restored.focusDurationMillis
        currentBreakMillis = restored.breakDurationMillis

        if (restored.state.phase == TimerPhase.BREAK) {
            // Odak fazı doğal olarak bitmiş ama uygulama kapalıyken ticker çalışamadığı için Room'daki
            // FocusSession hâlâ açık kalmış olabilir — şimdi sonlandır (endActiveSession no-op-safe).
            focusSessionRepository.endActiveSession()
            _isMonitoring.value = false
        } else if (restored.isPaused) {
            // design-mockup karşılaştırma turu: duraklatılmışken izleme servisi ÇALIŞMIYOR olmalı
            // (bkz. pauseTimer()) — restore da bu invaryantı korumalı, aksi halde process death
            // sonrası "duraklatılmış" bir oturum sessizce yeniden izlemeye başlardı.
            _isMonitoring.value = false
        } else {
            // FOCUS fazında restore ediliyorsa (process fiziksel cihazda öldürülüp yeniden açıldıysa,
            // ör. reinstall/OEM arka plan kısıtlaması/crash) dikkat dağınıklığı izleme servisi de
            // YENİDEN BAŞLATILMALI — aksi halde zamanlayıcı UI'da "izleniyor" görünmeye devam eder ama
            // gerçek UsageStatsManager polling'i (FocusMonitorService) hiç çalışmaz, kullanıcıya hiçbir
            // belirti verilmeden dikkat dağınıklığı algılaması sessizce durur. Fiziksel cihazda
            // keşfedilen gerçek bir bug — bkz. TESTING.md "Otomatik Test Sonuçları".
            FocusMonitorService.start(getApplication())
            _isMonitoring.value = true
        }

        val engine = FocusTimerEngine(
            focusDurationMillis = restored.focusDurationMillis,
            breakDurationMillis = restored.breakDurationMillis
        )
        timerEngine = engine
        _timerState.value = restored.state
        runTicker(engine)
    }

    /** Odak süresi doğal olarak (kullanıcı erken durdurmadan) bittiğinde çağrılır — mola başlıyor. */
    private suspend fun onFocusPhaseCompleted() {
        focusSessionRepository.endActiveSession()
        FocusMonitorService.stop(getApplication())
        _isMonitoring.value = false
        // Kalıcı state'e YENİDEN YAZMIYORUZ — TimerStateReconstructor, orijinal FOCUS başlangıç
        // kaydından "artık BREAK fazındayız" sonucunu her seferinde doğru şekilde türetiyor.
    }

    private fun onBreakPhaseCompleted() {
        // Bildirim burada GÖSTERİLMİYOR — tek kaynak BreakOverWorker (WorkManager). Uygulama açıkken
        // burada da göstermek, WorkManager'ın zaten aynı ana planladığı bildirimle çift bildirime yol
        // açardı. Burada sadece kalıcı state temizleniyor.
        viewModelScope.launch { timerStateRepository.clear() }
    }

    override fun onCleared() {
        tickerJob?.cancel()
        super.onCleared()
    }
}
