package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val BOOTSTRAPPED_ADMIN_EMAIL = "manjitswami8@gmail.com"

enum class ContentStatus(val label: String) {
    OFFICIAL_SYLLABUS("Official Syllabus"),
    SAMPLE_CONTENT("Sample Practice");

    companion object {
        fun fromRaw(value: String?): ContentStatus =
            entries.firstOrNull { it.name == value } ?: SAMPLE_CONTENT
    }
}

enum class QuizType(val label: String) {
    CHAPTER_QUIZ("Chapter Quiz"),
    MOCK_TEST("Mock Test"),
    PYQ("Past Paper Practice");

    companion object {
        fun fromRaw(value: String?): QuizType =
            entries.firstOrNull { it.name == value } ?: CHAPTER_QUIZ
    }
}

enum class DifficultyLevel(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard");

    companion object {
        fun fromRaw(value: String?): DifficultyLevel =
            entries.firstOrNull { it.name == value } ?: MEDIUM
    }
}

enum class ActivityKind(val label: String) {
    CHAPTER("Chapter"),
    QUIZ("Quiz"),
    NOTE("Note"),
    TUTOR("AI Tutor");

    companion object {
        fun fromRaw(value: String?): ActivityKind =
            entries.firstOrNull { it.name == value } ?: CHAPTER
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val boardId: String = "cbse",
    val classLevel: Long = 10L,
    val medium: String = "English",
    val selectedSubjectIds: List<String> = emptyList(),
    val dailyGoalMinutes: Long = 45L,
    val streakDays: Long = 1L,
    val darkThemeMode: String = "SYSTEM",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChapterProgress(
    @DocumentId val id: String = "",
    val chapterId: String = "",
    val subjectId: String = "",
    val completed: Boolean = false,
    val masteryPercent: Long = 0L,
    val timeSpentMinutes: Long = 0L,
    @ServerTimestamp val completedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Bookmark(
    @DocumentId val id: String = "",
    val targetId: String = "",
    val targetType: String = "CHAPTER",
    val title: String = "",
    val subjectName: String = "",
    val classLevel: Long = 10L,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val quizId: String = "",
    val quizTitle: String = "",
    val subjectId: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val timeTakenSeconds: Long = 0L,
    val passed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StudyActivity(
    @DocumentId val id: String = "",
    val title: String = "",
    val activityType: String = "CHAPTER",
    val minutesSpent: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TutorMessage(
    @DocumentId val id: String = "",
    val role: String = "user",
    val text: String = "",
    val language: String = "en",
    val subjectContext: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class EducationBoard(
    @DocumentId val id: String = "",
    val name: String = "",
    val code: String = "",
    val description: String = "",
    val region: String = "",
    val officialUrl: String = "",
    val verified: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Subject(
    @DocumentId val id: String = "",
    val boardId: String = "cbse",
    val classLevel: Long = 10L,
    val name: String = "",
    val code: String = "",
    val stream: String = "Core",
    val accentHex: String = "#1D4ED8",
    val chapterCount: Long = 0L,
    val verified: Boolean = true,
    val syllabusNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Chapter(
    @DocumentId val id: String = "",
    val subjectId: String = "",
    val boardId: String = "cbse",
    val classLevel: Long = 10L,
    val chapterNumber: Long = 1L,
    val title: String = "",
    val summary: String = "",
    val topics: List<String> = emptyList(),
    val definitionsAndFormulas: List<String> = emptyList(),
    val detailedNotes: String = "",
    val solvedExamples: String = "",
    val importantQuestions: List<String> = emptyList(),
    val revisionNotes: String = "",
    val pdfUrl: String = "",
    val pdfTitle: String = "",
    val contentStatus: String = "OFFICIAL_SYLLABUS",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Quiz(
    @DocumentId val id: String = "",
    val title: String = "",
    val boardId: String = "cbse",
    val classLevel: Long = 10L,
    val subjectId: String = "",
    val chapterId: String = "",
    val quizType: String = "CHAPTER_QUIZ",
    val durationMinutes: Long = 15L,
    val questionCount: Long = 0L,
    val contentStatus: String = "SAMPLE_CONTENT",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class QuizQuestion(
    @DocumentId val id: String = "",
    val prompt: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanation: String = "",
    val difficulty: String = "MEDIUM",
    val orderIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
