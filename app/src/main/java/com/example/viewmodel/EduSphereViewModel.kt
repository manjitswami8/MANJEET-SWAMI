package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.CourseLanguage
import com.example.core.userFriendlyError
import com.example.data.ActivityKind
import com.example.data.AiTutorRepository
import com.example.data.Bookmark
import com.example.data.Chapter
import com.example.data.ChapterProgress
import com.example.data.EduSphereRepository
import com.example.data.EducationBoard
import com.example.data.OfficialCurriculumCatalog
import com.example.data.Quiz
import com.example.data.QuizAttempt
import com.example.data.QuizQuestion
import com.example.data.StudentProfile
import com.example.data.StudyActivity
import com.example.data.Subject
import com.example.data.TutorMessage
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "EduSphereVM"
private const val STOP_TIMEOUT_MS = 5_000L

sealed interface TutorStreamState {
    data object Idle : TutorStreamState
    data object Loading : TutorStreamState
    data class Streaming(val partialText: String) : TutorStreamState
    data class Error(val message: String) : TutorStreamState
}

data class ActiveQuizSession(
    val quiz: Quiz,
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val submitted: Boolean = false,
    val startedAtMillis: Long = System.currentTimeMillis(),
    val timeTakenSeconds: Int = 0,
) {
    val score: Int
        get() = questions.indices.count { idx ->
            selectedAnswers[idx] == questions[idx].correctIndex.toInt()
        }
}

