package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOut
import com.example.core.ThemeStore
import com.example.core.configureAppCheck
import com.example.core.eduStringsFor
import com.example.data.AiTutorRepository
import com.example.data.Chapter
import com.example.data.EduSphereRepository
import com.example.data.Subject
import com.example.data.UiState
import com.example.ui.components.BoardClassSelectorSheet
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.EbookChapterReaderView
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.EduSphereTheme
import com.example.ui.theme.ThemePreference
import com.example.viewmodel.EduSphereViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class EduTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME(Icons.Filled.Home, Icons.Outlined.Home),
    LEARN(Icons.Filled.AutoStories, Icons.Outlined.AutoStories),
    PRACTICE(Icons.Filled.Quiz, Icons.Outlined.Quiz),
    TUTOR(Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    PROFILE(Icons.Filled.Person, Icons.Outlined.Person),
}

private fun eduTabLabel(tab: EduTab, langStrings: com.example.core.EduStrings): String = when (tab) {
    EduTab.HOME -> langStrings.navHome
    EduTab.LEARN -> langStrings.navChapters
    EduTab.PRACTICE -> langStrings.navPractice
    EduTab.TUTOR -> langStrings.navTutor
    EduTab.PROFILE -> langStrings.navProfile
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // App Check MUST run before setContent, ViewModels, or any Firebase call.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        val themeStore = ThemeStore(applicationContext)

        setContent {
            val scope = rememberCoroutineScope()
            val themePreference by themeStore.themePreference
                .collectAsStateWithLifecycle(initialValue = ThemePreference.SYSTEM)

            EduSphereTheme(themePreference = themePreference) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    EduSphereRoot(
                        themePreference = themePreference,
                        onThemeChanged = { mode ->
                            scope.launch {
                                themeStore.setTheme(ThemePreference.fromStored(mode))
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EduSphereRoot(
    themePreference: ThemePreference,
    onThemeChanged: (String) -> Unit,
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: EduSphereViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        val resolvedEmail = user.email
                            ?.takeIf { it.isNotBlank() }
                            ?: user.providerData.firstOrNull { !it.email.isNullOrBlank() }?.email.orEmpty()
                        EduSphereViewModel(
                            repository = EduSphereRepository(db),
                            aiTutorRepository = AiTutorRepository(),
                            currentUserId = uid,
                            currentUserName = user.displayName.orEmpty(),
                            currentUserEmail = resolvedEmail,
                            onThemeChanged = onThemeChanged
                        )
                    }
                }
            )
            AuthenticatedEduSphereShell(
                viewModel = viewModel,
                themePreference = themePreference,
                onThemeChanged = onThemeChanged
            )
        }
    }
}

