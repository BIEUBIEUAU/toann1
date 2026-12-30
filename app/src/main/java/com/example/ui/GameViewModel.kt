package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.CurriculumExtras
import com.example.data.curriculum.CurriculumRepository
import com.example.data.local.GameDatabase
import com.example.data.local.GameRepository
import com.example.data.local.GameSettingEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.model.ActiveOverlay
import com.example.data.model.AppTab
import com.example.data.model.QuizQuestion
import com.example.ui.theme.AppThemeMode
import com.example.util.BrainwaveMusicPlayer
import com.example.util.BrainwaveTrack
import com.example.util.SpeechHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

const val MIN_FONT_SCALE_PERCENT = 90
const val MAX_FONT_SCALE_PERCENT = 170
const val DEFAULT_FONT_SCALE_PERCENT = 110
const val FONT_SCALE_STEP_PERCENT = 10
const val MIN_AUTO_NEXT_SECONDS = 1
const val MAX_AUTO_NEXT_SECONDS = 60
const val DEFAULT_BGM_VOLUME_PERCENT = 70
const val DEFAULT_TOUCH_GUARD_MS = 300
const val MIN_TOUCH_GUARD_MS = 0
const val MAX_TOUCH_GUARD_MS = 2000
const val EYE_BREAK_DURATION_SECONDS = 300

enum class AutoNextMode(val key: String, val label: String) {
    OFF("off", "Tắt"),
    AFTER_SECONDS("seconds", "Nhập giây"),
    AFTER_SPEECH("after_speech", "Đọc xong");

    companion object {
        fun fromKey(key: String?, legacyEnabled: Boolean): AutoNextMode =
            entries.firstOrNull { it.key == key }
                ?: if (legacyEnabled) AFTER_SECONDS else OFF
    }
}

data class QuizSessionState(
    val lessonNumber: Int = 21,
    val activeQuestions: List<QuizQuestion> = emptyList(),
    val questionIndex: Int = 0,
    val answersCorrect: Int = 0,
    val selectedOption: Int? = null,
    val wrongAttemptOptions: Set<Int> = emptySet(),
    val hadWrongAttempt: Boolean = false,
    val answeredEventually: Boolean = false,
    val isTouchLocked: Boolean = false,
    val matchConnections: Map<String, String> = emptyMap(),
    val matchChecked: Boolean = false,
    val questionAnswered: Boolean = false,
    val isCurrentCorrect: Boolean = false,
    val feedbackTitle: String = "",
    val autoAdvanceRemainingSec: Int? = null,
    val autoAdvanceWaitingSpeech: Boolean = false,
    val diamondBurstTick: Int = 0,
)

data class AppSettingsState(
    val soundEnabled: Boolean = true,
    val voiceEnabled: Boolean = true,
    val autoReadQuestion: Boolean = true,
    val bgmEnabled: Boolean = false,
    val bgmTrack: BrainwaveTrack = BrainwaveTrack.SUNNY_GARDEN,
    val bgmVolumePercent: Int = DEFAULT_BGM_VOLUME_PERCENT,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val autoNextMode: AutoNextMode = AutoNextMode.OFF,
    val autoNextSeconds: Int = 3,
    val touchGuardMs: Int = DEFAULT_TOUCH_GUARD_MS,
    val eyeBreakMinutes: Int = 0,
    val fontScalePercent: Int = DEFAULT_FONT_SCALE_PERCENT,
    val testModeEnabled: Boolean = false,
) {
    val darkMode: Boolean get() = themeMode == AppThemeMode.DARK
    val autoNextEnabled: Boolean get() = autoNextMode != AutoNextMode.OFF
}

