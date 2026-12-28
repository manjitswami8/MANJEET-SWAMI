package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private val VALID_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")

fun sanitizeDocId(raw: String, prefix: String = "item"): String {
    val cleaned = raw.lowercase()
        .replace(Regex("[^a-z0-9_\\-]+"), "_")
        .trim('_')
        .take(80)
    return cleaned.ifEmpty { "${prefix}_${System.currentTimeMillis()}" }
}

fun isValidHttpsUrlOrEmpty(url: String): Boolean =
    url.isBlank() || (url.startsWith("https://") && !url.contains(" ") && url.length <= 500)

class EduSphereRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun handleStreamError(error: Throwable, uid: String, op: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val target = firestoreError ?: (error as? Exception)
        if (target != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(target, op, path)
        }
    }

    // ---- Student Profile ----

    fun observeProfile(userId: String): Flow<StudentProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }

    suspend fun saveProfile(profile: StudentProfile, isNew: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            require(uid == profile.userId || profile.userId.isBlank()) { "Cannot modify another student's profile." }
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val cleanName = profile.displayName.trim().ifBlank { "Student" }.take(80)
            val cleanEmail = profile.email.trim().take(120)
            val cleanGoal = profile.dailyGoalMinutes.coerceIn(10L, 480L)
            val cleanClass = profile.classLevel.coerceIn(1L, 12L)
            val cleanMedium = if (profile.medium in listOf("English", "Hindi", "Bilingual")) profile.medium else "English"
            val cleanTheme = if (profile.darkThemeMode in listOf("SYSTEM", "LIGHT", "DARK")) profile.darkThemeMode else "SYSTEM"
            val cleanSubjects = profile.selectedSubjectIds.take(20)

            if (isNew) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "boardId" to profile.boardId.take(64).ifBlank { "cbse" },
                    "classLevel" to cleanClass,
                    "medium" to cleanMedium,
                    "selectedSubjectIds" to cleanSubjects,
                    "dailyGoalMinutes" to cleanGoal,
                    "streakDays" to profile.streakDays.coerceIn(0L, 3650L),
                    "darkThemeMode" to cleanTheme,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                ref.set(payload).await()
            } else {
                val updates = mapOf(
                    "displayName" to cleanName,
                    "boardId" to profile.boardId.take(64).ifBlank { "cbse" },
                    "classLevel" to cleanClass,
                    "medium" to cleanMedium,
                    "selectedSubjectIds" to cleanSubjects,
                    "dailyGoalMinutes" to cleanGoal,
                    "streakDays" to profile.streakDays.coerceIn(0L, 3650L),
                    "darkThemeMode" to cleanTheme,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateThemeMode(mode: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanTheme = if (mode in listOf("SYSTEM", "LIGHT", "DARK")) mode else "SYSTEM"
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "darkThemeMode" to cleanTheme,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateMedium(medium: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanMedium = if (medium in listOf("English", "Hindi", "Bilingual")) medium else "English"
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "medium" to cleanMedium,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // ---- Progress, Bookmarks, Quiz Attempts, Activity ----

    fun observeProgress(userId: String): Flow<List<ChapterProgress>> = flow {
        val path = "users/$userId/progress"
        emitAll(
            db.collection("users").document(userId).collection("progress")
                .snapshots()
                .map { snap -> snap.toObjects(ChapterProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveChapterProgress(
        chapterId: String,
        subjectId: String,
        completed: Boolean,
        masteryPercent: Int,
        minutesSpent: Int = 10,
        chapterTitle: String? = null,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/progress/$chapterId"
        return try {
            val uid = requireUserId()
            val safeChapterId = sanitizeDocId(chapterId, "ch")
            val ref = db.collection("users").document(uid).collection("progress").document(safeChapterId)
            docPath = ref.path
            val existing = ref.get().await()
            val cleanMastery = masteryPercent.coerceIn(0, 100).toLong()
            val cleanMinutes = minutesSpent.coerceIn(0, 600).toLong()
            val existingMinutes = existing.getLong("timeSpentMinutes") ?: 0L
            val baseMap = mutableMapOf<String, Any>(
                "completed" to completed,
                "masteryPercent" to cleanMastery,
                "timeSpentMinutes" to (existingMinutes + cleanMinutes).coerceAtMost(10000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (completed) {
                baseMap["completedAt"] = FieldValue.serverTimestamp()
            }
            if (!existing.exists()) {
                baseMap["chapterId"] = safeChapterId
                baseMap["subjectId"] = subjectId.take(128)
                ref.set(baseMap).await()
            } else {
                ref.update(baseMap).await()
            }
            if (!chapterTitle.isNullOrBlank()) {
                logStudyActivity(
                    title = if (completed) "Completed: $chapterTitle" else "Studied: $chapterTitle",
                    type = ActivityKind.CHAPTER,
                    minutesSpent = minutesSpent
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeBookmarks(userId: String): Flow<List<Bookmark>> = flow {
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(Bookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun toggleBookmark(
        targetId: String,
        targetType: String,
        title: String,
        subjectName: String,
        classLevel: Int,
        currentlySaved: Boolean,
    ): Result<Unit> {
        val safeId = sanitizeDocId(targetId, "bm")
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks/$safeId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("bookmarks").document(safeId)
            docPath = ref.path
            if (currentlySaved) {
                ref.delete().await()
            } else {
                val payload = mapOf(
                    "targetId" to safeId,
                    "targetType" to if (targetType == "NOTE") "NOTE" else "CHAPTER",
                    "title" to title.trim().take(160).ifBlank { "Saved Lesson" },
                    "subjectName" to subjectName.trim().take(80).ifBlank { "Subject" },
                    "classLevel" to classLevel.coerceIn(1, 12).toLong(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeQuizAttempts(userId: String): Flow<List<QuizAttempt>> = flow {
        val path = "users/$userId/quiz_attempts"
        emitAll(
            db.collection("users").document(userId).collection("quiz_attempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(QuizAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun recordQuizAttempt(
        quizId: String,
        quizTitle: String,
        subjectId: String,
        score: Int,
        totalQuestions: Int,
        timeTakenSeconds: Int,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/quiz_attempts"
        return try {
            val uid = requireUserId()
            val total = totalQuestions.coerceIn(1, 500)
            val safeScore = score.coerceIn(0, total)
            val passed = safeScore * 100 >= total * 40
            val ref = db.collection("users").document(uid).collection("quiz_attempts").document()
            docPath = ref.path
            val payload = mapOf(
                "quizId" to quizId.take(128).ifBlank { "quiz" },
                "quizTitle" to quizTitle.trim().take(160).ifBlank { "Practice Quiz" },
                "subjectId" to subjectId.take(128).ifBlank { "general" },
                "score" to safeScore.toLong(),
                "totalQuestions" to total.toLong(),
                "timeTakenSeconds" to timeTakenSeconds.coerceIn(0, 36000).toLong(),
                "passed" to passed,
                "createdAt" to FieldValue.serverTimestamp(),
            )
            ref.set(payload).await()
            val mins = (timeTakenSeconds / 60).coerceAtLeast(1)
            logStudyActivity("Quiz: $quizTitle ($safeScore/$total)", ActivityKind.QUIZ, mins)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeActivities(userId: String): Flow<List<StudyActivity>> = flow {
        val path = "users/$userId/study_activity"
        emitAll(
            db.collection("users").document(userId).collection("study_activity")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap -> snap.toObjects(StudyActivity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun logStudyActivity(title: String, type: ActivityKind, minutesSpent: Int): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/study_activity"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("study_activity").document()
            docPath = ref.path
            val payload = mapOf(
                "title" to title.trim().take(160).ifBlank { "Study session" },
                "activityType" to type.name,
                "minutesSpent" to minutesSpent.coerceIn(0, 600).toLong(),
                "createdAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // ---- AI Tutor Messages ----

    fun observeTutorMessages(userId: String): Flow<List<TutorMessage>> = flow {
        val path = "users/$userId/tutor_messages"
        emitAll(
            db.collection("users").document(userId).collection("tutor_messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(60)
                .snapshots()
                .map { snap -> snap.toObjects(TutorMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveTutorMessage(
        role: String,
        text: String,
        language: String,
        subjectContext: String = "",
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tutor_messages"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("tutor_messages").document()
            docPath = ref.path
            val payload = mutableMapOf<String, Any>(
                "role" to if (role == "model") "model" else "user",
                "text" to text.trim().take(12000).ifBlank { "..." },
                "language" to if (language == "hi") "hi" else "en",
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (subjectContext.isNotBlank()) {
                payload["subjectContext"] = subjectContext.take(120)
            }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearTutorHistory(): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tutor_messages"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("tutor_messages")
            docPath = col.path
            val docs = col.get().await()
            val batch = db.batch()
            docs.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ---- Shared Curriculum Catalog (Reads) ----

    fun observeBoards(userId: String): Flow<List<EducationBoard>> = flow {
        emitAll(
            db.collection("boards").snapshots()
                .map { snap -> snap.toObjects(EducationBoard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleStreamError(error, userId, OperationType.LIST, "boards")
                    throw error
                }
        )
    }

    fun observeSubjects(userId: String): Flow<List<Subject>> = flow {
        emitAll(
            db.collection("subjects").snapshots()
                .map { snap -> snap.toObjects(Subject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleStreamError(error, userId, OperationType.LIST, "subjects")
                    throw error
                }
        )
    }

    fun observeChapters(userId: String): Flow<List<Chapter>> = flow {
        emitAll(
            db.collection("chapters").snapshots()
                .map { snap -> snap.toObjects(Chapter::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleStreamError(error, userId, OperationType.LIST, "chapters")
                    throw error
                }
        )
    }

    fun observeQuizzes(userId: String): Flow<List<Quiz>> = flow {
        emitAll(
            db.collection("quizzes").snapshots()
                .map { snap -> snap.toObjects(Quiz::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleStreamError(error, userId, OperationType.LIST, "quizzes")
                    throw error
                }
        )
    }

    suspend fun getQuizQuestions(quizId: String): Result<List<QuizQuestion>> {
        val path = "quizzes/$quizId/questions"
        return try {
            val snap = db.collection("quizzes").document(quizId)
                .collection("questions")
                .orderBy("orderIndex", Query.Direction.ASCENDING)
                .get()
                .await()
            val list = snap.toObjects(QuizQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    // ---- Admin Role Verification ----

    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified) {
            return true
        }
        return try {
            val doc = db.collection("admins").document(user.uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    // ---- Protected Admin CRUD ----

    suspend fun upsertBoard(board: EducationBoard): Result<Unit> {
        val safeId = sanitizeDocId(board.id.ifBlank { board.code }, "board")
        val docPath = "boards/$safeId"
        return try {
            requireUserId()
            require(isValidHttpsUrlOrEmpty(board.officialUrl)) { "Official URL must start with https://" }
            val ref = db.collection("boards").document(safeId)
            val exists = ref.get().await().exists()
            val payload = mutableMapOf<String, Any>(
                "name" to board.name.trim().take(100),
                "code" to board.code.trim().uppercase().take(24),
                "description" to board.description.trim().take(400),
                "region" to board.region.trim().take(80),
                "verified" to board.verified,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (board.officialUrl.isNotBlank()) payload["officialUrl"] = board.officialUrl.trim()
            if (exists) {
                ref.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBoard(boardId: String): Result<Unit> {
        val docPath = "boards/$boardId"
        return try {
            requireUserId()
            require(VALID_ID_REGEX.matches(boardId)) { "Invalid board ID" }
            db.collection("boards").document(boardId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertSubject(subject: Subject): Result<Unit> {
        val safeId = sanitizeDocId(
            subject.id.ifBlank { "${subject.boardId}_c${subject.classLevel}_${subject.code}" },
            "sub"
        )
        val docPath = "subjects/$safeId"
        return try {
            requireUserId()
            val ref = db.collection("subjects").document(safeId)
            val exists = ref.get().await().exists()
            val accent = if (Regex("^#[0-9A-Fa-f]{6}$").matches(subject.accentHex)) subject.accentHex else "#1D4ED8"
            val payload = mutableMapOf<String, Any>(
                "boardId" to subject.boardId.trim().take(64),
                "classLevel" to subject.classLevel.coerceIn(1L, 12L),
                "name" to subject.name.trim().take(100),
                "code" to subject.code.trim().uppercase().take(32),
                "stream" to subject.stream.trim().take(40).ifBlank { "Core" },
                "accentHex" to accent,
                "chapterCount" to subject.chapterCount.coerceIn(0L, 200L),
                "verified" to subject.verified,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (subject.syllabusNote.isNotBlank()) payload["syllabusNote"] = subject.syllabusNote.trim().take(400)
            if (exists) {
                ref.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSubject(subjectId: String): Result<Unit> {
        val docPath = "subjects/$subjectId"
        return try {
            requireUserId()
            require(VALID_ID_REGEX.matches(subjectId)) { "Invalid subject ID" }
            db.collection("subjects").document(subjectId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertChapter(chapter: Chapter): Result<Unit> {
        val safeId = sanitizeDocId(
            chapter.id.ifBlank { "${chapter.subjectId}_ch${chapter.chapterNumber}" },
            "ch"
        )
        val docPath = "chapters/$safeId"
        return try {
            requireUserId()
            require(isValidHttpsUrlOrEmpty(chapter.pdfUrl)) { "PDF URL must start with https://" }
            val ref = db.collection("chapters").document(safeId)
            val exists = ref.get().await().exists()
            val payload = mutableMapOf<String, Any>(
                "subjectId" to chapter.subjectId.take(128),
                "boardId" to chapter.boardId.take(64),
                "classLevel" to chapter.classLevel.coerceIn(1L, 12L),
                "chapterNumber" to chapter.chapterNumber.coerceIn(1L, 200L),
                "title" to chapter.title.trim().take(160),
                "summary" to chapter.summary.trim().take(2000),
                "topics" to chapter.topics.filter { it.isNotBlank() }.take(30),
                "definitionsAndFormulas" to chapter.definitionsAndFormulas.filter { it.isNotBlank() }.take(30),
                "detailedNotes" to chapter.detailedNotes.trim().take(20000),
                "solvedExamples" to chapter.solvedExamples.trim().take(12000),
                "importantQuestions" to chapter.importantQuestions.filter { it.isNotBlank() }.take(25),
                "revisionNotes" to chapter.revisionNotes.trim().take(8000),
                "contentStatus" to if (chapter.contentStatus == ContentStatus.OFFICIAL_SYLLABUS.name)
                    ContentStatus.OFFICIAL_SYLLABUS.name else ContentStatus.SAMPLE_CONTENT.name,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (chapter.pdfUrl.isNotBlank()) payload["pdfUrl"] = chapter.pdfUrl.trim()
            if (chapter.pdfTitle.isNotBlank()) payload["pdfTitle"] = chapter.pdfTitle.trim().take(160)
            if (exists) {
                ref.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteChapter(chapterId: String): Result<Unit> {
        val docPath = "chapters/$chapterId"
        return try {
            requireUserId()
            require(VALID_ID_REGEX.matches(chapterId)) { "Invalid chapter ID" }
            db.collection("chapters").document(chapterId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertQuiz(quiz: Quiz): Result<String> {
        val safeId = sanitizeDocId(quiz.id.ifBlank { "quiz_${quiz.subjectId}_${System.currentTimeMillis()}" }, "quiz")
        val docPath = "quizzes/$safeId"
        return try {
            requireUserId()
            val ref = db.collection("quizzes").document(safeId)
            val exists = ref.get().await().exists()
            val payload = mutableMapOf<String, Any>(
                "title" to quiz.title.trim().take(160),
                "boardId" to quiz.boardId.take(64),
                "classLevel" to quiz.classLevel.coerceIn(1L, 12L),
                "subjectId" to quiz.subjectId.take(128),
                "quizType" to if (quiz.quizType in QuizType.entries.map { it.name }) quiz.quizType else QuizType.CHAPTER_QUIZ.name,
                "durationMinutes" to quiz.durationMinutes.coerceIn(1L, 180L),
                "questionCount" to quiz.questionCount.coerceIn(0L, 200L),
                "contentStatus" to if (quiz.contentStatus == ContentStatus.OFFICIAL_SYLLABUS.name)
                    ContentStatus.OFFICIAL_SYLLABUS.name else ContentStatus.SAMPLE_CONTENT.name,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (quiz.chapterId.isNotBlank()) payload["chapterId"] = quiz.chapterId.take(128)
            if (exists) {
                ref.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(safeId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addQuizQuestion(quizId: String, question: QuizQuestion): Result<Unit> {
        val qId = sanitizeDocId(question.id.ifBlank { "q_${System.currentTimeMillis()}" }, "q")
        val docPath = "quizzes/$quizId/questions/$qId"
        return try {
            requireUserId()
            require(question.options.size == 4) { "Each question must have exactly 4 options." }
            val ref = db.collection("quizzes").document(quizId).collection("questions").document(qId)
            val payload = mapOf(
                "prompt" to question.prompt.trim().take(1200),
                "options" to question.options.map { it.trim() },
                "correctIndex" to question.correctIndex.coerceIn(0L, 3L),
                "explanation" to question.explanation.trim().take(2000),
                "difficulty" to if (question.difficulty in DifficultyLevel.entries.map { it.name }) question.difficulty else DifficultyLevel.MEDIUM.name,
                "orderIndex" to question.orderIndex.coerceIn(0L, 500L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            ref.set(payload).await()
            db.collection("quizzes").document(quizId).update(
                mapOf(
                    "questionCount" to FieldValue.increment(1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteQuiz(quizId: String): Result<Unit> {
        val docPath = "quizzes/$quizId"
        return try {
            requireUserId()
            require(VALID_ID_REGEX.matches(quizId)) { "Invalid quiz ID" }
            db.collection("quizzes").document(quizId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Publishes the verified starter boards, Class 10 CBSE core subjects/chapters,
     * and starter quizzes into Cloud Firestore for dynamic admin management.
     */
    suspend fun seedStarterCatalogToCloud(): Result<Int> {
        return try {
            requireUserId()
            var count = 0
            for (board in OfficialCurriculumCatalog.boards) {
                upsertBoard(board).getOrThrow()
                count++
            }
            val class10Subjects = OfficialCurriculumCatalog.subjectsFor("cbse", 10)
            for (sub in class10Subjects) {
                upsertSubject(sub).getOrThrow()
                count++
                val chapters = OfficialCurriculumCatalog.defaultChaptersFor(sub.id, "cbse", 10)
                for (ch in chapters.take(2)) {
                    upsertChapter(ch).getOrThrow()
                    count++
                }
            }
            val quizzes = OfficialCurriculumCatalog.starterQuizzesFor("cbse", 10)
            for (bundle in quizzes) {
                val qid = upsertQuiz(bundle.quiz.copy(questionCount = 0)).getOrThrow()
                count++
                bundle.questions.forEach { q ->
                    addQuizQuestion(qid, q).getOrThrow()
                }
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "catalog_seed")
            Result.failure(e)
        }
    }
}
