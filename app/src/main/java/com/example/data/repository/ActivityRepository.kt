package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.ChatMessageRecord
import com.example.data.model.ChatSession
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LearningLesson
import com.example.data.model.LessonProgress
import com.example.data.model.Quiz
import com.example.data.model.QuizAttempt
import com.example.data.model.QuizQuestion
import com.example.data.model.TeamChallenge
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ActivityRepository(
    private val db: FirebaseFirestore,
    private val knowledgeRepository: KnowledgeRepository
) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        KnowledgeRepository(context)
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول أولًا.")

    private fun requireDisplayName(): String =
        auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "مستخدم Q-BOT"

    // --- Quizzes & Questions ---

    fun observeQuizzes(): Flow<List<Quiz>> =
        db.collection("quizzes").snapshots().map { snap ->
            snap.toObjects(Quiz::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedBy { it.learningLevel }
        }

    fun observeQuizQuestions(quizId: String): Flow<List<QuizQuestion>> =
        db.collection("quizzes").document(quizId)
            .collection("questions")
            .snapshots()
            .map { snap ->
                snap.toObjects(QuizQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.orderIndex }
            }

    suspend fun saveQuiz(quiz: Quiz): Result<String> {
        val uid = requireUserId()
        val isNew = quiz.id.isBlank()
        val docRef = if (isNew) db.collection("quizzes").document() else db.collection("quizzes").document(quiz.id)
        return try {
            if (isNew) {
                val payload = mapOf(
                    "title" to quiz.title.trim(),
                    "description" to quiz.description.trim(),
                    "topicCategory" to quiz.topicCategory.trim(),
                    "difficulty" to quiz.difficulty,
                    "quizType" to quiz.quizType,
                    "pointsPerQuestion" to quiz.pointsPerQuestion.coerceIn(1L, 200L),
                    "learningLevel" to quiz.learningLevel.coerceIn(0L, 4L),
                    "questionCount" to quiz.questionCount,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                knowledgeRepository.recordAuditLog("CREATE", "QUIZ", quiz.title, "إنشاء اختبار جديد", payload)
            } else {
                val updates = mapOf(
                    "title" to quiz.title.trim(),
                    "description" to quiz.description.trim(),
                    "topicCategory" to quiz.topicCategory.trim(),
                    "difficulty" to quiz.difficulty,
                    "quizType" to quiz.quizType,
                    "pointsPerQuestion" to quiz.pointsPerQuestion.coerceIn(1L, 200L),
                    "learningLevel" to quiz.learningLevel.coerceIn(0L, 4L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
                knowledgeRepository.recordAuditLog("UPDATE", "QUIZ", quiz.title, "تعديل بيانات اختبار", updates)
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteQuiz(quiz: Quiz): Result<Unit> {
        return try {
            requireUserId()
            val quizRef = db.collection("quizzes").document(quiz.id)
            val qs = quizRef.collection("questions").get().await()
            qs.documents.forEach { it.reference.delete().await() }
            quizRef.delete().await()
            knowledgeRepository.recordAuditLog("DELETE", "QUIZ", quiz.title, "حذف اختبار", mapOf("title" to quiz.title))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "quizzes/${quiz.id}")
            Result.failure(e)
        }
    }

    suspend fun saveQuizQuestion(quizId: String, question: QuizQuestion): Result<Unit> {
        requireUserId()
        val quizRef = db.collection("quizzes").document(quizId)
        val isNew = question.id.isBlank()
        val qRef = if (isNew) quizRef.collection("questions").document() else quizRef.collection("questions").document(question.id)
        return try {
            if (isNew) {
                val existingCount = quizRef.collection("questions").get().await().size().toLong()
                val payload = mapOf(
                    "quizId" to quizId,
                    "questionText" to question.questionText.trim(),
                    "questionType" to question.questionType,
                    "options" to question.options.filter { it.isNotBlank() }.take(6),
                    "correctAnswer" to question.correctAnswer.trim(),
                    "explanation" to question.explanation.trim(),
                    "points" to question.points.coerceIn(1L, 200L),
                    "difficulty" to question.difficulty,
                    "orderIndex" to existingCount,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                qRef.set(payload).await()
                quizRef.update(
                    mapOf(
                        "questionCount" to existingCount + 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                knowledgeRepository.recordAuditLog("CREATE", "QUIZ_QUESTION", question.questionText.take(60), "إضافة سؤال لاختبار", payload)
            } else {
                val updates = mapOf(
                    "questionText" to question.questionText.trim(),
                    "questionType" to question.questionType,
                    "options" to question.options.filter { it.isNotBlank() }.take(6),
                    "correctAnswer" to question.correctAnswer.trim(),
                    "explanation" to question.explanation.trim(),
                    "points" to question.points.coerceIn(1L, 200L),
                    "difficulty" to question.difficulty,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                qRef.update(updates).await()
                knowledgeRepository.recordAuditLog("UPDATE", "QUIZ_QUESTION", question.questionText.take(60), "تعديل سؤال باختبار", updates)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, qRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteQuizQuestion(quizId: String, question: QuizQuestion): Result<Unit> {
        return try {
            requireUserId()
            val quizRef = db.collection("quizzes").document(quizId)
            quizRef.collection("questions").document(question.id).delete().await()
            val remaining = quizRef.collection("questions").get().await().size().toLong()
            quizRef.update(
                mapOf(
                    "questionCount" to remaining,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            knowledgeRepository.recordAuditLog("DELETE", "QUIZ_QUESTION", question.questionText.take(60), "حذف سؤال من اختبار", mapOf("quizId" to quizId))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "quizzes/$quizId/questions/${question.id}")
            Result.failure(e)
        }
    }

    // --- Quiz Attempts & Analytics ---

    fun observeUserQuizAttempts(userId: String): Flow<List<QuizAttempt>> =
        db.collection("quiz_attempts")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(QuizAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeAllQuizAttemptsForAdmin(): Flow<List<QuizAttempt>> =
        db.collection("quiz_attempts")
            .snapshots()
            .map { snap ->
                snap.toObjects(QuizAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    suspend fun recordQuizAttempt(
        quiz: Quiz,
        score: Long,
        maxScore: Long
    ): Result<Unit> {
        val uid = requireUserId()
        val safeMax = maxScore.coerceAtLeast(1L)
        val percentage = ((score * 100L) / safeMax).coerceIn(0L, 100L)
        val passed = percentage >= 60L
        return try {
            db.collection("quiz_attempts").document().set(
                mapOf(
                    "userId" to uid,
                    "userName" to requireDisplayName(),
                    "quizId" to quiz.id,
                    "quizTitle" to quiz.title,
                    "score" to score,
                    "maxScore" to safeMax,
                    "percentage" to percentage,
                    "passed" to passed,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            knowledgeRepository.awardPointsToCurrentUser(score, isQuiz = true)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "quiz_attempts")
            Result.failure(e)
        }
    }

    // --- Chat Sessions & Messages ---

    fun observeUserChatSessions(userId: String): Flow<List<ChatSession>> =
        db.collection("chat_sessions")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(ChatSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }

    fun observeAllChatSessionsForAdmin(): Flow<List<ChatSession>> =
        db.collection("chat_sessions")
            .snapshots()
            .map { snap ->
                snap.toObjects(ChatSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }

    fun observeSessionMessages(sessionId: String, userId: String): Flow<List<ChatMessageRecord>> =
        db.collection("chat_sessions").document(sessionId)
            .collection("messages")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(ChatMessageRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(
                        compareBy<ChatMessageRecord>(
                            { it.createdAt?.seconds ?: Long.MAX_VALUE },
                            { it.createdAt?.nanoseconds ?: 0 },
                            { if (it.role == "user") 0 else 1 }
                        )
                    )
            }

    suspend fun deleteChatSession(sessionId: String, userId: String): Result<Unit> {
        val uid = requireUserId()
        if (uid != userId) return Result.failure(SecurityException("غير مصرح بحذف هذه المحادثة."))
        return try {
            val sessionRef = db.collection("chat_sessions").document(sessionId)
            val msgs = sessionRef.collection("messages")
                .whereEqualTo("userId", uid)
                .get()
                .await()
            msgs.documents.forEach { it.reference.delete().await() }
            sessionRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "chat_sessions/$sessionId")
            Result.failure(e)
        }
    }

    suspend fun createOrAppendChatExchange(
        existingSessionId: String?,
        userQuestion: String,
        assistantAnswer: String,
        topicMatched: String,
        sourcesUsed: List<String>
    ): Result<String> {
        val uid = requireUserId()
        return try {
            val sessionRef = if (existingSessionId.isNullOrBlank()) {
                val ref = db.collection("chat_sessions").document()
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "userName" to requireDisplayName(),
                        "firstQuestion" to userQuestion.take(900),
                        "topicMatched" to topicMatched.take(180),
                        "messageCount" to 2L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                ref
            } else {
                val ref = db.collection("chat_sessions").document(existingSessionId)
                ref.update(
                    mapOf(
                        "topicMatched" to topicMatched.take(180),
                        "messageCount" to FieldValue.increment(2L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                ref
            }

            sessionRef.collection("messages").document().set(
                mapOf(
                    "userId" to uid,
                    "role" to "user",
                    "content" to userQuestion.take(19000),
                    "sourcesUsed" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            sessionRef.collection("messages").document().set(
                mapOf(
                    "userId" to uid,
                    "role" to "assistant",
                    "content" to assistantAnswer.take(19000),
                    "sourcesUsed" to sourcesUsed.take(10),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(sessionRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "chat_sessions")
            Result.failure(e)
        }
    }

    // --- Learning Path Lessons & Progress ---

    fun observeLearningLessons(): Flow<List<LearningLesson>> =
        db.collection("learning_lessons").snapshots().map { snap ->
            snap.toObjects(LearningLesson::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedWith(compareBy<LearningLesson> { it.levelNumber }.thenBy { it.orderIndex })
        }

    fun observeLessonProgress(userId: String): Flow<List<LessonProgress>> =
        db.collection("users").document(userId)
            .collection("lesson_progress")
            .snapshots()
            .map { snap ->
                snap.toObjects(LessonProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    suspend fun completeLesson(lesson: LearningLesson): Result<Unit> {
        val uid = requireUserId()
        val progressRef = db.collection("users").document(uid)
            .collection("lesson_progress").document(lesson.id)
        return try {
            val existing = progressRef.get().await()
            if (!existing.exists()) {
                progressRef.set(
                    mapOf(
                        "lessonId" to lesson.id,
                        "levelNumber" to lesson.levelNumber,
                        "completedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                knowledgeRepository.awardPointsToCurrentUser(lesson.pointsReward, isLesson = true)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, progressRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveLearningLesson(lesson: LearningLesson): Result<Unit> {
        requireUserId()
        val isNew = lesson.id.isBlank()
        val docRef = if (isNew) db.collection("learning_lessons").document() else db.collection("learning_lessons").document(lesson.id)
        return try {
            if (isNew) {
                val payload = mapOf(
                    "levelNumber" to lesson.levelNumber.coerceIn(1L, 4L),
                    "levelTitle" to lesson.levelTitle.trim(),
                    "title" to lesson.title.trim(),
                    "summary" to lesson.summary.trim(),
                    "activityPrompt" to lesson.activityPrompt.trim(),
                    "pointsReward" to lesson.pointsReward.coerceIn(1L, 500L),
                    "orderIndex" to lesson.orderIndex,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                knowledgeRepository.recordAuditLog("CREATE", "LESSON", lesson.title, "إضافة درس تعليمي", payload)
            } else {
                val updates = mapOf(
                    "levelNumber" to lesson.levelNumber.coerceIn(1L, 4L),
                    "levelTitle" to lesson.levelTitle.trim(),
                    "title" to lesson.title.trim(),
                    "summary" to lesson.summary.trim(),
                    "activityPrompt" to lesson.activityPrompt.trim(),
                    "pointsReward" to lesson.pointsReward.coerceIn(1L, 500L),
                    "orderIndex" to lesson.orderIndex,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
                knowledgeRepository.recordAuditLog("UPDATE", "LESSON", lesson.title, "تعديل درس تعليمي", updates)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteLearningLesson(lesson: LearningLesson): Result<Unit> {
        return try {
            requireUserId()
            db.collection("learning_lessons").document(lesson.id).delete().await()
            knowledgeRepository.recordAuditLog("DELETE", "LESSON", lesson.title, "حذف درس تعليمي", mapOf("title" to lesson.title))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "learning_lessons/${lesson.id}")
            Result.failure(e)
        }
    }

    // --- Leaderboard & Team Challenges ---

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> =
        db.collection("leaderboard").snapshots().map { snap ->
            snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.points }
        }

    fun observeTeamChallenges(): Flow<List<TeamChallenge>> =
        db.collection("team_challenges").snapshots().map { snap ->
            snap.toObjects(TeamChallenge::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    suspend fun saveTeamChallenge(challenge: TeamChallenge): Result<Unit> {
        val uid = requireUserId()
        val isNew = challenge.id.isBlank()
        val docRef = if (isNew) db.collection("team_challenges").document() else db.collection("team_challenges").document(challenge.id)
        return try {
            if (isNew) {
                val payload = mapOf(
                    "title" to challenge.title.trim(),
                    "teamName" to challenge.teamName.trim(),
                    "topicCategory" to challenge.topicCategory.trim(),
                    "targetScore" to challenge.targetScore.coerceAtLeast(10L),
                    "currentScore" to 0L,
                    "participantCount" to 0L,
                    "active" to challenge.active,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                knowledgeRepository.recordAuditLog("CREATE", "TEAM_CHALLENGE", challenge.title, "إنشاء تحدٍ جماعي", payload)
            } else {
                val updates = mapOf(
                    "title" to challenge.title.trim(),
                    "teamName" to challenge.teamName.trim(),
                    "topicCategory" to challenge.topicCategory.trim(),
                    "targetScore" to challenge.targetScore.coerceAtLeast(10L),
                    "active" to challenge.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
                knowledgeRepository.recordAuditLog("UPDATE", "TEAM_CHALLENGE", challenge.title, "تعديل تحدٍ جماعي", updates)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun contributeToTeamChallenge(challengeId: String, points: Long): Result<Unit> {
        requireUserId()
        return try {
            db.collection("team_challenges").document(challengeId).update(
                mapOf(
                    "currentScore" to FieldValue.increment(points),
                    "participantCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            knowledgeRepository.awardPointsToCurrentUser(points)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "team_challenges/$challengeId")
            Result.failure(e)
        }
    }

    suspend fun deleteTeamChallenge(challenge: TeamChallenge): Result<Unit> {
        return try {
            requireUserId()
            db.collection("team_challenges").document(challenge.id).delete().await()
            knowledgeRepository.recordAuditLog("DELETE", "TEAM_CHALLENGE", challenge.title, "حذف تحدٍ جماعي", mapOf("title" to challenge.title))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "team_challenges/${challenge.id}")
            Result.failure(e)
        }
    }

    suspend fun awardDailyQuickQuizPoints(points: Long): Result<Unit> {
        requireUserId()
        return knowledgeRepository.awardPointsToCurrentUser(points, isQuiz = false)
    }
}
