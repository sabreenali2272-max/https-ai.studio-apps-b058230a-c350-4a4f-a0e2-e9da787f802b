package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AcademicRole
import com.example.data.model.AmbassadorLevels
import com.example.data.model.ChatSession
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LearningLesson
import com.example.data.model.LessonProgress
import com.example.data.model.LibraryDocument
import com.example.data.model.QaEntry
import com.example.data.model.QualityTopic
import com.example.data.model.Quiz
import com.example.data.model.QuizAttempt
import com.example.data.model.UserProfile
import com.example.ui.components.DonutSlice
import com.example.ui.components.LevelProgressBarRow
import com.example.ui.components.QBotFooterSignature
import com.example.ui.components.QBotSectionHeader
import com.example.ui.components.QualityAmbassadorBadgeChip
import com.example.ui.components.QualityProgressDonutChart
import com.example.ui.components.QuizPerformanceBarChart
import com.example.ui.theme.CreamGoldLight
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MintAquaLight
import com.example.ui.theme.OutlineBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyLightTint
import com.example.ui.theme.SoftSlateSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.theme.TurquoiseSoft

private data class QualityAchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accent: Color,
    val current: Int,
    val target: Int
) {
    val unlocked: Boolean get() = current >= target
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressDashboardScreen(
    isAdmin: Boolean,
    userProfile: UserProfile?,
    lessons: List<LearningLesson>,
    lessonProgress: List<LessonProgress>,
    leaderboard: List<LeaderboardEntry>,
    documents: List<LibraryDocument>,
    quizzes: List<Quiz>,
    topics: List<QualityTopic>,
    qaEntries: List<QaEntry>,
    userChatSessions: List<ChatSession>,
    userAttempts: List<QuizAttempt>,
    adminAllChatSessions: List<ChatSession>,
    adminAllAttempts: List<QuizAttempt>,
    onNavigateToLearning: () -> Unit,
    onNavigateToQuizzes: () -> Unit
) {
    val context = LocalContext.current
    val favCount = remember(context) {
        val prefs = context.applicationContext.getSharedPreferences("qbot_library_prefs", Context.MODE_PRIVATE)
        prefs.getStringSet("favorite_standard_ids", emptySet())?.size ?: 0
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedDonutSlice by rememberSaveable { mutableIntStateOf(0) }
    var selectedQuizBar by rememberSaveable { mutableIntStateOf(0) }
    var selectedBadgeId by rememberSaveable { mutableStateOf<String?>(null) }

    val completedLessonIds = remember(lessonProgress) { lessonProgress.map { it.lessonId }.toSet() }
    val completedLessonsCount = remember(lessons, completedLessonIds) {
        if (lessons.isEmpty()) completedLessonIds.size else lessons.count { completedLessonIds.contains(it.id) }
    }
    val passedQuizIds = remember(userAttempts) {
        userAttempts.filter { it.passed }.map { it.quizId.ifBlank { it.quizTitle } }.toSet()
    }
    val userPoints = (userProfile?.points ?: 0L).toInt()
    val userLevel = AmbassadorLevels.levelForPoints(userPoints)
    val levelInfo = AmbassadorLevels.infoForLevel(userLevel)
    val nextLevelInfo = AmbassadorLevels.all.firstOrNull { it.level == userLevel + 1 }

    val userRank = remember(leaderboard, userProfile) {
        val uid = userProfile?.userId.orEmpty()
        val idx = leaderboard.indexOfFirst { it.userId == uid || it.id == uid }
        if (idx >= 0) idx + 1 else null
    }

    val totalLessons = lessons.size
    val totalQuizzes = quizzes.size
    val overallPercent = remember(completedLessonsCount, totalLessons, passedQuizIds.size, totalQuizzes, userPoints) {
        val lessonRatio = if (totalLessons > 0) completedLessonsCount.toFloat() / totalLessons else 0f
        val quizRatio = if (totalQuizzes > 0) passedQuizIds.size.toFloat() / totalQuizzes else 0f
        val pointsRatio = (userPoints.toFloat() / 450f).coerceIn(0f, 1f)
        (((lessonRatio * 0.40f) + (quizRatio * 0.35f) + (pointsRatio * 0.25f)) * 100f).toInt().coerceIn(0, 100)
    }

    val donutSlices = remember(completedLessonsCount, passedQuizIds.size, userChatSessions.size, favCount) {
        listOf(
            DonutSlice(
                label = "الدروس",
                value = completedLessonsCount,
                color = TurquoiseAccent,
                detailText = "أتممت $completedLessonsCount من أصل $totalLessons درسًا في معايير الجودة."
            ),
            DonutSlice(
                label = "الاختبارات",
                value = passedQuizIds.size,
                color = RoyalBlue,
                detailText = "اجتزت ${passedQuizIds.size} اختبارًا من أصل $totalQuizzes اختبار جودة متاح."
            ),
            DonutSlice(
                label = "المحادثات",
                value = userChatSessions.size,
                color = GoldAccent,
                detailText = "أجريت ${userChatSessions.size} جلسة استشارة معرفية مع المساعد الذكي Q-BOT."
            ),
            DonutSlice(
                label = "المفضلة",
                value = favCount,
                color = SuccessGreen,
                detailText = "حفظت $favCount معيار جودة في قائمة المفضلة للرجوع السريع بالمكتبة."
            )
        )
    }

    val badges = remember(completedLessonsCount, favCount, userChatSessions.size, userAttempts, userPoints, userLevel) {
        val bestScore = userAttempts.maxOfOrNull { it.percentage.toInt() } ?: 0
        listOf(
            QualityAchievementBadge(
                id = "first_step",
                title = "بداية سفير الجودة",
                description = "إتمام أول درس أو نشاط تطبيقي في معايير الجودة",
                icon = Icons.Default.School,
                accent = TurquoiseAccent,
                current = completedLessonsCount,
                target = 1
            ),
            QualityAchievementBadge(
                id = "standards_collector",
                title = "باحث المعايير",
                description = "حفظ 3 معايير جودة في المفضلة داخل مكتبة الجودة",
                icon = Icons.Default.Favorite,
                accent = RoyalBlue,
                current = favCount,
                target = 3
            ),
            QualityAchievementBadge(
                id = "smart_inquirer",
                title = "محاور الجودة الذكي",
                description = "بدء 3 جلسات نقاش واستفسار مع Q-BOT",
                icon = Icons.AutoMirrored.Filled.Chat,
                accent = GoldAccent,
                current = userChatSessions.size,
                target = 3
            ),
            QualityAchievementBadge(
                id = "quiz_master",
                title = "متفوق التقييم",
                description = "تحقيق نسبة 80% فأكثر في أي اختبار من اختبارات الجودة",
                icon = Icons.Default.Stars,
                accent = SuccessGreen,
                current = bestScore,
                target = 80
            ),
            QualityAchievementBadge(
                id = "path_explorer",
                title = "مستكشف المسار",
                description = "إتمام 4 دروس تطبيقية عبر مستويات الجودة",
                icon = Icons.Default.MenuBook,
                accent = TurquoiseAccent,
                current = completedLessonsCount,
                target = 4
            ),
            QualityAchievementBadge(
                id = "ambassador_certified",
                title = "سفير الجودة المعتمد",
                description = "الوصول إلى المستوى الرابع (450 نقطة جودة)",
                icon = Icons.Default.Verified,
                accent = GoldAccent,
                current = userPoints,
                target = 450
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("progress_dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            QBotSectionHeader(
                title = stringResource(R.string.dashboard_title),
                subtitle = stringResource(R.string.dashboard_subtitle),
                icon = Icons.Default.Analytics,
                modifier = Modifier.widthIn(max = 760.dp)
            )
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, OutlineBlue)
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = RoyalBlue
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("تقدمي وإنجازاتي", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("dashboard_tab_progress")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("إحصائيات المنصة", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("dashboard_tab_platform")
                    )
                }
            }
        }

        if (selectedTab == 0) {
            // 1. Ambassador Level & Next Milestone Hero Card
            item {
                val levelProgressFraction = if (nextLevelInfo == null) {
                    1f
                } else {
                    val span = (nextLevelInfo.minPoints - levelInfo.minPoints).coerceAtLeast(1)
                    ((userPoints - levelInfo.minPoints).toFloat() / span.toFloat()).coerceIn(0f, 1f)
                }
                var heroRevealed by remember { mutableStateOf(false) }
                LaunchedEffect(levelProgressFraction) { heroRevealed = true }
                val animLevelRatio by animateFloatAsState(
                    targetValue = if (heroRevealed) levelProgressFraction else 0f,
                    animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
                    label = "hero_level_progress"
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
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
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = userProfile?.displayName?.ifBlank { "سفير الجودة" } ?: "سفير الجودة",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = DeepNavy,
                                            fontWeight = FontWeight.Bold
                                        )
                                        QualityAmbassadorBadgeChip(points = userPoints.toLong(), compact = true)
                                    }
                                    Text(
                                        text = "${AcademicRole.fromCode(userProfile?.academicRole).arabicLabel} • المستوى $userLevel: ${levelInfo.title}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RoyalBlue,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Surface(
                                    color = GoldSoft,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = if (userRank != null) "المركز #$userRank" else "$userPoints نقطة",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = DeepNavy,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(14.dp)
                            ) {
                                val r = CornerRadius(size.height / 2f, size.height / 2f)
                                drawRoundRect(color = SoftSlateSurface, cornerRadius = r, size = size)
                                if (animLevelRatio > 0f) {
                                    drawRoundRect(
                                        brush = Brush.horizontalGradient(listOf(TurquoiseAccent, RoyalBlue, GoldAccent)),
                                        cornerRadius = r,
                                        size = Size((size.width * animLevelRatio).coerceAtLeast(size.height), size.height)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "رصيدك الحالي: $userPoints نقطة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepNavy,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (nextLevelInfo != null) {
                                        "المتبقي للمستوى ${nextLevelInfo.level}: ${(nextLevelInfo.minPoints - userPoints).coerceAtLeast(0)} نقطة"
                                    } else {
                                        "أتممت أعلى مستوى لسفراء الجودة!"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalBlue
                                )
                            }
                        }
                    }
                }
            }

            // 2. 2x2 KPI Summary Cards
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DashboardKpiCard(
                            title = "نقاط الجودة",
                            value = "$userPoints",
                            icon = Icons.Default.EmojiEvents,
                            accent = GoldAccent,
                            modifier = Modifier.weight(1f)
                        )
                        DashboardKpiCard(
                            title = "الدروس المكتملة",
                            value = "$completedLessonsCount / ${totalLessons.coerceAtLeast(completedLessonsCount)}",
                            icon = Icons.Default.School,
                            accent = TurquoiseAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DashboardKpiCard(
                            title = "اختبارات مجتازة",
                            value = "${passedQuizIds.size} / ${totalQuizzes.coerceAtLeast(passedQuizIds.size)}",
                            icon = Icons.Default.Quiz,
                            accent = RoyalBlue,
                            modifier = Modifier.weight(1f)
                        )
                        DashboardKpiCard(
                            title = "معايير المفضلة",
                            value = "$favCount",
                            icon = Icons.Default.Favorite,
                            accent = SuccessGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Interactive Donut Chart (Activity & Study Distribution)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, TurquoiseAccent.copy(alpha = 0.25f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QBotSectionHeader(
                            title = "توزيع إنجازاتك في الجودة",
                            subtitle = "اضغط على أي فئة لعرض ملخص نشاطك",
                            icon = Icons.Default.AutoAwesome
                        )
                        QualityProgressDonutChart(
                            slices = donutSlices,
                            overallPercent = overallPercent,
                            centerSubtitle = "الإنجاز الكلي",
                            selectedIndex = selectedDonutSlice,
                            onSelectSlice = { selectedDonutSlice = it }
                        )
                    }
                }
            }

            // 4. 4-Level Quality Standards Study Bar Chart
            item {
                val levelAccents = listOf(TurquoiseAccent, RoyalBlue, GoldAccent, SuccessGreen)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.2f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        QBotSectionHeader(
                            title = "التقدم في دراسة معايير الجودة",
                            subtitle = "نسبة إنجازك في المستويات الأربعة لمسار سفير الجودة",
                            icon = Icons.Default.TrendingUp
                        )
                        AmbassadorLevels.all.forEachIndexed { idx, lvl ->
                            val lvlLessons = lessons.filter { it.levelNumber.toInt() == lvl.level }
                            val done = lvlLessons.count { completedLessonIds.contains(it.id) }
                            LevelProgressBarRow(
                                levelNumber = lvl.level,
                                title = lvl.title,
                                completed = done,
                                total = lvlLessons.size,
                                accent = levelAccents[idx % levelAccents.size],
                                onContinueClick = onNavigateToLearning
                            )
                        }
                    }
                }
            }

            // 5. Quiz Performance Bar Chart
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.2f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QBotSectionHeader(
                            title = "تطور أدائك في اختبارات المعايير",
                            subtitle = "الخط الذهبي المتقطع يمثل حد الاجتياز (60%)",
                            icon = Icons.Default.Quiz
                        )
                        QuizPerformanceBarChart(
                            attempts = userAttempts,
                            selectedIndex = selectedQuizBar,
                            onSelectAttempt = { selectedQuizBar = it },
                            onStartQuiz = onNavigateToQuizzes
                        )
                    }
                }
            }

            // 6. Interactive Achievements & Badges Grid
            item {
                val unlockedCount = badges.count { it.unlocked }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QBotSectionHeader(
                            title = "أوسمة سفير الجودة ($unlockedCount / ${badges.size})",
                            subtitle = "اضغط على أي وسام لمعرفة متطلبات الحصول عليه",
                            icon = Icons.Default.EmojiEvents
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            maxItemsInEachRow = 2
                        ) {
                            badges.forEach { badge ->
                                val isSelected = selectedBadgeId == badge.id
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            selectedBadgeId = if (isSelected) null else badge.id
                                        }
                                        .testTag("achievement_badge_${badge.id}"),
                                    color = when {
                                        badge.unlocked -> SuccessSoft.copy(alpha = 0.7f)
                                        isSelected -> SkyLightTint
                                        else -> SoftSlateSurface.copy(alpha = 0.65f)
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (badge.unlocked) badge.accent.copy(alpha = 0.6f) else OutlineBlue
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (badge.unlocked) badge.accent.copy(alpha = 0.18f)
                                                        else OutlineBlue.copy(alpha = 0.5f)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = badge.icon,
                                                    contentDescription = badge.title,
                                                    tint = if (badge.unlocked) badge.accent else DeepNavy.copy(alpha = 0.45f),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Icon(
                                                imageVector = if (badge.unlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                                                contentDescription = if (badge.unlocked) "وسام مكتمل" else "قيد التقدم",
                                                tint = if (badge.unlocked) SuccessGreen else DeepNavy.copy(alpha = 0.4f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = badge.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = DeepNavy,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (badge.unlocked) "تم الإنجاز بنجاح" else "${badge.current.coerceAtMost(badge.target)} / ${badge.target}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (badge.unlocked) SuccessGreen else RoyalBlue,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        val activeBadge = badges.firstOrNull { it.id == selectedBadgeId }
                        AnimatedVisibility(visible = activeBadge != null) {
                            if (activeBadge != null) {
                                Surface(
                                    color = CreamGoldLight,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${activeBadge.title}: ${activeBadge.description}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DeepNavy,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Platform Statistics Tab (preserving & enhancing AnalyticsScreen)
            val chats = if (isAdmin) adminAllChatSessions else userChatSessions
            val attempts = if (isAdmin) adminAllAttempts else userAttempts
            val avgPct = if (attempts.isEmpty()) null else (attempts.sumOf { it.percentage } / attempts.size)
            val topTopics = topics.filter { it.requestCount > 0 }.sortedByDescending { it.requestCount }.take(5)
            val maxTopicCount = (topTopics.maxOfOrNull { it.requestCount } ?: 1L).coerceAtLeast(1L)
            val topQuestions = qaEntries.filter { it.askCount > 0 }.sortedByDescending { it.askCount }.take(5)

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DashboardKpiCard("سفراء الجودة", "${leaderboard.size}", Icons.Default.Verified, RoyalBlue, Modifier.weight(1f))
                        DashboardKpiCard(
                            if (isAdmin) "إجمالي المحادثات" else "محادثاتك المسجلة",
                            "${chats.size}",
                            Icons.AutoMirrored.Filled.Chat,
                            TurquoiseAccent,
                            Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DashboardKpiCard("وثائق المكتبة", "${documents.size}", Icons.Default.MenuBook, GoldAccent, Modifier.weight(1f))
                        DashboardKpiCard(
                            "متوسط الاختبارات",
                            avgPct?.let { "$it%" } ?: "--",
                            Icons.Default.Quiz,
                            SuccessGreen,
                            Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("أكثر معايير وموضوعات الجودة طلبًا", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = RoyalBlue)
                        if (topTopics.isEmpty()) {
                            Text("لا توجد طلبات مسجلة على الموضوعات بعد.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            topTopics.forEach { topic ->
                                val ratio = (topic.requestCount.toFloat() / maxTopicCount.toFloat()).coerceIn(0.08f, 1f)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(topic.title, style = MaterialTheme.typography.bodyMedium, color = DeepNavy, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${topic.requestCount} طلب", style = MaterialTheme.typography.labelMedium, color = TurquoiseAccent, fontWeight = FontWeight.Bold)
                                    }
                                    Canvas(modifier = Modifier.fillMaxWidth().height(8.dp)) {
                                        val r = CornerRadius(size.height / 2f, size.height / 2f)
                                        drawRoundRect(color = SoftSlateSurface, cornerRadius = r, size = size)
                                        drawRoundRect(color = TurquoiseAccent, cornerRadius = r, size = Size(size.width * ratio, size.height))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("أكثر الأسئلة شيوعًا", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = RoyalBlue)
                        if (topQuestions.isEmpty()) {
                            Text("لا توجد بيانات كافية للأسئلة الشائعة بعد.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            topQuestions.forEach { q ->
                                Text("• ${q.question} (${q.askCount} مرة)", style = MaterialTheme.typography.bodyMedium, color = DeepNavy)
                            }
                        }
                    }
                }
            }
        }

        item {
            QBotFooterSignature(modifier = Modifier.widthIn(max = 760.dp))
        }
    }
}

@Composable
private fun DashboardKpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepNavy,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}
