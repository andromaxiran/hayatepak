package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.PersianUtils
import com.example.domain.RecoveryContent
import com.example.ui.PelleNoUiState
import kotlinx.coroutines.delay

private enum class BreathPhase(val labelFa: String, val durationSec: Int, val targetScale: Float) {
    INHALE("دم آرام از بینی", 4, 1.0f),
    HOLD("حبس ملایم نفس", 7, 1.0f),
    EXHALE("بازدم آهسته از دهان", 8, 0.62f)
}

@Composable
fun SosScreen(
    state: PelleNoUiState,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val context = LocalContext.current

    // 4-7-8 Breathing Timer
    var breathRunning by remember { mutableStateOf(true) }
    var breathPhase by remember { mutableStateOf(BreathPhase.INHALE) }
    var phaseSecondLeft by remember { mutableIntStateOf(BreathPhase.INHALE.durationSec) }

    LaunchedEffect(breathRunning) {
        while (breathRunning) {
            delay(1_000L)
            if (phaseSecondLeft > 1) {
                phaseSecondLeft -= 1
            } else {
                breathPhase = when (breathPhase) {
                    BreathPhase.INHALE -> BreathPhase.HOLD
                    BreathPhase.HOLD -> BreathPhase.EXHALE
                    BreathPhase.EXHALE -> BreathPhase.INHALE
                }
                phaseSecondLeft = breathPhase.durationSec
            }
        }
    }

    val animatedScale by animateFloatAsState(
        targetValue = breathPhase.targetScale,
        animationSpec = tween(
            durationMillis = when (breathPhase) {
                BreathPhase.INHALE -> 3500
                BreathPhase.EXHALE -> 6000
                BreathPhase.HOLD -> 600
            },
            easing = FastOutSlowInEasing
        ),
        label = "breathCircleScale"
    )

    // 15-minute Craving Wave Countdown Timer
    val totalWaveSec = 15L * 60L
    var waveSecondsLeft by remember { mutableLongStateOf(totalWaveSec) }
    var waveRunning by remember { mutableStateOf(true) }

    LaunchedEffect(waveRunning) {
        while (waveRunning && waveSecondsLeft > 0L) {
            delay(1_000L)
            waveSecondsLeft -= 1L
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "نفس عمیق بکش؛ این موج می‌گذرد",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "شما تنها نیستید و قوی‌تر از وسوسه هستید",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("sos_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Guided 4-7-8 Breathing Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.SelfImprovement,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "تمرین تنفس آرامش‌بخش ۴-۷-۸",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Box(
                        modifier = Modifier.size(188.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(180.dp)
                                .scale(animatedScale)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                        )
                        Box(
                            modifier = Modifier
                                .size(126.dp)
                                .scale(animatedScale)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.24f))
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = PersianUtils.toPersianDigits(phaseSecondLeft),
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = breathPhase.labelFa,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledTonalButton(
                            onClick = { breathRunning = !breathRunning },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("sos_breath_toggle")
                        ) {
                            Icon(
                                imageVector = if (breathRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (breathRunning) "توقف موقت" else "ادامه تنفس")
                        }
                        TextButton(
                            onClick = {
                                breathPhase = BreathPhase.INHALE
                                phaseSecondLeft = BreathPhase.INHALE.durationSec
                                breathRunning = true
                            }
                        ) {
                            Text("شروع دوباره")
                        }
                    }
                }
            }

            // 15-Minute Craving Wave Timer Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تایمر عبور از موج وسوسه",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (waveSecondsLeft == 0L) "آفرین! از این موج با موفقیت عبور کردید."
                            else "اغلب وسوسه‌ها ظرف ۱۵ دقیقه فروکش می‌کنند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = PersianUtils.formatTimerMmSs(waveSecondsLeft),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row {
                            IconButton(onClick = { waveRunning = !waveRunning }) {
                                Icon(
                                    imageVector = if (waveRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (waveRunning) "توقف تایمر" else "ادامه تایمر",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = {
                                    waveSecondsLeft = totalWaveSec
                                    waveRunning = true
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = "تنظیم مجدد تایمر",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Personal "Why" Reminder
            if (state.profile.mainWhy.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "یادآوری چرای اصلی من:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.profile.mainWhy,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            // Quick Grounding Steps
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "چند کار ساده برای همین لحظه:",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    RecoveryContent.sosGroundingSteps.forEachIndexed { idx, step ->
                        Row(verticalAlignment = Alignment.Top) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(26.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = PersianUtils.toPersianDigits(idx + 1),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = step.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Support Contacts (zero-permission ACTION_DIAL)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "تماس حمایتی",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    if (state.profile.supportPhone.isNotBlank()) {
                        val name = state.profile.supportName.ifBlank { "حامی شخصی" }
                        DialContactRow(
                            title = name,
                            phoneDisplay = PersianUtils.toPersianDigits(state.profile.supportPhone),
                            onDial = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${state.profile.supportPhone}"))
                                runCatching { context.startActivity(intent) }
                            }
                        )
                    }
                    RecoveryContent.emergencyHelplines.forEach { (label, phone) ->
                        DialContactRow(
                            title = label,
                            phoneDisplay = PersianUtils.toPersianDigits(phone),
                            onDial = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                                runCatching { context.startActivity(intent) }
                            }
                        )
                    }
                }
            }

            Button(
                onClick = onClose,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sos_done_button")
            ) {
                Text("حالم بهتر است، بازگشت به برنامه")
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun DialContactRow(
    title: String,
    phoneDisplay: String,
    onDial: () -> Unit
) {
    Surface(
        onClick = onDial,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = phoneDisplay,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Rounded.Call,
                contentDescription = stringResource(R.string.cd_call),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
