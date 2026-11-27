package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.QuizAttempt
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.OutlineBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyLightTint
import com.example.ui.theme.SoftSlateSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.theme.WarningAmber

data class DonutSlice(
    val label: String,
    val value: Int,
    val color: Color,
    val detailText: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QualityProgressDonutChart(
    slices: List<DonutSlice>,
    overallPercent: Int,
    centerSubtitle: String,
    selectedIndex: Int,
    onSelectSlice: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }

    val animProgress by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "donut_reveal"
    )

    val totalValue = slices.sumOf { it.value.coerceAtLeast(0) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(184.dp)
                .testTag("dashboard_donut_chart")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val baseStroke = 20.dp.toPx()
                val activeStroke = 26.dp.toPx()
                val pad = activeStroke / 2f + 4.dp.toPx()
                val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                val topLeft = Offset(pad, pad)

                // Background track
                drawArc(
                    color = SoftSlateSurface,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = baseStroke, cap = StrokeCap.Round)
                )

                if (totalValue > 0) {
                    var startAngle = -90f
                    slices.forEachIndexed { idx, slice ->
                        if (slice.value > 0) {
                            val fraction = slice.value.toFloat() / totalValue.toFloat()
                            val rawSweep = fraction * 360f * animProgress
                            val gap = if (slices.count { it.value > 0 } > 1) 4f else 0f
                            val sweep = (rawSweep - gap).coerceAtLeast(1.5f)
                            val strokeW = if (idx == selectedIndex) activeStroke else baseStroke
                            drawArc(
                                color = slice.color,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                            )
                            startAngle += rawSweep
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${overallPercent.coerceIn(0, 100)}%",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
                Text(
                    text = centerSubtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = RoyalBlue,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Interactive Legend Chips
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            slices.forEachIndexed { idx, slice ->
                val isSelected = idx == selectedIndex
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) slice.color.copy(alpha = 0.16f) else SkyLightTint,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) slice.color else OutlineBlue
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelectSlice(idx) }
                        .testTag("donut_legend_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(slice.color)
                        )
                        Text(
                            text = "${slice.label} (${slice.value})",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepNavy,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        val activeSlice = slices.getOrNull(selectedIndex)
        if (activeSlice != null) {
            Surface(
                color = activeSlice.color.copy(alpha = 0.09f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, activeSlice.color.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = activeSlice.detailText,
                    style = MaterialTheme.typography.bodySmall,
                    color = DeepNavy,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }
    }
}

@Composable
fun LevelProgressBarRow(
    levelNumber: Int,
    title: String,
    completed: Int,
    total: Int,
    accent: Color,
    onContinueClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val safeTotal = total.coerceAtLeast(1)
    val ratio = if (total == 0) 0f else (completed.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    val pct = (ratio * 100).toInt()

    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(ratio) { revealed = true }

    val animRatio by animateFloatAsState(
        targetValue = if (revealed) ratio else 0f,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "level_bar_$levelNumber"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("level_progress_row_$levelNumber"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = accent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "م$levelNumber",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepNavy,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (total > 0) "$completed/$total ($pct%)" else "قريبًا",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (total > 0 && completed >= total) SuccessGreen else RoyalBlue,
                    fontWeight = FontWeight.Bold
                )
                if (total > 0 && completed >= total) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "مكتمل",
                        tint = SuccessGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
        ) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(
                color = SoftSlateSurface,
                cornerRadius = radius,
                size = size
            )
            if (animRatio > 0f) {
                val fillW = (size.width * animRatio).coerceAtLeast(size.height)
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(accent.copy(alpha = 0.8f), accent)
                    ),
                    cornerRadius = radius,
                    size = Size(fillW, size.height)
                )
            }
        }

        if (total > 0 && completed < total && onContinueClick != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onContinueClick,
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("متابعة دروس المستوى", style = MaterialTheme.typography.labelMedium, color = RoyalBlue)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp), tint = RoyalBlue)
                }
            }
        }
    }
}

@Composable
fun QuizPerformanceBarChart(
    attempts: List<QuizAttempt>,
    selectedIndex: Int,
    onSelectAttempt: (Int) -> Unit,
    onStartQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recentAttempts = remember(attempts) {
        attempts
            .sortedBy { it.createdAt?.seconds ?: 0L }
            .takeLast(7)
    }

    if (recentAttempts.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "لم تخض أي اختبار في معايير الجودة بعد. خض اختبارك الأول ليظهر الرسم البياني لأدائك هنا!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onStartQuiz,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("dashboard_start_first_quiz_btn")
            ) {
                Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("ابدأ أول اختبار جودة الآن")
            }
        }
        return
    }

    var revealed by remember(recentAttempts.size) { mutableStateOf(false) }
    LaunchedEffect(recentAttempts.size) { revealed = true }

    val animProgress by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "quiz_bars_reveal"
    )

    val safeSelected = selectedIndex.coerceIn(0, recentAttempts.lastIndex)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "اضغط على أي عمود لعرض تفاصيل الاختبار (آخر ${recentAttempts.size} محاولات)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .testTag("dashboard_quiz_bar_chart")
        ) {
            // Grid reference lines (100%, 60% pass line, 0%)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 24.dp, bottom = 28.dp)
            ) {
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                drawLine(
                    color = OutlineBlue,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dashEffect
                )
                val passY = size.height * 0.40f // 60% from bottom
                drawLine(
                    color = GoldAccent.copy(alpha = 0.65f),
                    start = Offset(0f, passY),
                    end = Offset(size.width, passY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = dashEffect
                )
                drawLine(
                    color = OutlineBlue,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.2.dp.toPx()
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                recentAttempts.forEachIndexed { idx, attempt ->
                    val pct = attempt.percentage.toInt().coerceIn(0, 100)
                    val isSelected = idx == safeSelected
                    val barColor = when {
                        pct >= 80 -> SuccessGreen
                        pct >= 60 -> TurquoiseAccent
                        else -> WarningAmber
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectAttempt(idx) }
                            .testTag("quiz_bar_$idx"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) DeepNavy else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .width(if (isSelected) 28.dp else 22.dp)
                                    .fillMaxHeight()
                            ) {
                                val barH = (size.height * (pct / 100f) * animProgress)
                                    .coerceAtLeast(if (pct > 0) 6.dp.toPx() else 3.dp.toPx())
                                val topY = size.height - barH
                                drawRoundRect(
                                    color = if (isSelected) barColor else barColor.copy(alpha = 0.72f),
                                    topLeft = Offset(0f, topY),
                                    size = Size(size.width, barH),
                                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "#${idx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) RoyalBlue else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        val selectedAttempt = recentAttempts[safeSelected]
        Surface(
            color = SkyLightTint,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.25f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("selected_quiz_attempt_detail")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = selectedAttempt.quizTitle.ifBlank { "اختبار جودة #${safeSelected + 1}" },
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepNavy,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "الدرجة: ${selectedAttempt.score} من ${selectedAttempt.maxScore}",
                        style = MaterialTheme.typography.bodySmall,
                        color = RoyalBlue
                    )
                }
                Surface(
                    color = if (selectedAttempt.passed) SuccessGreen else WarningAmber,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (selectedAttempt.passed) "اجتياز (${selectedAttempt.percentage}%)" else "يحتاج مراجعة (${selectedAttempt.percentage}%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
