package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class AcademicRole(val code: String, val arabicLabel: String) {
    STUDENT("student", "طالب / طالبة"),
    FACULTY("faculty", "عضو هيئة تدريس"),
    ASSISTANT("assistant", "الهيئة المعاونة"),
    STAFF("staff", "الجهاز الإداري"),
    QA_MEMBER("qa_member", "عضو وحدة ضمان الجودة");

    companion object {
        fun fromCode(code: String?): AcademicRole =
            entries.firstOrNull { it.code == code } ?: STUDENT
    }
}

object DocumentCategories {
    val all = listOf(
        "الأدلة الرسمية للهيئة القومية لضمان جودة التعليم والاعتماد NAQAAE",
        "معايير الاعتماد المؤسسي",
        "معايير الاعتماد البرامجي",
        "أدلة قطاع التمريض",
        "اللوائح والقرارات",
        "النماذج والاستمارات",
        "التقارير السنوية",
        "خطط التحسين",
        "الأدلة الداخلية للكلية"
    )
}

object QualityTopicCategories {
    val all = listOf(
        "مفهوم الجودة الشاملة",
        "ثقافة الجودة",
        "الاعتماد المؤسسي",
        "الاعتماد البرامجي",
        "معايير الاعتماد المؤسسي",
        "معايير الاعتماد البرامجي",
        "معايير قطاع التمريض",
        "القيادة والحوكمة",
        "التخطيط الاستراتيجي",
        "أعضاء هيئة التدريس والهيئة المعاونة",
        "التعليم والتعلم",
        "الطلاب والخريجون",
        "البحث العلمي",
        "خدمة المجتمع وتنمية البيئة",
        "الدراسات العليا",
        "الموارد المالية والمادية",
        "نظم ضمان الجودة والتحسين المستمر",
        "التدريب العملي والتدريب الميداني",
        "دور وحدة ضمان الجودة",
        "دور الطالب في تحقيق الجودة",
        "دور عضو هيئة التدريس في الجودة"
    )
}

object AmbassadorLevels {
    data class LevelInfo(val level: Int, val title: String, val subtitle: String, val minPoints: Int)

    val all = listOf(
        LevelInfo(1, "أنا أفهم الجودة", "التعرف على مفاهيم الجودة الشاملة وأهميتها في التعليم التمريضي", 0),
        LevelInfo(2, "أنا أعرف الاعتماد", "فهم معايير الاعتماد المؤسسي والبرامجي وقطاع التمريض", 100),
        LevelInfo(3, "أنا أشارك في الجودة", "تطبيق معايير الجودة في المقررات والتدريب الإكلينيكي", 250),
        LevelInfo(4, "أنا سفير الجودة", "قيادة مبادرات التحسين المستمر ونشر ثقافة الجودة بالكلية", 450)
    )

    fun levelForPoints(points: Int): Int =
        all.lastOrNull { points >= it.minPoints }?.level ?: 1

    fun infoForLevel(level: Int): LevelInfo =
        all.firstOrNull { it.level == level } ?: all.first()
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val academicRole: String = AcademicRole.STUDENT.code,
    val points: Long = 0L,
    val level: Long = 1L,
    val quizzesCompleted: Long = 0L,
    val lessonsCompleted: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val academicRole: String = AcademicRole.STUDENT.code,
    val points: Long = 0L,
    val level: Long = 1L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminMember(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val addedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QualityTopic(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "",
    val officialInfo: String = "",
    val simplifiedExplanation: String = "",
    val referenceSource: String = "",
    val requestCount: Long = 0L,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QaEntry(
    @DocumentId val id: String = "",
    val question: String = "",
    val answer: String = "",
    val topicCategory: String = "",
    val referenceSource: String = "",
    val askCount: Long = 0L,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val priority: String = "normal",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LibraryDocument(
    @DocumentId val id: String = "",
    val title: String = "",
    val issuer: String = "",
    val issueYear: String = "",
    val category: String = "",
    val description: String = "",
    val fileName: String = "",
    val fileType: String = "TXT",
    val chunkCount: Long = 0L,
    val indexed: Boolean = false,
    val contentPreview: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DocumentChunk(
    @DocumentId val id: String = "",
    val docId: String = "",
    val docTitle: String = "",
    val issuer: String = "",
    val issueYear: String = "",
    val chunkIndex: Long = 0L,
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Quiz(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val topicCategory: String = "",
    val difficulty: String = "easy",
    val quizType: String = "mixed",
    val pointsPerQuestion: Long = 10L,
    val learningLevel: Long = 0L,
    val questionCount: Long = 0L,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizQuestion(
    @DocumentId val id: String = "",
    val quizId: String = "",
    val questionText: String = "",
    val questionType: String = "mcq",
    val options: List<String> = emptyList(),
    val correctAnswer: String = "",
    val explanation: String = "",
    val points: Long = 10L,
    val difficulty: String = "easy",
    val orderIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val quizId: String = "",
    val quizTitle: String = "",
    val score: Long = 0L,
    val maxScore: Long = 100L,
    val percentage: Long = 0L,
    val passed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val firstQuestion: String = "",
    val topicMatched: String = "",
    val messageCount: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessageRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user",
    val content: String = "",
    val sourcesUsed: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LearningLesson(
    @DocumentId val id: String = "",
    val levelNumber: Long = 1L,
    val levelTitle: String = "",
    val title: String = "",
    val summary: String = "",
    val activityPrompt: String = "",
    val pointsReward: Long = 20L,
    val orderIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val lessonId: String = "",
    val levelNumber: Long = 1L,
    @ServerTimestamp val completedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QaUnitInfo(
    @DocumentId val id: String = "",
    val mission: String = "",
    val vision: String = "",
    val objectives: List<String> = emptyList(),
    val responsibilities: List<String> = emptyList(),
    val cultureRole: String = "",
    val studentRole: String = "",
    val participationImportance: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val adminUid: String = "",
    val adminName: String = "",
    val actionType: String = "CREATE",
    val entityType: String = "",
    val entityTitle: String = "",
    val details: String = "",
    val snapshotJson: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TeamChallenge(
    @DocumentId val id: String = "",
    val title: String = "",
    val teamName: String = "",
    val topicCategory: String = "",
    val targetScore: Long = 100L,
    val currentScore: Long = 0L,
    val participantCount: Long = 0L,
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class RagRetrievedItem(
    val sourceTitle: String,
    val sourceMeta: String,
    val content: String,
    val score: Double,
    val isOfficialDocument: Boolean
)
