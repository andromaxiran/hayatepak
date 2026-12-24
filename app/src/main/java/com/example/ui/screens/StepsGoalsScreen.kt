package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Stairs
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.RecoveryGoal
import com.example.data.local.RecoveryMode
import com.example.data.local.TaperStep
import com.example.domain.PersianUtils
import com.example.domain.RecoveryContent
import com.example.ui.PelleNoUiState
import com.example.ui.components.EmptyStateCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StepsGoalsScreen(
    state: PelleNoUiState,
    onAddGoal: (title: String, category: String) -> Unit,
    onUpdateGoal: (goal: RecoveryGoal, title: String, category: String) -> Unit,
    onToggleGoal: (RecoveryGoal) -> Unit,
    onDeleteGoal: (RecoveryGoal) -> Unit,
    onToggleTaperStep: (TaperStep) -> Unit,
    onAddTaperStep: (title: String, startDay: Int, endDay: Int, maxDaily: Double, note: String) -> Unit,
    onSaveTaperStep: (TaperStep) -> Unit,
    onDeleteTaperStep: (TaperStep) -> Unit,
    onRegenerateTaperPlan: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var goalFilter by rememberSaveable { mutableIntStateOf(0) } // 0=all, 1=active, 2=done

    var showGoalSheet by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<RecoveryGoal?>(null) }

    var showTaperStepSheet by remember { mutableStateOf(false) }
    var editingTaperStep by remember { mutableStateOf<TaperStep?>(null) }

    var showRegenerateConfirm by remember { mutableStateOf(false) }

    val tabs = listOf(
        if (state.profile.mode == RecoveryMode.TAPERING) "پله‌ها" else "نشان‌ها",
        "اهداف من",
        "بهبود جسمی"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Text(
                text = "اهداف و مسیر پله‌پله",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(12.dp))

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, title ->
                    SegmentedButton(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("steps_tab_$index")
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (selectedTab) {
                0 -> {
                    if (state.profile.mode == RecoveryMode.TAPERING) {
                        TaperStepsList(
                            state = state,
                            onToggleStep = onToggleTaperStep,
                            onEditStep = {
                                editingTaperStep = it
                                showTaperStepSheet = true
                            },
                            onDeleteStep = onDeleteTaperStep,
                            onAddStep = {
                                editingTaperStep = null
                                showTaperStepSheet = true
                            },
                            onRegenerateClick = { showRegenerateConfirm = true }
                        )
                    } else {
                        AbstinenceMilestonesList(state = state)
                    }
                }
                1 -> {
                    GoalsListTab(
                        goals = state.goals,
                        filterIndex = goalFilter,
                        onFilterChange = { goalFilter = it },
                        onToggleGoal = onToggleGoal,
                        onEditGoal = {
                            editingGoal = it
                            showGoalSheet = true
                        },
                        onDeleteGoal = onDeleteGoal,
                        onAddGoalClick = {
                            editingGoal = null
                            showGoalSheet = true
                        }
                    )
                }
                2 -> HealthTimelineList(state = state)
            }
        }

        // Contextual FAB for creating Goals or Taper Steps
        if (selectedTab == 1 || (selectedTab == 0 && state.profile.mode == RecoveryMode.TAPERING)) {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 1) {
                        editingGoal = null
                        showGoalSheet = true
                    } else {
                        editingTaperStep = null
                        showTaperStepSheet = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp)
                    .testTag("steps_fab_add")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_add_goal)
                )
            }
        }
    }

    if (showGoalSheet) {
        GoalEditorSheet(
            existing = editingGoal,
            onDismiss = { showGoalSheet = false },
            onSave = { title, category ->
                val target = editingGoal
                if (target == null) {
                    onAddGoal(title, category)
                } else {
                    onUpdateGoal(target, title, category)
                }
                showGoalSheet = false
            }
        )
    }

    if (showTaperStepSheet) {
        TaperStepEditorSheet(
            existing = editingTaperStep,
            unitLabel = state.profile.unitLabel,
            suggestedStartDay = (state.taperSteps.maxOfOrNull { it.endDay } ?: 0) + 1,
            onDismiss = { showTaperStepSheet = false },
            onSave = { title, startDay, endDay, maxDaily, note ->
                val target = editingTaperStep
                if (target == null) {
                    onAddTaperStep(title, startDay, endDay, maxDaily, note)
                } else {
                    onSaveTaperStep(
                        target.copy(
                            title = title,
                            startDay = startDay,
                            endDay = endDay,
                            maxDailyAmount = maxDaily,
                            note = note
                        )
                    )
                }
                showTaperStepSheet = false
            }
        )
    }

    if (showRegenerateConfirm) {
        AlertDialog(
            onDismissRequest = { showRegenerateConfirm = false },
            title = { Text("بازسازی برنامه پله‌پله") },
            text = {
                Text(
                    "آیا می‌خواهید پله‌های کاهش تدریجی بر اساس مصرف اولیه (${PersianUtils.formatAmount(state.profile.baselineDailyAmount)} ${state.profile.unitLabel}) و مدت ${PersianUtils.toPersianDigits(state.profile.taperWeeks)} هفته دوباره ساخته شوند؟"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRegenerateConfirm = false
                        onRegenerateTaperPlan()
                    }
                ) {
                    Text("بله، بساز")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRegenerateConfirm = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun TaperStepsList(
    state: PelleNoUiState,
    onToggleStep: (TaperStep) -> Unit,
    onEditStep: (TaperStep) -> Unit,
    onDeleteStep: (TaperStep) -> Unit,
    onAddStep: () -> Unit,
    onRegenerateClick: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "روز ${PersianUtils.toPersianDigits(state.currentJourneyDay)} از برنامه کاهش تدریجی",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "می‌توانید پله‌ها را ویرایش یا بازسازی کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    IconButton(onClick = onRegenerateClick) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = "بازسازی برنامه پله‌پله",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (state.taperSteps.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Stairs,
                    title = "هنوز پله‌ای تعریف نشده است",
                    message = "برنامه کاهش تدریجی را به‌صورت خودکار بسازید یا اولین پله را اضافه کنید.",
                    action = {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onRegenerateClick) { Text("ساخت خودکار") }
                            TextButton(onClick = onAddStep) { Text("افزودن دستی") }
                        }
                    }
                )
            }
        } else {
            items(state.taperSteps, key = { it.id }) { step ->
                val isCurrent = state.currentTaperStep?.id == step.id
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    border = if (isCurrent) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    else null
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onToggleStep(step) }) {
                                Icon(
                                    imageVector = if (step.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (step.isCompleted) "انجام شده" else "علامت‌گذاری انجام",
                                    tint = if (step.isCompleted) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = PersianUtils.toPersianDigits(step.title),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = if (step.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "روز ${PersianUtils.toPersianDigits(step.startDay)} تا ${PersianUtils.toPersianDigits(step.endDay)} • سقف: ${PersianUtils.formatAmount(step.maxDailyAmount)} ${state.profile.unitLabel}/روز",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { onEditStep(step) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = stringResource(R.string.cd_edit),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(onClick = { onDeleteStep(step) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        if (step.note.isNotBlank()) {
                            Text(
                                text = step.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AbstinenceMilestonesList(state: PelleNoUiState) {
    val elapsedDays = state.elapsedSeconds / 86_400.0
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(RecoveryContent.cleanlinessMilestones, key = { it.id }) { milestone ->
            val reached = elapsedDays >= milestone.daysRequired
            val progress = (elapsedDays / milestone.daysRequired.toDouble()).toFloat().coerceIn(0f, 1f)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (reached) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (reached) MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.surfaceContainer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = if (reached) MaterialTheme.colorScheme.onTertiary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = milestone.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${PersianUtils.toPersianDigits(milestone.daysRequired)} روز",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (reached) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = milestone.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = if (reached) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalsListTab(
    goals: List<RecoveryGoal>,
    filterIndex: Int,
    onFilterChange: (Int) -> Unit,
    onToggleGoal: (RecoveryGoal) -> Unit,
    onEditGoal: (RecoveryGoal) -> Unit,
    onDeleteGoal: (RecoveryGoal) -> Unit,
    onAddGoalClick: () -> Unit
) {
    val filtered = remember(goals, filterIndex) {
        when (filterIndex) {
            1 -> goals.filter { !it.isCompleted }
            2 -> goals.filter { it.isCompleted }
            else -> goals
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("همه", "در جریان", "انجام شده").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = filterIndex == idx,
                        onClick = { onFilterChange(idx) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("goal_filter_$idx")
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.TrackChanges,
                    title = "هدفی در این بخش نیست",
                    message = "تعیین اهداف کوچک و قابل دسترس انگیزه شما را در مسیر ترک چند برابر می‌کند.",
                    action = {
                        Button(onClick = onAddGoalClick) {
                            Text("افزودن هدف جدید")
                        }
                    }
                )
            }
        } else {
            items(filtered, key = { it.id }) { goal ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (goal.isCompleted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onToggleGoal(goal) },
                            modifier = Modifier.testTag("toggle_goal_${goal.id}")
                        ) {
                            Icon(
                                imageVector = if (goal.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = if (goal.isCompleted) "انجام شده" else "علامت‌گذاری انجام",
                                tint = if (goal.isCompleted) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = goal.title,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Medium,
                                    textDecoration = if (goal.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = goal.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(onClick = { onEditGoal(goal) }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.cd_edit),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { onDeleteGoal(goal) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthTimelineList(state: PelleNoUiState) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "زمان‌بندی زیر برآورد عمومی فرآیند بهبود بدن است و بسته به نوع ماده و شرایط جسمی هر فرد ممکن است متفاوت باشد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        items(RecoveryContent.healthRecoveryStages, key = { it.id }) { stage ->
            val progress = state.healthStageProgress(stage)
            val pct = (progress * 100).toInt()
            val completed = progress >= 1f
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (completed) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    else MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stage.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (completed) "تکمیل شد" else "${PersianUtils.toPersianDigits(pct)}٪",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stage.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(7.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun GoalEditorSheet(
    existing: RecoveryGoal?,
    onDismiss: () -> Unit,
    onSave: (title: String, category: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existing) { mutableStateOf(existing?.title ?: "") }
    var category by remember(existing) { mutableStateOf(existing?.category ?: RecoveryContent.goalCategories.first()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (existing == null) "افزودن هدف جدید" else "ویرایش هدف",
                style = MaterialTheme.typography.titleLarge
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("عنوان هدف") },
                placeholder = { Text("مثلاً: ۲۰ دقیقه پیاده‌روی روزانه") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_title_input")
            )
            Text(
                text = "دسته‌بندی",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RecoveryContent.goalCategories.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
            Button(
                onClick = { if (title.isNotBlank()) onSave(title, category) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_goal_button")
            ) {
                Text(if (existing == null) "ثبت هدف" else "ذخیره تغییرات")
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaperStepEditorSheet(
    existing: TaperStep?,
    unitLabel: String,
    suggestedStartDay: Int,
    onDismiss: () -> Unit,
    onSave: (title: String, startDay: Int, endDay: Int, maxDaily: Double, note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existing) { mutableStateOf(existing?.title ?: "") }
    var startDayText by remember(existing) { mutableStateOf((existing?.startDay ?: suggestedStartDay).toString()) }
    var endDayText by remember(existing) { mutableStateOf((existing?.endDay ?: (suggestedStartDay + 6)).toString()) }
    var maxDailyText by remember(existing) {
        mutableStateOf(
            if (existing != null) PersianUtils.toLatinDigits(PersianUtils.formatAmount(existing.maxDailyAmount))
            else "1"
        )
    }
    var note by remember(existing) { mutableStateOf(existing?.note ?: "") }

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
                text = if (existing == null) "افزودن پله جدید" else "ویرایش پله",
                style = MaterialTheme.typography.titleLarge
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("عنوان پله") },
                placeholder = { Text("مثلاً: هفته کاهش عصرانه") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = startDayText,
                    onValueChange = { startDayText = it },
                    label = { Text("از روز") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = endDayText,
                    onValueChange = { endDayText = it },
                    label = { Text("تا روز") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = maxDailyText,
                onValueChange = { maxDailyText = it },
                label = { Text("سقف مجاز روزانه ($unitLabel)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("راهنما یا یادداشت") },
                minLines = 2,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val s = PersianUtils.toLatinDigits(startDayText).toIntOrNull()?.coerceAtLeast(1) ?: 1
                    val e = PersianUtils.toLatinDigits(endDayText).toIntOrNull()?.coerceAtLeast(s) ?: s
                    val m = PersianUtils.toLatinDigits(maxDailyText).replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    onSave(title.trim().ifEmpty { "پله سفارشی" }, s, e, m, note)
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("ذخیره پله")
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