class EduSphereViewModel(
    private val repository: EduSphereRepository,
    private val aiTutorRepository: AiTutorRepository,
    val currentUserId: String,
    val currentUserName: String,
    val currentUserEmail: String,
    private val onThemeChanged: (String) -> Unit = {},
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _tutorLanguage = MutableStateFlow("en")
    val tutorLanguage: StateFlow<String> = _tutorLanguage.asStateFlow()

    private val _tutorStreamState = MutableStateFlow<TutorStreamState>(TutorStreamState.Idle)
    val tutorStreamState: StateFlow<TutorStreamState> = _tutorStreamState.asStateFlow()

    private val _activeQuiz = MutableStateFlow<ActiveQuizSession?>(null)
    val activeQuiz: StateFlow<ActiveQuizSession?> = _activeQuiz.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _browseBoardId = MutableStateFlow<String?>(null)
    private val _browseClassLevel = MutableStateFlow<Int?>(null)
    private val _courseLanguageOverride = MutableStateFlow<CourseLanguage?>(null)

    private fun <T> Flow<T>.asUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Stream error ($label)", root)
                emit(UiState.Error(userFriendlyError(root, "Could not load $label.")))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<StudentProfile?>> =
        repository.observeProfile(currentUserId).asUiState("profile")

    val progressState: StateFlow<UiState<List<ChapterProgress>>> =
        repository.observeProgress(currentUserId).asUiState("progress")

    val bookmarksState: StateFlow<UiState<List<Bookmark>>> =
        repository.observeBookmarks(currentUserId).asUiState("bookmarks")

    val attemptsState: StateFlow<UiState<List<QuizAttempt>>> =
        repository.observeQuizAttempts(currentUserId).asUiState("quiz history")

    val activitiesState: StateFlow<UiState<List<StudyActivity>>> =
        repository.observeActivities(currentUserId).asUiState("recent activity")

    val tutorMessagesState: StateFlow<UiState<List<TutorMessage>>> =
        repository.observeTutorMessages(currentUserId).asUiState("tutor history")

    val cloudBoardsState: StateFlow<UiState<List<EducationBoard>>> =
        repository.observeBoards(currentUserId).asUiState("boards")

    val cloudSubjectsState: StateFlow<UiState<List<Subject>>> =
        repository.observeSubjects(currentUserId).asUiState("subjects")

    val cloudChaptersState: StateFlow<UiState<List<Chapter>>> =
        repository.observeChapters(currentUserId).asUiState("chapters")

    val cloudQuizzesState: StateFlow<UiState<List<Quiz>>> =
        repository.observeQuizzes(currentUserId).asUiState("quizzes")

    // Merged Boards (Cloud overrides Official catalog by ID)
    val boards: StateFlow<List<EducationBoard>> = cloudBoardsState
        .map { state ->
            val cloud = (state as? UiState.Success)?.data.orEmpty()
            val byId = LinkedHashMap<String, EducationBoard>()
            OfficialCurriculumCatalog.boards.forEach { byId[it.id] = it }
            cloud.forEach { byId[it.id] = it }
            byId.values.toList()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), OfficialCurriculumCatalog.boards)

    val activeBoardId: StateFlow<String> = combine(profileState, _browseBoardId) { pState, override ->
        override ?: (pState as? UiState.Success)?.data?.boardId ?: "cbse"
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "cbse")

    val activeClassLevel: StateFlow<Int> = combine(profileState, _browseClassLevel) { pState, override ->
        override ?: (pState as? UiState.Success)?.data?.classLevel?.toInt() ?: 10
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 10)

    val courseLanguage: StateFlow<CourseLanguage> = combine(profileState, _courseLanguageOverride) { pState, override ->
        override ?: CourseLanguage.fromMedium((pState as? UiState.Success)?.data?.medium)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CourseLanguage.ENGLISH)

    val activeSubjects: StateFlow<List<Subject>> = combine(
        cloudSubjectsState,
        activeBoardId,
        activeClassLevel
    ) { state, boardId, classLevel ->
        val cloud = (state as? UiState.Success)?.data.orEmpty()
            .filter { it.boardId == boardId && it.classLevel.toInt() == classLevel }
        val byId = LinkedHashMap<String, Subject>()
        OfficialCurriculumCatalog.subjectsFor(boardId, classLevel).forEach { byId[it.id] = it }
        cloud.forEach { byId[it.id] = it }
        byId.values.toList()
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        OfficialCurriculumCatalog.subjectsFor("cbse", 10)
    )

    val allMergedChapters: StateFlow<List<Chapter>> = combine(
        cloudChaptersState,
        activeSubjects,
        activeBoardId,
        activeClassLevel
    ) { state, subjects, boardId, classLevel ->
        val cloud = (state as? UiState.Success)?.data.orEmpty()
        val byId = LinkedHashMap<String, Chapter>()
        subjects.forEach { sub ->
            OfficialCurriculumCatalog.defaultChaptersFor(
                subjectId = sub.id,
                boardId = boardId,
                classLevel = classLevel,
                subjectName = sub.name
            ).forEach { byId[it.id] = it }
        }
        cloud.forEach { byId[it.id] = it }
        byId.values.toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val activeQuizzes: StateFlow<List<Quiz>> = combine(
        cloudQuizzesState,
        activeBoardId,
        activeClassLevel
    ) { state, boardId, classLevel ->
        val cloud = (state as? UiState.Success)?.data.orEmpty()
            .filter { it.boardId == boardId && it.classLevel.toInt() == classLevel }
        val byId = LinkedHashMap<String, Quiz>()
        OfficialCurriculumCatalog.starterQuizzesFor(boardId, classLevel).forEach { byId[it.quiz.id] = it.quiz }
        cloud.forEach { byId[it.id] = it }
        byId.values.toList()
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        OfficialCurriculumCatalog.starterQuizzesFor("cbse", 10).map { it.quiz }
    )

    init {
        refreshAdminStatus()
    }

    private fun refreshAdminStatus() {
        viewModelScope.launch {
            _isAdmin.value = repository.checkIsAdmin()
        }
    }

    fun selectBrowseContext(boardId: String, classLevel: Int) {
        _browseBoardId.value = boardId
        _browseClassLevel.value = classLevel.coerceIn(1, 12)
    }

    fun resetBrowseToProfile() {
        _browseBoardId.value = null
        _browseClassLevel.value = null
    }

    fun completeOnboarding(
        displayName: String,
        boardId: String,
        classLevel: Int,
        medium: String,
        dailyGoalMinutes: Int,
        selectedSubjectIds: List<String>,
        isNew: Boolean,
        currentStreak: Long = 1L,
        darkThemeMode: String = "SYSTEM",
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val profile = StudentProfile(
                userId = currentUserId,
                displayName = displayName.ifBlank { currentUserName.ifBlank { "Student" } },
                email = currentUserEmail,
                boardId = boardId,
                classLevel = classLevel.toLong(),
                medium = medium,
                selectedSubjectIds = selectedSubjectIds,
                dailyGoalMinutes = dailyGoalMinutes.toLong(),
                streakDays = currentStreak,
                darkThemeMode = darkThemeMode,
            )
            repository.saveProfile(profile, isNew)
                .onSuccess {
                    _browseBoardId.value = null
                    _browseClassLevel.value = null
                    val savedLang = CourseLanguage.fromMedium(medium)
                    _courseLanguageOverride.value = null
                    _tutorLanguage.value = savedLang.code
                    _events.tryEmit(
                        if (savedLang == CourseLanguage.HINDI) {
                            if (isNew) "EduSphere में आपका स्वागत है!" else "प्रोफ़ाइल अपडेट हुई"
                        } else {
                            if (isNew) "Welcome to EduSphere!" else "Profile updated"
                        }
                    )
                }
                .onFailure { e ->
                    _events.tryEmit(userFriendlyError(e, "Failed to save profile."))
                }
            _isBusy.value = false
        }
    }

    fun updateThemeMode(mode: String) {
        onThemeChanged(mode)
        viewModelScope.launch {
            if ((profileState.value as? UiState.Success)?.data != null) {
                repository.updateThemeMode(mode)
            }
        }
    }

    fun setCourseLanguage(lang: CourseLanguage) {
        _courseLanguageOverride.value = lang
        _tutorLanguage.value = lang.code
        val mediumValue = if (lang == CourseLanguage.HINDI) "Hindi" else "English"
        viewModelScope.launch {
            if ((profileState.value as? UiState.Success)?.data != null) {
                repository.updateMedium(mediumValue)
            }
        }
        _events.tryEmit(
            if (lang == CourseLanguage.HINDI) "कोर्स भाषा: हिन्दी" else "Course language: English"
        )
    }

    fun chaptersForSubject(subject: Subject): List<Chapter> {
        val merged = allMergedChapters.value.filter { it.subjectId == subject.id }
        val result = if (merged.isNotEmpty()) merged else OfficialCurriculumCatalog.defaultChaptersFor(
            subjectId = subject.id,
            boardId = subject.boardId,
            classLevel = subject.classLevel.toInt(),
            subjectName = subject.name
        )
        return result.sortedBy { it.chapterNumber }
    }

    fun toggleChapterComplete(chapter: Chapter, markCompleted: Boolean) {
        viewModelScope.launch {
            val mastery = if (markCompleted) 100 else 35
            repository.saveChapterProgress(
                chapterId = chapter.id,
                subjectId = chapter.subjectId,
                completed = markCompleted,
                masteryPercent = mastery,
                minutesSpent = if (markCompleted) 15 else 5,
                chapterTitle = chapter.title
            ).onSuccess {
                _events.tryEmit(if (markCompleted) "Chapter marked complete!" else "Chapter moved to in-progress")
            }.onFailure { e ->
                _events.tryEmit(userFriendlyError(e, "Could not update progress."))
            }
        }
    }

    fun toggleBookmark(chapter: Chapter, subjectName: String, isSaved: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(
                targetId = chapter.id,
                targetType = "CHAPTER",
                title = chapter.title,
                subjectName = subjectName,
                classLevel = chapter.classLevel.toInt(),
                currentlySaved = isSaved
            ).onSuccess {
                _events.tryEmit(if (isSaved) "Bookmark removed" else "Saved to Bookmarks")
            }.onFailure { e ->
                _events.tryEmit(userFriendlyError(e, "Could not update bookmark."))
            }
        }
    }

    // ---- Quiz & Mock Test Engine ----

    fun startQuiz(quiz: Quiz) {
        viewModelScope.launch {
            _isBusy.value = true
            val starterBundle = OfficialCurriculumCatalog
                .starterQuizzesFor(quiz.boardId, quiz.classLevel.toInt())
                .firstOrNull { it.quiz.id == quiz.id }
            val cloudResult = repository.getQuizQuestions(quiz.id)
            val cloudQuestions = cloudResult.getOrNull().orEmpty()
            val questions = when {
                cloudQuestions.isNotEmpty() -> cloudQuestions
                starterBundle != null -> starterBundle.questions
                else -> emptyList()
            }
            if (questions.isEmpty()) {
                _events.tryEmit("No questions added to this quiz yet. Admins can add questions in Admin Panel.")
            } else {
                _activeQuiz.value = ActiveQuizSession(
                    quiz = quiz,
                    questions = questions,
                    startedAtMillis = System.currentTimeMillis()
                )
            }
            _isBusy.value = false
        }
    }

    fun selectQuizAnswer(questionIndex: Int, optionIndex: Int) {
        val session = _activeQuiz.value ?: return
        if (session.submitted) return
        _activeQuiz.value = session.copy(
            selectedAnswers = session.selectedAnswers + (questionIndex to optionIndex)
        )
    }

    fun navigateQuizQuestion(newIndex: Int) {
        val session = _activeQuiz.value ?: return
        val clamped = newIndex.coerceIn(0, (session.questions.size - 1).coerceAtLeast(0))
        _activeQuiz.value = session.copy(currentIndex = clamped)
    }

    fun submitActiveQuiz() {
        val session = _activeQuiz.value ?: return
        if (session.submitted) return
        val elapsedSec = ((System.currentTimeMillis() - session.startedAtMillis) / 1000L).toInt().coerceAtLeast(1)
        val completed = session.copy(submitted = true, timeTakenSeconds = elapsedSec)
        _activeQuiz.value = completed
        viewModelScope.launch {
            repository.recordQuizAttempt(
                quizId = completed.quiz.id,
                quizTitle = completed.quiz.title,
                subjectId = completed.quiz.subjectId,
                score = completed.score,
                totalQuestions = completed.questions.size,
                timeTakenSeconds = elapsedSec
            ).onFailure { e ->
                _events.tryEmit(userFriendlyError(e, "Score shown locally; cloud save failed."))
            }
        }
    }

    fun closeQuizSession() {
        _activeQuiz.value = null
    }

    // ---- AI Personal Study Tutor (Firebase AI Logic) ----

    fun setTutorLanguage(langCode: String) {
        _tutorLanguage.value = if (langCode == "hi") "hi" else "en"
    }

    fun clearTutorError() {
        if (_tutorStreamState.value is TutorStreamState.Error) {
            _tutorStreamState.value = TutorStreamState.Idle
        }
    }

    fun askTutor(
        rawPrompt: String,
        subjectContext: String = "",
        questionBitmap: android.graphics.Bitmap? = null,
    ) {
        val defaultPrompt = if (_tutorLanguage.value == "hi") {
            "इस स्कैन किए गए प्रश्न को ध्यान से पढ़ें और हर सूत्र के अर्थ सहित सरल चरण-दर-चरण हल दें।"
        } else {
            "Read this scanned question carefully and solve it step by step, explaining every formula and symbol used."
        }
        val prompt = rawPrompt.trim().ifBlank {
            if (questionBitmap != null) defaultPrompt else return
        }
        if (_tutorStreamState.value is TutorStreamState.Loading || _tutorStreamState.value is TutorStreamState.Streaming) {
            return
        }
        val profile = (profileState.value as? UiState.Success)?.data
        val boardId = activeBoardId.value
        val boardName = boards.value.firstOrNull { it.id == boardId }?.name ?: OfficialCurriculumCatalog.boardDisplayName(boardId)
        val classLevel = activeClassLevel.value
        val medium = profile?.medium ?: "English"
        val lang = _tutorLanguage.value
        val existingHistory = (tutorMessagesState.value as? UiState.Success)?.data.orEmpty()
        val displayUserText = if (questionBitmap != null) {
            val tag = if (lang == "hi") "[स्कैन किया गया प्रश्न]" else "[Scanned Question]"
            "$tag $prompt"
        } else {
            prompt
        }

        viewModelScope.launch {
            _tutorStreamState.value = TutorStreamState.Loading
            repository.saveTutorMessage("user", displayUserText, lang, subjectContext)
            try {
                val reply = aiTutorRepository.streamReply(
                    prompt = prompt,
                    historyMessages = existingHistory,
                    boardName = boardName,
                    classLevel = classLevel,
                    medium = medium,
                    languageCode = lang,
                    questionBitmap = questionBitmap,
                    onChunk = { accumulated ->
                        _tutorStreamState.value = TutorStreamState.Streaming(accumulated)
                    }
                )
                if (reply.isNotBlank()) {
                    _tutorStreamState.value = TutorStreamState.Idle
                    repository.saveTutorMessage("model", reply, lang, subjectContext)
                    repository.logStudyActivity("Doubt Solver: ${prompt.take(44)}", ActivityKind.TUTOR, 3)
                } else {
                    _tutorStreamState.value = TutorStreamState.Error("Tutor returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Tutor timed out", e)
                _tutorStreamState.value = TutorStreamState.Error("The Doubt Solver took too long to respond. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Tutor generation failed", e)
                _tutorStreamState.value = TutorStreamState.Error(
                    e.localizedMessage ?: "Doubt Solver is temporarily unavailable."
                )
            }
        }
    }

    fun clearTutorChat() {
        viewModelScope.launch {
            repository.clearTutorHistory()
                .onSuccess { _events.tryEmit("Chat history cleared") }
                .onFailure { e -> _events.tryEmit(userFriendlyError(e, "Failed to clear chat.")) }
        }
    }

    // ---- Admin CRUD Actions ----

    fun adminSaveBoard(board: EducationBoard) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.upsertBoard(board)
                .onSuccess { _events.tryEmit("Board saved to cloud") }
                .onFailure { e -> _events.tryEmit(userFriendlyError(e, "Failed to save board.")) }
            _isBusy.value = false
        }
    }

    fun adminDeleteBoard(boardId: String) {
        viewModelScope.launch {
            repository.deleteBoard(boardId)
                .onSuccess { _events.tryEmit("Board deleted") }
                .onFailure { e -> _events.tryEmit(userFriendlyError(e, "Failed to delete board.")) }
        }
    }

    fun adminSaveSubject(subject: Subject) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.upsertSubject(subject)
                .onSuccess { _events.tryEmit("Subject saved to cloud") }
                .onFailure { e -> _events.tryEmit(userFriendlyError(e, "Failed to save subject.")) }
            _isBusy.value = false
        }
    }

    fun adminDeleteSubject(subjectId: String) {
        viewModelScope.launch {
            repository.deleteSubject(subjectId)
                .onSuccess { _events.tryEmit("Subject deleted") }
                .onFailure { e -> _events.tryEmit(userFriendlyError(e, "Failed to delete subject.")) }
        }
    }

    fun adminSaveChapter(chapter: Chapter) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.upsertChapter(chapter)
                .onSuccess { _events.tryEmit("Chapter saved to cloud") }
                .onFailure { e -> _events.tryEmit(userFriendlyError(e, "Failed to save chapter.")) }
            _isBusy.value = false
        }
    }

    fun adminDeleteChapter(chapterId: String) {
        viewModelScope.launch {
            repository.deleteChapter(chapterId)
                .onSuccess { _events.tryEmit("Chapter deleted") }
                .onFailure { e -> _events.tryEmit(userFriendlyError(e, "Failed to delete chapter.")) }
        }
    }

    fun adminSaveQuizWithQuestion(quiz: Quiz, firstQuestion: QuizQuestion?) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.upsertQuiz(quiz)
                .onSuccess { quizId ->
                    if (firstQuestion != null && firstQuestion.prompt.isNotBlank()) {
                        repository.addQuizQuestion(quizId, firstQuestion)
                    }
                    _events.tryEmit("Quiz published to cloud")
                }
                .onFailure { e -> _events.tryEmit(userFriendlyError(e, "Failed to publish quiz.")) }
            _isBusy.value = false
        }
    }

    fun adminDeleteQuiz(quizId: String) {
        viewModelScope.launch {
            repository.deleteQuiz(quizId)
                .onSuccess { _events.tryEmit("Quiz deleted") }
                .onFailure { e -> _events.tryEmit(userFriendlyError(e, "Failed to delete quiz.")) }
        }
    }

    fun adminSeedStarterCatalog() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.seedStarterCatalogToCloud()
                .onSuccess { count -> _events.tryEmit("Synced $count curriculum records to Cloud Firestore!") }
                .onFailure { e -> _events.tryEmit(userFriendlyError(e, "Failed to sync starter catalog.")) }
            _isBusy.value = false
        }
    }
}
