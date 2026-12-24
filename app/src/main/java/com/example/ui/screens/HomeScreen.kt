package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Stairs
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.RecoveryMode
import com.example.domain.PersianUtils
import com.example.ui.PelleNoUiState
import com.example.ui.components.MetricCard
import com.example.ui.components.MotivationBannerCard
import com.example.ui.components.ProgressRing
import com.example.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: PelleNoUiState,
    onOpenSos: () -> Unit,
    onRefreshQuote: () -> Unit,
    onSaveCheckIn: (epochDay: Long, mood: Int, craving: Int, triggers: Set<String>, note: String) -> Unit,
    onLogUsage: (amount: Double, note: String) -> Unit,
    onNavigateToSteps: () -> Unit,
    onNavigateToInsights: () -> Unit
) {
    var showCheckInSheet by remember { mutableStateOf(false) }
    var showLogUsageSheet by remember { mutableStateOf(false) }

    val jalaliToday = PersianUtils.jalaliFromEpochDay(state.todayEpochDay)
    val activeGoals = state.goals.count { !it.isCompleted }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Greeting Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${PersianUtils.greetingForHour()}، حیات پاک",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${jalaliToday.formatFull()} • ${state.profile.substanceName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = if (state.profile.mode == RecoveryMode.ABSTINENCE) "پاکی کامل" else "کاهش تدریجی",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Primary Hero Progress Card (mode-aware)
            item {
                if (state.profile.mode == RecoveryMode.ABSTINENCE) {
                    AbstinenceHeroCard(
                        state = state,
                        onOpenMilestones = onNavigateToSteps
                    )
                } else {
                    TaperingHeroCard(
                        state = state,
                        onLogUsageClick = { showLogUsageSheet = true },
                        onOpenSteps = onNavigateToSteps
                    )
                }
            }

            // Prominent SOS Button
            item {
                Button(
                    onClick = onOpenSos,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("home_sos_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "وسوسه دارم؟ کمک فوری و تمرین تنفس",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Motivation Banner with Watercolor Art
            item {
                MotivationBannerCard(
                    quote = state.currentQuote,
                    mainWhy = state.profile.mainWhy,
                    onRefreshQuote = onRefreshQuote
                )
            }

            // Financial Savings + Health Recovery Summary Row
            item {
                val nextHealth = state.nextHealthStage
                val healthPct = (state.healthStageProgress(nextHealth) * 100).toInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        icon = Icons.Rounded.Savings,
                        label = "صرفه‌جویی تخمینی",
                        value = PersianUtils.formatToman(state.estimatedSavedToman),
                        subtitle = if (state.profile.dailyCostToman > 0) "بر اساس هزینه روزانه شما" else "در تنظیمات مبلغ را وارد کنید",
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToInsights
                    )
                    MetricCard(
                        icon = Icons.Rounded.FavoriteBorder,
                        label = "بهبود جسمی بعدی",
                        value = "${PersianUtils.toPersianDigits(healthPct)}٪",
                        subtitle = nextHealth.title,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToSteps
                    )
                }
            }

            // Today's Check-In Card
            item {
                val todayEntry = state.todayCheckIn
                Card(
                    onClick = { showCheckInSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_checkin_card"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (todayEntry != null) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (todayEntry != null) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.secondaryContainer
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (todayEntry != null) Icons.Rounded.CheckCircle else Icons.Rounded.Mood,
                                contentDescription = null,
                                tint = if (todayEntry != null) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (todayEntry != null) "گزارش امروز ثبت شد" else "حال روحی و وسوسه امروز را ثبت کنید",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (todayEntry != null) {
                                    "حال: ${PersianUtils.moodLabel(todayEntry.moodScore)} • شدت وسوسه: ${PersianUtils.toPersianDigits(todayEntry.cravingLevel)} از ۱۰"
                                } else {
                                    "با ثبت روزانه، نمودار پیشرفت و محرک‌های شما دقیق‌تر می‌شود."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Quick Personal Goals Snapshot
            item {
                SectionHeader(
                    title = "اهداف پیش رو",
                    subtitle = "${PersianUtils.toPersianDigits(activeGoals)} هدف فعال در مسیر شما",
                    trailing = {
                        TextButton(onClick = onNavigateToSteps) {
                            Text("مشاهده همه")
                        }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                val previewGoals = state.goals.filter { !it.isCompleted }.take(2)
                if (previewGoals.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TrackChanges,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "هدف جدیدی برای امروز یا این هفته اضافه کنید تا انگیزه بیشتری بگیرید.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        previewGoals.forEach { goal ->
                            Surface(
                                onClick = onNavigateToSteps,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Spa,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = goal.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = goal.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showCheckInSheet) {
        DailyCheckInSheet(
            epochDay = state.todayEpochDay,
            existing = state.todayCheckIn,
            onDismiss = { showCheckInSheet = false },
            onSave = { mood, craving, triggers, note ->
                onSaveCheckIn(state.todayEpochDay, mood, craving, triggers, note)
                showCheckInSheet = false
            }
        )
    }

    if (showLogUsageSheet) {
        LogUsageSheet(
            unitLabel = state.profile.unitLabel,
            dailyLimit = state.currentTaperStep?.maxDailyAmount,
            alreadyLogged = state.todayUsageTotal,
            onDismiss = { showLogUsageSheet = false },
            onSave = { amount, note ->
                onLogUsage(amount, note)
                showLogUsageSheet = false
            }
        )
    }
}

@Composable
private fun AbstinenceHeroCard(
    state: PelleNoUiState,
    onOpenMilestones: () -> Unit
) {
    val parts = PersianUtils.splitDuration(state.elapsedSeconds)
    val nextMilestone = state.nextMilestone
    val progress = state.nextMilestoneProgress

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProgressRing(
                progress = progress,
                size = 188.dp,
                strokeWidth = 13.dp
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = PersianUtils.toPersianDigits(parts.days),
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "روز پاکی",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TimeMiniBox(value = PersianUtils.toPersianDigits(parts.hours), label = "ساعت")
                TimeMiniBox(value = PersianUtils.toPersianDigits(parts.minutes), label = "دقیقه")
                TimeMiniBox(value = PersianUtils.toPersianDigits(parts.seconds), label = "ثانیه")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                onClick = onOpenMilestones,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "نشان بعدی: ${nextMilestone.title}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${PersianUtils.toPersianDigits((progress * 100).toInt())}٪",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeMiniBox(value: String, label: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.width(86.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TaperingHeroCard(
    state: PelleNoUiState,
    onLogUsageClick: () -> Unit,
    onOpenSteps: () -> Unit
) {
    val currentStep = state.currentTaperStep
    val targetLimit = currentStep?.maxDailyAmount ?: state.profile.baselineDailyAmount
    val loggedToday = state.todayUsageTotal
    val ratio = if (targetLimit > 0.0) {
        (loggedToday / targetLimit).toFloat().coerceIn(0f, 1f)
    } else {
        if (loggedToday > 0.0) 1f else 0f
    }
    val isOver = loggedToday > targetLimit + 0.001

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Stairs,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = currentStep?.title?.let { PersianUtils.toPersianDigits(it) } ?: "مسیر کاهش تدریجی",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "روز ${PersianUtils.toPersianDigits(state.currentJourneyDay)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            ProgressRing(
                progress = ratio,
                size = 172.dp,
                strokeWidth = 13.dp,
                indicatorColor = if (isOver) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${PersianUtils.formatAmount(loggedToday)} از ${PersianUtils.formatAmount(targetLimit)}",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isOver) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${state.profile.unitLabel} امروز",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = when {
                    isOver -> "امروز کمی از سقف مجاز عبور کردید؛ نگران نباشید، برای ادامه روز مراقبت بیشتری داشته باشید."
                    targetLimit == 0.0 && loggedToday == 0.0 -> "عالی است! امروز بدون مصرف و در مسیر رهایی کامل هستید."
                    else -> "در محدوده مجاز پله امروز قرار دارید؛ همین آرامش را ادامه دهید."
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (isOver) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onLogUsageClick,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("log_usage_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ثبت مصرف")
                }
                TextButton(
                    onClick = onOpenSteps,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("مشاهده پله‌ها")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogUsageSheet(
    unitLabel: String,
    dailyLimit: Double?,
    alreadyLogged: Double,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf("1") }
    var noteText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "ثبت مصرف امروز",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (dailyLimit != null) {
                Text(
                    text = "سقف پله امروز: ${PersianUtils.formatAmount(dailyLimit)} $unitLabel • ثبت‌شده تا الان: ${PersianUtils.formatAmount(alreadyLogged)} $unitLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("مقدار ($unitLabel)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("usage_amount_input")
            )
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("یادداشت کوتاه (اختیاری)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val value = PersianUtils.toLatinDigits(amountText)
                        .replace(',', '.')
                        .toDoubleOrNull() ?: 0.0
                    if (value > 0.0) {
                        onSave(value, noteText)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_usage_button")
            ) {
                Text("ثبت در گزارش")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
