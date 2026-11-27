package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CreamGoldLight
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.IceBackground
import com.example.ui.theme.MintAquaLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyLightTint
import com.example.ui.theme.SoftBlueMist
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.theme.TurquoiseSoft
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object QualityMotivationalPhrases {
    data class PhraseItem(val badge: String, val text: String)

    val all = listOf(
        PhraseItem("ثقافة الجودة", "الجودة ليست مجرد أوراق ومعايير.. الجودة أسلوب حياة نمارسه كل يوم بإخلاص وإتقان."),
        PhraseItem("رسالة تمريض الفيوم", "كل مهارة تتقنها في معمل التمريض أو التدريب الإكلينيكي تصنع فارقًا حقيقيًا في حياة مريض."),
        PhraseItem("تحفيز مستمر", "التميّز رحلة لا تنتهي؛ خطوة صغيرة للتحسين اليوم تقود كلية التمريض إلى الريادة غدًا."),
        PhraseItem("شراكة طلابية", "مشاركتك الواعية في تقييم المقررات وأنشطة الجودة هي صوتك الحقيقي لصناعة مستقبل أفضل."),
        PhraseItem("سفير الجودة", "أنت سفير الجودة في مكانك؛ التزامك بالمعايير يرفع راية كلية التمريض – جامعة الفيوم عاليًا."),
        PhraseItem("الاعتماد الأكاديمي", "معًا نحقق الجودة.. معًا نصنع الفرق نحو اعتماد مؤسسي وبرامجي مستدام.")
    )
}