@Composable
private fun AuthenticatedEduSphereShell(
    viewModel: EduSphereViewModel,
    themePreference: ThemePreference,
    onThemeChanged: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val boards by viewModel.boards.collectAsStateWithLifecycle()
    val activeBoardId by viewModel.activeBoardId.collectAsStateWithLifecycle()
    val activeClassLevel by viewModel.activeClassLevel.collectAsStateWithLifecycle()
    val activeSubjects by viewModel.activeSubjects.collectAsStateWithLifecycle()
    val allMergedChapters by viewModel.allMergedChapters.collectAsStateWithLifecycle()
    val activeQuizzes by viewModel.activeQuizzes.collectAsStateWithLifecycle()

    val progressState by viewModel.progressState.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.bookmarksState.collectAsStateWithLifecycle()
    val attemptsState by viewModel.attemptsState.collectAsStateWithLifecycle()
    val activitiesState by viewModel.activitiesState.collectAsStateWithLifecycle()
    val tutorMessagesState by viewModel.tutorMessagesState.collectAsStateWithLifecycle()
    val cloudSubjectsState by viewModel.cloudSubjectsState.collectAsStateWithLifecycle()
    val cloudChaptersState by viewModel.cloudChaptersState.collectAsStateWithLifecycle()
    val cloudQuizzesState by viewModel.cloudQuizzesState.collectAsStateWithLifecycle()

    val tutorLanguage by viewModel.tutorLanguage.collectAsStateWithLifecycle()
    val courseLanguage by viewModel.courseLanguage.collectAsStateWithLifecycle()
    val langStrings = remember(courseLanguage) { eduStringsFor(courseLanguage) }
    val tutorStreamState by viewModel.tutorStreamState.collectAsStateWithLifecycle()
    val activeQuiz by viewModel.activeQuiz.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    var currentTab by remember { mutableIntStateOf(0) }
    var selectedSubject by remember { mutableStateOf<Subject?>(null) }
    var selectedChapter by remember { mutableStateOf<Chapter?>(null) }
    var showBoardClassSheet by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }
    var prefillTutorPrompt by remember { mutableStateOf<String?>(null) }

    val progressList = (progressState as? UiState.Success)?.data.orEmpty()
    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()
    val activities = (activitiesState as? UiState.Success)?.data.orEmpty()
    val tutorMessages = (tutorMessagesState as? UiState.Success)?.data.orEmpty()
    val cloudSubjects = (cloudSubjectsState as? UiState.Success)?.data.orEmpty()
    val cloudChapters = (cloudChaptersState as? UiState.Success)?.data.orEmpty()
    val cloudQuizzes = (cloudQuizzesState as? UiState.Success)?.data.orEmpty()

    when (val pState = profileState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return
        }
        is UiState.Error -> {
            Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pState.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
            return
        }
        is UiState.Success -> {
            val profile = pState.data
            if (profile == null || editingProfile) {
                OnboardingScreen(
                    boards = boards,
                    initialProfile = profile,
                    defaultName = viewModel.currentUserName,
                    isEditing = profile != null,
                    isBusy = isBusy,
                    onBack = if (profile != null) ({ editingProfile = false }) else null,
                    onSave = { name, boardId, cls, medium, goal, subjectIds ->
                        viewModel.completeOnboarding(
                            displayName = name,
                            boardId = boardId,
                            classLevel = cls,
                            medium = medium,
                            dailyGoalMinutes = goal,
                            selectedSubjectIds = subjectIds,
                            isNew = profile == null,
                            currentStreak = profile?.streakDays ?: 1L,
                            darkThemeMode = themePreference.name
                        )
                        editingProfile = false
                    }
                )
                return
            }

            if (showAdminPanel && isAdmin) {
                Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        AdminScreen(
                            boards = boards,
                            cloudSubjects = cloudSubjects,
                            cloudChapters = cloudChapters,
                            cloudQuizzes = cloudQuizzes,
                            isBusy = isBusy,
                            onBack = { showAdminPanel = false },
                            onSeedStarterCatalog = { viewModel.adminSeedStarterCatalog() },
                            onSaveBoard = { viewModel.adminSaveBoard(it) },
                            onDeleteBoard = { viewModel.adminDeleteBoard(it) },
                            onSaveSubject = { viewModel.adminSaveSubject(it) },
                            onDeleteSubject = { viewModel.adminDeleteSubject(it) },
                            onSaveChapter = { viewModel.adminSaveChapter(it) },
                            onDeleteChapter = { viewModel.adminDeleteChapter(it) },
                            onSaveQuiz = { q, first -> viewModel.adminSaveQuizWithQuestion(q, first) },
                            onDeleteQuiz = { viewModel.adminDeleteQuiz(it) }
                        )
                    }
                }
                return
            }

            val activeBoard = boards.firstOrNull { it.id == activeBoardId }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 720.dp
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useNavRail) {
                            NavigationBar {
                                EduTab.entries.forEachIndexed { idx, tab ->
                                    val selected = currentTab == idx
                                    val tabLabel = eduTabLabel(tab, langStrings)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            selectedSubject = null
                                            selectedChapter = null
                                            currentTab = idx
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tabLabel
                                            )
                                        },
                                        label = { Text(tabLabel, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail) {
                            NavigationRail {
                                EduTab.entries.forEachIndexed { idx, tab ->
                                    val selected = currentTab == idx
                                    val tabLabel = eduTabLabel(tab, langStrings)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            selectedSubject = null
                                            selectedChapter = null
                                            currentTab = idx
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tabLabel
                                            )
                                        },
                                        label = { Text(tabLabel) },
                                        modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            val activeReaderChapter = selectedChapter
                            val activeReaderSubject = selectedSubject
                            if (activeReaderChapter != null && activeReaderSubject != null) {
                                val subjectChapters = remember(allMergedChapters, activeReaderSubject.id) {
                                    allMergedChapters
                                        .filter { it.subjectId == activeReaderSubject.id }
                                        .sortedBy { it.chapterNumber }
                                }
                                val chIndex = subjectChapters.indexOfFirst { it.id == activeReaderChapter.id }
                                    .coerceAtLeast(0)
                                val isCompleted = progressList.any {
                                    it.chapterId == activeReaderChapter.id && it.completed
                                }
                                val isBookmarked = bookmarks.any {
                                    it.targetId == activeReaderChapter.id
                                }
                                val matchingQuiz = activeQuizzes.firstOrNull {
                                    it.chapterId == activeReaderChapter.id || it.subjectId == activeReaderSubject.id
                                }
                                BackHandler {
                                    selectedChapter = null
                                    selectedSubject = null
                                }
                                EbookChapterReaderView(
                                    chapter = activeReaderChapter,
                                    subject = activeReaderSubject,
                                    board = activeBoard,
                                    language = courseLanguage,
                                    chapterPosition = chIndex + 1,
                                    totalChaptersInSubject = subjectChapters.size.coerceAtLeast(1),
                                    hasPrevious = chIndex > 0,
                                    hasNext = chIndex < subjectChapters.lastIndex,
                                    completed = isCompleted,
                                    bookmarked = isBookmarked,
                                    matchingQuiz = matchingQuiz,
                                    onLanguageChange = { viewModel.setCourseLanguage(it) },
                                    onBack = {
                                        selectedChapter = null
                                        selectedSubject = null
                                    },
                                    onPrevChapter = {
                                        if (chIndex > 0) selectedChapter = subjectChapters[chIndex - 1]
                                    },
                                    onNextChapter = {
                                        if (chIndex < subjectChapters.lastIndex) selectedChapter = subjectChapters[chIndex + 1]
                                    },
                                    onToggleComplete = { completed ->
                                        viewModel.toggleChapterComplete(activeReaderChapter, completed)
                                    },
                                    onToggleBookmark = {
                                        viewModel.toggleBookmark(
                                            chapter = activeReaderChapter,
                                            subjectName = activeReaderSubject.name,
                                            isSaved = isBookmarked
                                        )
                                    },
                                    onAskTutor = { prompt ->
                                        prefillTutorPrompt = prompt
                                        selectedChapter = null
                                        selectedSubject = null
                                        currentTab = EduTab.TUTOR.ordinal
                                    },
                                    onStartQuiz = { quiz ->
                                        selectedChapter = null
                                        selectedSubject = null
                                        viewModel.startQuiz(quiz)
                                        currentTab = EduTab.PRACTICE.ordinal
                                    }
                                )
                            } else {
                            when (EduTab.entries[currentTab]) {
                                EduTab.HOME -> HomeDashboardScreen(
                                    profile = profile,
                                    activeBoard = activeBoard,
                                    activeClassLevel = activeClassLevel,
                                    language = courseLanguage,
                                    subjects = activeSubjects,
                                    chapters = allMergedChapters,
                                    quizzes = activeQuizzes,
                                    progressList = progressList,
                                    attempts = attempts,
                                    activities = activities,
                                    onLanguageChange = { viewModel.setCourseLanguage(it) },
                                    onOpenBoardClassSheet = { showBoardClassSheet = true },
                                    onOpenSubject = {
                                        selectedSubject = null
                                        selectedChapter = null
                                        currentTab = EduTab.LEARN.ordinal
                                    },
                                    onOpenChapter = { ch, sub ->
                                        selectedSubject = sub
                                        selectedChapter = ch
                                    },
                                    onStartQuiz = { quiz ->
                                        viewModel.startQuiz(quiz)
                                        currentTab = EduTab.PRACTICE.ordinal
                                    },
                                    onOpenLearnTab = {
                                        selectedSubject = null
                                        selectedChapter = null
                                        currentTab = EduTab.LEARN.ordinal
                                    },
                                    onOpenPracticeTab = { currentTab = EduTab.PRACTICE.ordinal },
                                    onOpenTutorTab = { currentTab = EduTab.TUTOR.ordinal },
                                    onOpenBookmarks = { currentTab = EduTab.PROFILE.ordinal }
                                )
                                EduTab.LEARN -> LearnScreen(
                                    activeClassLevel = activeClassLevel,
                                    language = courseLanguage,
                                    onLanguageChange = { viewModel.setCourseLanguage(it) },
                                    onOpenBoardClassSheet = { showBoardClassSheet = true },
                                    onAskDoubt = { prompt ->
                                        if (prompt.isNotBlank()) prefillTutorPrompt = prompt
                                        currentTab = EduTab.TUTOR.ordinal
                                    }
                                )
                                EduTab.PRACTICE -> PracticeScreen(
                                    activeClassLevel = activeClassLevel,
                                    boardCode = activeBoard?.code ?: "CBSE",
                                    language = courseLanguage,
                                    quizzes = activeQuizzes,
                                    attempts = attempts,
                                    activeQuiz = activeQuiz,
                                    onStartQuiz = { viewModel.startQuiz(it) },
                                    onSelectAnswer = { qi, oi -> viewModel.selectQuizAnswer(qi, oi) },
                                    onNavigateQuestion = { viewModel.navigateQuizQuestion(it) },
                                    onSubmitQuiz = { viewModel.submitActiveQuiz() },
                                    onCloseQuiz = { viewModel.closeQuizSession() }
                                )
                                EduTab.TUTOR -> AiTutorScreen(
                                    boardName = activeBoard?.name ?: "CBSE",
                                    classLevel = activeClassLevel,
                                    languageCode = tutorLanguage,
                                    messages = tutorMessages,
                                    streamState = tutorStreamState,
                                    prefillPrompt = prefillTutorPrompt,
                                    onPrefillConsumed = { prefillTutorPrompt = null },
                                    onLanguageChange = { viewModel.setTutorLanguage(it) },
                                    onSendPrompt = { prompt, bmp ->
                                        viewModel.askTutor(prompt, questionBitmap = bmp)
                                    },
                                    onClearError = { viewModel.clearTutorError() },
                                    onClearHistory = { viewModel.clearTutorChat() }
                                )
                                EduTab.PROFILE -> ProfileScreen(
                                    profile = profile,
                                    board = activeBoard,
                                    language = courseLanguage,
                                    themePreference = themePreference,
                                    isAdmin = isAdmin,
                                    progressList = progressList,
                                    bookmarks = bookmarks,
                                    attempts = attempts,
                                    activities = activities,
                                    onLanguageChange = { viewModel.setCourseLanguage(it) },
                                    onEditProfile = { editingProfile = true },
                                    onChangeTheme = { pref ->
                                        onThemeChanged(pref.name)
                                        viewModel.updateThemeMode(pref.name)
                                    },
                                    onOpenAdminPanel = { showAdminPanel = true },
                                    onOpenBookmark = { bm ->
                                        val ch = allMergedChapters.firstOrNull { it.id == bm.targetId }
                                        val sub = ch?.let { c -> activeSubjects.firstOrNull { it.id == c.subjectId } }
                                        if (ch != null && sub != null) {
                                            selectedSubject = sub
                                            selectedChapter = ch
                                        }
                                    },
                                    onSignOut = {
                                        signOut(credentialManager, scope)
                                    }
                                )
                            }
                            }
                        }
                    }
                }
            }

            if (showBoardClassSheet) {
                BoardClassSelectorSheet(
                    boards = boards,
                    currentBoardId = activeBoardId,
                    currentClassLevel = activeClassLevel,
                    language = courseLanguage,
                    onDismiss = { showBoardClassSheet = false },
                    onConfirm = { boardId, cls ->
                        viewModel.selectBrowseContext(boardId, cls)
                        selectedSubject = null
                        selectedChapter = null
                    }
                )
            }
        }
    }
}
