package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecoveryDao {

    // Daily check-ins
    @Query("SELECT * FROM daily_check_ins ORDER BY epochDay DESC")
    fun observeAllCheckIns(): Flow<List<DailyCheckIn>>

    @Query("SELECT * FROM daily_check_ins WHERE epochDay >= :fromEpochDay ORDER BY epochDay ASC")
    fun observeCheckInsSince(fromEpochDay: Long): Flow<List<DailyCheckIn>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCheckIn(checkIn: DailyCheckIn)

    @Query("DELETE FROM daily_check_ins WHERE epochDay = :epochDay")
    suspend fun deleteCheckIn(epochDay: Long)

    // Personal goals
    @Query("SELECT * FROM recovery_goals ORDER BY isCompleted ASC, createdAtMillis DESC")
    fun observeAllGoals(): Flow<List<RecoveryGoal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: RecoveryGoal): Long

    @Update
    suspend fun updateGoal(goal: RecoveryGoal)

    @Delete
    suspend fun deleteGoal(goal: RecoveryGoal)

    // Taper steps
    @Query("SELECT * FROM taper_steps ORDER BY stepNumber ASC")
    fun observeTaperSteps(): Flow<List<TaperStep>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaperStep(step: TaperStep): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaperSteps(steps: List<TaperStep>)

    @Update
    suspend fun updateTaperStep(step: TaperStep)

    @Delete
    suspend fun deleteTaperStep(step: TaperStep)

    @Query("DELETE FROM taper_steps")
    suspend fun clearTaperSteps()

    // Usage logs
    @Query("SELECT * FROM usage_logs ORDER BY loggedAtMillis DESC")
    fun observeAllUsageLogs(): Flow<List<UsageLog>>

    @Query("SELECT * FROM usage_logs WHERE epochDay >= :fromEpochDay ORDER BY loggedAtMillis ASC")
    fun observeUsageLogsSince(fromEpochDay: Long): Flow<List<UsageLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsageLog(log: UsageLog): Long

    @Delete
    suspend fun deleteUsageLog(log: UsageLog)

    // Relapse records
    @Query("SELECT * FROM relapse_records ORDER BY occurredAtMillis DESC")
    fun observeRelapseRecords(): Flow<List<RelapseRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRelapseRecord(record: RelapseRecord): Long

    // Wipe all local tables
    @Query("DELETE FROM daily_check_ins")
    suspend fun clearCheckIns()

    @Query("DELETE FROM recovery_goals")
    suspend fun clearGoals()

    @Query("DELETE FROM usage_logs")
    suspend fun clearUsageLogs()

    @Query("DELETE FROM relapse_records")
    suspend fun clearRelapseRecords()
}