@Composable
fun ModernAnimatedQualityBackground(
    modifier: Modifier = Modifier,
    includeWatermark: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "qbot_bg_motion")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_pulse"
    )
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val floatProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_float"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(PureWhite, IceBackground, SkyLightTint, MintAquaLight)
                )
            )
            .testTag("modern_animated_quality_background")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Soft pastel luminous ambient glows
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SoftBlueMist.copy(alpha = 0.65f), Color.Transparent)
                ),
                radius = w * 0.55f * pulse,
                center = Offset(w * 0.16f, h * 0.14f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(TurquoiseSoft.copy(alpha = 0.72f), Color.Transparent)
                ),
                radius = w * 0.52f * (2.0f - pulse),
                center = Offset(w * 0.88f, h * 0.34f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CreamGoldLight.copy(alpha = 0.85f), Color.Transparent)
                ),
                radius = w * 0.45f * pulse,
                center = Offset(w * 0.25f, h * 0.84f)
            )

            // 2. Modern dual sine-wave ribbons
            val ribbonPath1 = Path().apply {
                val baseY = h * 0.28f
                moveTo(0f, baseY)
                var x = 0f
                while (x <= w + 24f) {
                    val angle = (x / w) * 2.2f * PI.toFloat() + wavePhase
                    val y = baseY + sin(angle) * (h * 0.032f)
                    lineTo(x, y)
                    x += 24f
                }
            }
            drawPath(
                path = ribbonPath1,
                color = TurquoiseAccent.copy(alpha = 0.13f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            val ribbonPath2 = Path().apply {
                val baseY = h * 0.74f
                moveTo(0f, baseY)
                var x = 0f
                while (x <= w + 24f) {
                    val angle = (x / w) * 1.8f * PI.toFloat() - wavePhase * 0.85f
                    val y = baseY + cos(angle) * (h * 0.036f)
                    lineTo(x, y)
                    x += 24f
                }
            }
            drawPath(
                path = ribbonPath2,
                color = RoyalBlue.copy(alpha = 0.09f),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // 3. Futuristic orbiting concentric geometric rings
            val ringCenter = Offset(w * 0.82f, h * 0.16f)
            val outerRadius = w * 0.16f
            drawCircle(
                color = TurquoiseAccent.copy(alpha = 0.14f),
                radius = outerRadius,
                center = ringCenter,
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawCircle(
                color = GoldAccent.copy(alpha = 0.18f),
                radius = outerRadius * 0.66f,
                center = ringCenter,
                style = Stroke(width = 1.4.dp.toPx())
            )
            val orbitRad = orbitAngle * (PI.toFloat() / 180f)
            val orbDot = Offset(
                ringCenter.x + cos(orbitRad) * outerRadius,
                ringCenter.y + sin(orbitRad) * outerRadius
            )
            drawCircle(
                color = TurquoiseAccent.copy(alpha = 0.45f),
                radius = 5.dp.toPx(),
                center = orbDot
            )

            // 4. Gently rising modern nodes / sparkles
            val seeds = listOf(0.12f, 0.28f, 0.44f, 0.62f, 0.78f, 0.91f)
            seeds.forEachIndexed { idx, xFrac ->
                val yFrac = (1.15f - ((floatProgress + idx * 0.17f) % 1.0f) * 1.3f)
                val cx = w * xFrac + sin(wavePhase + idx) * 14.dp.toPx()
                val cy = h * yFrac
                val nodeColor = when (idx % 3) {
                    0 -> TurquoiseAccent.copy(alpha = 0.24f)
                    1 -> GoldAccent.copy(alpha = 0.24f)
                    else -> RoyalBlue.copy(alpha = 0.16f)
                }
                drawCircle(
                    color = nodeColor,
                    radius = (4 + (idx % 3) * 2).dp.toPx(),
                    center = Offset(cx, cy)
                )
            }
        }

        // Subtle floating Arabic quality keywords in the light backdrop
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp)
                .alpha(0.08f),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("التميّز الأكاديمي", style = MaterialTheme.typography.titleMedium, color = RoyalBlue, fontWeight = FontWeight.Bold)
                Text("التحسين المستمر", style = MaterialTheme.typography.titleMedium, color = TurquoiseAccent, fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("سفراء الجودة", style = MaterialTheme.typography.titleMedium, color = GoldAccent, fontWeight = FontWeight.Bold)
                Text("الجودة ثقافة", style = MaterialTheme.typography.titleMedium, color = RoyalBlue, fontWeight = FontWeight.Bold)
            }
        }

        if (includeWatermark) {
            QaUnitBackgroundWatermark(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
fun QualityEncouragementBanner(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    var phraseIndex by remember { mutableIntStateOf(0) }
    val phrases = QualityMotivationalPhrases.all

    LaunchedEffect(Unit) {
        while (true) {
            delay(4500L)
            phraseIndex = (phraseIndex + 1) % phrases.size
        }
    }

    val current = phrases[phraseIndex]

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { phraseIndex = (phraseIndex + 1) % phrases.size }
            .testTag("quality_encouragement_banner"),
        color = CreamGoldLight,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = if (compact) 8.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = GoldSoft,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "رسالة تحفيزية عن الجودة",
                    tint = GoldAccent,
                    modifier = Modifier
                        .padding(7.dp)
                        .size(if (compact) 16.dp else 20.dp)
                )
            }
            AnimatedContent(
                targetState = current,
                transitionSpec = {
                    (fadeIn(tween(350)) + slideInVertically { it / 3 })
                        .togetherWith(fadeOut(tween(250)) + slideOutVertically { -it / 3 })
                },
                label = "encouragement_phrase_anim",
                modifier = Modifier.weight(1f)
            ) { item ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalBlue,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.text,
                        style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                        color = DeepNavy,
                        fontWeight = FontWeight.Medium,
                        maxLines = if (compact) 2 else 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun QaUnitBackgroundWatermark(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("qa_unit_background_watermark"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(32.dp)
                .alpha(0.08f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_qa_unit_logo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(220.dp)
                    .clip(RoundedCornerShape(24.dp))
            )
        }
    }
}

@Composable
fun QBotFooterSignature(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 20.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DeepNavy),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = PureWhite,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_qa_unit_logo),
                    contentDescription = "شعار وحدة ضمان الجودة – كلية التمريض جامعة الفيوم",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .padding(6.dp)
                        .size(width = 120.dp, height = 84.dp)
                        .testTag("footer_qa_unit_logo")
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "«معًا نحقق الجودة.. معًا نصنع الفرق»",
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.official_signature),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun QBotSectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (icon != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RoyalBlue.copy(alpha = 0.12f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = RoyalBlue,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(22.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun QBotEmptyState(
    title: String,
    message: String,
    icon: ImageVector = Icons.Default.Info,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TurquoiseAccent,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

private const val QBOT_SHARED_URL = "https://ais-pre-iyhsy3mwkf7azuibxuiuxc-837054337960.europe-west2.run.app"

@Composable
fun ShareAppButton(context: Context, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = { shareQBotOnWhatsAppOrApps(context) },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, TurquoiseAccent),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("share_app_button")
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = null,
                tint = TurquoiseAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = "مشاركة عبر واتساب",
                color = RoyalBlue,
                style = MaterialTheme.typography.labelLarge
            )
        }
        OutlinedButton(
            onClick = { copyQBotLink(context) },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GoldAccent),
            modifier = Modifier
                .height(48.dp)
                .testTag("copy_app_link_button")
        ) {
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "نسخ رابط المنصة",
                tint = GoldAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = "نسخ الرابط",
                color = DeepNavy,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

fun copyQBotLink(context: Context) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("Q-BOT Link", QBOT_SHARED_URL))
    Toast.makeText(context, "تم نسخ رابط المنصة لمشاركته مجانًا", Toast.LENGTH_SHORT).show()
}

fun shareQBotOnWhatsAppOrApps(context: Context) {
    val shareText = """
        ✨ منصة Q-BOT – سفير الجودة الذكي ✨
        كلية التمريض – جامعة الفيوم
        «معًا نحقق الجودة.. معًا نصنع الفرق»
        
        انضم الآن للتعرف على معايير الجودة والاعتماد، تصفح مكتبة الجودة، وشارك في تحديات سفراء الجودة!
        
        🔗 رابط فتح ومشاركة المنصة:
        $QBOT_SHARED_URL
    """.trimIndent()
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Q-BOT – سفير الجودة الذكي")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة منصة Q-BOT"))
}
