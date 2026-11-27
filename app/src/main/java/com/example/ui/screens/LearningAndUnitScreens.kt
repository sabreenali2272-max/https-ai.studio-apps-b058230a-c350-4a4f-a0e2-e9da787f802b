package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AmbassadorLevels
import com.example.data.model.ChatSession
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LearningLesson
import com.example.data.model.LessonProgress
import com.example.data.model.LibraryDocument
import com.example.data.model.QaEntry
import com.example.data.model.QaUnitInfo
import com.example.data.model.QualityTopic
import com.example.data.model.Quiz
import com.example.data.model.QuizAttempt
import com.example.ui.components.QBotEmptyState
import com.example.ui.components.QBotFooterSignature
import com.example.ui.components.QBotSectionHeader
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseAccent

@Composable
fun LearningPathScreen(
    lessons: List<LearningLesson>,
    completedProgress: List<LessonProgress>,
    quizzes: List<Quiz>,
    onCompleteLesson: (LearningLesson) -> Unit,
    onStartLevelQuiz: (Quiz) -> Unit
) {
    val completedIds = completedProgress.map { it.lessonId }.toSet()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            QBotSectionHeader(
                title = "نظام التعلم التفاعلي (4 مستويات)",
                subtitle = "تدرّج من فهم الجودة حتى تصبح سفير الجودة بكلية التمريض",
                icon = Icons.Default.School
            )
        }

        items(AmbassadorLevels.all, key = { it.level }) { levelInfo ->
            val levelLessons = lessons.filter { it.levelNumber.toInt() == levelInfo.level }
            val levelQuiz = quizzes.firstOrNull { it.learningLevel.toInt() == levelInfo.level }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.2f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(color = GoldSoft, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = "المستوى ${levelInfo.level}",
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(levelInfo.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = RoyalBlue)
                    }
                    Text(levelInfo.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    if (levelLessons.isEmpty()) {
                        Text(
                            text = "لم تُضف دروس لهذا المستوى بعد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        levelLessons.forEach { lesson ->
                            val isDone = completedIds.contains(lesson.id)
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(lesson.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(lesson.summary, style = MaterialTheme.typography.bodyMedium)
                                    Text("النشاط التطبيقي: ${lesson.activityPrompt}", style = MaterialTheme.typography.bodySmall, color = TurquoiseAccent)
                                    Button(
                                        onClick = { onCompleteLesson(lesson) },
                                        enabled = !isDone,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isDone) SuccessGreen else RoyalBlue
                                        ),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        if (isDone) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.size(6.dp))
                                            Text("تم إتمام الدرس")
                                        } else {
                                            Text("أتممت الدرس والنشاط (+${lesson.pointsReward} نقطة)")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (levelQuiz != null) {
                        Button(
                            onClick = { onStartLevelQuiz(levelQuiz) },
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoiseAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("اختبار المستوى: ${levelQuiz.title}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QaUnitScreen(info: QaUnitInfo?) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.Transparent),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            QBotSectionHeader(
                title = "وحدة ضمان الجودة – كلية التمريض",
                subtitle = "جامعة الفيوم • محتوى مُدار ومحدّث عبر لوحة الإدارة",
                icon = Icons.Default.Verified
            )
        }

        if (info == null) {
            item {
                QBotEmptyState(
                    title = "بيانات وحدة ضمان الجودة غير مضافة بعد",
                    message = "يمكن لإدارة الجودة إضافة وتحديث رسالة الوحدة وأهدافها واختصاصاتها من لوحة الإدارة."
                )
            }
        } else {
            item { InfoCard(title = "رسالة وحدة ضمان الجودة", body = info.mission) }
            item { InfoCard(title = "رؤية الوحدة", body = info.vision) }
            item {
                InfoListCard(title = "أهداف الوحدة", items = info.objectives)
            }
            item {
                InfoListCard(title = "اختصاصات الوحدة", items = info.responsibilities)
            }
            item { InfoCard(title = "دور الوحدة في نشر ثقافة الجودة", body = info.cultureRole) }
            item { InfoCard(title = "دور الطلاب في دعم الاعتماد", body = info.studentRole) }
            item { InfoCard(title = "أهمية المشاركة في أنشطة الجودة", body = info.participationImportance) }
        }

        item { QBotFooterSignature() }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = RoyalBlue, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun InfoListCard(title: String, items: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = RoyalBlue, fontWeight = FontWeight.Bold)
            items.forEachIndexed { idx, text ->
                Text("${idx + 1}. $text", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun AnalyticsScreen(
    isAdmin: Boolean,
    leaderboard: List<LeaderboardEntry>,
    documents: List<LibraryDocument>,
    quizzes: List<Quiz>,
    topics: List<QualityTopic>,
    qaEntries: List<QaEntry>,
    userChatSessions: List<ChatSession>,
    userAttempts: List<QuizAttempt>,
    adminAllChatSessions: List<ChatSession>,
    adminAllAttempts: List<QuizAttempt>
) {
    val chats = if (isAdmin) adminAllChatSessions else userChatSessions
    val attempts = if (isAdmin) adminAllAttempts else userAttempts
    val avgPct = if (attempts.isEmpty()) null else (attempts.sumOf { it.percentage } / attempts.size)
    val topTopics = topics.filter { it.requestCount > 0 }.sortedByDescending { it.requestCount }.take(5)
    val topQuestions = qaEntries.filter { it.askCount > 0 }.sortedByDescending { it.askCount }.take(5)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            QBotSectionHeader(
                title = "لوحة الإحصائيات الفعلية",
                subtitle = if (isAdmin) "إحصائيات شاملة لجميع مستخدمي المنصة" else "إحصائيات المنصة ونشاطك الشخصي (بيانات حقيقية فقط)",
                icon = Icons.Default.Analytics
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricBox("عدد المستخدمين", "${leaderboard.size}", Modifier.weight(1f))
                MetricBox(
                    if (isAdmin) "إجمالي المحادثات" else "محادثاتك المسجلة",
                    "${chats.size}",
                    Modifier.weight(1f)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricBox("الوثائق المضافة", "${documents.size}", Modifier.weight(1f))
                MetricBox("عدد الاختبارات", "${quizzes.size}", Modifier.weight(1f))
            }
        }

        item {
            MetricBox(
                title = if (isAdmin) "متوسط نتائج الاختبارات (عام)" else "متوسط نتائج اختباراتك",
                value = avgPct?.let { "$it% (من ${attempts.size} محاولة)" } ?: "غير متاح بعد (لا توجد محاولات مسجلة)",
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("أكثر الموضوعات طلبًا", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = RoyalBlue)
                    if (topTopics.isEmpty()) {
                        Text("لا توجد طلبات مسجلة على الموضوعات بعد.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        topTopics.forEach { t ->
                            Text("• ${t.title} (${t.requestCount} طلب)", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("أكثر الأسئلة شيوعًا", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = RoyalBlue)
                    if (topQuestions.isEmpty()) {
                        Text("لا توجد بيانات كافية للأسئلة الشائعة بعد.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        topQuestions.forEach { q ->
                            Text("• ${q.question} (${q.askCount} مرة)", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.16f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = RoyalBlue)
        }
    }
}
