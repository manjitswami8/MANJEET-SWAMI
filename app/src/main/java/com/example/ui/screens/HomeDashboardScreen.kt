package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.CourseLanguage
import com.example.core.HindiCurriculumCatalog
import com.example.core.eduStringsFor
import com.example.core.quizTypeLabel
import com.example.core.visualExampleFor
import com.example.data.ActivityKind
import com.example.data.Chapter
import com.example.data.ChapterProgress
import com.example.data.EducationBoard
import com.example.data.Quiz
import com.example.data.QuizAttempt
import com.example.data.QuizType
import com.example.data.StudentProfile
import com.example.data.StudyActivity
import com.example.data.Subject
import com.example.ui.components.ContentStatusBadge
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudyGoalRing
import com.example.ui.components.parseHexColor
import com.example.ui.components.subjectIconFor
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ScholarTeal
import java.util.Calendar

@Composable
fun HomeDashboardScreen(
    profile: StudentProfile,
    activeBoard: EducationBoard?,
    activeClassLevel: Int,
    language: CourseLanguage,
    subjects: List<Subject>,
    chapters: List<Chapter>,
    quizzes: List<Quiz>,
    progressList: List<ChapterProgress>,
    attempts: List<QuizAttempt>,
    activities: List<StudyActivity>,
    onLanguageChange: (CourseLanguage) -> Unit,
    onOpenBoardClassSheet: () -> Unit,
    onOpenSubject: (Subject) -> Unit,
    onOpenChapter: (Chapter, Subject) -> Unit,
    onStartQuiz: (Quiz) -> Unit,
    onOpenLearnTab: () -> Unit,
    onOpenPracticeTab: () -> Unit,
    onOpenTutorTab: () -> Unit,
    onOpenBookmarks: () -> Unit,
) {
    val s = eduStringsFor(language)
    val boardLabel = activeBoard?.let { HindiCurriculumCatalog.boardName(it, language) } ?: "CBSE"
    val boardCode = HindiCurriculumCatalog.boardCode(activeBoard, language)

    val completedChapterIds = remember(progressList) {
        progressList.filter { it.completed }.map { it.chapterId }.toSet()
    }
    val minutesToday = remember(activities) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfDay = cal.timeInMillis
        activities.filter { (it.createdAt?.toDate()?.time ?: Long.MAX_VALUE) >= startOfDay }
            .sumOf { it.minutesSpent.toInt() }
    }
    val goalMinutes = profile.dailyGoalMinutes.toInt().coerceAtLeast(15)
    val avgQuizAccuracy = remember(attempts) {
        if (attempts.isEmpty()) 0
        else (attempts.sumOf { it.score * 100 / it.totalQuestions.coerceAtLeast(1) } / attempts.size).toInt()
    }
    val subjectById = remember(subjects) { subjects.associateBy { it.id } }
    val continueChapterPair = remember(chapters, subjectById, completedChapterIds) {
        val nextCh = chapters.firstOrNull { it.id !in completedChapterIds } ?: chapters.firstOrNull()
        val sub = nextCh?.let { ch -> subjectById[ch.subjectId] }
        if (nextCh != null && sub != null) nextCh to sub else null
    }
    val featuredVisualChapters = remember(chapters, subjectById) {
        val picks = mutableListOf<Pair<Chapter, Subject>>()
        val usedSubjects = mutableSetOf<String>()
        for (ch in chapters) {
            val sub = subjectById[ch.subjectId] ?: continue
            if (sub.id !in usedSubjects) {
                picks.add(ch to sub)
                usedSubjects.add(sub.id)
                if (picks.size >= 5) break
            }
        }
        picks
    }

    val firstName = profile.displayName.trim().substringBefore(" ").ifBlank { s.studentFallback }
    val greeting = remember(language) {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 4..11 -> s.goodMorning
            in 12..16 -> s.goodAfternoon
            else -> s.goodEvening
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header Greeting + EN/HI Switch + Board/Class Switcher
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$greeting,",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$firstName 👋",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    LanguageTogglePill(
                        language = language,
                        onLanguageChange = onLanguageChange
                    )
                }

                // Clear Board & Class Pill Bar
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenBoardClassSheet)
                        .testTag("dashboard_board_class_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Outlined.AutoStories,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "$boardLabel • ${s.classPrefix} $activeClassLevel",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = s.switchLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Outlined.SwapHoriz,
                                contentDescription = "Switch board and class",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Hero Editorial Banner
        item {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_hero_study)
            } else null

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(RoyalNavy)
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_study,
                    contentDescription = "Academic study desk illustration",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    RoyalNavy.copy(alpha = 0.94f),
                                    RoyalNavy.copy(alpha = 0.78f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .align(Alignment.CenterStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = SaffronGold.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "$boardCode • ${s.classPrefix} $activeClassLevel",
                            style = MaterialTheme.typography.labelSmall,
                            color = SaffronGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = s.heroTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = s.heroSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 2
                    )
                    Spacer(Modifier.height(2.dp))
                    Button(
                        onClick = {
                            if (continueChapterPair != null) {
                                onOpenChapter(continueChapterPair.first, continueChapterPair.second)
                            } else {
                                onOpenLearnTab()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronGold,
                            contentColor = Color(0xFF1F1600)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("hero_continue_button")
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.continueBtn, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Daily Study Goal + Key Metrics Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StudyGoalRing(
                        progress = minutesToday.toFloat() / goalMinutes.toFloat(),
                        minutesToday = minutesToday,
                        goalMinutes = goalMinutes
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = s.dailyGoal,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface(
                                color = SaffronAmber.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.LocalFireDepartment,
                                        contentDescription = "Streak",
                                        tint = SaffronAmber,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${profile.streakDays}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SaffronAmber,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MiniStat(s.completed, "${completedChapterIds.size}", Modifier.weight(1f))
                            MiniStat(s.quizAvg, if (attempts.isEmpty()) "--" else "$avgQuizAccuracy%", Modifier.weight(1f))
                            MiniStat(s.subjectsLabel, "${subjects.size}", Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Student-Friendly Quick Actions Row (E-Books | AI Tutor | Mock Tests)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Outlined.AutoStories,
                    label = s.quickEbooks,
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = onOpenLearnTab,
                    tag = "quick_ebooks",
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.Outlined.AutoAwesome,
                    label = s.quickTutor,
                    accent = ScholarTeal,
                    onClick = onOpenTutorTab,
                    tag = "quick_ai_tutor",
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.Outlined.Quiz,
                    label = s.quickMockTests,
                    accent = SaffronAmber,
                    onClick = onOpenPracticeTab,
                    tag = "quick_mock_tests",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Featured Visual E-Book Chapters Carousel!
        if (featuredVisualChapters.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = s.featuredVisualTitle,
                        actionLabel = s.viewAll,
                        onAction = onOpenLearnTab
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        items(featuredVisualChapters, key = { "feat_${it.first.id}" }) { (chapter, subject) ->
                            val accent = parseHexColor(subject.accentHex)
                            val subName = HindiCurriculumCatalog.subjectName(subject, language)
                            val locChapter = HindiCurriculumCatalog.localizeChapter(chapter, subName, boardLabel, language)
                            val visual = visualExampleFor(locChapter, language)
                            val previewPainter = if (LocalInspectionMode.current) {
                                painterResource(visual.drawableRes)
                            } else null

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .width(210.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onOpenChapter(chapter, subject) }
                                    .testTag("featured_chapter_${chapter.id}")
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(4f / 2.6f)
                                    ) {
                                        AsyncImage(
                                            model = visual.drawableRes,
                                            contentDescription = visual.title,
                                            placeholder = previewPainter,
                                            error = previewPainter,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = accent,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(8.dp)
                                        ) {
                                            Text(
                                                text = visual.figureLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "$subName • ${s.chapterShort} ${locChapter.chapterNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = locChapter.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(top = 2.dp)
                                        ) {
                                            Text(
                                                text = s.openEbook,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Icon(
                                                Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Continue Learning Highlight Card with Visual Preview
        if (continueChapterPair != null) {
            val (chapter, subject) = continueChapterPair
            val accent = parseHexColor(subject.accentHex)
            val subName = HindiCurriculumCatalog.subjectName(subject, language)
            val locChapter = HindiCurriculumCatalog.localizeChapter(chapter, subName, boardLabel, language)
            val visual = visualExampleFor(locChapter, language)
            item {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(visual.drawableRes)
                } else null
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = s.continueLearning)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenChapter(chapter, subject) }
                            .testTag("continue_learning_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AsyncImage(
                                model = visual.drawableRes,
                                contentDescription = visual.title,
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "$subName • ${s.chapterShort} ${locChapter.chapterNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent
                                )
                                Text(
                                    text = locChapter.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                ContentStatusBadge(locChapter.contentStatus, language = language)
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = s.openEbook,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Subjects Horizontal Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = s.yourSubjects,
                    actionLabel = s.viewAll,
                    onAction = onOpenLearnTab
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(subjects, key = { it.id }) { subject ->
                        val accent = parseHexColor(subject.accentHex)
                        val subjectChapters = chapters.filter { it.subjectId == subject.id }
                        val done = subjectChapters.count { it.id in completedChapterIds }
                        val total = subjectChapters.size.coerceAtLeast(1)
                        val progress = done.toFloat() / total.toFloat()
                        val locName = HindiCurriculumCatalog.subjectName(subject, language)

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .width(158.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenSubject(subject) }
                                .testTag("home_subject_${subject.code.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = subjectIconFor(subject.name),
                                        contentDescription = locName,
                                        tint = accent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Text(
                                    text = locName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$done / ${subjectChapters.size} ${s.chapterCountSuffix}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = accent,
                                    trackColor = accent.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Upcoming Tests & Practice Quizzes
        if (quizzes.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = s.upcomingTests,
                        actionLabel = s.allTests,
                        onAction = onOpenPracticeTab
                    )
                    quizzes.take(2).forEach { quiz ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onStartQuiz(quiz) }
                                .testTag("home_quiz_${quiz.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.tertiaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Outlined.Timer,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = HindiCurriculumCatalog.localizeQuizTitle(quiz, language),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${quizTypeLabel(QuizType.fromRaw(quiz.quizType), language)} • ${quiz.durationMinutes} ${s.minLabel} • ${quiz.questionCount} ${s.qsLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    Icons.Outlined.PlayArrow,
                                    contentDescription = s.startNow,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Activity Feed
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = s.recentActivity)
                if (activities.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Outlined.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = s.emptyActivityHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    activities.take(5).forEach { activity ->
                        val kind = ActivityKind.fromRaw(activity.activityType)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = when (kind) {
                                        ActivityKind.CHAPTER -> Icons.Outlined.CheckCircle
                                        ActivityKind.QUIZ -> Icons.Outlined.Quiz
                                        ActivityKind.TUTOR -> Icons.Outlined.AutoAwesome
                                        ActivityKind.NOTE -> Icons.Outlined.BookmarkBorder
                                    },
                                    contentDescription = null,
                                    tint = ScholarTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = activity.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${activity.minutesSpent}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(22.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
