package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.configureAppCheck
import com.example.data.ai.QBotAiService
import com.example.data.model.AcademicRole
import com.example.data.model.UiState
import com.example.data.repository.ActivityRepository
import com.example.data.repository.KnowledgeRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.ModernAnimatedQualityBackground
import com.example.ui.components.QualityAmbassadorPolicy
import com.example.ui.components.UserProfileBottomSheet
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.ChallengeScreen
import com.example.ui.screens.ProgressDashboardScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.GlossaryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearningPathScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.QaUnitScreen
import com.example.ui.screens.UserGuideScreen
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.PureWhite
import com.example.ui.theme.QBotTheme
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.ChallengeViewModel
import com.example.ui.viewmodel.ChatViewModel
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object QBotRoutes {
    const val HOME = "home"
    const val CHAT = "chat"
    const val LIBRARY = "library"
    const val CHALLENGE = "challenge"
    const val LEARNING = "learning"
    const val QA_UNIT = "qa_unit"
    const val ANALYTICS = "analytics"
    const val GLOSSARY = "glossary"
    const val USER_GUIDE = "user_guide"
    const val ADMIN = "admin"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mandatory Step 1: Configure App Check with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            QBotTheme {
                QBotRootApp()
            }
        }
    }
}

@Composable
fun QBotRootApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var selectedRole by remember { mutableStateOf(AcademicRole.STUDENT) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            selectedRole = selectedRole,
            onRoleSelected = { selectedRole = it },
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            QBotAuthenticatedApp(
                currentUserId = user.uid,
                initialRole = selectedRole
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QBotAuthenticatedApp(
    currentUserId: String,
    initialRole: AcademicRole
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val databaseId = remember { context.getString(R.string.firestore_database_id) }
    val db = remember(databaseId) { FirebaseFirestore.getInstance(databaseId) }
    val knowledgeRepo = remember(db) { KnowledgeRepository(db) }
    val activityRepo = remember(db, knowledgeRepo) { ActivityRepository(db, knowledgeRepo) }
    val aiService = remember { QBotAiService() }

    val mainViewModel: MainViewModel = viewModel(
        key = "main_$currentUserId",
        factory = viewModelFactory {
            initializer {
                MainViewModel(db, knowledgeRepo, activityRepo, currentUserId, initialRole)
            }
        }
    )

    val chatViewModel: ChatViewModel = viewModel(
        key = "chat_$currentUserId",
        factory = viewModelFactory {
            initializer { ChatViewModel(aiService, knowledgeRepo, activityRepo) }
        }
    )

    val challengeViewModel: ChallengeViewModel = viewModel(
        key = "challenge_$currentUserId",
        factory = viewModelFactory {
            initializer { ChallengeViewModel(activityRepo) }
        }
    )

    val adminViewModel: AdminViewModel = viewModel(
        key = "admin_$currentUserId",
        factory = viewModelFactory {
            initializer { AdminViewModel(aiService, knowledgeRepo, activityRepo) }
        }
    )

    val isAdmin by mainViewModel.isAdmin.collectAsStateWithLifecycle()
    val statusMsg by mainViewModel.statusMessage.collectAsStateWithLifecycle()
    val userProfileState by mainViewModel.userProfile.collectAsStateWithLifecycle()
    val announcementsState by mainViewModel.announcements.collectAsStateWithLifecycle()
    val topicsState by mainViewModel.topics.collectAsStateWithLifecycle()
    val qaEntriesState by mainViewModel.qaEntries.collectAsStateWithLifecycle()
    val documentsState by mainViewModel.documents.collectAsStateWithLifecycle()
    val qaUnitState by mainViewModel.qaUnitInfo.collectAsStateWithLifecycle()
    val quizzesState by mainViewModel.quizzes.collectAsStateWithLifecycle()
    val lessonsState by mainViewModel.learningLessons.collectAsStateWithLifecycle()
    val lessonProgressState by mainViewModel.lessonProgress.collectAsStateWithLifecycle()
    val leaderboardState by mainViewModel.leaderboard.collectAsStateWithLifecycle()
    val teamChallengesState by mainViewModel.teamChallenges.collectAsStateWithLifecycle()
    val userAttemptsState by mainViewModel.userQuizAttempts.collectAsStateWithLifecycle()
    val userChatsState by mainViewModel.userChatSessions.collectAsStateWithLifecycle()

    val userProfile = (userProfileState as? UiState.Success)?.data
    val announcements = (announcementsState as? UiState.Success)?.data.orEmpty()
    val topics = (topicsState as? UiState.Success)?.data.orEmpty()
    val qaEntries = (qaEntriesState as? UiState.Success)?.data.orEmpty()
    val documents = (documentsState as? UiState.Success)?.data.orEmpty()
    val qaUnitInfo = (qaUnitState as? UiState.Success)?.data
    val quizzes = (quizzesState as? UiState.Success)?.data.orEmpty()
    val lessons = (lessonsState as? UiState.Success)?.data.orEmpty()
    val lessonProgress = (lessonProgressState as? UiState.Success)?.data.orEmpty()
    val leaderboard = (leaderboardState as? UiState.Success)?.data.orEmpty()
    val teamChallenges = (teamChallengesState as? UiState.Success)?.data.orEmpty()
    val userAttempts = (userAttemptsState as? UiState.Success)?.data.orEmpty()
    val userChats = (userChatsState as? UiState.Success)?.data.orEmpty()
    val dailyQuickQuizState by mainViewModel.dailyQuickQuizState.collectAsStateWithLifecycle()

    LaunchedEffect(currentUserId) {
        mainViewModel.syncDailyQuickQuizState(context)
    }

    LaunchedEffect(statusMsg) {
        if (!statusMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusMsg!!)
            mainViewModel.clearStatusMessage()
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: QBotRoutes.HOME

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    var showProfileSheet by remember { mutableStateOf(false) }
    val userPoints = userProfile?.points ?: 0L
    val hasAmbassadorBadge = QualityAmbassadorPolicy.hasAmbassadorBadge(userPoints)
    val userRank = remember(leaderboard, currentUserId) {
        val idx = leaderboard.indexOfFirst { it.userId == currentUserId || it.id == currentUserId }
        if (idx >= 0) idx + 1 else null
    }

    if (showProfileSheet) {
        UserProfileBottomSheet(
            userProfile = userProfile,
            userAttempts = userAttempts,
            rank = userRank,
            onUpdateRole = { role -> mainViewModel.updateRole(role) },
            onDismiss = { showProfileSheet = false }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = DeepNavy,
                    titleContentColor = PureWhite,
                    actionIconContentColor = PureWhite,
                    navigationIconContentColor = PureWhite
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Q-BOT", fontWeight = FontWeight.Bold, color = GoldAccent)
                        Text("• تمريض الفيوم", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                    }
                },
                navigationIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isAdmin && currentRoute != QBotRoutes.ADMIN) {
                            IconButton(
                                onClick = { navigateTop(QBotRoutes.ADMIN) },
                                modifier = Modifier.testTag("topbar_admin_button")
                            ) {
                                Icon(Icons.Default.AdminPanelSettings, contentDescription = "لوحة الإدارة", tint = GoldAccent)
                            }
                        }
                        if (currentRoute != QBotRoutes.USER_GUIDE) {
                            IconButton(
                                onClick = { navigateTop(QBotRoutes.USER_GUIDE) },
                                modifier = Modifier.testTag("topbar_user_guide_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                    contentDescription = "دليل المستخدم",
                                    tint = PureWhite
                                )
                            }
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showProfileSheet = true },
                        modifier = Modifier.testTag("topbar_profile_button")
                    ) {
                        Icon(
                            imageVector = if (hasAmbassadorBadge) Icons.Default.WorkspacePremium else Icons.Default.AccountCircle,
                            contentDescription = "الملف الشخصي وشارة سفير الجودة",
                            tint = if (hasAmbassadorBadge) GoldAccent else PureWhite
                        )
                    }
                    IconButton(
                        onClick = { signOutUser(credentialManager, scope) },
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "تسجيل الخروج")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                val navItems = listOf(
                    Triple(QBotRoutes.HOME, "الرئيسية", Icons.Default.Home),
                    Triple(QBotRoutes.CHAT, "المحادثة", Icons.AutoMirrored.Filled.Chat),
                    Triple(QBotRoutes.LIBRARY, "المكتبة", Icons.Default.MenuBook),
                    Triple(QBotRoutes.CHALLENGE, "التحديات", Icons.Default.EmojiEvents),
                    Triple(QBotRoutes.LEARNING, "التعلم", Icons.Default.School)
                )
                navItems.forEach { (route, label, icon) ->
                    NavigationBarItem(
                        selected = currentRoute == route,
                        onClick = { navigateTop(route) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.testTag("nav_$route")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ModernAnimatedQualityBackground(modifier = Modifier.matchParentSize())
            if (userProfileState is UiState.Loading && announcementsState is UiState.Loading) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(40.dp))
                }
            } else {
                NavHost(
                    navController = navController,
                    startDestination = QBotRoutes.HOME
                ) {
                    composable(QBotRoutes.HOME) {
                        HomeScreen(
                            userProfile = userProfile,
                            announcements = announcements,
                            isAdmin = isAdmin,
                            dailyQuickQuizState = dailyQuickQuizState,
                            onSubmitDailyQuickQuiz = { dayKey, idx, question ->
                                mainViewModel.submitDailyQuickQuizAnswer(context, dayKey, idx, question)
                            },
                            onStartChatWithQuestion = { q ->
                                chatViewModel.sendQuestion(q, documents, topics, qaEntries)
                                navigateTop(QBotRoutes.CHAT)
                            },
                            onNavigateToChat = { navigateTop(QBotRoutes.CHAT) },
                            onNavigateToQuizzes = { navigateTop(QBotRoutes.CHALLENGE) },
                            onNavigateToLibrary = { navigateTop(QBotRoutes.LIBRARY) },
                            onNavigateToChallenges = { navigateTop(QBotRoutes.CHALLENGE) },
                            onNavigateToQaUnit = { navigateTop(QBotRoutes.QA_UNIT) },
                            onNavigateToLearning = { navigateTop(QBotRoutes.LEARNING) },
                            onNavigateToAnalytics = { navigateTop(QBotRoutes.ANALYTICS) },
                            onNavigateToGlossary = { navigateTop(QBotRoutes.GLOSSARY) },
                            onNavigateToUserGuide = { navigateTop(QBotRoutes.USER_GUIDE) },
                            onNavigateToAdmin = { navigateTop(QBotRoutes.ADMIN) }
                        )
                    }

                    composable(QBotRoutes.CHAT) {
                        val chatMsgs by chatViewModel.messages.collectAsStateWithLifecycle()
                        val generating by chatViewModel.isGenerating.collectAsStateWithLifecycle()
                        val chatErr by chatViewModel.errorBanner.collectAsStateWithLifecycle()
                        val activeSessionId by chatViewModel.activeSessionId.collectAsStateWithLifecycle()
                        ChatScreen(
                            messages = chatMsgs,
                            isGenerating = generating,
                            errorBanner = chatErr,
                            sessions = userChats,
                            activeSessionId = activeSessionId,
                            documents = documents,
                            topics = topics,
                            qaEntries = qaEntries,
                            currentUserId = currentUserId,
                            onSendQuestion = { q -> chatViewModel.sendQuestion(q, documents, topics, qaEntries) },
                            onNewChat = { chatViewModel.startNewChat() },
                            onLoadSession = { sid, uid -> chatViewModel.loadSessionMessages(sid, uid) },
                            onDeleteSession = { sid, uid -> chatViewModel.deleteSession(sid, uid) }
                        )
                    }

                    composable(QBotRoutes.LIBRARY) {
                        LibraryScreen(
                            documents = documents,
                            topics = topics,
                            knowledgeRepo = knowledgeRepo
                        )
                    }

                    composable(QBotRoutes.CHALLENGE) {
                        val activeQuiz by challengeViewModel.activeQuiz.collectAsStateWithLifecycle()
                        val chMsg by challengeViewModel.message.collectAsStateWithLifecycle()
                        ChallengeScreen(
                            quizzes = quizzes,
                            teamChallenges = teamChallenges,
                            leaderboard = leaderboard,
                            userProfile = userProfile,
                            userAttempts = userAttempts,
                            activeQuiz = activeQuiz,
                            feedbackMessage = chMsg,
                            dailyQuickQuizState = dailyQuickQuizState,
                            onSubmitDailyQuickQuiz = { dayKey, idx, question ->
                                mainViewModel.submitDailyQuickQuizAnswer(context, dayKey, idx, question)
                            },
                            onAskQBot = { q ->
                                chatViewModel.sendQuestion(q, documents, topics, qaEntries)
                                navigateTop(QBotRoutes.CHAT)
                            },
                            onStartQuiz = { quiz -> challengeViewModel.startQuiz(quiz) },
                            onSelectOption = { opt -> challengeViewModel.selectAndCheckAnswer(opt) },
                            onNextQuestion = { challengeViewModel.nextQuestion() },
                            onExitQuiz = { challengeViewModel.exitQuiz() },
                            onContributeTeam = { id -> challengeViewModel.contributeToTeamChallenge(id) },
                            onPrintCertificate = {
                                challengeViewModel.printCertificate(
                                    context = context,
                                    userName = userProfile?.displayName ?: "سفير الجودة",
                                    roleLabel = AcademicRole.fromCode(userProfile?.academicRole).arabicLabel,
                                    points = userProfile?.points ?: 0L,
                                    level = (userProfile?.level ?: 1L).toInt()
                                )
                            }
                        )
                    }

                    composable(QBotRoutes.LEARNING) {
                        LearningPathScreen(
                            lessons = lessons,
                            completedProgress = lessonProgress,
                            quizzes = quizzes,
                            onCompleteLesson = { lesson -> mainViewModel.completeLesson(lesson) },
                            onStartLevelQuiz = { quiz ->
                                challengeViewModel.startQuiz(quiz)
                                navigateTop(QBotRoutes.CHALLENGE)
                            }
                        )
                    }

                    composable(QBotRoutes.QA_UNIT) {
                        QaUnitScreen(info = qaUnitInfo)
                    }

                    composable(QBotRoutes.ANALYTICS) {
                        val adminChats by mainViewModel.allChatSessionsAdmin.collectAsStateWithLifecycle()
                        val adminAttempts by mainViewModel.allQuizAttemptsAdmin.collectAsStateWithLifecycle()
                        ProgressDashboardScreen(
                            isAdmin = isAdmin,
                            userProfile = userProfile,
                            lessons = lessons,
                            lessonProgress = lessonProgress,
                            leaderboard = leaderboard,
                            documents = documents,
                            quizzes = quizzes,
                            topics = topics,
                            qaEntries = qaEntries,
                            userChatSessions = userChats,
                            userAttempts = userAttempts,
                            adminAllChatSessions = adminChats,
                            adminAllAttempts = adminAttempts,
                            onNavigateToLearning = { navigateTop(QBotRoutes.LEARNING) },
                            onNavigateToQuizzes = { navigateTop(QBotRoutes.CHALLENGE) }
                        )
                    }

                    composable(QBotRoutes.GLOSSARY) {
                        GlossaryScreen(
                            onAskQBot = { question ->
                                chatViewModel.sendQuestion(question, documents, topics, qaEntries)
                                navigateTop(QBotRoutes.CHAT)
                            }
                        )
                    }

                    composable(QBotRoutes.USER_GUIDE) {
                        UserGuideScreen(
                            onNavigateToGlossary = { navigateTop(QBotRoutes.GLOSSARY) },
                            onNavigateToQuizzes = { navigateTop(QBotRoutes.CHALLENGE) },
                            onNavigateToDashboard = { navigateTop(QBotRoutes.ANALYTICS) },
                            onNavigateToLibrary = { navigateTop(QBotRoutes.LIBRARY) },
                            onNavigateToChat = { navigateTop(QBotRoutes.CHAT) },
                            onNavigateToLearning = { navigateTop(QBotRoutes.LEARNING) }
                        )
                    }

                    composable(QBotRoutes.ADMIN) {
                        val busy by adminViewModel.busy.collectAsStateWithLifecycle()
                        val feedback by adminViewModel.feedback.collectAsStateWithLifecycle()
                        val extName by adminViewModel.extractedFileName.collectAsStateWithLifecycle()
                        val extType by adminViewModel.extractedFileType.collectAsStateWithLifecycle()
                        val extText by adminViewModel.extractedFileText.collectAsStateWithLifecycle()
                        val allUsers by mainViewModel.allUsersAdmin.collectAsStateWithLifecycle()
                        val allAttempts by mainViewModel.allQuizAttemptsAdmin.collectAsStateWithLifecycle()
                        val allChats by mainViewModel.allChatSessionsAdmin.collectAsStateWithLifecycle()
                        val admins by mainViewModel.adminMembers.collectAsStateWithLifecycle()
                        val auditLogs by mainViewModel.auditLogsAdmin.collectAsStateWithLifecycle()

                        AdminDashboardScreen(
                            isAdmin = isAdmin,
                            adminViewModel = adminViewModel,
                            busy = busy,
                            feedback = feedback,
                            extractedFileName = extName,
                            extractedFileType = extType,
                            extractedFileText = extText,
                            topics = topics,
                            qaEntries = qaEntries,
                            announcements = announcements,
                            documents = documents,
                            qaUnitInfo = qaUnitInfo,
                            quizzes = quizzes,
                            lessons = lessons,
                            teamChallenges = teamChallenges,
                            allUsers = allUsers,
                            allAttempts = allAttempts,
                            allChats = allChats,
                            admins = admins,
                            auditLogs = auditLogs,
                            onSeedStarter = { mainViewModel.seedStarterContent() },
                            onBack = { navigateTop(QBotRoutes.HOME) }
                        )
                    }
                }
            }
        }
    }
}
