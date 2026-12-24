package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.DailyCheckIn
import com.example.data.local.ProfileDataStore
import com.example.data.local.RecoveryGoal
import com.example.data.local.RecoveryMode
import com.example.data.local.RecoveryProfile
import com.example.data.local.RecoveryRepository
import com.example.data.local.RelapseRecord
import com.example.data.local.TaperStep
import com.example.data.local.UsageLog
import com.example.domain.CleanMilestone
import com.example.domain.HealthRecoveryStage
import com.example.domain.PersianUtils
import com.example.domain.PinSecurityHelper
import com.example.domain.RecoveryContent
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.max

data class DailyChartPoint(
    val epochDay: Long,
    val label: String,
    val moodScore: Int?,
    val cravingLevel: Int?,
    val usageAmount: Double,
    val taperTarget: Double?
)

data class TriggerStat(
    val trigger: String,
    val count: Int
)

data class PelleNoUiState(
    val isLoaded: Boolean = false,
    val profile: RecoveryProfile = RecoveryProfile(),
    val nowMillis: Long = System.currentTimeMillis(),
    val todayEpochDay: Long = PersianUtils.currentEpochDay(),
    val checkIns: List<DailyCheckIn> = emptyList(),
    val goals: List<RecoveryGoal> = emptyList(),
    val taperSteps: List<TaperStep> = emptyList(),
    val usageLogs: List<UsageLog> = emptyList(),
    val relapseRecords: List<RelapseRecord> = emptyList()
) {
    val elapsedSeconds: Long
        get() = max(0L, (nowMillis - profile.startTimeMillis) / 1000L)

    val elapsedDays: Int
        get() = (elapsedSeconds / 86_400L).toInt()

    val currentJourneyDay: Int
        get() = max(1, (todayEpochDay - PersianUtils.epochDayFromMillis(profile.startTimeMillis)).toInt() + 1)

    val todayCheckIn: DailyCheckIn?
        get() = checkIns.firstOrNull { it.epochDay == todayEpochDay }

    val todayUsageLogs: List<UsageLog>
        get() = usageLogs.filter { it.epochDay == todayEpochDay }

    val todayUsageTotal: Double
        get() = todayUsageLogs.sumOf { it.amount }

    val currentTaperStep: TaperStep?
        get() {
            if (taperSteps.isEmpty()) return null
            val day = currentJourneyDay
            return taperSteps.firstOrNull { day in it.startDay..it.endDay }
                ?: taperSteps.firstOrNull { !it.isCompleted }
                ?: taperSteps.last()
        }

    val currentQuote: String
        get() {
            val quotes = RecoveryContent.motivationalQuotes
            if (quotes.isEmpty()) return ""
            val safeIdx = ((profile.quoteIndex % quotes.size) + quotes.size) % quotes.size
            return quotes[safeIdx]
        }

    val estimatedSavedToman: Long
        get() {
            if (profile.dailyCostToman <= 0L) return 0L
            return if (profile.mode == RecoveryMode.ABSTINENCE) {
                val daysFraction = elapsedSeconds.toDouble() / 86_400.0
                (daysFraction * profile.dailyCostToman).toLong().coerceAtLeast(0L)
            } else {
                // Estimate savings compared to baseline daily usage since start date
                val days = currentJourneyDay.toLong().coerceAtLeast(1L)
                val baselineTotal = days * profile.baselineDailyAmount
                val startDay = PersianUtils.epochDayFromMillis(profile.startTimeMillis)
                val loggedTotal = usageLogs.filter { it.epochDay >= startDay }.sumOf { it.amount }
                val avoidedUnits = max(0.0, baselineTotal - loggedTotal)
                val costPerUnit = if (profile.baselineDailyAmount > 0.0) {
                    profile.dailyCostToman.toDouble() / profile.baselineDailyAmount
                } else 0.0
                (avoidedUnits * costPerUnit).toLong().coerceAtLeast(0L)
            }
        }

    val nextMilestone: CleanMilestone
        get() = RecoveryContent.cleanlinessMilestones.firstOrNull {
            elapsedSeconds < it.daysRequired * 86_400L
        } ?: RecoveryContent.cleanlinessMilestones.last()

    val nextMilestoneProgress: Float
        get() {
            val list = RecoveryContent.cleanlinessMilestones
            val nextIdx = list.indexOfFirst { elapsedSeconds < it.daysRequired * 86_400L }
            if (nextIdx == -1) return 1f
            val targetSec = list[nextIdx].daysRequired * 86_400L
            val prevSec = if (nextIdx == 0) 0L else list[nextIdx - 1].daysRequired * 86_400L
            val span = max(1L, targetSec - prevSec)
            return ((elapsedSeconds - prevSec).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }

    val nextHealthStage: HealthRecoveryStage
        get() {
            val elapsedHours = elapsedSeconds / 3600.0
            return RecoveryContent.healthRecoveryStages.firstOrNull {
                elapsedHours < it.hoursRequired
            } ?: RecoveryContent.healthRecoveryStages.last()
        }

    fun healthStageProgress(stage: HealthRecoveryStage): Float {
        val elapsedHours = elapsedSeconds / 3600.0
        if (stage.hoursRequired <= 0L) return 1f
        return (elapsedHours / stage.hoursRequired.toDouble()).toFloat().coerceIn(0f, 1f)
    }

    fun buildChartSeries(daysCount: Int): List<DailyChartPoint> {
        val checkInMap = checkIns.associateBy { it.epochDay }
        val usageMap = usageLogs.groupBy { it.epochDay }.mapValues { (_, list) -> list.sumOf { it.amount } }
        val startEpochDay = PersianUtils.epochDayFromMillis(profile.startTimeMillis)
        val result = mutableListOf<DailyChartPoint>()
        for (offset in (daysCount - 1) downTo 0) {
            val day = todayEpochDay - offset
            val checkIn = checkInMap[day]
            val journeyDay = (day - startEpochDay).toInt() + 1
            val target = if (profile.mode == RecoveryMode.TAPERING && taperSteps.isNotEmpty() && journeyDay >= 1) {
                taperSteps.firstOrNull { journeyDay in it.startDay..it.endDay }?.maxDailyAmount
                    ?: if (journeyDay > taperSteps.last().endDay) 0.0 else profile.baselineDailyAmount
            } else {
                null
            }
            val jalali = PersianUtils.jalaliFromEpochDay(day)
            val label = if (daysCount <= 7) {
                PersianUtils.toPersianDigits("${jalali.day}")
            } else {
                jalali.formatNumericShort()
            }
            result.add(
                DailyChartPoint(
                    epochDay = day,
                    label = label,
                    moodScore = checkIn?.moodScore,
                    cravingLevel = checkIn?.cravingLevel,
                    usageAmount = usageMap[day] ?: 0.0,
                    taperTarget = target
                )
            )
        }
        return result
    }

    fun topTriggers(daysCount: Int): List<TriggerStat> {
        val fromDay = todayEpochDay - (daysCount - 1)
        val counts = mutableMapOf<String, Int>()
        checkIns.filter { it.epochDay >= fromDay }.forEach { entry ->
            entry.triggersCsv.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .forEach { trigger ->
                    counts[trigger] = (counts[trigger] ?: 0) + 1
                }
        }
        return counts.entries
            .sortedByDescending { it.value }
            .take(5)
            .map { TriggerStat(it.key, it.value) }
    }
}

class PelleNoViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val profileStore = ProfileDataStore(application)
    private val repository = RecoveryRepository(database.recoveryDao(), profileStore)

    private val nowMillisFlow = MutableStateFlow(System.currentTimeMillis())

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private data class LocalBundle(
        val checkIns: List<DailyCheckIn>,
        val goals: List<RecoveryGoal>,
        val taperSteps: List<TaperStep>,
        val usageLogs: List<UsageLog>,
        val relapses: List<RelapseRecord>
    )

    private val localBundleFlow = combine(
        repository.allCheckIns,
        repository.allGoals,
        repository.taperSteps,
        repository.allUsageLogs,
        repository.relapseRecords
    ) { checkIns, goals, steps, logs, relapses ->
        LocalBundle(checkIns, goals, steps, logs, relapses)
    }

    val uiState: StateFlow<PelleNoUiState> = combine(
        repository.profile,
        localBundleFlow,
        nowMillisFlow
    ) { profile, bundle, now ->
        PelleNoUiState(
            isLoaded = true,
            profile = profile,
            nowMillis = now,
            todayEpochDay = PersianUtils.epochDayFromMillis(now),
            checkIns = bundle.checkIns,
            goals = bundle.goals,
            taperSteps = bundle.taperSteps,
            usageLogs = bundle.usageLogs,
            relapseRecords = bundle.relapses
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PelleNoUiState(isLoaded = false)
    )

    init {
        // Keep the live counter ticking smoothly every second while app is active.
        viewModelScope.launch {
            while (true) {
                delay(1_000L)
                nowMillisFlow.value = System.currentTimeMillis()
            }
        }
    }

    fun completeOnboarding(profile: RecoveryProfile) {
        viewModelScope.launch {
            repository.completeOnboarding(profile)
            // Seed two starter supportive goals on fresh start for immediate guidance
            if (uiState.value.goals.isEmpty()) {
                repository.addGoal("نوشیدن ۸ لیوان آب در روز", "سلامتی")
                repository.addGoal("ثبت حال روحی و میزان وسوسه امشب", "روزانه")
            }
            emitMessage("برنامه پله‌پله شما با موفقیت آماده شد.")
        }
    }

    fun nextMotivationalQuote() {
        viewModelScope.launch {
            val next = (uiState.value.profile.quoteIndex + 1) % RecoveryContent.motivationalQuotes.size
            repository.updateQuoteIndex(next)
        }
    }

    fun saveDailyCheckIn(
        epochDay: Long,
        moodScore: Int,
        cravingLevel: Int,
        triggers: Set<String>,
        note: String
    ) {
        viewModelScope.launch {
            repository.upsertCheckIn(
                DailyCheckIn(
                    epochDay = epochDay,
                    moodScore = moodScore.coerceIn(1, 5),
                    cravingLevel = cravingLevel.coerceIn(0, 10),
                    triggersCsv = triggers.joinToString(","),
                    note = note.trim()
                )
            )
            emitMessage("گزارش روزانه با موفقیت ثبت شد.")
        }
    }

    fun deleteCheckIn(epochDay: Long) {
        viewModelScope.launch {
            repository.deleteCheckIn(epochDay)
            emitMessage("گزارش حذف شد.")
        }
    }

    fun addGoal(title: String, category: String) {
        val clean = title.trim()
        if (clean.isEmpty()) {
            emitMessage("لطفاً عنوان هدف را وارد کنید.")
            return
        }
        viewModelScope.launch {
            repository.addGoal(clean, category)
            emitMessage("هدف جدید اضافه شد.")
        }
    }

    fun updateGoal(goal: RecoveryGoal, newTitle: String, newCategory: String) {
        val clean = newTitle.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repository.updateGoal(goal.copy(title = clean, category = newCategory))
            emitMessage("هدف ویرایش شد.")
        }
    }

    fun toggleGoal(goal: RecoveryGoal) {
        viewModelScope.launch {
            repository.toggleGoalCompleted(goal)
            if (!goal.isCompleted) {
                emitMessage("آفرین! یک هدف دیگر با موفقیت انجام شد.")
            }
        }
    }

    fun deleteGoal(goal: RecoveryGoal) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
            emitMessage("هدف حذف شد.")
        }
    }

    fun toggleTaperStep(step: TaperStep) {
        viewModelScope.launch {
            repository.updateTaperStep(step.copy(isCompleted = !step.isCompleted))
            if (!step.isCompleted) {
                emitMessage("تبریک! این پله با موفقیت پشت سر گذاشته شد.")
            }
        }
    }

    fun saveTaperStep(step: TaperStep) {
        viewModelScope.launch {
            repository.updateTaperStep(step)
            emitMessage("پله کاهش تدریجی به‌روزرسانی شد.")
        }
    }

    fun addCustomTaperStep(title: String, startDay: Int, endDay: Int, maxDailyAmount: Double, note: String) {
        viewModelScope.launch {
            val nextNum = (uiState.value.taperSteps.maxOfOrNull { it.stepNumber } ?: 0) + 1
            repository.addTaperStep(
                TaperStep(
                    stepNumber = nextNum,
                    title = title.trim().ifEmpty { "پله ${PersianUtils.toPersianDigits(nextNum)}" },
                    startDay = max(1, startDay),
                    endDay = max(startDay, endDay),
                    maxDailyAmount = max(0.0, maxDailyAmount),
                    note = note.trim()
                )
            )
            emitMessage("پله جدید اضافه شد.")
        }
    }

    fun deleteTaperStep(step: TaperStep) {
        viewModelScope.launch {
            repository.deleteTaperStep(step)
            emitMessage("پله حذف شد.")
        }
    }

    fun regenerateTaperPlan(baselineAmount: Double, weeks: Int, unitLabel: String) {
        viewModelScope.launch {
            repository.regenerateTaperPlan(baselineAmount, weeks, unitLabel)
            emitMessage("برنامه کاهش تدریجی دوباره ساخته شد.")
        }
    }

    fun logUsage(amount: Double, note: String) {
        if (amount <= 0.0) {
            emitMessage("مقدار مصرف باید بیشتر از صفر باشد.")
            return
        }
        viewModelScope.launch {
            val currentDay = PersianUtils.currentEpochDay()
            repository.logUsage(currentDay, amount, note)
            emitMessage("مصرف امروز ثبت شد.")
        }
    }

    fun deleteUsageLog(log: UsageLog) {
        viewModelScope.launch {
            repository.deleteUsageLog(log)
            emitMessage("مورد ثبت‌شده حذف شد.")
        }
    }

    fun updateProfile(updated: RecoveryProfile, rebuildTaperIfNeeded: Boolean = false) {
        viewModelScope.launch {
            repository.saveProfile(updated)
            if (rebuildTaperIfNeeded && updated.mode == RecoveryMode.TAPERING) {
                repository.regenerateTaperPlan(
                    baselineDailyAmount = updated.baselineDailyAmount,
                    weeks = updated.taperWeeks,
                    unitLabel = updated.unitLabel
                )
            }
            emitMessage("تنظیمات با موفقیت ذخیره شد.")
        }
    }

    fun recordRelapse(trigger: String, note: String) {
        viewModelScope.launch {
            val current = uiState.value
            repository.recordRelapse(
                previousStreakSeconds = current.elapsedSeconds,
                currentBestSeconds = current.profile.bestStreakSeconds,
                trigger = trigger,
                note = note
            )
            nowMillisFlow.value = System.currentTimeMillis()
            emitMessage("لغزش پایان مسیر نیست؛ شمارنده دوباره با حفظ رکورد قبلی شروع شد.")
        }
    }

    fun wipeAllData() {
        viewModelScope.launch {
            repository.wipeAllData()
            _isUnlocked.value = false
            emitMessage("تمامی اطلاعات محلی با موفقیت پاک شد.")
        }
    }

    fun enableOrUpdatePin(pin: String, biometricEnabled: Boolean) {
        val normalized = PersianUtils.toLatinDigits(pin).trim()
        if (normalized.length != 4 || !normalized.all { it.isDigit() }) {
            emitMessage("رمز عبور باید دقیقاً ۴ رقم باشد.")
            return
        }
        viewModelScope.launch {
            val salt = PinSecurityHelper.generateSalt()
            val hash = PinSecurityHelper.hashPin(normalized, salt)
            repository.updateAppLock(
                enabled = true,
                biometricEnabled = biometricEnabled,
                pinHash = hash,
                pinSalt = salt
            )
            _isUnlocked.value = true
            emitMessage("قفل برنامه با موفقیت فعال شد.")
        }
    }

    fun disableAppLock(currentPin: String): Boolean {
        val profile = uiState.value.profile
        if (!PinSecurityHelper.verifyPin(currentPin, profile.pinSalt, profile.pinHash)) {
            return false
        }
        viewModelScope.launch {
            repository.updateAppLock(
                enabled = false,
                biometricEnabled = false,
                pinHash = "",
                pinSalt = ""
            )
            _isUnlocked.value = false
            emitMessage("قفل برنامه غیرفعال شد.")
        }
        return true
    }

    fun setBiometricEnabled(enabled: Boolean) {
        val profile = uiState.value.profile
        if (!profile.appLockEnabled || profile.pinHash.isEmpty()) return
        viewModelScope.launch {
            repository.updateAppLock(
                enabled = true,
                biometricEnabled = enabled,
                pinHash = profile.pinHash,
                pinSalt = profile.pinSalt
            )
            emitMessage(if (enabled) "ورود با اثر انگشت فعال شد." else "ورود با اثر انگشت غیرفعال شد.")
        }
    }

    fun verifyPinAndUnlock(candidatePin: String): Boolean {
        val profile = uiState.value.profile
        val ok = PinSecurityHelper.verifyPin(candidatePin, profile.pinSalt, profile.pinHash)
        if (ok) {
            _isUnlocked.value = true
        }
        return ok
    }

    fun unlockWithBiometric() {
        _isUnlocked.value = true
    }

    fun lockAppIfEnabled() {
        val profile = uiState.value.profile
        if (profile.appLockEnabled && profile.pinHash.isNotEmpty()) {
            _isUnlocked.value = false
        }
    }

    fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }
}