data class MainUiState(
    val currentTab: AppTab = AppTab.MAP,
    val overlay: ActiveOverlay = ActiveOverlay.None,
    val selectedRegionFilter: Int? = null,
    val progressByLesson: Map<Int, LessonProgressEntity> = emptyMap(),
    val ownedQuantities: Map<String, Int> = emptyMap(),
    val settings: AppSettingsState = AppSettingsState(),
    val showSettingsDialog: Boolean = false,
    val xuBalance: Int = 0,
    val quizSession: QuizSessionState = QuizSessionState(),
    val cart: Map<String, Int> = emptyMap(),
    val lastCheckoutMessage: String? = null,
    val mapToastMessage: String? = null,
    val hasVietnameseVoice: Boolean = true,
    val eyeBreakRemainingSec: Int? = null,
) {
    val soundEnabled: Boolean get() = settings.soundEnabled || settings.voiceEnabled

    /** Core diamonds from Bài 21–41 (max 21, unlocks Supermarket). */
    val diamondCount: Int
        get() = progressByLesson.count { (lessonNum, prog) -> lessonNum <= 41 && prog.hasDiamond }

    /** Bonus stars from Super Star review stages 42–51 (max 10). */
    val superStarCount: Int
        get() = progressByLesson.count { (lessonNum, prog) -> lessonNum >= 42 && prog.hasDiamond }

    val supermarketUnlocked: Boolean
        get() = diamondCount >= CurriculumRepository.TOTAL_DIAMONDS || settings.testModeEnabled

    val hasAllRealDiamonds: Boolean
        get() = diamondCount >= CurriculumRepository.TOTAL_DIAMONDS

    val cartTotalXu: Int
        get() = cart.entries.sumOf { (itemId, qty) ->
            val price = CurriculumRepository.shopItems.firstOrNull { it.id == itemId }?.priceXu ?: 0
            price * qty
        }

    fun isLessonUnlocked(lessonNumber: Int): Boolean {
        if (settings.testModeEnabled || lessonNumber <= 21) return true
        return progressByLesson[lessonNumber - 1]?.hasDiamond == true
    }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = GameDatabase.getInstance(application).gameDao()
    private val repository = GameRepository(dao)
    private val speechHelper = SpeechHelper(application)
    private val musicPlayer = BrainwaveMusicPlayer()

    private val currentTab = MutableStateFlow(AppTab.MAP)
    private val overlay = MutableStateFlow<ActiveOverlay>(ActiveOverlay.None)
    private val selectedRegionFilter = MutableStateFlow<Int?>(null)
    private val quizSession = MutableStateFlow(QuizSessionState())
    private val cart = MutableStateFlow<Map<String, Int>>(emptyMap())
    private val lastCheckoutMessage = MutableStateFlow<String?>(null)
    private val showSettingsDialog = MutableStateFlow(false)
    private val mapToastMessage = MutableStateFlow<String?>(null)
    private val isAppForeground = MutableStateFlow(true)
    private val eyeBreakRemainingSec = MutableStateFlow<Int?>(null)

    private var autoAdvanceJob: Job? = null
    private var touchGuardJob: Job? = null
    private var studySecondsAccumulated = 0

    private data class PersistedSnapshot(
        val progress: Map<Int, LessonProgressEntity>,
        val owned: Map<String, Int>,
        val settings: AppSettingsState,
        val xuBalance: Int,
    )

    private data class NavSnapshot(
        val tab: AppTab,
        val overlay: ActiveOverlay,
        val region: Int?,
        val session: QuizSessionState,
        val cart: Map<String, Int>,
        val checkoutMsg: String?,
        val showSettings: Boolean,
        val toastMsg: String?,
    )

    private data class BgmConfig(
        val enabled: Boolean,
        val track: BrainwaveTrack,
        val volumePercent: Int,
    )

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    private val persistedFlow = combine(
        repository.allProgress,
        repository.ownedItems,
        repository.settings,
    ) { progressList, ownedList, settingsList ->
        val settingsMap = settingsList.associate { it.key to it.value }
        val bonusXu = settingsMap["bonus_xu"]?.toIntOrNull() ?: 0
        val spentXu = settingsMap["spent_xu"]?.toIntOrNull() ?: 0
        val legacyFontPct = when (settingsMap["font_size"]) {
            "small" -> 90
            "large" -> 120
            else -> DEFAULT_FONT_SCALE_PERCENT
        }
        val parsedFontPct = (settingsMap["font_scale_pct"]?.toIntOrNull() ?: legacyFontPct)
            .coerceIn(MIN_FONT_SCALE_PERCENT, MAX_FONT_SCALE_PERCENT)
        val legacyAutoEnabled = settingsMap["auto_next_enabled"]?.toBooleanStrictOrNull() ?: false
        val legacyDark = settingsMap["dark_mode"]?.toBooleanStrictOrNull() ?: false
        val parsedSettings = AppSettingsState(
            soundEnabled = settingsMap["sound_enabled"]?.toBooleanStrictOrNull() ?: true,
            voiceEnabled = settingsMap["voice_enabled"]?.toBooleanStrictOrNull() ?: true,
            autoReadQuestion = settingsMap["auto_read_question"]?.toBooleanStrictOrNull() ?: true,
            bgmEnabled = settingsMap["bgm_enabled"]?.toBooleanStrictOrNull() ?: false,
            bgmTrack = BrainwaveTrack.fromKey(settingsMap["bgm_track"]),
            bgmVolumePercent = (settingsMap["bgm_volume_pct"]?.toIntOrNull() ?: DEFAULT_BGM_VOLUME_PERCENT)
                .coerceIn(0, 100),
            themeMode = AppThemeMode.fromKey(settingsMap["theme_mode"], legacyDark),
            autoNextMode = AutoNextMode.fromKey(settingsMap["auto_next_mode"], legacyAutoEnabled),
            autoNextSeconds = (settingsMap["auto_next_seconds"]?.toIntOrNull() ?: 3)
                .coerceIn(MIN_AUTO_NEXT_SECONDS, MAX_AUTO_NEXT_SECONDS),
            touchGuardMs = (settingsMap["touch_guard_ms"]?.toIntOrNull() ?: DEFAULT_TOUCH_GUARD_MS)
                .coerceIn(MIN_TOUCH_GUARD_MS, MAX_TOUCH_GUARD_MS),
            eyeBreakMinutes = (settingsMap["eye_break_minutes"]?.toIntOrNull() ?: 0)
                .coerceIn(0, 60),
            fontScalePercent = parsedFontPct,
            testModeEnabled = settingsMap["test_mode_enabled"]?.toBooleanStrictOrNull() ?: false,
        )
        PersistedSnapshot(
            progress = progressList.associateBy { it.lessonNumber },
            owned = ownedList.associate { it.itemId to it.quantity },
            settings = parsedSettings,
            xuBalance = (bonusXu - spentXu).coerceAtLeast(0),
        )
    }

    private val navPart1 = combine(currentTab, overlay, selectedRegionFilter, quizSession) { tab, ov, reg, sess ->
        Quad(tab, ov, reg, sess)
    }

    private val navPart2 = combine(cart, lastCheckoutMessage, showSettingsDialog, mapToastMessage) { c, msg, show, toast ->
        Quad(c, msg, show, toast)
    }

    private val navFlow = combine(navPart1, navPart2) { p1, p2 ->
        NavSnapshot(
            tab = p1.a,
            overlay = p1.b,
            region = p1.c,
            session = p1.d,
            cart = p2.a,
            checkoutMsg = p2.b,
            showSettings = p2.c,
            toastMsg = p2.d,
        )
    }

    val uiState: StateFlow<MainUiState> = combine(
        persistedFlow,
        navFlow,
        speechHelper.hasVietnameseVoice,
        eyeBreakRemainingSec,
    ) { persisted, nav, hasVi, breakSec ->
        MainUiState(
            currentTab = nav.tab,
            overlay = nav.overlay,
            selectedRegionFilter = nav.region,
            progressByLesson = persisted.progress,
            ownedQuantities = persisted.owned,
            settings = persisted.settings,
            showSettingsDialog = nav.showSettings,
            xuBalance = persisted.xuBalance,
            quizSession = nav.session,
            cart = nav.cart,
            lastCheckoutMessage = nav.checkoutMsg,
            mapToastMessage = nav.toastMsg,
            hasVietnameseVoice = hasVi,
            eyeBreakRemainingSec = breakSec,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    init {
        // Cheerful BGM with live volume + automatic audio ducking while TTS speaks
        viewModelScope.launch {
            combine(
                uiState.map {
                    BgmConfig(
                        enabled = it.settings.bgmEnabled,
                        track = it.settings.bgmTrack,
                        volumePercent = it.settings.bgmVolumePercent,
                    )
                }.distinctUntilChanged(),
                isAppForeground,
                speechHelper.isSpeaking,
            ) { cfg, foreground, speaking ->
                Triple(cfg, foreground, speaking)
            }.collect { (cfg, foreground, speaking) ->
                musicPlayer.update(
                    enabled = cfg.enabled,
                    track = cfg.track,
                    isForeground = foreground,
                    volumePercent = cfg.volumePercent,
                    ducked = speaking,
                )
            }
        }

        // Foreground eye-break study timer & 5-minute rest lock countdown
        viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val breakLeft = eyeBreakRemainingSec.value
                if (breakLeft != null) {
                    if (breakLeft <= 1) {
                        eyeBreakRemainingSec.value = null
                        studySecondsAccumulated = 0
                        speechHelper.speak(
                            "Hết giờ nghỉ mắt rồi! Bé quay lại học tiếp thật vui nhé!",
                            uiState.value.settings.voiceEnabled,
                        )
                    } else {
                        eyeBreakRemainingSec.value = breakLeft - 1
                    }
                    continue
                }

                val limitMinutes = uiState.value.settings.eyeBreakMinutes
                if (limitMinutes <= 0 || !isAppForeground.value || showSettingsDialog.value) {
                    continue
                }
                studySecondsAccumulated++
                if (studySecondsAccumulated >= limitMinutes * 60) {
                    triggerEyeBreakOverlay()
                }
            }
        }
    }

    private fun triggerEyeBreakOverlay() {
        cancelAutoAdvance()
        showSettingsDialog.value = false
        studySecondsAccumulated = 0
        eyeBreakRemainingSec.value = EYE_BREAK_DURATION_SECONDS
        speechHelper.speak(
            "Đến giờ nghỉ mắt 5 phút rồi! Bé nhớ uống nước, đi vệ sinh và nhìn ra xa nhé!",
            uiState.value.settings.voiceEnabled,
        )
    }

    fun triggerEyeBreakNowForTest() {
        triggerEyeBreakOverlay()
    }

    fun unlockEyeBreakEarly() {
        eyeBreakRemainingSec.value = null
        studySecondsAccumulated = 0
    }

    fun setAppForeground(foreground: Boolean) {
        isAppForeground.value = foreground
        if (!foreground) {
            speechHelper.stopSpeaking()
        }
    }

    fun selectTab(tab: AppTab) {
        cancelAutoAdvance()
        currentTab.value = tab
        overlay.value = ActiveOverlay.None
        lastCheckoutMessage.value = null
    }

    fun selectRegionFilter(regionId: Int?) {
        selectedRegionFilter.value = regionId
    }

    fun openSettings() {
        cancelAutoAdvance()
        showSettingsDialog.value = true
    }

    fun closeSettings() {
        showSettingsDialog.value = false
    }

    fun setTestModeEnabled(enabled: Boolean) {
        mapToastMessage.value = null
        viewModelScope.launch {
            dao.upsertSetting(GameSettingEntity("test_mode_enabled", enabled.toString()))
        }
    }

    fun clearMapToast() {
        mapToastMessage.value = null
    }

    fun openLessonIntro(lessonNumber: Int) {
        if (!uiState.value.isLessonUnlocked(lessonNumber)) {
            val prevLabel = if (lessonNumber >= 42) "Màn ${lessonNumber - 1}" else "Bài ${lessonNumber - 1}"
            val curLabel = if (lessonNumber >= 42) "Màn $lessonNumber" else "Bài $lessonNumber"
            mapToastMessage.value = "Bé hoàn thành $prevLabel (đạt 8/10) để mở khóa $curLabel nhé!"
            speechHelper.playWrong(uiState.value.settings.soundEnabled)
            return
        }
        mapToastMessage.value = null
        overlay.value = ActiveOverlay.LessonIntro(lessonNumber)
    }

    fun startLesson(lessonNumber: Int) {
        cancelAutoAdvance()
        val prepared = prepareQuestionsForLesson(lessonNumber)
        quizSession.value = QuizSessionState(
            lessonNumber = lessonNumber,
            activeQuestions = prepared,
        )
        overlay.value = ActiveOverlay.Quiz(lessonNumber)
        triggerTouchGuard()
        val firstQ = prepared.firstOrNull()
        val settings = uiState.value.settings
        if (firstQ != null && settings.autoReadQuestion) {
            speechHelper.speak(firstQ.speakText, settings.voiceEnabled)
        }
    }

    private fun prepareQuestionsForLesson(lessonNumber: Int): List<QuizQuestion> {
        val rawQuestions = if (lessonNumber >= 42) {
            CurriculumExtras.pickRandomReviewQuestions(CurriculumRepository.coreLessons)
        } else {
            CurriculumRepository.lessonByNumber(lessonNumber).questions
        }
        return rawQuestions.map { q -> shuffleMcqOptionsIfSafe(q) }
    }

    private fun shuffleMcqOptionsIfSafe(q: QuizQuestion): QuizQuestion {
        if (q !is QuizQuestion.MultipleChoice) return q
        val hasRelativeOption = q.options.any { raw ->
            val lower = raw.lowercase()
            lower.contains("cả ") ||
                lower.contains("tất cả") ||
                lower.contains("a và b") ||
                lower.contains("a và c") ||
                lower.contains("b và c")
        }
        if (hasRelativeOption || q.options.size <= 1) return q
        val indices = q.options.indices.shuffled(Random.Default)
        val newOptions = indices.map { q.options[it] }
        val newCorrectIndex = indices.indexOf(q.correctIndex)
        return q.copy(options = newOptions, correctIndex = newCorrectIndex)
    }

    private fun triggerTouchGuard() {
        touchGuardJob?.cancel()
        val guardMs = uiState.value.settings.touchGuardMs
        if (guardMs <= 0) {
            if (quizSession.value.isTouchLocked) {
                quizSession.value = quizSession.value.copy(isTouchLocked = false)
            }
            return
        }
        quizSession.value = quizSession.value.copy(isTouchLocked = true)
        touchGuardJob = viewModelScope.launch {
            delay(guardMs.toLong())
            quizSession.value = quizSession.value.copy(isTouchLocked = false)
        }
    }

    private fun currentQuestions(session: QuizSessionState): List<QuizQuestion> =
        session.activeQuestions.ifEmpty { CurriculumRepository.lessonByNumber(session.lessonNumber).questions }

    fun closeOverlay() {
        cancelAutoAdvance()
        touchGuardJob?.cancel()
        speechHelper.stopSpeaking()
        overlay.value = ActiveOverlay.None
    }

    /** Quick mute/unmute toggle from the Map top bar. */
    fun toggleSound() {
        val currentlyAnyOn = uiState.value.settings.soundEnabled || uiState.value.settings.voiceEnabled
        val next = !currentlyAnyOn
        if (!next) speechHelper.stopSpeaking()
        viewModelScope.launch {
            repository.setSoundEnabled(next)
            dao.upsertSetting(GameSettingEntity("voice_enabled", next.toString()))
        }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setVoiceEnabled(enabled: Boolean) {
        if (!enabled) speechHelper.stopSpeaking()
        viewModelScope.launch {
            dao.upsertSetting(GameSettingEntity("voice_enabled", enabled.toString()))
        }
        if (enabled) {
            speechHelper.speak("Đã bật giọng đọc tiếng Việt!", true)
        }
    }

    fun setAutoReadQuestion(enabled: Boolean) {
        viewModelScope.launch {
            dao.upsertSetting(GameSettingEntity("auto_read_question", enabled.toString()))
        }
    }

    fun testVoiceSample() {
        speechHelper.speak("Đúng rồi! 35 cộng 14 bằng 49.", true)
    }

    fun setBgmEnabled(enabled: Boolean) {
        viewModelScope.launch {
            dao.upsertSetting(GameSettingEntity("bgm_enabled", enabled.toString()))
        }
    }

    fun selectBgmTrack(track: BrainwaveTrack) {
        viewModelScope.launch {
            dao.upsertSetting(GameSettingEntity("bgm_track", track.key))
            dao.upsertSetting(GameSettingEntity("bgm_enabled", "true"))
        }
    }

    fun setBgmVolumePercent(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        viewModelScope.launch {
            dao.upsertSetting(GameSettingEntity("bgm_volume_pct", clamped.toString()))
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            dao.upsertSetting(GameSettingEntity("theme_mode", mode.key))
            dao.upsertSetting(GameSettingEntity("dark_mode", (mode == AppThemeMode.DARK).toString()))
        }
    }

    fun setAutoNextMode(mode: AutoNextMode) {
        viewModelScope.launch {
            dao.upsertSetting(GameSettingEntity("auto_next_mode", mode.key))
            dao.upsertSetting(GameSettingEntity("auto_next_enabled", (mode != AutoNextMode.OFF).toString()))
        }
        if (mode == AutoNextMode.OFF) cancelAutoAdvance()
    }

    fun setAutoNextSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(MIN_AUTO_NEXT_SECONDS, MAX_AUTO_NEXT_SECONDS)
        viewModelScope.launch { dao.upsertSetting(GameSettingEntity("auto_next_seconds", clamped.toString())) }
    }

    fun setTouchGuardMs(ms: Int) {
        val clamped = ms.coerceIn(MIN_TOUCH_GUARD_MS, MAX_TOUCH_GUARD_MS)
        viewModelScope.launch { dao.upsertSetting(GameSettingEntity("touch_guard_ms", clamped.toString())) }
    }

    fun setEyeBreakMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(0, 60)
        studySecondsAccumulated = 0
        viewModelScope.launch { dao.upsertSetting(GameSettingEntity("eye_break_minutes", clamped.toString())) }
    }

    fun increaseFontSize() {
        val next = (uiState.value.settings.fontScalePercent + FONT_SCALE_STEP_PERCENT)
            .coerceIn(MIN_FONT_SCALE_PERCENT, MAX_FONT_SCALE_PERCENT)
        viewModelScope.launch {
            dao.upsertSetting(GameSettingEntity("font_scale_pct", next.toString()))
        }
    }

    fun decreaseFontSize() {
        val next = (uiState.value.settings.fontScalePercent - FONT_SCALE_STEP_PERCENT)
            .coerceIn(MIN_FONT_SCALE_PERCENT, MAX_FONT_SCALE_PERCENT)
        viewModelScope.launch {
            dao.upsertSetting(GameSettingEntity("font_scale_pct", next.toString()))
        }
    }

    fun resetFontSize() {
        viewModelScope.launch {
            dao.upsertSetting(GameSettingEntity("font_scale_pct", DEFAULT_FONT_SCALE_PERCENT.toString()))
        }
    }

    fun speakText(text: String) {
        speechHelper.speak(text, uiState.value.settings.voiceEnabled)
    }

    fun selectMultipleChoice(optionIndex: Int) {
        val session = quizSession.value
        if (session.questionAnswered || session.isTouchLocked) return
        if (optionIndex in session.wrongAttemptOptions) return
        val q = currentQuestions(session).getOrNull(session.questionIndex) as? QuizQuestion.MultipleChoice ?: return
        val correct = optionIndex == q.correctIndex
        val settings = uiState.value.settings

        if (correct) {
            if (!session.hadWrongAttempt) {
                // Correct on 1st try -> award point + diamond burst!
                val feedbackTitle = "Đúng rồi! Bé giỏi quá!"
                val spokenFeedback = "$feedbackTitle ${q.explanation}"
                speechHelper.playDiamond(settings.soundEnabled)
                quizSession.value = session.copy(
                    selectedOption = optionIndex,
                    questionAnswered = true,
                    isCurrentCorrect = true,
                    answeredEventually = false,
                    feedbackTitle = feedbackTitle,
                    answersCorrect = session.answersCorrect + 1,
                    diamondBurstTick = session.diamondBurstTick + 1,
                )
                speakFeedbackAndScheduleAdvance(session.lessonNumber, session.questionIndex, spokenFeedback)
            } else {
                // Correct on 2nd try -> encouraging message, NO point awarded (cannot get 10/10)
                val feedbackTitle = "Đúng ở lần thử 2 rồi! Bé cố gắng phát huy nhé!"
                val spokenFeedback = "Đúng ở lần thử hai rồi! ${q.explanation}"
                speechHelper.playCheckoutBeep(settings.soundEnabled)
                quizSession.value = session.copy(
                    selectedOption = optionIndex,
                    questionAnswered = true,
                    isCurrentCorrect = false,
                    answeredEventually = true,
                    feedbackTitle = feedbackTitle,
                )
                speakFeedbackAndScheduleAdvance(session.lessonNumber, session.questionIndex, spokenFeedback)
            }
        } else {
            speechHelper.playWrong(settings.soundEnabled)
            if (!session.hadWrongAttempt) {
                // Wrong 1st try -> keep question open, lock that wrong option, speak random gentle prompt
                val prompt = RETRY_PROMPTS.random()
                speechHelper.speak(prompt, settings.voiceEnabled)
                quizSession.value = session.copy(
                    wrongAttemptOptions = session.wrongAttemptOptions + optionIndex,
                    hadWrongAttempt = true,
                    feedbackTitle = prompt,
                )
            } else {
                // Wrong 2nd try -> reveal correct answer & explanation
                val feedbackTitle = "Chưa đúng rồi! Cùng xem đáp án nhé."
                val spokenFeedback = "$feedbackTitle ${q.explanation}"
                quizSession.value = session.copy(
                    selectedOption = optionIndex,
                    wrongAttemptOptions = session.wrongAttemptOptions + optionIndex,
                    questionAnswered = true,
                    isCurrentCorrect = false,
                    answeredEventually = false,
                    feedbackTitle = feedbackTitle,
                )
                speakFeedbackAndScheduleAdvance(session.lessonNumber, session.questionIndex, spokenFeedback)
            }
        }
    }

    fun updateMatchConnection(leftPairId: String, rightText: String) {
        val session = quizSession.value
        if (session.questionAnswered || session.isTouchLocked) return
        val mutable = session.matchConnections.toMutableMap()
        mutable.entries.removeAll { it.value == rightText }
        mutable[leftPairId] = rightText
        quizSession.value = session.copy(matchConnections = mutable, matchChecked = false)
    }

    fun clearMatchConnections() {
        val session = quizSession.value
        if (session.questionAnswered || session.isTouchLocked) return
        quizSession.value = session.copy(matchConnections = emptyMap(), matchChecked = false)
    }

    fun checkMatchAnswer() {
        val session = quizSession.value
        if (session.questionAnswered || session.isTouchLocked) return
        val q = currentQuestions(session).getOrNull(session.questionIndex) as? QuizQuestion.TouchMatch ?: return
        val allLinked = q.pairs.all { session.matchConnections.containsKey(it.id) }
        if (!allLinked) return
        val allCorrect = q.pairs.all { session.matchConnections[it.id] == it.rightText }
        val settings = uiState.value.settings

        if (allCorrect) {
            if (!session.hadWrongAttempt) {
                val feedbackTitle = "Đúng rồi! Bé giỏi quá!"
                val spokenFeedback = "$feedbackTitle ${q.explanation}"
                speechHelper.playDiamond(settings.soundEnabled)
                quizSession.value = session.copy(
                    matchChecked = true,
                    questionAnswered = true,
                    isCurrentCorrect = true,
                    answeredEventually = false,
                    feedbackTitle = feedbackTitle,
                    answersCorrect = session.answersCorrect + 1,
                    diamondBurstTick = session.diamondBurstTick + 1,
                )
                speakFeedbackAndScheduleAdvance(session.lessonNumber, session.questionIndex, spokenFeedback)
            } else {
                // Fixed on 2nd try -> encouraging message, NO point awarded
                val feedbackTitle = "Đúng ở lần thử 2 rồi! Tuyệt lắm!"
                val spokenFeedback = "Đúng ở lần thử hai rồi! ${q.explanation}"
                speechHelper.playCheckoutBeep(settings.soundEnabled)
                quizSession.value = session.copy(
                    matchChecked = true,
                    questionAnswered = true,
                    isCurrentCorrect = false,
                    answeredEventually = true,
                    feedbackTitle = feedbackTitle,
                )
                speakFeedbackAndScheduleAdvance(session.lessonNumber, session.questionIndex, spokenFeedback)
            }
        } else {
            speechHelper.playWrong(settings.soundEnabled)
            if (session.hadWrongAttempt) {
                val feedbackTitle = "Chưa đúng rồi! Cùng xem đáp án nhé."
                val spokenFeedback = "$feedbackTitle ${q.explanation}"
                quizSession.value = session.copy(
                    matchChecked = true,
                    questionAnswered = true,
                    isCurrentCorrect = false,
                    answeredEventually = false,
                    feedbackTitle = feedbackTitle,
                )
                speakFeedbackAndScheduleAdvance(session.lessonNumber, session.questionIndex, spokenFeedback)
            } else {
                val prompt = MATCH_RETRY_PROMPTS.random()
                speechHelper.speak(prompt, settings.voiceEnabled)
                quizSession.value = session.copy(
                    matchChecked = true,
                    hadWrongAttempt = true,
                    feedbackTitle = prompt,
                )
            }
        }
    }

    private fun speakFeedbackAndScheduleAdvance(
        lessonNumber: Int,
        questionIndex: Int,
        spokenFeedback: String,
    ) {
        cancelAutoAdvance()
        val settings = uiState.value.settings
        when (settings.autoNextMode) {
            AutoNextMode.OFF -> {
                speechHelper.speak(spokenFeedback, settings.voiceEnabled)
            }

            AutoNextMode.AFTER_SECONDS -> {
                speechHelper.speak(spokenFeedback, settings.voiceEnabled)
                scheduleSecondsCountdown(settings.autoNextSeconds)
            }

            AutoNextMode.AFTER_SPEECH -> {
                if (!settings.voiceEnabled) {
                    scheduleSecondsCountdown(settings.autoNextSeconds.coerceAtLeast(2))
                    return
                }
                quizSession.value = quizSession.value.copy(
                    autoAdvanceWaitingSpeech = true,
                    autoAdvanceRemainingSec = null,
                )
                val started = speechHelper.speak(
                    text = spokenFeedback,
                    enabled = true,
                    onComplete = {
                        viewModelScope.launch {
                            delay(650L)
                            while (showSettingsDialog.value || eyeBreakRemainingSec.value != null) {
                                delay(200L)
                            }
                            val cur = quizSession.value
                            if (cur.lessonNumber == lessonNumber &&
                                cur.questionIndex == questionIndex &&
                                cur.questionAnswered &&
                                cur.autoAdvanceWaitingSpeech &&
                                uiState.value.settings.autoNextMode == AutoNextMode.AFTER_SPEECH
                            ) {
                                quizSession.value = cur.copy(autoAdvanceWaitingSpeech = false)
                                nextQuestion()
                            }
                        }
                    },
                )
                if (!started) {
                    quizSession.value = quizSession.value.copy(autoAdvanceWaitingSpeech = false)
                    scheduleSecondsCountdown(settings.autoNextSeconds.coerceAtLeast(2))
                }
            }
        }
    }

    private fun scheduleSecondsCountdown(seconds: Int) {
        cancelAutoAdvance()
        val totalSeconds = seconds.coerceIn(MIN_AUTO_NEXT_SECONDS, MAX_AUTO_NEXT_SECONDS)
        autoAdvanceJob = viewModelScope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                if (showSettingsDialog.value || eyeBreakRemainingSec.value != null) {
                    delay(200L)
                    continue
                }
                quizSession.value = quizSession.value.copy(
                    autoAdvanceRemainingSec = remaining,
                    autoAdvanceWaitingSpeech = false,
                )
                delay(1_000L)
                remaining--
            }
            quizSession.value = quizSession.value.copy(
                autoAdvanceRemainingSec = null,
                autoAdvanceWaitingSpeech = false,
            )
            nextQuestion()
        }
    }

    private fun cancelAutoAdvance() {
        autoAdvanceJob?.cancel()
        autoAdvanceJob = null
        val cur = quizSession.value
        if (cur.autoAdvanceRemainingSec != null || cur.autoAdvanceWaitingSpeech) {
            quizSession.value = cur.copy(
                autoAdvanceRemainingSec = null,
                autoAdvanceWaitingSpeech = false,
            )
        }
    }

    fun nextQuestion() {
        cancelAutoAdvance()
        val session = quizSession.value
        val questions = currentQuestions(session)
        val nextIdx = session.questionIndex + 1
        if (nextIdx >= questions.size) {
            finishLesson(session.lessonNumber, session.answersCorrect, questions.size)
        } else {
            quizSession.value = QuizSessionState(
                lessonNumber = session.lessonNumber,
                activeQuestions = questions,
                questionIndex = nextIdx,
                answersCorrect = session.answersCorrect,
                diamondBurstTick = session.diamondBurstTick,
            )
            triggerTouchGuard()
            val settings = uiState.value.settings
            if (settings.autoReadQuestion) {
                speechHelper.speak(questions[nextIdx].speakText, settings.voiceEnabled)
            }
        }
    }

    fun skipQuestionInTestMode() {
        if (!uiState.value.settings.testModeEnabled) return
        nextQuestion()
    }

    private fun finishLesson(lessonNumber: Int, score: Int, total: Int) {
        viewModelScope.launch {
            val (earnedNew, earnedXu) = repository.recordLessonResult(lessonNumber, score, total)
            val settings = uiState.value.settings
            if (score * 100 >= total * 80) {
                speechHelper.playDiamond(settings.soundEnabled)
                speechHelper.speak("Tuyệt vời! Bé được $score trên $total điểm!", settings.voiceEnabled)
            } else {
                speechHelper.speak("Bé được $score trên $total điểm. Cố thêm chút nữa nhé!", settings.voiceEnabled)
            }
            overlay.value = ActiveOverlay.Result(
                lessonNumber = lessonNumber,
                score = score,
                total = total,
                earnedNewDiamond = earnedNew,
                earnedXu = earnedXu,
            )
        }
    }

    fun addToCart(itemId: String) {
        val item = CurriculumRepository.shopItems.firstOrNull { it.id == itemId } ?: return
        val nextTotal = uiState.value.cartTotalXu + item.priceXu
        if (nextTotal > uiState.value.xuBalance) {
            lastCheckoutMessage.value = "Bé chưa đủ xu cho món này! Chọn món nhẹ hơn nhé."
            speechHelper.playWrong(uiState.value.settings.soundEnabled)
            return
        }
        val current = cart.value.toMutableMap()
        current[itemId] = (current[itemId] ?: 0) + 1
        cart.value = current
        lastCheckoutMessage.value = null
        speechHelper.playCheckoutBeep(uiState.value.settings.soundEnabled)
    }

    fun removeFromCart(itemId: String) {
        val current = cart.value.toMutableMap()
        val qty = (current[itemId] ?: 0) - 1
        if (qty <= 0) current.remove(itemId) else current[itemId] = qty
        cart.value = current
        lastCheckoutMessage.value = null
    }

    fun checkout() {
        val snapshotCart = cart.value
        val total = uiState.value.cartTotalXu
        if (snapshotCart.isEmpty() || total <= 0) return
        viewModelScope.launch {
            val ok = repository.checkoutCart(snapshotCart, total)
            if (ok) {
                cart.value = emptyMap()
                lastCheckoutMessage.value = "Tít tít! Mua xong rồi, quà đã cất vào Phòng quà của bé!"
                speechHelper.playDiamond(uiState.value.settings.soundEnabled)
            } else {
                lastCheckoutMessage.value = "Không đủ xu rồi bé ơi!"
            }
        }
    }

    fun resetAllProgress() {
        cancelAutoAdvance()
        touchGuardJob?.cancel()
        studySecondsAccumulated = 0
        eyeBreakRemainingSec.value = null
        viewModelScope.launch {
            repository.resetAll()
            cart.value = emptyMap()
            overlay.value = ActiveOverlay.None
            currentTab.value = AppTab.MAP
            lastCheckoutMessage.value = null
            showSettingsDialog.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        cancelAutoAdvance()
        touchGuardJob?.cancel()
        musicPlayer.release()
        speechHelper.release()
    }

    companion object {
        private val RETRY_PROMPTS = listOf(
            "Bé đọc kỹ đề nhé, thử chọn lại lần nữa nào!",
            "Gần đúng rồi! Bé suy nghĩ thêm chút xíu nhé!",
            "Chưa trúng mất rồi, bé thử tính lại một lần xem sao!",
            "Không sao đâu, bạn Rô-bốt tin bé chọn lại sẽ đúng!",
            "Suýt nữa thôi! Bé đếm chậm lại và chọn đáp án khác nhé!",
            "Mình thử lại lần 2 nhé, bé làm được mà!",
        )

        private val MATCH_RETRY_PROMPTS = listOf(
            "Có đường nối màu đỏ chưa đúng rồi! Bé kéo lại giúp bạn Rô-bốt nhé!",
            "Gần chuẩn hết rồi! Bé sửa lại đường nối màu đỏ nha!",
            "Bé nhìn kỹ các đường nối đỏ rồi thử kéo lại một lần nữa nhé!",
            "Suýt đúng cả bảng rồi! Bé nối lại cặp bị đỏ là xong ngay!",
        )
    }
}
