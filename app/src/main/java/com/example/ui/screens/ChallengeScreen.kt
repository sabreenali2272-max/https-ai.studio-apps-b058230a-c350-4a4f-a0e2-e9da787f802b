package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AcademicRole
import com.example.data.model.AmbassadorLevels
import com.example.data.model.LeaderboardEntry
import com.example.data.model.Quiz
import com.example.data.model.QuizAttempt
import com.example.data.model.TeamChallenge
import com.example.data.model.UserProfile
import com.example.ui.components.DailyQuickQuestion
import com.example.ui.components.DailyQuickQuizAnswerState
import com.example.ui.components.DailyQuickQuizCard
import com.example.ui.components.QBotEmptyState
import com.example.ui.components.QBotSectionHeader
import com.example.ui.components.QualityAmbassadorBadgeChip
import com.example.ui.components.QualityAmbassadorProfileCard
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorSoft
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.viewmodel.ActiveQuizState

@Composable
fun ChallengeScreen(
    quizzes: List<Quiz>,
    teamChallenges: List<TeamChallenge>,
    leaderboard: List<LeaderboardEntry>,
    userProfile: UserProfile?,
    userAttempts: List<QuizAttempt>,
    activeQuiz: ActiveQuizState?,
    feedbackMessage: String?,
    dailyQuickQuizState: DailyQuickQuizAnswerState,
    onSubmitDailyQuickQuiz: (Long, Int, DailyQuickQuestion) -> Unit,
    onAskQBot: (String) -> Unit,
    onStartQuiz: (Quiz) -> Unit,
    onSelectOption: (String) -> Unit,
    onNextQuestion: () -> Unit,
    onExitQuiz: () -> Unit,
    onContributeTeam: (String) -> Unit,
    onPrintCertificate: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    if (activeQuiz != null) {
        ActiveQuizRunner(
            state = activeQuiz,
            onSelectOption = onSelectOption,
            onNext = onNextQuestion,
            onExit = onExitQuiz
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("الاختبارات") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("تحديات جماعية") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("النقاط والشهادة") })
        }

        if (feedbackMessage != null) {
            Surface(
                color = GoldSoft,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(feedbackMessage, color = DeepNavy, modifier = Modifier.padding(12.dp))
            }
        }

        when (selectedTab) {
            0 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    DailyQuickQuizCard(
                        answerState = dailyQuickQuizState,
                        onSubmitAnswer = onSubmitDailyQuickQuiz,
                        onAskQBot = onAskQBot
                    )
                }
                item {
                    QBotSectionHeader(
                        title = "Q-BOT CHALLENGE",
                        subtitle = "اختيار من متعدد • صح أو خطأ • اكتشف الخطأ • أكمل • مواقف تطبيقية",
                        icon = Icons.Default.Quiz
                    )
                }
                if (quizzes.isEmpty()) {
                    item {
                        QBotEmptyState(
                            title = "لا توجد اختبارات مضافة بعد",
                            message = "يمكن لإدارة الجودة إضافة اختبارات متنوعة من لوحة الإدارة."
                        )
                    }
                } else {
                    items(quizzes, key = { it.id }) { quiz ->
                        QuizCard(quiz = quiz, onStart = { onStartQuiz(quiz) })
                    }
                }
            }

            1 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    QBotSectionHeader(
                        title = "التحديات الجماعية للفرق",
                        subtitle = "ساهم بنقاطك لدعم فريقك في نشر ثقافة الجودة بالكلية",
                        icon = Icons.Default.Groups
                    )
                }
                if (teamChallenges.isEmpty()) {
                    item {
                        QBotEmptyState(
                            title = "لا توجد تحديات جماعية حاليًا",
                            message = "سيتم الإعلان عن التحديات الجماعية من وحدة ضمان الجودة."
                        )
                    }
                } else {
                    items(teamChallenges, key = { it.id }) { tc ->
                        val progress = (tc.currentScore.toFloat() / tc.targetScore.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(tc.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("الفريق: ${tc.teamName} • المحور: ${tc.topicCategory}", style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = TurquoiseAccent
                                )
                                Text(
                                    text = "${tc.currentScore} / ${tc.targetScore} نقطة • عدد المشاركين: ${tc.participantCount}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Button(
                                    onClick = { onContributeTeam(tc.id) },
                                    enabled = tc.active,
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (tc.active) "سجل مشاركة ودعّم الفريق (+20 نقطة)" else "انتهى التحدي")
                                }
                            }
                        }
                    }
                }
            }

            2 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    val uid = userProfile?.userId.orEmpty()
                    val rankIdx = leaderboard.indexOfFirst { it.userId == uid || it.id == uid }
                    QualityAmbassadorProfileCard(
                        userProfile = userProfile,
                        userAttempts = userAttempts,
                        rank = if (rankIdx >= 0) rankIdx + 1 else null
                    )
                }

                item {
                    val points = userProfile?.points ?: 0L
                    val levelInfo = AmbassadorLevels.infoForLevel((userProfile?.level ?: 1L).toInt())
                    val eligibleForCert = points >= 20L || userAttempts.any { it.passed }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.5.dp, GoldAccent),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_certificate_seal_1795539757503),
                                contentDescription = "شعار شهادة الجودة",
                                modifier = Modifier.size(92.dp)
                            )
                            Text("شهادة مشاركة في نشر ثقافة الجودة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(
                                text = "رصيدك الحالي: $points نقطة • المستوى: ${levelInfo.title}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = RoyalBlue
                            )
                            Button(
                                onClick = onPrintCertificate,
                                enabled = eligibleForCert,
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = DeepNavy),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("print_certificate_button")
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null)
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    if (eligibleForCert) "طباعة / حفظ الشهادة بصيغة PDF"
                                    else "أتمّ اختبارًا واحدًا أو اجمع 20 نقطة لفتح الشهادة"
                                )
                            }
                        }
                    }
                }

                item {
                    QBotSectionHeader(
                        title = "لوحة سفراء الجودة (${leaderboard.size})",
                        icon = Icons.Default.EmojiEvents
                    )
                }

                items(leaderboard.take(20), key = { it.id }) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(entry.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    QualityAmbassadorBadgeChip(points = entry.points, compact = true)
                                }
                                Text(
                                    text = "${AcademicRole.fromCode(entry.academicRole).arabicLabel} • ${AmbassadorLevels.infoForLevel(entry.level.toInt()).title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(color = GoldSoft, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = "${entry.points} نقطة",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DeepNavy,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizCard(quiz: Quiz, onStart: () -> Unit) {
    val diffArabic = when (quiz.difficulty) {
        "hard" -> "متقدم"
        "medium" -> "متوسط"
        else -> "مبتدئ"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.16f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = TurquoiseAccent.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                    Text(quiz.topicCategory, style = MaterialTheme.typography.labelMedium, color = RoyalBlue, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
                Text("المستوى: $diffArabic • ${quiz.questionCount} أسئلة", style = MaterialTheme.typography.bodySmall, color = GoldAccent)
            }
            Text(quiz.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (quiz.description.isNotBlank()) {
                Text(quiz.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("start_quiz_${quiz.id}")
            ) {
                Text("ابدأ الاختبار")
            }
        }
    }
}

@Composable
private fun ActiveQuizRunner(
    state: ActiveQuizState,
    onSelectOption: (String) -> Unit,
    onNext: () -> Unit,
    onExit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(state.quiz.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            OutlinedButton(onClick = onExit) { Text("خروج") }
        }

        if (state.finished) {
            val pct = ((state.earnedScore * 100) / state.totalPossibleScore.coerceAtLeast(1)).toInt()
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.5.dp, GoldAccent)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(56.dp))
                    Text("انتهى الاختبار!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("الدرجة: ${state.earnedScore} من ${state.totalPossibleScore} ($pct%)", style = MaterialTheme.typography.titleMedium, color = RoyalBlue)
                    Text("الإجابات الصحيحة: ${state.correctCount} من ${state.questions.size}", style = MaterialTheme.typography.bodyMedium)
                    Button(
                        onClick = onExit,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("العودة للتحديات")
                    }
                }
            }
            return
        }

        val q = state.questions[state.currentIndex]
        val typeArabic = when (q.questionType) {
            "true_false" -> "صح أو خطأ"
            "find_error" -> "اكتشف الخطأ"
            "fill_blank" -> "أكمل العبارة"
            "scenario" -> "موقف تطبيقي من كلية التمريض"
            else -> "اختيار من متعدد"
        }

        LinearProgressIndicator(
            progress = { (state.currentIndex + 1).toFloat() / state.questions.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = TurquoiseAccent
        )

        Text(
            text = "السؤال ${state.currentIndex + 1} من ${state.questions.size} • $typeArabic (${q.points} نقطة)",
            style = MaterialTheme.typography.labelLarge,
            color = RoyalBlue
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Text(
                text = q.questionText,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(18.dp)
            )
        }

        q.options.forEach { option ->
            val isSelected = state.selectedOption == option
            val isCorrectOpt = option.trim() == q.correctAnswer.trim()
            val bgColor = when {
                !state.answerSubmitted -> MaterialTheme.colorScheme.surface
                isCorrectOpt -> SuccessSoft
                isSelected && !isCorrectOpt -> ErrorSoft
                else -> MaterialTheme.colorScheme.surface
            }
            val borderColor = when {
                !state.answerSubmitted -> RoyalBlue.copy(alpha = 0.25f)
                isCorrectOpt -> SuccessGreen
                isSelected && !isCorrectOpt -> ErrorCrimson
                else -> MaterialTheme.colorScheme.outline
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !state.answerSubmitted) { onSelectOption(option) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = bgColor),
                border = BorderStroke(1.5.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.answerSubmitted && isCorrectOpt) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen)
                    } else if (state.answerSubmitted && isSelected && !isCorrectOpt) {
                        Icon(Icons.Default.Cancel, contentDescription = null, tint = ErrorCrimson)
                    }
                    Text(option, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        if (state.answerSubmitted) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (state.isCorrect) SuccessSoft else GoldSoft
                )
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (state.isCorrect) "إجابة صحيحة! أحسنت" else "الإجابة الصحيحة: ${q.correctAnswer}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isCorrect) SuccessGreen else DeepNavy
                    )
                    Text("التفسير: ${q.explanation}", style = MaterialTheme.typography.bodyMedium, color = DeepNavy)
                }
            }

            Button(
                onClick = onNext,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(if (state.currentIndex + 1 < state.questions.size) "السؤال التالي" else "عرض النتيجة النهائية")
            }
        }
    }
}
