package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.recoveryDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pelleno_profile_prefs"
)

enum class RecoveryMode(val labelFa: String, val subtitleFa: String) {
    ABSTINENCE(
        labelFa = "ترک ناگهانی (پاکی کامل)",
        subtitleFa = "شروع از همین لحظه با شمارنده زنده پاکی"
    ),
    TAPERING(
        labelFa = "کاهش تدریجی پله‌پله",
        subtitleFa = "کاهش ایمن و مرحله‌به‌مرحله با سقف روزانه"
    )
}

enum class SubstanceCategory(val labelFa: String) {
    OPIOIDS("مواد مخدر"),
    PSYCHEDELICS("روانگردان و محرک"),
    CUSTOM("ماده یا عادت دیگر")
}

data class RecoveryProfile(
    val onboardingCompleted: Boolean = false,
    val substanceName: String = "ماده هدف",
    val category: SubstanceCategory = SubstanceCategory.OPIOIDS,
    val mode: RecoveryMode = RecoveryMode.ABSTINENCE,
    val startTimeMillis: Long = System.currentTimeMillis(),
    val bestStreakSeconds: Long = 0L,
    val baselineDailyAmount: Double = 4.0,
    val unitLabel: String = "واحد",
    val dailyCostToman: Long = 150_000L,
    val taperWeeks: Int = 8,
    val mainWhy: String = "",
    val supportName: String = "",
    val supportPhone: String = "",
    val quoteIndex: Int = 0,
    val appLockEnabled: Boolean = false,
    val biometricEnabled: Boolean = false,
    val pinHash: String = "",
    val pinSalt: String = ""
)

class ProfileDataStore(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SUBSTANCE_NAME = stringPreferencesKey("substance_name")
        val CATEGORY = stringPreferencesKey("category")
        val MODE = stringPreferencesKey("mode")
        val START_TIME_MILLIS = longPreferencesKey("start_time_millis")
        val BEST_STREAK_SECONDS = longPreferencesKey("best_streak_seconds")
        val BASELINE_DAILY_AMOUNT = doublePreferencesKey("baseline_daily_amount")
        val UNIT_LABEL = stringPreferencesKey("unit_label")
        val DAILY_COST_TOMAN = longPreferencesKey("daily_cost_toman")
        val TAPER_WEEKS = intPreferencesKey("taper_weeks")
        val MAIN_WHY = stringPreferencesKey("main_why")
        val SUPPORT_NAME = stringPreferencesKey("support_name")
        val SUPPORT_PHONE = stringPreferencesKey("support_phone")
        val QUOTE_INDEX = intPreferencesKey("quote_index")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
    }

    val profileFlow: Flow<RecoveryProfile> = context.recoveryDataStore.data.map { prefs ->
        val categoryName = prefs[Keys.CATEGORY] ?: SubstanceCategory.OPIOIDS.name
        val modeName = prefs[Keys.MODE] ?: RecoveryMode.ABSTINENCE.name
        RecoveryProfile(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            substanceName = prefs[Keys.SUBSTANCE_NAME] ?: "ماده هدف",
            category = runCatching { SubstanceCategory.valueOf(categoryName) }
                .getOrDefault(SubstanceCategory.OPIOIDS),
            mode = runCatching { RecoveryMode.valueOf(modeName) }
                .getOrDefault(RecoveryMode.ABSTINENCE),
            startTimeMillis = prefs[Keys.START_TIME_MILLIS] ?: System.currentTimeMillis(),
            bestStreakSeconds = prefs[Keys.BEST_STREAK_SECONDS] ?: 0L,
            baselineDailyAmount = prefs[Keys.BASELINE_DAILY_AMOUNT] ?: 4.0,
            unitLabel = prefs[Keys.UNIT_LABEL] ?: "نوبت",
            dailyCostToman = prefs[Keys.DAILY_COST_TOMAN] ?: 150_000L,
            taperWeeks = prefs[Keys.TAPER_WEEKS] ?: 8,
            mainWhy = prefs[Keys.MAIN_WHY] ?: "",
            supportName = prefs[Keys.SUPPORT_NAME] ?: "",
            supportPhone = prefs[Keys.SUPPORT_PHONE] ?: "",
            quoteIndex = prefs[Keys.QUOTE_INDEX] ?: 0,
            appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            pinHash = prefs[Keys.PIN_HASH] ?: "",
            pinSalt = prefs[Keys.PIN_SALT] ?: ""
        )
    }

    suspend fun saveProfile(profile: RecoveryProfile) {
        context.recoveryDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = profile.onboardingCompleted
            prefs[Keys.SUBSTANCE_NAME] = profile.substanceName
            prefs[Keys.CATEGORY] = profile.category.name
            prefs[Keys.MODE] = profile.mode.name
            prefs[Keys.START_TIME_MILLIS] = profile.startTimeMillis
            prefs[Keys.BEST_STREAK_SECONDS] = profile.bestStreakSeconds
            prefs[Keys.BASELINE_DAILY_AMOUNT] = profile.baselineDailyAmount
            prefs[Keys.UNIT_LABEL] = profile.unitLabel
            prefs[Keys.DAILY_COST_TOMAN] = profile.dailyCostToman
            prefs[Keys.TAPER_WEEKS] = profile.taperWeeks
            prefs[Keys.MAIN_WHY] = profile.mainWhy
            prefs[Keys.SUPPORT_NAME] = profile.supportName
            prefs[Keys.SUPPORT_PHONE] = profile.supportPhone
            prefs[Keys.QUOTE_INDEX] = profile.quoteIndex
            prefs[Keys.APP_LOCK_ENABLED] = profile.appLockEnabled
            prefs[Keys.BIOMETRIC_ENABLED] = profile.biometricEnabled
            prefs[Keys.PIN_HASH] = profile.pinHash
            prefs[Keys.PIN_SALT] = profile.pinSalt
        }
    }

    suspend fun updateAppLock(
        enabled: Boolean,
        biometricEnabled: Boolean,
        pinHash: String,
        pinSalt: String
    ) {
        context.recoveryDataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_ENABLED] = enabled
            prefs[Keys.BIOMETRIC_ENABLED] = biometricEnabled
            prefs[Keys.PIN_HASH] = pinHash
            prefs[Keys.PIN_SALT] = pinSalt
        }
    }

    suspend fun updateQuoteIndex(nextIndex: Int) {
        context.recoveryDataStore.edit { prefs ->
            prefs[Keys.QUOTE_INDEX] = nextIndex
        }
    }

    suspend fun updateStartTimeAndBestStreak(newStartMillis: Long, bestStreakSeconds: Long) {
        context.recoveryDataStore.edit { prefs ->
            prefs[Keys.START_TIME_MILLIS] = newStartMillis
            prefs[Keys.BEST_STREAK_SECONDS] = bestStreakSeconds
        }
    }

    suspend fun updateBestStreakIfGreater(streakSeconds: Long) {
        context.recoveryDataStore.edit { prefs ->
            val current = prefs[Keys.BEST_STREAK_SECONDS] ?: 0L
            if (streakSeconds > current) {
                prefs[Keys.BEST_STREAK_SECONDS] = streakSeconds
            }
        }
    }

    suspend fun clearAll() {
        context.recoveryDataStore.edit { it.clear() }
    }
}
