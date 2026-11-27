package com.example.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.QBotAiService
import com.example.data.model.Announcement
import com.example.data.model.AuditLog
import com.example.data.model.LearningLesson
import com.example.data.model.LibraryDocument
import com.example.data.model.QaEntry
import com.example.data.model.QaUnitInfo
import com.example.data.model.QualityTopic
import com.example.data.model.Quiz
import com.example.data.model.QuizQuestion
import com.example.data.model.TeamChallenge
import com.example.data.rag.DocumentParserAndRag
import com.example.data.repository.ActivityRepository
import com.example.data.repository.KnowledgeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class AdminViewModel(
    private val aiService: QBotAiService,
    private val knowledgeRepo: KnowledgeRepository,
    private val activityRepo: ActivityRepository
) : ViewModel() {

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback.asStateFlow()

    private val _extractedFileName = MutableStateFlow("")
    val extractedFileName: StateFlow<String> = _extractedFileName.asStateFlow()

    private val _extractedFileType = MutableStateFlow("TXT")
    val extractedFileType: StateFlow<String> = _extractedFileType.asStateFlow()

    private val _extractedFileText = MutableStateFlow("")
    val extractedFileText: StateFlow<String> = _extractedFileText.asStateFlow()

    fun setExtractedTextManually(text: String) {
        _extractedFileText.value = text
    }

    fun clearExtractedFile() {
        _extractedFileName.value = ""
        _extractedFileType.value = "TXT"
        _extractedFileText.value = ""
    }

    fun processSelectedFile(context: Context, uri: Uri) {
        viewModelScope.launch {
            _busy.value = true
            _feedback.value = "جارٍ قراءة الملف واستخراج النص..."
            try {
                val extracted = DocumentParserAndRag.extractFileContent(context, uri)
                _extractedFileName.value = extracted.fileName
                _extractedFileType.value = extracted.fileType
                var text = extracted.extractedText
                if (extracted.fileType == "PDF" && extracted.pageBitmapsForOcr.isNotEmpty()) {
                    _feedback.value = "جارٍ استخراج النص العربي من صفحات PDF بالذكاء الاصطناعي..."
                    val ocrText = aiService.extractTextFromPdfBitmaps(extracted.pageBitmapsForOcr, extracted.fileName)
                    if (ocrText.isNotBlank()) {
                        text = ocrText
                    }
                }
                _extractedFileText.value = text
                _feedback.value = if (text.isNotBlank()) {
                    "تم استخراج النص من (${extracted.fileName}) بنجاح. يمكنك مراجعته ثم الحفظ والفهرسة."
                } else {
                    extracted.extractionNote.ifBlank { "الملف فارغ أو مشفر. يمكنك لصق النص يدويًا للفهرسة في RAG." }
                }
            } catch (e: Exception) {
                _feedback.value = "تعذر قراءة الملف: ${e.localizedMessage}"
            } finally {
                _busy.value = false
            }
        }
    }

    fun loadExistingDocumentForEdit(doc: LibraryDocument) {
        viewModelScope.launch {
            _busy.value = true
            _extractedFileName.value = doc.fileName
            _extractedFileType.value = doc.fileType
            val full = knowledgeRepo.fetchDocumentFullText(doc.id)
            _extractedFileText.value = full.ifBlank { doc.contentPreview }
            _busy.value = false
        }
    }

    fun saveDocument(
        existingDocId: String?,
        title: String,
        issuer: String,
        issueYear: String,
        category: String,
        description: String,
        fileName: String,
        fileType: String,
        fullText: String
    ) {
        if (title.isBlank() || issuer.isBlank() || issueYear.isBlank()) {
            _feedback.value = "يرجى إدخال اسم الوثيقة والجهة المصدرة وسنة الإصدار."
            return
        }
        viewModelScope.launch {
            _busy.value = true
            val res = knowledgeRepo.saveDocumentWithChunks(
                existingDocId = existingDocId,
                title = title,
                issuer = issuer,
                issueYear = issueYear,
                category = category,
                description = description,
                fileName = fileName.ifBlank { "$title.txt" },
                fileType = fileType.ifBlank { "TXT" },
                fullText = fullText
            )
            _busy.value = false
            _feedback.value = if (res.isSuccess) {
                clearExtractedFile()
                "تم حفظ الوثيقة وفهرسة فقراتها بنجاح في قاعدة المعرفة."
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر حفظ الوثيقة."
            }
        }
    }

    fun deleteDocument(doc: LibraryDocument) {
        runAction("تم حذف الوثيقة بنجاح.") { knowledgeRepo.deleteDocument(doc) }
    }

    fun saveTopic(topic: QualityTopic) {
        if (topic.title.isBlank() || topic.officialInfo.isBlank()) {
            _feedback.value = "يرجى إدخال عنوان الموضوع والمعلومة الرسمية."
            return
        }
        runAction("تم حفظ الموضوع بنجاح.") { knowledgeRepo.saveTopic(topic) }
    }

    fun deleteTopic(topic: QualityTopic) {
        runAction("تم حذف الموضوع.") { knowledgeRepo.deleteTopic(topic) }
    }

    fun saveQa(entry: QaEntry) {
        if (entry.question.isBlank() || entry.answer.isBlank()) {
            _feedback.value = "يرجى كتابة السؤال والإجابة."
            return
        }
        runAction("تم حفظ السؤال والإجابة بنجاح.") { knowledgeRepo.saveQaEntry(entry) }
    }

    fun deleteQa(entry: QaEntry) {
        runAction("تم حذف السؤال.") { knowledgeRepo.deleteQaEntry(entry) }
    }

    fun saveAnnouncement(ann: Announcement) {
        if (ann.title.isBlank() || ann.body.isBlank()) {
            _feedback.value = "يرجى إدخال عنوان الإعلان ونصه."
            return
        }
        runAction("تم نشر الإعلان بنجاح.") { knowledgeRepo.saveAnnouncement(ann) }
    }

    fun deleteAnnouncement(ann: Announcement) {
        runAction("تم حذف الإعلان.") { knowledgeRepo.deleteAnnouncement(ann) }
    }

    fun saveQaUnitInfo(info: QaUnitInfo) {
        runAction("تم تحديث بيانات وحدة ضمان الجودة بنجاح.") { knowledgeRepo.saveQaUnitInfo(info) }
    }

    fun observeQuestionsForQuiz(quizId: String): Flow<List<QuizQuestion>> =
        activityRepo.observeQuizQuestions(quizId)

    fun saveQuiz(quiz: Quiz, onSaved: (String) -> Unit = {}) {
        if (quiz.title.isBlank()) {
            _feedback.value = "يرجى إدخال عنوان الاختبار."
            return
        }
        viewModelScope.launch {
            _busy.value = true
            val res = activityRepo.saveQuiz(quiz)
            _busy.value = false
            res.onSuccess { id ->
                _feedback.value = "تم حفظ الاختبار بنجاح."
                onSaved(id)
            }.onFailure { err ->
                _feedback.value = err.localizedMessage ?: "تعذر حفظ الاختبار."
            }
        }
    }

    fun deleteQuiz(quiz: Quiz) {
        runAction("تم حذف الاختبار.") { activityRepo.deleteQuiz(quiz) }
    }

    fun saveQuizQuestion(quizId: String, question: QuizQuestion) {
        if (question.questionText.isBlank() || question.correctAnswer.isBlank()) {
            _feedback.value = "يرجى إدخال نص السؤال والإجابة الصحيحة."
            return
        }
        runAction("تم حفظ السؤال بنجاح.") { activityRepo.saveQuizQuestion(quizId, question) }
    }

    fun deleteQuizQuestion(quizId: String, question: QuizQuestion) {
        runAction("تم حذف السؤال.") { activityRepo.deleteQuizQuestion(quizId, question) }
    }

    fun saveLesson(lesson: LearningLesson) {
        if (lesson.title.isBlank() || lesson.summary.isBlank()) {
            _feedback.value = "يرجى إدخال عنوان الدرس وملخصه."
            return
        }
        runAction("تم حفظ الدرس التعليمي.") { activityRepo.saveLearningLesson(lesson) }
    }

    fun deleteLesson(lesson: LearningLesson) {
        runAction("تم حذف الدرس.") { activityRepo.deleteLearningLesson(lesson) }
    }

    fun saveTeamChallenge(challenge: TeamChallenge) {
        if (challenge.title.isBlank() || challenge.teamName.isBlank()) {
            _feedback.value = "يرجى إدخال عنوان التحدي واسم الفريق."
            return
        }
        runAction("تم حفظ التحدي الجماعي.") { activityRepo.saveTeamChallenge(challenge) }
    }

    fun deleteTeamChallenge(challenge: TeamChallenge) {
        runAction("تم حذف التحدي.") { activityRepo.deleteTeamChallenge(challenge) }
    }

    fun addAdmin(uid: String, email: String, name: String) {
        if (uid.isBlank() || email.isBlank()) {
            _feedback.value = "يرجى إدخال معرّف المستخدم (UID) والبريد الإلكتروني."
            return
        }
        runAction("تم منح صلاحية الإدارة بنجاح.") { knowledgeRepo.addAdminMember(uid, email, name) }
    }

    fun removeAdmin(uid: String, name: String) {
        runAction("تمت إزالة صلاحية الإدارة.") { knowledgeRepo.removeAdminMember(uid, name) }
    }

    fun shareJsonBackup(
        context: Context,
        topics: List<QualityTopic>,
        qaEntries: List<QaEntry>,
        documents: List<LibraryDocument>,
        quizzes: List<Quiz>,
        logs: List<AuditLog>
    ) {
        viewModelScope.launch {
            val backupJson = JSONObject().apply {
                put("app", "Q-BOT Nursing Fayoum")
                put("topicsCount", topics.size)
                put("qaCount", qaEntries.size)
                put("documentsCount", documents.size)
                put("quizzesCount", quizzes.size)
                put("topics", JSONArray(topics.map { JSONObject().put("title", it.title).put("category", it.category).put("officialInfo", it.officialInfo) }))
                put("qaEntries", JSONArray(qaEntries.map { JSONObject().put("question", it.question).put("answer", it.answer) }))
                put("documents", JSONArray(documents.map { JSONObject().put("title", it.title).put("issuer", it.issuer).put("year", it.issueYear) }))
            }.toString(2)

            knowledgeRepo.recordAuditLog("BACKUP", "SYSTEM", "نسخة احتياطية شاملة", "تصدير نسخة احتياطية JSON للمحتوى", mapOf("topics" to topics.size, "docs" to documents.size))

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Q-BOT Backup JSON")
                putExtra(Intent.EXTRA_TEXT, backupJson)
            }
            context.startActivity(Intent.createChooser(sendIntent, "حفظ أو مشاركة النسخة الاحتياطية"))
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    private fun runAction(successText: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _busy.value = true
            val res = block()
            _busy.value = false
            _feedback.value = if (res.isSuccess) successText else (res.exceptionOrNull()?.localizedMessage ?: "حدث خطأ أثناء التنفيذ.")
        }
    }
}
