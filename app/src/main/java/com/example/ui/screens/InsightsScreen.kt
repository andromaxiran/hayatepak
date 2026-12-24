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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DailyCheckIn
import com.example.data.local.RecoveryMode
import com.example.data.local.UsageLog
import com.example.domain.PersianUtils
import com.example.ui.PelleNoUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MoodAndCravingChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.TaperUsageChart
import com.example.ui.components.TriggerBreakdownBars

@Composable
fun InsightsScreen(
    state: PelleNoUiState,
    onSaveCheckIn: (epochDay: Long, mood: Int, craving: Int, triggers: Set<String>, note: String) -> Unit,
    onDeleteCheckIn: (Long) -> Unit,
    onDeleteUsageLog: (UsageLog) -> Unit
) {
    var rangeDays by rememberSaveable { mutableIntStateOf(7) }
    var editingCheckIn by remember { mutableStateOf<DailyCheckIn?>(null) }
    var showCheckInSheet by remember { mutableStateOf(false) }

    val chartPoints = remember(state.checkIns, state.usageLogs, state.taperSteps, state.todayEpochDay, rangeDays, state.profile.mode) {
        state.buildChartSeries(rangeDays)
    }
    val rangeCheckIns = remember(state.checkIns, state.todayEpochDay, rangeDays) {
        val from = state.todayEpochDay - (rangeDays - 1)
        state.checkIns.filter { it.epochDay >= from }
    }
    val triggerStats = remember(state.checkIns, state.todayEpochDay, rangeDays) {
        state.topTriggers(rangeDays)
    }

    val avgMood = if (rangeCheckIns.isNotEmpty()) rangeCheckIns.map { it.moodScore }.average() else null
    val avgCraving = if (rangeCheckIns.isNotEmpty()) rangeCheckIns.map { it.cravingLevel }.average() else null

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
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "نمودار پیشرفت روزانه",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    FilledTonalButton(
                        onClick = {
                            editingCheckIn = state.todayCheckIn
                            showCheckInSheet = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("insights_add_checkin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ثبت امروز")
                    }
                }
            }

            // 7 / 30 Day Selector
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf(7 to "۷ روز اخیر", 30 to "۳۰ روز اخیر").forEachIndexed { idx, (days, label) ->
                        SegmentedButton(
                            selected = rangeDays == days,
                            onClick = { rangeDays = days },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("range_${days}_button")
                        ) {
                            Text(label)
                        }
                    }
                }
            }

            // Summary KPI Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMiniCard(
                        title = "میانگین حال",
                        value = avgMood?.let { "${PersianUtils.formatAmount(it)} / ۵" } ?: "—",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMiniCard(
                        title = "میانگین وسوسه",
                        value = avgCraving?.let { "${PersianUtils.formatAmount(it)} / ۱۰" } ?: "—",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMiniCard(
                        title = "روزهای ثبت‌شده",
                        value = PersianUtils.toPersianDigits(rangeCheckIns.size),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Mood & Craving Daily Chart Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        SectionHeader(
                            title = "روند حال روحی و وسوسه",
                            subtitle = "مقایسه روزانه احساس درونی و شدت وسوسه"
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        if (rangeCheckIns.isEmpty()) {
                            EmptyStateCard(
                                icon = Icons.Rounded.ShowChart,
                                title = "هنوز داده‌ای در این بازه ثبت نشده",
                                message = "با ثبت حال روحی و شدت وسوسه امروز، نمودار روند شما بلافاصله رسم می‌شود.",
                                action = {
                                    Button(
                                        onClick = {
                                            editingCheckIn = state.todayCheckIn
                                            showCheckInSheet = true
                                        }
                                    ) { Text("ثبت اولین گزارش") }
                                }
                            )
                        } else {
                            MoodAndCravingChart(points = chartPoints)
                        }
                    }
                }
            }

            // Taper Mode Consumption vs Target Chart
            if (state.profile.mode == RecoveryMode.TAPERING) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            SectionHeader(
                                title = "مصرف واقعی در برابر سقف پله",
                                subtitle = "خط‌چین نشان‌دهنده سقف مجاز کاهش تدریجی است"
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            TaperUsageChart(
                                points = chartPoints,
                                unitLabel = state.profile.unitLabel,
                                baselineAmount = state.profile.baselineDailyAmount
                            )
                        }
                    }
                }
            }

            // Top Triggers Card
            if (triggerStats.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            SectionHeader(
                                title = "پرتکرارترین محرک‌ها",
                                subtitle = "شناخت محرک‌ها به پیشگیری از وسوسه کمک می‌کند"
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            TriggerBreakdownBars(stats = triggerStats)
                        }
                    }
                }
            }

            // Daily Check-in History
            item {
                SectionHeader(
                    title = "تاریخچه گزارش‌های روزانه",
                    subtitle = "${PersianUtils.toPersianDigits(state.checkIns.size)} گزارش ذخیره شده روی گوشی"
                )
            }

            if (state.checkIns.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Mood,
                        title = "دفترچه شما هنوز خالی است",
                        message = "هر شب چند ثانیه وقت بگذارید و حال امروزتان را یادداشت کنید."
                    )
                }
            } else {
                items(state.checkIns.take(20), key = { it.epochDay }) { entry ->
                    val dateLabel = PersianUtils.jalaliFromEpochDay(entry.epochDay).formatFull()
                    val triggers = entry.triggersCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dateLabel,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "حال: ${PersianUtils.moodLabel(entry.moodScore)} • وسوسه: ${PersianUtils.toPersianDigits(entry.cravingLevel)}/۱۰",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        editingCheckIn = entry
                                        showCheckInSheet = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = stringResource(R.string.cd_edit),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(onClick = { onDeleteCheckIn(entry.epochDay) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_delete),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            if (triggers.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "محرک‌ها: ${triggers.joinToString("، ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            if (entry.note.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = entry.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Recent Usage Logs (for Tapering mode transparency)
            if (state.profile.mode == RecoveryMode.TAPERING && state.usageLogs.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "مصرف‌های ثبت‌شده اخیر",
                        subtitle = "برای اصلاح یا حذف هر نوبت"
                    )
                }
                items(state.usageLogs.take(10), key = { it.id }) { log ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Insights,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${PersianUtils.formatAmount(log.amount)} ${state.profile.unitLabel} — ${PersianUtils.jalaliFromEpochDay(log.epochDay).formatShort()} (${PersianUtils.formatTimeOfDay(log.loggedAtMillis)})",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (log.note.isNotBlank()) {
                                    Text(
                                        text = log.note,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteUsageLog(log) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showCheckInSheet) {
        val targetDay = editingCheckIn?.epochDay ?: state.todayEpochDay
        DailyCheckInSheet(
            epochDay = targetDay,
            existing = editingCheckIn,
            onDismiss = { showCheckInSheet = false },
            onSave = { mood, craving, triggers, note ->
                onSaveCheckIn(targetDay, mood, craving, triggers, note)
                showCheckInSheet = false
            }
        )
    }
}

@Composable
private fun SummaryMiniCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
