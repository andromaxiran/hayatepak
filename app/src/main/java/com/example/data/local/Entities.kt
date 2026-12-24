package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Daily mood, craving intensity, triggers, and reflection journal.
 * Keyed by local epochDay so each day has at most one check-in record.
 */
@Entity(tableName = "daily_check_ins")
data class DailyCheckIn(
    @PrimaryKey val epochDay: Long,
    val moodScore: Int,         // 1 (بسیار بد) .. 5 (عالی)
    val cravingLevel: Int,      // 0 (بدون وسوسه) .. 10 (بسیار شدید)
    val triggersCsv: String,    // Comma-separated Persian trigger labels
    val note: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

/**
 * Personal recovery goal created by the user.
 */
@Entity(tableName = "recovery_goals")
data class RecoveryGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,       // سلامتی / مالی / روابط / ذهنی / روزانه
    val targetEpochDay: Long? = null,
    val isCompleted: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

/**
 * Step-by-step tapering milestone for gradual reduction mode.
 */
@Entity(tableName = "taper_steps")
data class TaperStep(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val stepNumber: Int,
    val title: String,
    val startDay: Int,          // Day offset from start (1-based)
    val endDay: Int,            // Inclusive day offset
    val maxDailyAmount: Double,
    val note: String = "",
    val isCompleted: Boolean = false
)

/**
 * Individual consumption log used primarily in gradual tapering mode.
 */
@Entity(tableName = "usage_logs")
data class UsageLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val amount: Double,
    val note: String = "",
    val loggedAtMillis: Long = System.currentTimeMillis()
)

/**
 * Historical relapse record so resetting the streak preserves effort and insights.
 */
@Entity(tableName = "relapse_records")
data class RelapseRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val occurredAtMillis: Long,
    val previousStreakSeconds: Long,
    val trigger: String,
    val note: String = ""
)
