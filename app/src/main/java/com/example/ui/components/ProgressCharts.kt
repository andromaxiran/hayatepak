package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.domain.PersianUtils
import com.example.ui.DailyChartPoint
import com.example.ui.TriggerStat
import kotlin.math.max

/**
 * Renders daily Mood (1..5) line curve and Craving (0..10) soft vertical bars.
 * Reads smoothly from right (oldest) to left (today) or left-to-right consistently with axis labels.
 */
@Composable
fun MoodAndCravingChart(
    points: List<DailyChartPoint>,
    modifier: Modifier = Modifier
) {
    val moodColor = MaterialTheme.colorScheme.primary
    val cravingColor = MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChartLegendItem(color = moodColor, label = "حال روحی (۱ تا ۵)")
            ChartLegendItem(color = cravingColor, label = "شدت وسوسه (۰ تا ۱۰)")
        }
        Spacer(modifier = Modifier.height(14.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            if (points.isEmpty()) return@Canvas
            val w = size.width
            val h = size.height
            val padTop = 10.dp.toPx()
            val padBottom = 10.dp.toPx()
            val plotHeight = (h - padTop - padBottom).coerceAtLeast(1f)

            // Horizontal guide lines (0%, 25%, 50%, 75%, 100%)
            for (i in 0..4) {
                val y = padTop + plotHeight * (i / 4f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = if (i == 4) null else PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                )
            }

            val stepX = if (points.size > 1) w / points.size.toFloat() else w
            val barWidth = (stepX * 0.42f).coerceIn(4.dp.toPx(), 18.dp.toPx())

            // Draw craving bars behind mood line
            points.forEachIndexed { idx, pt ->
                val centerX = stepX * idx + stepX / 2f
                val craving = pt.cravingLevel
                if (craving != null && craving > 0) {
                    val ratio = (craving.toFloat() / 10f).coerceIn(0f, 1f)
                    val barH = plotHeight * ratio
                    drawRoundRect(
                        color = cravingColor,
                        topLeft = Offset(centerX - barWidth / 2f, padTop + plotHeight - barH),
                        size = Size(barWidth, barH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }

            // Build mood line segments across recorded days
            val moodCoords = mutableListOf<Offset>()
            points.forEachIndexed { idx, pt ->
                val mood = pt.moodScore
                if (mood != null) {
                    val centerX = stepX * idx + stepX / 2f
                    val ratio = ((mood - 1).toFloat() / 4f).coerceIn(0f, 1f)
                    val y = padTop + plotHeight * (1f - ratio)
                    moodCoords.add(Offset(centerX, y))
                }
            }

            if (moodCoords.size >= 2) {
                val path = Path().apply {
                    moveTo(moodCoords.first().x, moodCoords.first().y)
                    for (i in 1 until moodCoords.size) {
                        val prev = moodCoords[i - 1]
                        val curr = moodCoords[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }
                drawPath(
                    path = path,
                    color = moodColor,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            moodCoords.forEach { coord ->
                drawCircle(color = Color.White, radius = 5.5.dp.toPx(), center = coord)
                drawCircle(color = moodColor, radius = 3.5.dp.toPx(), center = coord)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        // X-axis date labels (evenly sampled so labels never overlap)
        val stride = when {
            points.size <= 7 -> 1
            points.size <= 14 -> 2
            else -> 5
        }
        // Keep chronological X-axis aligned strictly with the left-to-right Canvas series
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEachIndexed { index, pt ->
                    if (index % stride == 0 || index == points.lastIndex) {
                        Text(
                            text = pt.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * Renders daily actual consumption bars compared against the tapering daily ceiling dashed line.
 */
@Composable
fun TaperUsageChart(
    points: List<DailyChartPoint>,
    unitLabel: String,
    baselineAmount: Double,
    modifier: Modifier = Modifier
) {
    val withinColor = MaterialTheme.colorScheme.primary
    val overColor = MaterialTheme.colorScheme.error
    val targetLineColor = MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    val maxScale = max(
        baselineAmount,
        max(
            points.maxOfOrNull { it.usageAmount } ?: 1.0,
            points.mapNotNull { it.taperTarget }.maxOrNull() ?: 1.0
        )
    ).coerceAtLeast(1.0)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChartLegendItem(color = withinColor, label = "در حد مجاز")
            ChartLegendItem(color = overColor, label = "بیشتر از سقف")
            ChartLegendItem(color = targetLineColor, label = "سقف پله ($unitLabel)")
        }
        Spacer(modifier = Modifier.height(14.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
        ) {
            if (points.isEmpty()) return@Canvas
            val w = size.width
            val h = size.height
            val padTop = 10.dp.toPx()
            val padBottom = 10.dp.toPx()
            val plotHeight = (h - padTop - padBottom).coerceAtLeast(1f)

            for (i in 0..3) {
                val y = padTop + plotHeight * (i / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = if (i == 3) null else PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                )
            }

            val stepX = if (points.isNotEmpty()) w / points.size.toFloat() else w
            val barWidth = (stepX * 0.5f).coerceIn(5.dp.toPx(), 20.dp.toPx())

            points.forEachIndexed { idx, pt ->
                val centerX = stepX * idx + stepX / 2f
                if (pt.usageAmount > 0.0) {
                    val ratio = (pt.usageAmount / maxScale).toFloat().coerceIn(0f, 1f)
                    val barH = plotHeight * ratio
                    val isOver = pt.taperTarget != null && pt.usageAmount > pt.taperTarget + 0.001
                    drawRoundRect(
                        color = if (isOver) overColor else withinColor,
                        topLeft = Offset(centerX - barWidth / 2f, padTop + plotHeight - barH),
                        size = Size(barWidth, barH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }

            val targetPoints = points.mapIndexedNotNull { idx, pt ->
                val t = pt.taperTarget ?: return@mapIndexedNotNull null
                val x = stepX * idx + stepX / 2f
                val ratio = (t / maxScale).toFloat().coerceIn(0f, 1f)
                val y = padTop + plotHeight * (1f - ratio)
                Offset(x, y)
            }

            if (targetPoints.size >= 2) {
                val path = Path().apply {
                    moveTo(targetPoints.first().x, targetPoints.first().y)
                    for (i in 1 until targetPoints.size) {
                        lineTo(targetPoints[i].x, targetPoints[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = targetLineColor,
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                    )
                )
            } else if (targetPoints.size == 1) {
                drawCircle(color = targetLineColor, radius = 4.dp.toPx(), center = targetPoints.first())
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        val stride = if (points.size <= 7) 1 else 5
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEachIndexed { index, pt ->
                    if (index % stride == 0 || index == points.lastIndex) {
                        Text(
                            text = pt.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TriggerBreakdownBars(
    stats: List<TriggerStat>,
    modifier: Modifier = Modifier
) {
    val maxCount = (stats.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        stats.forEach { item ->
            val ratio = (item.count.toFloat() / maxCount.toFloat()).coerceIn(0f, 1f)
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.trigger,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${PersianUtils.toPersianDigits(item.count)} بار",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            }
        }
    }
}

@Composable
private fun ChartLegendItem(
    color: Color,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
