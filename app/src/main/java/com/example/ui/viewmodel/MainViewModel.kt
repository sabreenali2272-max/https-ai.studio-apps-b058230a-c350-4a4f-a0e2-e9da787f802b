package com.example.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AcademicRole
import com.example.data.model.AdminMember
import com.example.data.model.Announcement
import com.example.data.model.AuditLog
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
import com.example.data.model.TeamChallenge
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.ActivityRepository
import com.example.data.repository.KnowledgeRepository
import com.example.data.repository.SeedDataHelper
import com.example.ui.components.DailyQuickQuestion
import com.example.ui.components.DailyQuickQuizAnswerState
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val db: FirebaseFirestore,
    private val knowledgeRepo: KnowledgeRepository,
    private val activityRepo: ActivityRepository,
    private val currentUserId: String,
    initialRole: AcademicRole
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _dailyQuickQuizState = MutableStateFlow(DailyQuickQuizAnswerState())
    val dailyQuickQuizState: StateFlow<DailyQuickQuizAnswerState> = _dailyQuickQuizState.asStateFlow()

    val userProfile: StateFlow<UiState<UserProfile?>> =
        knowledgeRepo.observeCurrentUserProfile(currentUserId).toUiState()

    val announcements: StateFlow<UiState<List<Announcement>>> =
        knowledgeRepo.observeAnnouncements().toUiState()

    val topics: StateFlow<UiState<List<QualityTopic>>> =
        knowledgeRepo.observeTopics().toUiState()

    val qaEntries: StateFlow<UiState<List<QaEntry>>> =
        knowledgeRepo.observeQaEntries().toUiState()

    val documents: StateFlow<UiState<List<LibraryDocument>>> =
        knowledgeRepo.observeDocuments().toUiState()

    val qaUnitInfo: StateFlow<UiState<QaUnitInfo?>> =
        knowledgeRepo.observeQaUnitInfo().toUiState()

    val quizzes: StateFlow<UiState<List<Quiz>>> =
        activityRepo.observeQuizzes().toUiState()

    val learningLessons: StateFlow<UiState<List<LearningLesson>>> =
        activityRepo.observeLearningLessons().toUiState()

    val lessonProgress: StateFlow<UiState<List<LessonProgress>>> =
        activityRepo.observeLessonProgress(currentUserId).toUiState()

    val leaderboard: StateFlow<UiState<List<LeaderboardEntry>>> =
        activityRepo.observeLeaderboard().toUiState()

    val teamChallenges: StateFlow<UiState<List<TeamChallenge>>> =
        activityRepo.observeTeamChallenges().toUiState()

    val userQuizAttempts: StateFlow<UiState<List<QuizAttempt>>> =
        activityRepo.observeUserQuizAttempts(currentUserId).toUiState()

    val userChatSessions: StateFlow<UiState<List<ChatSession>>> =
        activityRepo.observeUserChatSessions(currentUserId).toUiState()

    // Admin-only aggregated streams (only collected when isAdmin == true)
    val allUsersAdmin: StateFlow<List<UserProfile>> =
        knowledgeRepo.observeAllUsersForAdmin()
            .catch { err -> handleNonFatalStreamError("allUsers", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allQuizAttemptsAdmin: StateFlow<List<QuizAttempt>> =
        activityRepo.observeAllQuizAttemptsForAdmin()
            .catch { err -> handleNonFatalStreamError("allAttempts", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allChatSessionsAdmin: StateFlow<List<ChatSession>> =
        activityRepo.observeAllChatSessionsForAdmin()
            .catch { err -> handleNonFatalStreamError("allChats", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val auditLogsAdmin: StateFlow<List<AuditLog>> =
        knowledgeRepo.observeAuditLogs()
            .catch { err -> handleNonFatalStreamError("auditLogs", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminMembers: StateFlow<List<AdminMember>> =
        knowledgeRepo.observeAdmins()
            .catch { err -> handleNonFatalStreamError("admins", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            knowledgeRepo.ensureUserProfile(initialRole)
            val adminFlag = knowledgeRepo.checkIsAdmin()
            _isAdmin.value = adminFlag
            if (adminFlag) {
                SeedDataHelper.seedInitialContentIfEmpty(db, knowledgeRepo, activityRepo)
            }
        }
    }

    fun updateRole(role: AcademicRole) {
        viewModelScope.launch {
            val res = knowledgeRepo.updateAcademicRole(role)
            _statusMessage.value = if (res.isSuccess) "تم تحديث الصفة الأكاديمية إلى: ${role.arabicLabel}" else "تعذر تحديث الصفة الأكاديمية."
        }
    }

    fun completeLesson(lesson: LearningLesson) {
        viewModelScope.launch {
            val res = activityRepo.completeLesson(lesson)
            _statusMessage.value = if (res.isSuccess) {
                "أحسنت! تم إتمام الدرس وإضافة ${lesson.pointsReward} نقطة لرصيدك."
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر حفظ تقدم الدرس."
            }
        }
    }

    fun seedStarterContent() {
        viewModelScope.launch {
            val res = SeedDataHelper.seedInitialContentIfEmpty(db, knowledgeRepo, activityRepo)
            _statusMessage.value = res.getOrElse { it.localizedMessage ?: "تعذر تهيئة المحتوى." }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun syncDailyQuickQuizState(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(
            "qbot_daily_quiz_$currentUserId",
            Context.MODE_PRIVATE
        )
        _dailyQuickQuizState.value = DailyQuickQuizAnswerState(
            answeredDayKey = prefs.getLong("answered_day_key", -1L),
            selectedOptionIndex = prefs.getInt("selected_option_index", -1),
            wasCorrect = prefs.getBoolean("was_correct", false),
            pointsAwarded = prefs.getLong("points_awarded", 0L),
            streakDays = prefs.getInt("streak_days", 0)
        )
    }

    fun submitDailyQuickQuizAnswer(
        context: Context,
        dayKey: Long,
        selectedIndex: Int,
        question: DailyQuickQuestion
    ) {
        val prev = _dailyQuickQuizState.value
        if (prev.answeredDayKey == dayKey) return

        val isCorrect = selectedIndex == question.correctIndex
        val pointsAwarded = if (isCorrect) question.correctPoints else question.participationPoints
        val newStreak = if (prev.answeredDayKey == dayKey - 1L) prev.streakDays + 1 else 1

        val updated = DailyQuickQuizAnswerState(
            answeredDayKey = dayKey,
            selectedOptionIndex = selectedIndex,
            wasCorrect = isCorrect,
            pointsAwarded = pointsAwarded,
            streakDays = newStreak
        )
        _dailyQuickQuizState.value = updated

        val prefs = context.applicationContext.getSharedPreferences(
            "qbot_daily_quiz_$currentUserId",
            Context.MODE_PRIVATE
        )
        prefs.edit()
            .putLong("answered_day_key", dayKey)
            .putInt("selected_option_index", selectedIndex)
            .putBoolean("was_correct", isCorrect)
            .putLong("points_awarded", pointsAwarded)
            .putInt("streak_days", newStreak)
            .apply()

        viewModelScope.launch {
            val res = activityRepo.awardDailyQuickQuizPoints(pointsAwarded)
            _statusMessage.value = if (res.isSuccess) {
                if (isCorrect) {
                    "إجابة صحيحة! أُضيفت +$pointsAwarded نقطة جودة لرصيدك."
                } else {
                    "شكرًا لمشاركتك! أُضيفت +$pointsAwarded نقاط تشجيعية لرصيدك."
                }
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر حفظ نقاط الاختبار السريع."
            }
        }
    }

    private fun <T> Flow<T>.toUiState(): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w("MainVM", "Stream error", root)
                emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل البيانات من السحابة."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    private fun handleNonFatalStreamError(tag: String, error: Throwable) {
        val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        Log.w("MainVM", "Admin stream $tag error", fsErr ?: error)
    }
}
