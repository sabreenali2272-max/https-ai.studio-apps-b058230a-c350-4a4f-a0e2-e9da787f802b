package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AcademicRole
import com.example.data.model.AmbassadorLevels
import com.example.data.model.Announcement
import com.example.data.model.UserProfile
import com.example.ui.components.DailyQualityTipCard
import com.example.ui.components.DailyQuickQuestion
import com.example.ui.components.DailyQuickQuizAnswerState
import com.example.ui.components.DailyQuickQuizCard
import com.example.ui.components.QBotFooterSignature
import com.example.ui.components.QBotSectionHeader
import com.example.ui.components.QualityAmbassadorBadgeChip
import com.example.ui.components.QualityEncouragementBanner
import com.example.ui.components.ShareAppButton
import com.example.ui.theme.CreamGoldLight
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MintAquaLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyLightTint
import com.example.ui.theme.SoftBlueMist
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.theme.TurquoiseSoft
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    userProfile: UserProfile?,
    announcements: List<Announcement>,
    isAdmin: Boolean,
    dailyQuickQuizState: DailyQuickQuizAnswerState,
    onSubmitDailyQuickQuiz: (Long, Int, DailyQuickQuestion) -> Unit,
    onStartChatWithQuestion: (String) -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToQuizzes: () -> Unit,
    onNavigateToLibrary: () -> Unit,
    onNavigateToChallenges: () -> Unit,
    onNavigateToQaUnit: () -> Unit,
    onNavigateToLearning: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToGlossary: () -> Unit,
    onNavigateToUserGuide: () -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    val context = LocalContext.current
    var quickInput by remember { mutableStateOf("") }
    val activeAnnouncements = remember(announcements) { announcements.filter { it.active } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Light & Animated Hero Header with Q-BOT Mascot, Logo, Slogan, Welcome Message & Encouraging Quality Phrases
        item {
            val heroTransition = rememberInfiniteTransition(label = "hero_bot_anim")
            val auraPulse by heroTransition.animateFloat(
                initialValue = 0.90f,
                targetValue = 1.12f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 3200, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "aura_pulse"
            )
            val heroWave by heroTransition.animateFloat(
                initialValue = 0f,
                targetValue = (2f * PI).toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 7500, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "hero_wave"
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                shape = RoundedCornerShape(26.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                border = BorderStroke(1.dp, TurquoiseAccent.copy(alpha = 0.28f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PureWhite, SkyLightTint, MintAquaLight, CreamGoldLight)
                            )
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_fayoum_banner_1795539757034),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.08f,
                        modifier = Modifier.matchParentSize()
                    )
                    // Futuristic light animated waves & orbiting rings inside bot card
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val w = size.width
                        val h = size.height

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(TurquoiseSoft.copy(alpha = 0.85f), Color.Transparent)
                            ),
                            radius = w * 0.36f * auraPulse,
                            center = Offset(w * 0.84f, h * 0.24f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(SoftBlueMist.copy(alpha = 0.75f), Color.Transparent)
                            ),
                            radius = w * 0.32f * (2f - auraPulse),
                            center = Offset(w * 0.14f, h * 0.82f)
                        )

                        val wave = Path().apply {
                            val baseY = h * 0.68f
                            moveTo(0f, baseY)
                            var x = 0f
                            while (x <= w + 20f) {
                                val y = baseY + sin((x / w) * 2.4f * PI.toFloat() + heroWave) * 10.dp.toPx()
                                lineTo(x, y)
                                x += 20f
                            }
                        }
                        drawPath(
                            path = wave,
                            color = TurquoiseAccent.copy(alpha = 0.16f),
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )

                        val orbitCenter = Offset(w * 0.14f, h * 0.20f)
                        drawCircle(
                            color = GoldAccent.copy(alpha = 0.22f),
                            radius = 34.dp.toPx(),
                            center = orbitCenter,
                            style = Stroke(width = 1.4.dp.toPx())
                        )
                        drawCircle(
                            color = TurquoiseAccent.copy(alpha = 0.45f),
                            radius = 4.dp.toPx(),
                            center = Offset(
                                orbitCenter.x + cos(heroWave) * 34.dp.toPx(),
                                orbitCenter.y + sin(heroWave) * 34.dp.toPx()
                            )
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(104.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                TurquoiseAccent.copy(alpha = 0.32f * auraPulse),
                                                GoldAccent.copy(alpha = 0.18f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(92.dp)
                                        .clip(CircleShape)
                                        .border(2.5.dp, GoldAccent, CircleShape)
                                        .testTag("home_qbot_mascot")
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_qbot_mascot_1795539756272),
                                        contentDescription = stringResource(R.string.cd_qbot_mascot),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_app_icon_qbot_1795539756663),
                                        contentDescription = "شعار Q-BOT",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(1.dp, GoldAccent.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                                            .testTag("home_qbot_logo")
                                    )
                                    Text(
                                        text = "Q-BOT",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = DeepNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        color = GoldSoft,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = "سفير الجودة",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = DeepNavy,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(R.string.app_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RoyalBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    color = TurquoiseSoft,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = stringResource(R.string.app_slogan),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DeepNavy,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            color = PureWhite.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.16f))
                        ) {
                            Text(
                                text = stringResource(R.string.welcome_message),
                                style = MaterialTheme.typography.bodyLarge,
                                color = DeepNavy,
                                modifier = Modifier.padding(14.dp)
                            )
                        }

                        QualityEncouragementBanner()

                        // User Ambassador Progress Bar (tappable to open Progress Dashboard)
                        if (userProfile != null) {
                            val levelInfo = AmbassadorLevels.infoForLevel(userProfile.level.toInt())
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onNavigateToAnalytics)
                                    .padding(vertical = 4.dp)
                                    .testTag("home_hero_progress_shortcut"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "مرحبًا ${userProfile.displayName} (${AcademicRole.fromCode(userProfile.academicRole).arabicLabel})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DeepNavy,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    QualityAmbassadorBadgeChip(points = userProfile.points, compact = true)
                                    Surface(
                                        color = TurquoiseAccent,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = "${userProfile.points} نقطة • ${levelInfo.title}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PureWhite,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Daily Quality Tip Card (auto-rotates every 24 hours)
        item {
            DailyQualityTipCard(
                onAskQBotAboutTip = onStartChatWithQuestion,
                modifier = Modifier.widthIn(max = 760.dp)
            )
        }

        // 3. Daily Quick Quality Quiz Card (1 daily accreditation question + instant points)
        item {
            DailyQuickQuizCard(
                answerState = dailyQuickQuizState,
                onSubmitAnswer = onSubmitDailyQuickQuiz,
                onAskQBot = onStartChatWithQuestion,
                modifier = Modifier.widthIn(max = 760.dp)
            )
        }

        // 4. Interactive Quick Chat Box right on Home Screen
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QBotSectionHeader(
                        title = "اسأل Q-BOT مباشرة",
                        subtitle = "يفهم الفصحى واللهجة المصرية ويستشهد بوثائق مكتبة الجودة",
                        icon = Icons.Default.AutoAwesome
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = quickInput,
                            onValueChange = { quickInput = it },
                            placeholder = { Text("اكتب سؤالك عن الجودة أو الاعتماد هنا...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_quick_chat_input")
                        )
                        IconButton(
                            onClick = {
                                if (quickInput.isNotBlank()) {
                                    onStartChatWithQuestion(quickInput)
                                    quickInput = ""
                                } else {
                                    onNavigateToChat()
                                }
                            },
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(RoyalBlue)
                                .testTag("home_quick_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "إرسال السؤال",
                                tint = PureWhite
                            )
                        }
                    }

                    Button(
                        onClick = onNavigateToChat,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("home_start_chat_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("ابدأ المحادثة مع Q-BOT", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }

        // 3. Primary Large Action Buttons Grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QBotSectionHeader(
                    title = "خدمات المنصة التفاعلية",
                    subtitle = "اختر القسم المناسب للوصول السريع"
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    maxItemsInEachRow = 2
                ) {
                    HomeActionTile(
                        title = "اختبر معلوماتك",
                        subtitle = "اختبارات قصيرة وتصحيح فوري",
                        icon = Icons.Default.Quiz,
                        accent = TurquoiseAccent,
                        onClick = onNavigateToQuizzes,
                        testTag = "home_btn_quiz",
                        modifier = Modifier.weight(1f)
                    )
                    HomeActionTile(
                        title = "مكتبة الجودة",
                        subtitle = "أدلة NAQAAE ومعايير التمريض",
                        icon = Icons.Default.MenuBook,
                        accent = RoyalBlue,
                        onClick = onNavigateToLibrary,
                        testTag = "home_btn_library",
                        modifier = Modifier.weight(1f)
                    )
                    HomeActionTile(
                        title = "التحديات والمسابقات",
                        subtitle = "Q-BOT CHALLENGE والشهادات",
                        icon = Icons.Default.EmojiEvents,
                        accent = GoldAccent,
                        onClick = onNavigateToChallenges,
                        testTag = "home_btn_challenges",
                        modifier = Modifier.weight(1f)
                    )
                    HomeActionTile(
                        title = "وحدة ضمان الجودة",
                        subtitle = "الرسالة والأهداف ودور الطلاب",
                        icon = Icons.Default.Verified,
                        accent = DeepNavy,
                        onClick = onNavigateToQaUnit,
                        testTag = "home_btn_qa_unit",
                        modifier = Modifier.weight(1f)
                    )
                    HomeActionTile(
                        title = "مسارات التعلم",
                        subtitle = "4 مستويات لتصبح سفير الجودة",
                        icon = Icons.Default.School,
                        accent = RoyalBlue,
                        onClick = onNavigateToLearning,
                        testTag = "home_btn_learning",
                        modifier = Modifier.weight(1f)
                    )
                    HomeActionTile(
                        title = "لوحة الإنجازات والتقدم",
                        subtitle = "رسوم بيانية لتقدمك في المعايير",
                        icon = Icons.Default.Analytics,
                        accent = TurquoiseAccent,
                        onClick = onNavigateToAnalytics,
                        testTag = "home_btn_analytics",
                        modifier = Modifier.weight(1f)
                    )
                    HomeActionTile(
                        title = "قاموس المصطلحات",
                        subtitle = "مصطلحات الجودة والاعتماد ببساطة",
                        icon = Icons.Default.AutoStories,
                        accent = GoldAccent,
                        onClick = onNavigateToGlossary,
                        testTag = "home_btn_glossary",
                        modifier = Modifier.weight(1f)
                    )
                    HomeActionTile(
                        title = "دليل المستخدم",
                        subtitle = "خطوات سهلة لاستخدام كل الميزات",
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        accent = RoyalBlue,
                        onClick = onNavigateToUserGuide,
                        testTag = "home_btn_user_guide",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Separate Admin Dashboard button ONLY visible to authorized Admin
                AnimatedVisibility(visible = isAdmin) {
                    Button(
                        onClick = onNavigateToAdmin,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = DeepNavy
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .height(54.dp)
                            .testTag("home_btn_admin_dashboard")
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "لوحة الإدارة الخاصة (صابرين علي عبدالمجيد)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 4. Announcements from QA Unit
        if (activeAnnouncements.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QBotSectionHeader(
                        title = "إعلانات وتنبيهات وحدة ضمان الجودة",
                        icon = Icons.Default.Campaign
                    )
                    activeAnnouncements.take(3).forEach { ann ->
                        val badgeColor = when (ann.priority) {
                            "urgent" -> MaterialTheme.colorScheme.error
                            "important" -> GoldAccent
                            else -> TurquoiseAccent
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        color = badgeColor.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = when (ann.priority) {
                                                "urgent" -> "عاجل"
                                                "important" -> "مهم"
                                                else -> "تنبيه"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = badgeColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = ann.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = ann.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. WhatsApp Share & Official Footer Signature
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ShareAppButton(context = context, modifier = Modifier.fillMaxWidth())
                QBotFooterSignature()
            }
        }
    }
}

@Composable
private fun HomeActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .heightIn(min = 116.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.14f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(22.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
