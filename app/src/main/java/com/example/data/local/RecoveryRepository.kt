package com.example.data.local

import kotlinx.coroutines.flow.Flow
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.round

class RecoveryRepository(
    private val dao: RecoveryDao,
    private val profileStore: ProfileDataStore
) {
    val profile: Flow<RecoveryProfile> = profileStore.profileFlow
    val allCheckIns: Flow<List<DailyCheckIn>> = dao.observeAllCheckIns()
    val allGoals: Flow<List<RecoveryGoal>> = dao.observeAllGoals()
    val taperSteps: Flow<List<TaperStep>> = dao.observeTaperSteps()
    val allUsageLogs: Flow<List<UsageLog>> = dao.observeAllUsageLogs()
    val relapseRecords: Flow<List<RelapseRecord>> = dao.observeRelapseRecords()

    suspend fun completeOnboarding(profile: RecoveryProfile) {
        profileStore.saveProfile(profile.copy(onboardingCompleted = true))
        if (profile.mode == RecoveryMode.TAPERING) {
            regenerateTaperPlan(
                baselineDailyAmount = profile.baselineDailyAmount,
                weeks = profile.taperWeeks,
                unitLabel = profile.unitLabel
            )
        }
    }

    suspend fun saveProfile(profile: RecoveryProfile) {
        profileStore.saveProfile(profile)
    }

    suspend fun updateQuoteIndex(nextIndex: Int) {
        profileStore.updateQuoteIndex(nextIndex)
    }

    suspend fun updateBestStreakIfGreater(streakSeconds: Long) {
        profileStore.updateBestStreakIfGreater(streakSeconds)
    }

    suspend fun updateAppLock(
        enabled: Boolean,
        biometricEnabled: Boolean,
        pinHash: String,
        pinSalt: String
    ) {
        profileStore.updateAppLock(enabled, biometricEnabled, pinHash, pinSalt)
    }

    suspend fun upsertCheckIn(checkIn: DailyCheckIn) {
        dao.upsertCheckIn(checkIn)
    }

    suspend fun deleteCheckIn(epochDay: Long) {
        dao.deleteCheckIn(epochDay)
    }

    suspend fun addGoal(title: String, category: String, targetEpochDay: Long? = null) {
        dao.insertGoal(
            RecoveryGoal(
                title = title.trim(),
                category = category,
                targetEpochDay = targetEpochDay
            )
        )
    }

    suspend fun toggleGoalCompleted(goal: RecoveryGoal) {
        dao.updateGoal(goal.copy(isCompleted = !goal.isCompleted))
    }

    suspend fun updateGoal(goal: RecoveryGoal) {
        dao.updateGoal(goal)
    }

    suspend fun deleteGoal(goal: RecoveryGoal) {
        dao.deleteGoal(goal)
    }

    suspend fun addTaperStep(step: TaperStep) {
        dao.insertTaperStep(step)
    }

    suspend fun updateTaperStep(step: TaperStep) {
        dao.updateTaperStep(step)
    }

    suspend fun deleteTaperStep(step: TaperStep) {
        dao.deleteTaperStep(step)
    }

    suspend fun regenerateTaperPlan(
        baselineDailyAmount: Double,
        weeks: Int,
        unitLabel: String
    ) {
        val safeWeeks = weeks.coerceIn(2, 16)
        val safeBaseline = max(0.5, baselineDailyAmount)
        val stepsCount = safeWeeks.coerceIn(4, 12)
        val totalDays = safeWeeks * 7
        val daysPerStep = max(1, ceil(totalDays.toDouble() / stepsCount).toInt())

        val generated = mutableListOf<TaperStep>()
        var currentStart = 1
        for (i in 1..stepsCount) {
            val endDay = if (i == stepsCount) totalDays else minOf(totalDays, currentStart + daysPerStep - 1)
            val progress = i.toDouble() / stepsCount.toDouble()
            val rawTarget = safeBaseline * (1.0 - progress)
            // Keep final step at 0.0 for full freedom
            val rounded = if (i == stepsCount) 0.0 else max(0.25, round(rawTarget * 4.0) / 4.0)
            val title = when {
                i == stepsCount -> "پله آخر: رهایی کامل"
                i == 1 -> "پله ۱: تثبیت و کاهش اولیه"
                else -> "پله $i: کاهش آرام"
            }
            val note = when {
                i == stepsCount -> "رسیدن به صفر $unitLabel در روز و ورود به دوران پاکی کامل."
                i == 1 -> "رعایت دقیق سقف مجاز و ثبت هر نوبت برای شناخت عادت‌های مصرف."
                else -> "با نوشیدن آب کافی، پیاده‌روی و تمرین تنفس در لحظه وسوسه این پله را پشت سر بگذارید."
            }
            generated.add(
                TaperStep(
                    stepNumber = i,
                    title = title,
                    startDay = currentStart,
                    endDay = endDay,
                    maxDailyAmount = rounded,
                    note = note,
                    isCompleted = false
                )
            )
            currentStart = endDay + 1
            if (currentStart > totalDays) break
        }

        dao.clearTaperSteps()
        dao.insertTaperSteps(generated)
    }

    suspend fun logUsage(epochDay: Long, amount: Double, note: String) {
        dao.insertUsageLog(
            UsageLog(
                epochDay = epochDay,
                amount = amount,
                note = note.trim()
            )
        )
    }

    suspend fun deleteUsageLog(log: UsageLog) {
        dao.deleteUsageLog(log)
    }

    suspend fun recordRelapse(
        previousStreakSeconds: Long,
        currentBestSeconds: Long,
        trigger: String,
        note: String
    ) {
        val now = System.currentTimeMillis()
        dao.insertRelapseRecord(
            RelapseRecord(
                occurredAtMillis = now,
                previousStreakSeconds = max(0L, previousStreakSeconds),
                trigger = trigger,
                note = note.trim()
            )
        )
        val best = max(currentBestSeconds, previousStreakSeconds)
        profileStore.updateStartTimeAndBestStreak(now, best)
    }

    suspend fun wipeAllData() {
        dao.clearCheckIns()
        dao.clearGoals()
        dao.clearTaperSteps()
        dao.clearUsageLogs()
        dao.clearRelapseRecords()
        profileStore.clearAll()
    }
}
