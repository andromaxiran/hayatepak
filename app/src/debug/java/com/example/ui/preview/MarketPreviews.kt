package com.example.ui.preview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.data.local.DailyCheckIn
import com.example.data.local.RecoveryGoal
import com.example.data.local.RecoveryMode
import com.example.data.local.RecoveryProfile
import com.example.data.local.SubstanceCategory
import com.example.domain.PersianUtils
import com.example.ui.PelleNoUiState
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.SosScreen
import com.example.ui.screens.StepsGoalsScreen
import com.example.ui.theme.PelleNoTheme

private fun sampleMarketState(): PelleNoUiState {
    val now = System.currentTimeMillis()
    val today = PersianUtils.epochDayFromMillis(now)
    val startMillis = now - (24L * 86_400L + 16L * 3_600L + 34L * 60L) * 1000L

    val profile = RecoveryProfile(
        onboardingCompleted = true,
        substanceName = "مواد مخدر و روانگردان",
        category = SubstanceCategory.OPIOIDS,
        mode = RecoveryMode.ABSTINENCE,
        startTimeMillis = startMillis,
        bestStreakSeconds = 24L * 86_400L,
        baselineDailyAmount = 3.0,
        unitLabel = "نوبت",
        dailyCostToman = 200_000L,
        taperWeeks = 8,
        mainWhy = "بازگشت به سلامت، آرامش خانواده و ساختن آینده‌ای آزاد",
        supportName = "پشتیبان من",
        supportPhone = "09358988693",
        quoteIndex = 0
    )

    val checkIns = listOf(
        DailyCheckIn(today, 5, 2, "استرس و فشار", "امروز حال بسیار خوبی داشتم و ۲۰ دقیقه پیاده‌روی کردم."),
        DailyCheckIn(today - 1, 4, 3, "خستگی جسمی,بی‌حوصلگی", "با تمرین تنفس وسوسه عصر را راحت گذراندم."),
        DailyCheckIn(today - 2, 4, 4, "استرس و فشار", "گفت‌وگو با حامی باعث آرامش ذهنم شد."),
        DailyCheckIn(today - 3, 3, 6, "تنهایی,استرس و فشار", "کمی سخت بود اما از موج ۱۵ دقیقه‌ای عبور کردم."),
        DailyCheckIn(today - 4, 3, 5, "بی‌خوابی", "خوابم کمی دیر تنظیم شد ولی پایبند ماندم."),
        DailyCheckIn(today - 5, 4, 3, "بی‌حوصلگی", "نوشیدن آب خنک و موسیقی آرام کمک زیادی کرد."),
        DailyCheckIn(today - 6, 2, 7, "تنهایی,خستگی جسمی", "روز شروعی سخت بود، امروز به خودم افتخار می‌کنم.")
    )

    val goals = listOf(
        RecoveryGoal(1, "۳۰ دقیقه پیاده‌روی آرام روزانه", "سلامتی", isCompleted = true),
        RecoveryGoal(2, "نوشیدن ۸ لیوان آب در روز", "سلامتی", isCompleted = false),
        RecoveryGoal(3, "ثبت حال روحی و میزان وسوسه شبانه", "روزانه", isCompleted = true),
        RecoveryGoal(4, "پس‌انداز هزینه یک ماهه برای هدف جدید", "مالی", isCompleted = false),
        RecoveryGoal(5, "خواب منظم پیش از ساعت ۱۲ شب", "ذهنی", isCompleted = false)
    )

    return PelleNoUiState(
        isLoaded = true,
        profile = profile,
        nowMillis = now,
        todayEpochDay = today,
        checkIns = checkIns,
        goals = goals
    )
}

@Preview(name = "01_home", widthDp = 412, heightDp = 892, showBackground = true)
@Composable
fun MarketPreviewHome() {
    PelleNoTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            HomeScreen(
                state = sampleMarketState(),
                onOpenSos = {},
                onRefreshQuote = {},
                onSaveCheckIn = { _, _, _, _, _ -> },
                onLogUsage = { _, _ -> },
                onNavigateToSteps = {},
                onNavigateToInsights = {}
            )
        }
    }
}

@Preview(name = "02_sos", widthDp = 412, heightDp = 892, showBackground = true)
@Composable
fun MarketPreviewSos() {
    PelleNoTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            SosScreen(
                state = sampleMarketState(),
                onClose = {}
            )
        }
    }
}

@Preview(name = "03_insights", widthDp = 412, heightDp = 892, showBackground = true)
@Composable
fun MarketPreviewInsights() {
    PelleNoTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            InsightsScreen(
                state = sampleMarketState(),
                onSaveCheckIn = { _, _, _, _, _ -> },
                onDeleteCheckIn = {},
                onDeleteUsageLog = {}
            )
        }
    }
}

@Preview(name = "04_milestones", widthDp = 412, heightDp = 892, showBackground = true)
@Composable
fun MarketPreviewSteps() {
    PelleNoTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            StepsGoalsScreen(
                state = sampleMarketState(),
                onAddGoal = { _, _ -> },
                onUpdateGoal = { _, _, _ -> },
                onToggleGoal = {},
                onDeleteGoal = {},
                onToggleTaperStep = {},
                onAddTaperStep = { _, _, _, _, _ -> },
                onSaveTaperStep = {},
                onDeleteTaperStep = {},
                onRegenerateTaperPlan = {}
            )
        }
    }
}
