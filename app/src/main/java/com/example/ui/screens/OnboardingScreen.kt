package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stairs
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.RecoveryMode
import com.example.data.local.RecoveryProfile
import com.example.data.local.SubstanceCategory
import com.example.domain.PersianUtils
import com.example.domain.RecoveryContent

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onComplete: (RecoveryProfile) -> Unit
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var selectedPresetName by rememberSaveable { mutableStateOf(RecoveryContent.substancePresets.first().name) }
    var customSubstanceName by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(SubstanceCategory.OPIOIDS.name) }
    var selectedMode by rememberSaveable { mutableStateOf(RecoveryMode.ABSTINENCE.name) }
    var dailyAmountText by rememberSaveable { mutableStateOf("3") }
    var unitLabel by rememberSaveable { mutableStateOf("نوبت") }
    var dailyCostText by rememberSaveable { mutableStateOf("200000") }
    var taperWeeks by rememberSaveable { mutableIntStateOf(8) }
    var mainWhy by rememberSaveable { mutableStateOf("") }
    var supportName by rememberSaveable { mutableStateOf("") }
    var supportPhone by rememberSaveable { mutableStateOf("") }

    BackHandler(enabled = step > 0) {
        step -= 1
    }

    val totalSteps = 4

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            if (step > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { step -= 1 },
                        modifier = Modifier.testTag("onboarding_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Text(
                        text = "گام ${PersianUtils.toPersianDigits(step)} از ${PersianUtils.toPersianDigits(totalSteps - 1)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.size(48.dp))
                }
                LinearProgressIndicator(
                    progress = { step.toFloat() / (totalSteps - 1).toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            AnimatedContent(
                targetState = step,
                modifier = Modifier.weight(1f),
                label = "onboardingStep"
            ) { currentStep ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (currentStep) {
                        0 -> WelcomeStep()
                        1 -> SubstanceStep(
                            selectedPresetName = selectedPresetName,
                            customSubstanceName = customSubstanceName,
                            selectedCategory = SubstanceCategory.valueOf(selectedCategory),
                            onPresetSelected = { preset ->
                                selectedPresetName = preset.name
                                selectedCategory = preset.category.name
                                unitLabel = preset.defaultUnit
                                dailyAmountText = PersianUtils.toLatinDigits(PersianUtils.formatAmount(preset.defaultDailyAmount))
                                dailyCostText = preset.defaultCostToman.toString()
                            },
                            onCustomNameChange = { customSubstanceName = it },
                            onCategoryChange = { selectedCategory = it.name }
                        )
                        2 -> ModeAndPlanStep(
                            selectedMode = RecoveryMode.valueOf(selectedMode),
                            dailyAmountText = dailyAmountText,
                            unitLabel = unitLabel,
                            dailyCostText = dailyCostText,
                            taperWeeks = taperWeeks,
                            onModeSelected = { selectedMode = it.name },
                            onDailyAmountChange = { dailyAmountText = it },
                            onUnitLabelChange = { unitLabel = it },
                            onDailyCostChange = { dailyCostText = it },
                            onTaperWeeksChange = { taperWeeks = it }
                        )
                        3 -> MotivationStep(
                            mainWhy = mainWhy,
                            supportName = supportName,
                            supportPhone = supportPhone,
                            onMainWhyChange = { mainWhy = it },
                            onSupportNameChange = { supportName = it },
                            onSupportPhoneChange = { supportPhone = it }
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Bottom action bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step == totalSteps - 1) {
                    TextButton(
                        onClick = {
                            onComplete(
                                buildProfileFromInputs(
                                    selectedPresetName,
                                    customSubstanceName,
                                    SubstanceCategory.valueOf(selectedCategory),
                                    RecoveryMode.valueOf(selectedMode),
                                    dailyAmountText,
                                    unitLabel,
                                    dailyCostText,
                                    taperWeeks,
                                    mainWhy,
                                    supportName,
                                    supportPhone
                                )
                            )
                        },
                        modifier = Modifier.testTag("onboarding_skip_why_button")
                    ) {
                        Text("رد کردن")
                    }
                }
                Button(
                    onClick = {
                        if (step < totalSteps - 1) {
                            step += 1
                        } else {
                            onComplete(
                                buildProfileFromInputs(
                                    selectedPresetName,
                                    customSubstanceName,
                                    SubstanceCategory.valueOf(selectedCategory),
                                    RecoveryMode.valueOf(selectedMode),
                                    dailyAmountText,
                                    unitLabel,
                                    dailyCostText,
                                    taperWeeks,
                                    mainWhy,
                                    supportName,
                                    supportPhone
                                )
                            )
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag(if (step == totalSteps - 1) "onboarding_finish_button" else "onboarding_next_button")
                ) {
                    Text(
                        text = when (step) {
                            0 -> "شروع مسیر من"
                            totalSteps - 1 -> "ساخت برنامه پله‌پله"
                            else -> "ادامه"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    if (step < totalSteps - 1) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun buildProfileFromInputs(
    selectedPresetName: String,
    customSubstanceName: String,
    category: SubstanceCategory,
    mode: RecoveryMode,
    dailyAmountText: String,
    unitLabel: String,
    dailyCostText: String,
    taperWeeks: Int,
    mainWhy: String,
    supportName: String,
    supportPhone: String
): RecoveryProfile {
    val finalName = if (selectedPresetName.startsWith("سایر") && customSubstanceName.isNotBlank()) {
        customSubstanceName.trim()
    } else if (customSubstanceName.isNotBlank()) {
        customSubstanceName.trim()
    } else {
        selectedPresetName
    }
    val parsedAmount = PersianUtils.toLatinDigits(dailyAmountText)
        .replace(',', '.')
        .toDoubleOrNull()
        ?.takeIf { it > 0.0 } ?: 2.0
    val parsedCost = PersianUtils.toLatinDigits(dailyCostText)
        .filter { it.isDigit() }
        .toLongOrNull() ?: 0L
    return RecoveryProfile(
        onboardingCompleted = true,
        substanceName = finalName,
        category = category,
        mode = mode,
        startTimeMillis = System.currentTimeMillis(),
        bestStreakSeconds = 0L,
        baselineDailyAmount = parsedAmount,
        unitLabel = unitLabel.trim().ifEmpty { "نوبت" },
        dailyCostToman = parsedCost,
        taperWeeks = taperWeeks.coerceIn(2, 16),
        mainWhy = mainWhy.trim(),
        supportName = supportName.trim(),
        supportPhone = PersianUtils.toLatinDigits(supportPhone).trim()
    )
}

@Composable
private fun WelcomeStep() {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_welcome_hero)
    } else {
        null
    }

    Spacer(modifier = Modifier.height(12.dp))
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        AsyncImage(
            model = R.drawable.img_welcome_hero,
            contentDescription = stringResource(R.string.cd_welcome_hero),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
        )
    }

    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "به حیات پاک خوش آمدید",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
    Text(
        text = "همراهی آرام، محرمانه و پله‌پله برای عبور از وابستگی به مواد مخدر و روانگردان؛ با سرعت خودتان و بدون قضاوت.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(4.dp))
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WelcomeHighlightRow(
                icon = Icons.Rounded.Lock,
                text = "کاملاً خصوصی و آفلاین روی گوشی شما (بدون نیاز به ورود)"
            )
            WelcomeHighlightRow(
                icon = Icons.Rounded.Stairs,
                text = "پشتیبانی از هر دو روش ترک ناگهانی و کاهش تدریجی پله‌پله"
            )
            WelcomeHighlightRow(
                icon = Icons.Rounded.Shield,
                text = "ابزار کمک فوری هنگام وسوسه با تمرین تنفس و تایمر آرامش"
            )
        }
    }
    Text(
        text = "سازنده: احمد شمسایی • ۰۹۳۵۸۹۸۸۶۹۳",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
    )
}

@Composable
private fun WelcomeHighlightRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubstanceStep(
    selectedPresetName: String,
    customSubstanceName: String,
    selectedCategory: SubstanceCategory,
    onPresetSelected: (com.example.domain.SubstancePreset) -> Unit,
    onCustomNameChange: (String) -> Unit,
    onCategoryChange: (SubstanceCategory) -> Unit
) {
    Text(
        text = "هدف ترک شما چیست؟",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
    Text(
        text = "این مورد فقط روی گوشی شما ذخیره می‌شود و هر زمان قابل تغییر است.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        RecoveryContent.substancePresets.forEach { preset ->
            val selected = preset.name == selectedPresetName
            Card(
                onClick = { onPresetSelected(preset) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("preset_${preset.category.name}_${preset.name.hashCode()}"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    else MaterialTheme.colorScheme.surface
                ),
                border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = preset.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = preset.category.labelFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    if (selectedPresetName.startsWith("سایر")) {
        OutlinedTextField(
            value = customSubstanceName,
            onValueChange = onCustomNameChange,
            label = { Text("نام ماده یا عادت دلخواه") },
            placeholder = { Text("مثلاً: داروی خاص یا عادت وابسته‌ساز") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("custom_substance_input")
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SubstanceCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onCategoryChange(cat) },
                    label = { Text(cat.labelFa) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModeAndPlanStep(
    selectedMode: RecoveryMode,
    dailyAmountText: String,
    unitLabel: String,
    dailyCostText: String,
    taperWeeks: Int,
    onModeSelected: (RecoveryMode) -> Unit,
    onDailyAmountChange: (String) -> Unit,
    onUnitLabelChange: (String) -> Unit,
    onDailyCostChange: (String) -> Unit,
    onTaperWeeksChange: (Int) -> Unit
) {
    Text(
        text = "روش ترک را انتخاب کنید",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
    Text(
        text = "می‌توانید همین امروز با پاکی کامل شروع کنید یا با برنامه کاهش تدریجی پله‌پله جلو بروید.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    RecoveryMode.entries.forEach { mode ->
        val isSelected = selectedMode == mode
        Card(
            onClick = { onModeSelected(mode) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mode_${mode.name}"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                else MaterialTheme.colorScheme.surface
            ),
            border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (mode == RecoveryMode.ABSTINENCE) Icons.Rounded.Timer else Icons.Rounded.Stairs,
                        contentDescription = null,
                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mode.labelFa,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = mode.subtitleFa,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    OutlinedTextField(
        value = dailyCostText,
        onValueChange = { dailyCostTextFilter -> onDailyCostChange(dailyCostTextFilter) },
        label = { Text("هزینه تقریبی مصرف روزانه (تومان)") },
        supportingText = { Text("برای محاسبه صرفه‌جویی مالی شما در مسیر ترک") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_cost_input")
    )

    if (selectedMode == RecoveryMode.TAPERING) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = dailyAmountText,
                onValueChange = onDailyAmountChange,
                label = { Text("میزان مصرف فعلی") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("daily_amount_input")
            )
            OutlinedTextField(
                value = unitLabel,
                onValueChange = onUnitLabelChange,
                label = { Text("واحد") },
                placeholder = { Text("نوبت / قرص") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            text = "مدت پیشنهادی کاهش پله‌پله:",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(4, 6, 8, 12).forEach { w ->
                FilterChip(
                    selected = taperWeeks == w,
                    onClick = { onTaperWeeksChange(w) },
                    label = { Text("${PersianUtils.toPersianDigits(w)} هفته") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }
    }
}

@Composable
private fun MotivationStep(
    mainWhy: String,
    supportName: String,
    supportPhone: String,
    onMainWhyChange: (String) -> Unit,
    onSupportNameChange: (String) -> Unit,
    onSupportPhoneChange: (String) -> Unit
) {
    Text(
        text = "چرای اصلی شما چیست؟",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
    Text(
        text = "در لحظه‌های سخت وسوسه، خواندن این جمله به شما یادآوری می‌کند چرا این مسیر را آغاز کرده‌اید.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    OutlinedTextField(
        value = mainWhy,
        onValueChange = onMainWhyChange,
        label = { Text("دلیل اصلی من برای ترک (اختیاری)") },
        placeholder = { Text("مثلاً: سلامت خودم، آرامش خانواده‌ام و ساختن آینده‌ای آزاد") },
        minLines = 3,
        maxLines = 4,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("main_why_input")
    )

    Spacer(modifier = Modifier.height(6.dp))
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "شماره حامی مورد اعتماد (اختیاری)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "در صفحه کمک فوری می‌توانید با یک لمس از این شماره حمایت بگیرید.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = supportName,
                onValueChange = onSupportNameChange,
                label = { Text("نام حامی (مثلاً برادر، دوست، پزشک)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = supportPhone,
                onValueChange = onSupportPhoneChange,
                label = { Text("شماره تماس حامی") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
