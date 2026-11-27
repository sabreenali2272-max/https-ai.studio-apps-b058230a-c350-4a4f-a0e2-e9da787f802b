package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminMember
import com.example.data.model.Announcement
import com.example.data.model.AuditLog
import com.example.data.model.ChatSession
import com.example.data.model.DocumentCategories
import com.example.data.model.LearningLesson
import com.example.data.model.LibraryDocument
import com.example.data.model.QaEntry
import com.example.data.model.QaUnitInfo
import com.example.data.model.QualityTopic
import com.example.data.model.QualityTopicCategories
import com.example.data.model.Quiz
import com.example.data.model.QuizAttempt
import com.example.data.model.TeamChallenge
import com.example.data.model.UserProfile
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.viewmodel.AdminViewModel

@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    adminViewModel: AdminViewModel,
    busy: Boolean,
    feedback: String?,
    extractedFileName: String,
    extractedFileType: String,
    extractedFileText: String,
    topics: List<QualityTopic>,
    qaEntries: List<QaEntry>,
    announcements: List<Announcement>,
    documents: List<LibraryDocument>,
    qaUnitInfo: QaUnitInfo?,
    quizzes: List<Quiz>,
    lessons: List<LearningLesson>,
    teamChallenges: List<TeamChallenge>,
    allUsers: List<UserProfile>,
    allAttempts: List<QuizAttempt>,
    allChats: List<ChatSession>,
    admins: List<AdminMember>,
    auditLogs: List<AuditLog>,
    onSeedStarter: () -> Unit,
    onBack: () -> Unit
) {
    if (!isAdmin) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(56.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text("لوحة الإدارة محمية ومقصورة على المسؤولة المعتمدة فقط.", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onBack) { Text("العودة") }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "المحتوى ووحدة الجودة",
        "إدارة الملفات وRAG",
        "الاختبارات والأسئلة",
        "التعلم والتحديات",
        "المستخدمون والإحصائيات",
        "سجل التعديلات والنسخ"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = DeepNavy) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("لوحة الإدارة الخاصة", style = MaterialTheme.typography.titleLarge, color = GoldAccent, fontWeight = FontWeight.Bold)
                        Text("صابرين علي عبدالمجيد • إدارة متكاملة ودائمة", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary)
                    }
                    OutlinedButton(onClick = onSeedStarter, border = BorderStroke(1.dp, GoldAccent)) {
                        Text("تهيئة المحتوى الأساسي", color = GoldSoft, style = MaterialTheme.typography.labelMedium)
                    }
                }
                if (busy) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = TurquoiseAccent)
                }
            }
        }

        if (feedback != null) {
            Surface(color = GoldSoft, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(feedback, color = DeepNavy, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { adminViewModel.clearFeedback() }) { Text("إغلاق") }
                }
            }
        }

        ScrollableTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title) }
                )
            }
        }

        when (selectedTab) {
            0 -> AdminContentAndUnitTab(
                adminViewModel = adminViewModel,
                topics = topics,
                qaEntries = qaEntries,
                announcements = announcements,
                qaUnitInfo = qaUnitInfo
            )
            1 -> AdminFilesAndRagTab(
                adminViewModel = adminViewModel,
                documents = documents,
                extractedFileName = extractedFileName,
                extractedFileType = extractedFileType,
                extractedFileText = extractedFileText
            )
            2 -> AdminQuizzesTab(adminViewModel = adminViewModel, quizzes = quizzes)
            3 -> AdminLearningAndChallengesTab(
                adminViewModel = adminViewModel,
                lessons = lessons,
                teamChallenges = teamChallenges
            )
            4 -> AdminUsersAndAnalyticsTab(
                adminViewModel = adminViewModel,
                allUsers = allUsers,
                allAttempts = allAttempts,
                allChats = allChats,
                admins = admins
            )
            5 -> AdminAuditAndBackupTab(
                adminViewModel = adminViewModel,
                auditLogs = auditLogs,
                topics = topics,
                qaEntries = qaEntries,
                documents = documents,
                quizzes = quizzes
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminContentAndUnitTab(
    adminViewModel: AdminViewModel,
    topics: List<QualityTopic>,
    qaEntries: List<QaEntry>,
    announcements: List<Announcement>,
    qaUnitInfo: QaUnitInfo?
) {
    var subSection by remember { mutableIntStateOf(0) }

    // Topic form states
    var editingTopicId by remember { mutableStateOf("") }
    var topicTitle by remember { mutableStateOf("") }
    var topicCategory by remember { mutableStateOf(QualityTopicCategories.all.first()) }
    var topicOfficial by remember { mutableStateOf("") }
    var topicSimplified by remember { mutableStateOf("") }
    var topicRef by remember { mutableStateOf("") }
    var catExpanded by remember { mutableStateOf(false) }

    // QA form states
    var editingQaId by remember { mutableStateOf("") }
    var qaQuestion by remember { mutableStateOf("") }
    var qaAnswer by remember { mutableStateOf("") }
    var qaCategory by remember { mutableStateOf(QualityTopicCategories.all.first()) }
    var qaRef by remember { mutableStateOf("") }

    // Announcement form states
    var editingAnnId by remember { mutableStateOf("") }
    var annTitle by remember { mutableStateOf("") }
    var annBody by remember { mutableStateOf("") }
    var annPriority by remember { mutableStateOf("important") }
    var annActive by remember { mutableStateOf(true) }

    // QA Unit Info form states
    var mission by remember(qaUnitInfo) { mutableStateOf(qaUnitInfo?.mission.orEmpty()) }
    var vision by remember(qaUnitInfo) { mutableStateOf(qaUnitInfo?.vision.orEmpty()) }
    var objectivesText by remember(qaUnitInfo) { mutableStateOf(qaUnitInfo?.objectives?.joinToString("\n").orEmpty()) }
    var responsibilitiesText by remember(qaUnitInfo) { mutableStateOf(qaUnitInfo?.responsibilities?.joinToString("\n").orEmpty()) }
    var cultureRole by remember(qaUnitInfo) { mutableStateOf(qaUnitInfo?.cultureRole.orEmpty()) }
    var studentRole by remember(qaUnitInfo) { mutableStateOf(qaUnitInfo?.studentRole.orEmpty()) }
    var participationImp by remember(qaUnitInfo) { mutableStateOf(qaUnitInfo?.participationImportance.orEmpty()) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("الموضوعات (${topics.size})", "سؤال وجواب (${qaEntries.size})", "الإعلانات (${announcements.size})", "صفحة وحدة الجودة").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = subSection == idx,
                        onClick = { subSection = idx },
                        label = { Text(label) }
                    )
                }
            }
        }

        when (subSection) {
            0 -> {
                item {
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (editingTopicId.isBlank()) "إضافة موضوع جديد" else "تعديل موضوع", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedTextField(topicTitle, { topicTitle = it }, label = { Text("عنوان الموضوع") }, modifier = Modifier.fillMaxWidth())
                            ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
                                OutlinedTextField(
                                    value = topicCategory,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("التصنيف") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                                    QualityTopicCategories.all.forEach { c ->
                                        DropdownMenuItem(text = { Text(c) }, onClick = { topicCategory = c; catExpanded = false })
                                    }
                                }
                            }
                            OutlinedTextField(topicOfficial, { topicOfficial = it }, label = { Text("المعلومة الرسمية") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(topicSimplified, { topicSimplified = it }, label = { Text("الشرح المبسط مع مثال من كلية التمريض") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(topicRef, { topicRef = it }, label = { Text("المرجع وتاريخ الإصدار / المؤشر") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        adminViewModel.saveTopic(
                                            QualityTopic(
                                                id = editingTopicId,
                                                title = topicTitle,
                                                category = topicCategory,
                                                officialInfo = topicOfficial,
                                                simplifiedExplanation = topicSimplified,
                                                referenceSource = topicRef
                                            )
                                        )
                                        editingTopicId = ""; topicTitle = ""; topicOfficial = ""; topicSimplified = ""; topicRef = ""
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                    Text(if (editingTopicId.isBlank()) "حفظ الموضوع" else "تحديث الموضوع")
                                }
                                if (editingTopicId.isNotBlank()) {
                                    OutlinedButton(onClick = { editingTopicId = ""; topicTitle = ""; topicOfficial = ""; topicSimplified = ""; topicRef = "" }) {
                                        Text("إلغاء")
                                    }
                                }
                            }
                        }
                    }
                }
                items(topics, key = { it.id }) { t ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t.title, fontWeight = FontWeight.Bold)
                                Text(t.category, style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                            }
                            IconButton(onClick = {
                                editingTopicId = t.id; topicTitle = t.title; topicCategory = t.category
                                topicOfficial = t.officialInfo; topicSimplified = t.simplifiedExplanation; topicRef = t.referenceSource
                            }) { Icon(Icons.Default.Edit, contentDescription = "تعديل") }
                            IconButton(onClick = { adminViewModel.deleteTopic(t) }) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (editingQaId.isBlank()) "إضافة سؤال وجواب" else "تعديل سؤال وجواب", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedTextField(qaQuestion, { qaQuestion = it }, label = { Text("السؤال") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(qaAnswer, { qaAnswer = it }, label = { Text("الإجابة المعتمدة") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(qaCategory, { qaCategory = it }, label = { Text("الموضوع") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(qaRef, { qaRef = it }, label = { Text("المرجع") }, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    adminViewModel.saveQa(QaEntry(id = editingQaId, question = qaQuestion, answer = qaAnswer, topicCategory = qaCategory, referenceSource = qaRef))
                                    editingQaId = ""; qaQuestion = ""; qaAnswer = ""; qaRef = ""
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(if (editingQaId.isBlank()) "حفظ السؤال والإجابة" else "تحديث") }
                        }
                    }
                }
                items(qaEntries, key = { it.id }) { qa ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(qa.question, fontWeight = FontWeight.Bold)
                                Text(qa.answer, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                            }
                            IconButton(onClick = {
                                editingQaId = qa.id; qaQuestion = qa.question; qaAnswer = qa.answer; qaCategory = qa.topicCategory; qaRef = qa.referenceSource
                            }) { Icon(Icons.Default.Edit, contentDescription = "تعديل") }
                            IconButton(onClick = { adminViewModel.deleteQa(qa) }) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            2 -> {
                item {
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("إضافة / تعديل إعلان", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedTextField(annTitle, { annTitle = it }, label = { Text("عنوان الإعلان") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(annBody, { annBody = it }, label = { Text("نص الإعلان") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("normal" to "عادي", "important" to "مهم", "urgent" to "عاجل").forEach { (code, lbl) ->
                                    FilterChip(selected = annPriority == code, onClick = { annPriority = code }, label = { Text(lbl) })
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("مفعّل في الصفحة الرئيسية")
                                Switch(checked = annActive, onCheckedChange = { annActive = it })
                            }
                            Button(
                                onClick = {
                                    adminViewModel.saveAnnouncement(Announcement(id = editingAnnId, title = annTitle, body = annBody, priority = annPriority, active = annActive))
                                    editingAnnId = ""; annTitle = ""; annBody = ""
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("حفظ الإعلان") }
                        }
                    }
                }
                items(announcements, key = { it.id }) { ann ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ann.title, fontWeight = FontWeight.Bold)
                                Text(ann.body, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                            }
                            IconButton(onClick = {
                                editingAnnId = ann.id; annTitle = ann.title; annBody = ann.body; annPriority = ann.priority; annActive = ann.active
                            }) { Icon(Icons.Default.Edit, contentDescription = "تعديل") }
                            IconButton(onClick = { adminViewModel.deleteAnnouncement(ann) }) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            3 -> {
                item {
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("تحديث صفحة التعريف بوحدة ضمان الجودة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedTextField(mission, { mission = it }, label = { Text("رسالة الوحدة") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(vision, { vision = it }, label = { Text("رؤية الوحدة") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(objectivesText, { objectivesText = it }, label = { Text("أهداف الوحدة (كل هدف في سطر)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(responsibilitiesText, { responsibilitiesText = it }, label = { Text("اختصاصات الوحدة (كل اختصاص في سطر)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(cultureRole, { cultureRole = it }, label = { Text("دور الوحدة في نشر ثقافة الجودة") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(studentRole, { studentRole = it }, label = { Text("دور الطلاب في دعم الاعتماد") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(participationImp, { participationImp = it }, label = { Text("أهمية المشاركة في أنشطة الجودة") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    adminViewModel.saveQaUnitInfo(
                                        QaUnitInfo(
                                            mission = mission,
                                            vision = vision,
                                            objectives = objectivesText.lines().map { it.trim() }.filter { it.isNotEmpty() },
                                            responsibilities = responsibilitiesText.lines().map { it.trim() }.filter { it.isNotEmpty() },
                                            cultureRole = cultureRole,
                                            studentRole = studentRole,
                                            participationImportance = participationImp
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("حفظ تحديثات وحدة ضمان الجودة") }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminFilesAndRagTab(
    adminViewModel: AdminViewModel,
    documents: List<LibraryDocument>,
    extractedFileName: String,
    extractedFileType: String,
    extractedFileText: String
) {
    val context = LocalContext.current
    var editingDocId by remember { mutableStateOf<String?>(null) }
    var docTitle by remember { mutableStateOf("") }
    var docIssuer by remember { mutableStateOf("الهيئة القومية لضمان جودة التعليم والاعتماد NAQAAE") }
    var docYear by remember { mutableStateOf("2025") }
    var docCategory by remember { mutableStateOf(DocumentCategories.all.first()) }
    var docDesc by remember { mutableStateOf("") }
    var catExpanded by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            adminViewModel.processSelectedFile(context, uri)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (editingDocId == null) "رفع وثيقة رسمية وفهرستها في RAG" else "تعديل / استبدال الوثيقة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = {
                            filePicker.launch(
                                arrayOf(
                                    "application/pdf",
                                    "text/plain",
                                    "application/msword",
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                    "application/vnd.ms-excel",
                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                    "application/vnd.ms-powerpoint",
                                    "application/vnd.openxmlformats-officedocument.presentationml.presentation"
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoiseAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pick_file_button")
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("اختر ملفًا (PDF / Word / Excel / PPT / TXT)")
                    }

                    if (extractedFileName.isNotBlank()) {
                        Text("الملف المختار: $extractedFileName ($extractedFileType)", style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                    }

                    OutlinedTextField(docTitle, { docTitle = it }, label = { Text("اسم الوثيقة") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(docIssuer, { docIssuer = it }, label = { Text("الجهة المصدرة") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(docYear, { docYear = it }, label = { Text("سنة الإصدار") }, modifier = Modifier.fillMaxWidth())

                    ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
                        OutlinedTextField(
                            value = docCategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("التصنيف") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                            DocumentCategories.all.forEach { c ->
                                DropdownMenuItem(text = { Text(c) }, onClick = { docCategory = c; catExpanded = false })
                            }
                        }
                    }

                    OutlinedTextField(docDesc, { docDesc = it }, label = { Text("وصف مختصر") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = extractedFileText,
                        onValueChange = { adminViewModel.setExtractedTextManually(it) },
                        label = { Text("النص المستخرج القابل للبحث والفهرسة في المساعد الذكي (RAG)") },
                        minLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                adminViewModel.saveDocument(
                                    existingDocId = editingDocId,
                                    title = docTitle,
                                    issuer = docIssuer,
                                    issueYear = docYear,
                                    category = docCategory,
                                    description = docDesc,
                                    fileName = extractedFileName,
                                    fileType = extractedFileType,
                                    fullText = extractedFileText
                                )
                                editingDocId = null; docTitle = ""; docDesc = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (editingDocId == null) "حفظ وفهرسة الوثيقة" else "تحديث واستبدال الفهرس")
                        }
                        if (editingDocId != null) {
                            OutlinedButton(onClick = {
                                editingDocId = null; docTitle = ""; docDesc = ""; adminViewModel.clearExtractedFile()
                            }) { Text("إلغاء") }
                        }
                    }
                }
            }
        }

        items(documents, key = { it.id }) { doc ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(doc.title, fontWeight = FontWeight.Bold)
                        Text("${doc.fileType} • ${doc.issuer} (${doc.issueYear}) • ${doc.chunkCount} فقرة", style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                    }
                    IconButton(onClick = {
                        editingDocId = doc.id
                        docTitle = doc.title; docIssuer = doc.issuer; docYear = doc.issueYear
                        docCategory = doc.category; docDesc = doc.description
                        adminViewModel.loadExistingDocumentForEdit(doc)
                    }) { Icon(Icons.Default.Edit, contentDescription = "تعديل/استبدال") }
                    IconButton(onClick = { adminViewModel.deleteDocument(doc) }) {
                        Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
