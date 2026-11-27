package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AcademicRole
import com.example.data.model.AdminMember
import com.example.data.model.AmbassadorLevels
import com.example.data.model.AuditLog
import com.example.data.model.ChatSession
import com.example.data.model.LearningLesson
import com.example.data.model.LibraryDocument
import com.example.data.model.QaEntry
import com.example.data.model.QualityTopic
import com.example.data.model.QualityTopicCategories
import com.example.data.model.Quiz
import com.example.data.model.QuizAttempt
import com.example.data.model.QuizQuestion
import com.example.data.model.TeamChallenge
import com.example.data.model.UserProfile
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.viewmodel.AdminViewModel

@Composable
fun AdminQuizzesTab(
    adminViewModel: AdminViewModel,
    quizzes: List<Quiz>
) {
    var editingQuizId by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(QualityTopicCategories.all.first()) }
    var difficulty by remember { mutableStateOf("easy") }
    var levelNum by remember { mutableIntStateOf(0) }

    var selectedQuizForQuestions by remember { mutableStateOf<Quiz?>(null) }
    var editingQId by remember { mutableStateOf("") }
    var qText by remember { mutableStateOf("") }
    var qType by remember { mutableStateOf("mcq") }
    var qOptionsText by remember { mutableStateOf("") }
    var qCorrect by remember { mutableStateOf("") }
    var qExplanation by remember { mutableStateOf("") }
    var qPoints by remember { mutableStateOf("20") }

    val activeQuizId = selectedQuizForQuestions?.id ?: ""
    val questions by remember(activeQuizId) {
        if (activeQuizId.isNotBlank()) adminViewModel.observeQuestionsForQuiz(activeQuizId)
        else kotlinx.coroutines.flow.flowOf(emptyList())
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (editingQuizId.isBlank()) "إنشاء اختبار جديد" else "تعديل اختبار", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(title, { title = it }, label = { Text("عنوان الاختبار") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(description, { description = it }, label = { Text("وصف الاختبار") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(category, { category = it }, label = { Text("الموضوع") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("easy" to "سهل", "medium" to "متوسط", "hard" to "متقدم").forEach { (code, lbl) ->
                            FilterChip(selected = difficulty == code, onClick = { difficulty = code }, label = { Text(lbl) })
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0 to "عام", 1 to "مستوى 1", 2 to "مستوى 2", 3 to "مستوى 3", 4 to "مستوى 4").forEach { (lvl, lbl) ->
                            FilterChip(selected = levelNum == lvl, onClick = { levelNum = lvl }, label = { Text(lbl) })
                        }
                    }
                    Button(
                        onClick = {
                            adminViewModel.saveQuiz(
                                Quiz(
                                    id = editingQuizId,
                                    title = title,
                                    description = description,
                                    topicCategory = category,
                                    difficulty = difficulty,
                                    learningLevel = levelNum.toLong()
                                )
                            )
                            editingQuizId = ""; title = ""; description = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (editingQuizId.isBlank()) "حفظ الاختبار" else "تحديث الاختبار") }
                }
            }
        }

        items(quizzes, key = { it.id }) { quiz ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(quiz.title, fontWeight = FontWeight.Bold)
                            Text("عدد الأسئلة: ${quiz.questionCount} • ${quiz.difficulty}", style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                        }
                        IconButton(onClick = {
                            editingQuizId = quiz.id; title = quiz.title; description = quiz.description
                            category = quiz.topicCategory; difficulty = quiz.difficulty; levelNum = quiz.learningLevel.toInt()
                        }) { Icon(Icons.Default.Edit, contentDescription = "تعديل") }
                        IconButton(onClick = { adminViewModel.deleteQuiz(quiz) }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                    OutlinedButton(
                        onClick = { selectedQuizForQuestions = quiz },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (selectedQuizForQuestions?.id == quiz.id) "إدارة أسئلة هذا الاختبار (مفتوح)" else "إدارة أسئلة الاختبار")
                    }
                }
            }
        }

        if (selectedQuizForQuestions != null) {
            val targetQuiz = selectedQuizForQuestions!!
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("إضافة/تعديل سؤال في: ${targetQuiz.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = RoyalBlue)
                        OutlinedTextField(qText, { qText = it }, label = { Text("نص السؤال") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "mcq" to "اختيار من متعدد",
                                "true_false" to "صح أو خطأ",
                                "find_error" to "اكتشف الخطأ",
                                "fill_blank" to "أكمل العبارة",
                                "scenario" to "موقف تطبيقي"
                            ).forEach { (code, lbl) ->
                                FilterChip(selected = qType == code, onClick = { qType = code }, label = { Text(lbl) })
                            }
                        }
                        OutlinedTextField(qOptionsText, { qOptionsText = it }, label = { Text("الخيارات (كل خيار في سطر)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(qCorrect, { qCorrect = it }, label = { Text("الإجابة الصحيحة تمامًا كما في الخيارات") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(qExplanation, { qExplanation = it }, label = { Text("شرح سبب الإجابة") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(qPoints, { qPoints = it }, label = { Text("الدرجة / النقاط") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                val opts = if (qType == "true_false" && qOptionsText.isBlank()) listOf("صح", "خطأ")
                                else qOptionsText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                                adminViewModel.saveQuizQuestion(
                                    targetQuiz.id,
                                    QuizQuestion(
                                        id = editingQId,
                                        quizId = targetQuiz.id,
                                        questionText = qText,
                                        questionType = qType,
                                        options = opts,
                                        correctAnswer = qCorrect,
                                        explanation = qExplanation.ifBlank { "راجع المعايير المرجعية بالمكتبة." },
                                        points = qPoints.toLongOrNull() ?: 20L,
                                        difficulty = targetQuiz.difficulty
                                    )
                                )
                                editingQId = ""; qText = ""; qOptionsText = ""; qCorrect = ""; qExplanation = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (editingQId.isBlank()) "إضافة السؤال" else "تحديث السؤال") }
                    }
                }
            }

            items(questions, key = { it.id }) { q ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(q.questionText, fontWeight = FontWeight.Bold)
                            Text("الإجابة: ${q.correctAnswer} • ${q.points} نقطة", style = MaterialTheme.typography.bodySmall, color = TurquoiseAccent)
                        }
                        IconButton(onClick = {
                            editingQId = q.id; qText = q.questionText; qType = q.questionType
                            qOptionsText = q.options.joinToString("\n"); qCorrect = q.correctAnswer
                            qExplanation = q.explanation; qPoints = q.points.toString()
                        }) { Icon(Icons.Default.Edit, contentDescription = "تعديل") }
                        IconButton(onClick = { adminViewModel.deleteQuizQuestion(targetQuiz.id, q) }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminLearningAndChallengesTab(
    adminViewModel: AdminViewModel,
    lessons: List<LearningLesson>,
    teamChallenges: List<TeamChallenge>
) {
    var editingLessonId by remember { mutableStateOf("") }
    var levelNum by remember { mutableIntStateOf(1) }
    var lessonTitle by remember { mutableStateOf("") }
    var lessonSummary by remember { mutableStateOf("") }
    var lessonActivity by remember { mutableStateOf("") }
    var lessonPoints by remember { mutableStateOf("30") }

    var chTitle by remember { mutableStateOf("") }
    var chTeam by remember { mutableStateOf("") }
    var chCat by remember { mutableStateOf("ثقافة الجودة") }
    var chTarget by remember { mutableStateOf("500") }
    var chActive by remember { mutableStateOf(true) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("إضافة / تعديل درس في مسارات التعلم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AmbassadorLevels.all.forEach { info ->
                            FilterChip(selected = levelNum == info.level, onClick = { levelNum = info.level }, label = { Text("${info.level}: ${info.title}") })
                        }
                    }
                    OutlinedTextField(lessonTitle, { lessonTitle = it }, label = { Text("عنوان الدرس") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(lessonSummary, { lessonSummary = it }, label = { Text("ملخص الدرس") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(lessonActivity, { lessonActivity = it }, label = { Text("النشاط التطبيقي") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(lessonPoints, { lessonPoints = it }, label = { Text("نقاط المكافأة") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            val info = AmbassadorLevels.infoForLevel(levelNum)
                            adminViewModel.saveLesson(
                                LearningLesson(
                                    id = editingLessonId,
                                    levelNumber = levelNum.toLong(),
                                    levelTitle = info.title,
                                    title = lessonTitle,
                                    summary = lessonSummary,
                                    activityPrompt = lessonActivity,
                                    pointsReward = lessonPoints.toLongOrNull() ?: 25L
                                )
                            )
                            editingLessonId = ""; lessonTitle = ""; lessonSummary = ""; lessonActivity = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (editingLessonId.isBlank()) "حفظ الدرس" else "تحديث الدرس") }
                }
            }
        }

        items(lessons, key = { it.id }) { l ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(l.title, fontWeight = FontWeight.Bold)
                        Text("المستوى ${l.levelNumber}: ${l.levelTitle}", style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                    }
                    IconButton(onClick = {
                        editingLessonId = l.id; levelNum = l.levelNumber.toInt(); lessonTitle = l.title
                        lessonSummary = l.summary; lessonActivity = l.activityPrompt; lessonPoints = l.pointsReward.toString()
                    }) { Icon(Icons.Default.Edit, contentDescription = "تعديل") }
                    IconButton(onClick = { adminViewModel.deleteLesson(l) }) {
                        Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("إضافة تحدٍ جماعي للفرق", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(chTitle, { chTitle = it }, label = { Text("عنوان التحدي") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(chTeam, { chTeam = it }, label = { Text("اسم الفريق") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(chCat, { chCat = it }, label = { Text("محور الجودة") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(chTarget, { chTarget = it }, label = { Text("الهدف بالنقاط") }, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("التحدي نشط", modifier = Modifier.weight(1f))
                        Switch(checked = chActive, onCheckedChange = { chActive = it })
                    }
                    Button(
                        onClick = {
                            adminViewModel.saveTeamChallenge(
                                TeamChallenge(title = chTitle, teamName = chTeam, topicCategory = chCat, targetScore = chTarget.toLongOrNull() ?: 500L, active = chActive)
                            )
                            chTitle = ""; chTeam = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("إنشاء التحدي الجماعي") }
                }
            }
        }

        items(teamChallenges, key = { it.id }) { tc ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tc.title, fontWeight = FontWeight.Bold)
                        Text("${tc.teamName} • ${tc.currentScore}/${tc.targetScore}", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { adminViewModel.deleteTeamChallenge(tc) }) {
                        Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminUsersAndAnalyticsTab(
    adminViewModel: AdminViewModel,
    allUsers: List<UserProfile>,
    allAttempts: List<QuizAttempt>,
    allChats: List<ChatSession>,
    admins: List<AdminMember>
) {
    var newAdminUid by remember { mutableStateOf("") }
    var newAdminEmail by remember { mutableStateOf("") }
    var newAdminName by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ملخص الاستخدام الفعلي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = RoyalBlue)
                    Text("إجمالي المستخدمين المسجلين: ${allUsers.size}")
                    Text("إجمالي جلسات المحادثة: ${allChats.size}")
                    Text("إجمالي محاولات الاختبارات: ${allAttempts.size}")
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("إدارة صلاحيات المسؤولين", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(newAdminUid, { newAdminUid = it }, label = { Text("معرف المستخدم (UID)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(newAdminEmail, { newAdminEmail = it }, label = { Text("البريد الإلكتروني") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(newAdminName, { newAdminName = it }, label = { Text("الاسم") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            adminViewModel.addAdmin(newAdminUid, newAdminEmail, newAdminName)
                            newAdminUid = ""; newAdminEmail = ""; newAdminName = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("منح صلاحية الإدارة") }
                }
            }
        }

        items(admins, key = { it.id }) { adm ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(adm.displayName, fontWeight = FontWeight.Bold)
                        Text("${adm.email} • UID: ${adm.uid}", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { adminViewModel.removeAdmin(adm.uid, adm.displayName) }) {
                        Icon(Icons.Default.Delete, contentDescription = "إزالة", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        item {
            Text("المستخدمون المسجلون (${allUsers.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(allUsers, key = { it.id }) { user ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(user.displayName, fontWeight = FontWeight.Bold)
                    Text("${AcademicRole.fromCode(user.academicRole).arabicLabel} • ${user.email}", style = MaterialTheme.typography.bodySmall)
                    Text("UID: ${user.userId} • النقاط: ${user.points} • الاختبارات: ${user.quizzesCompleted}", style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                }
            }
        }
    }
}

@Composable
fun AdminAuditAndBackupTab(
    adminViewModel: AdminViewModel,
    auditLogs: List<AuditLog>,
    topics: List<QualityTopic>,
    qaEntries: List<QaEntry>,
    documents: List<LibraryDocument>,
    quizzes: List<Quiz>
) {
    val context = LocalContext.current

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = { adminViewModel.shareJsonBackup(context, topics, qaEntries, documents, quizzes, auditLogs) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = MaterialTheme.colorScheme.onTertiary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Backup, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("تصدير وحفظ نسخة احتياطية كاملة (JSON)")
            }
        }

        item {
            Text("سجل التعديلات (${auditLogs.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(auditLogs, key = { it.id }) { log ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Surface(color = RoyalBlue.copy(alpha = 0.12f), shape = RoundedCornerShape(6.dp)) {
                            Text("${log.actionType} • ${log.entityType}", style = MaterialTheme.typography.labelSmall, color = RoyalBlue, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                        Text(log.createdAt?.toDate()?.toString().orEmpty(), style = MaterialTheme.typography.labelSmall)
                    }
                    Text(log.entityTitle, fontWeight = FontWeight.Bold)
                    Text("${log.details} (بواسطة: ${log.adminName})", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
