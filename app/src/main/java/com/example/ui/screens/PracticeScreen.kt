package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.CourseLanguage
import com.example.core.HindiCurriculumCatalog
import com.example.core.eduStringsFor
import com.example.core.quizTypeLabel
import com.example.data.Quiz
import com.example.data.QuizAttempt
import com.example.data.QuizType
import com.example.ui.components.ContentStatusBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.ScholarTeal
import com.example.ui.theme.SuccessEmerald
import com.example.viewmodel.ActiveQuizSession
import kotlinx.coroutines.delay

@Composable
fun PracticeScreen(
    activeClassLevel: Int,
    boardCode: String,
    language: CourseLanguage = CourseLanguage.ENGLISH,
    quizzes: List<Quiz>,
    attempts: List<QuizAttempt>,
    activeQuiz: ActiveQuizSession?,
    onStartQuiz: (Quiz) -> Unit,
    onSelectAnswer: (Int, Int) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onSubmitQuiz: () -> Unit,
    onCloseQuiz: () -> Unit,
) {
    val s = eduStringsFor(language)
    if (activeQuiz != null) {
        BackHandler { onCloseQuiz() }
        QuizPlayerView(
            session = activeQuiz,
            language = language,
            onSelectAnswer = onSelectAnswer,
            onNavigateQuestion = onNavigateQuestion,
            onSubmit = onSubmitQuiz,
            onClose = onCloseQuiz
        )
        return
    }

    var filterType by remember { mutableStateOf("ALL") }
    val filtered = remember(quizzes, filterType) {
        if (filterType == "ALL") quizzes else quizzes.filter { it.quizType == filterType }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = s.quizzesTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$boardCode • ${s.classPrefix} $activeClassLevel • ${s.quizzesSubtitle}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterType == "ALL",
                        onClick = { filterType = "ALL" },
                        label = { Text("${s.all} (${quizzes.size})") },
                        modifier = Modifier.testTag("filter_quiz_all")
                    )
                }
                QuizType.entries.forEach { qt ->
                    item {
                        FilterChip(
                            selected = filterType == qt.name,
                            onClick = { filterType = qt.name },
                            label = { Text(quizTypeLabel(qt, language)) },
                            modifier = Modifier.testTag("filter_quiz_${qt.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.Quiz, contentDescription = null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(s.noQuizzesCategory, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { quiz ->
                val qt = QuizType.fromRaw(quiz.quizType)
                val accent = when (qt) {
                    QuizType.CHAPTER_QUIZ -> ScholarTeal
                    QuizType.MOCK_TEST -> SaffronAmber
                    QuizType.PYQ -> MaterialTheme.colorScheme.primary
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onStartQuiz(quiz) }
                        .testTag("quiz_card_${quiz.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Quiz, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = HindiCurriculumCatalog.localizeQuizTitle(quiz, language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${quizTypeLabel(qt, language)} • ${quiz.durationMinutes} ${s.minLabel} • ${quiz.questionCount} ${s.qsLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            ContentStatusBadge(quiz.contentStatus, language = language)
                        }
                        Button(
                            onClick = { onStartQuiz(quiz) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("start_quiz_${quiz.id}")
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(s.startNow)
                        }
                    }
                }
            }
        }

        // Past attempts
        if (attempts.isNotEmpty()) {
            item {
                SectionHeader(title = s.recentScores)
            }
            items(attempts.take(8), key = { it.id }) { attempt ->
                val pct = (attempt.score * 100 / attempt.totalQuestions.coerceAtLeast(1)).toInt()
                val passed = attempt.passed
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = attempt.quizTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${attempt.score}/${attempt.totalQuestions} correct • ${attempt.timeTakenSeconds}s",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = (if (passed) SuccessEmerald else ErrorCoral).copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (passed) SuccessEmerald else ErrorCoral,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun QuizPlayerView(
    session: ActiveQuizSession,
    language: CourseLanguage,
    onSelectAnswer: (Int, Int) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit,
) {
    val isHi = language == CourseLanguage.HINDI
    val localizedQuestions = remember(session.questions, language) {
        session.questions.map { HindiCurriculumCatalog.localizeQuizQuestion(it, language) }
    }
    val totalSeconds = (session.quiz.durationMinutes * 60L).toInt().coerceAtLeast(60)
    var remainingSeconds by remember(session.quiz.id, session.startedAtMillis) {
        mutableIntStateOf(totalSeconds)
    }

    LaunchedEffect(session.submitted, session.startedAtMillis) {
        while (!session.submitted && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
        if (!session.submitted && remainingSeconds <= 0) {
            onSubmit()
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60

    if (session.submitted) {
        val pct = (session.score * 100) / session.questions.size.coerceAtLeast(1)
        val passed = pct >= 40
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("quiz_result_close_button")) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close quiz results")
                }
                Text(
                    if (isHi) "परिणाम और व्याख्या" else "Results & Explanations",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (passed) SuccessEmerald.copy(alpha = 0.12f) else SaffronAmber.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, if (passed) SuccessEmerald.copy(alpha = 0.35f) else SaffronAmber.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Outlined.EmojiEvents,
                            contentDescription = null,
                            tint = if (passed) SuccessEmerald else SaffronAmber,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = if (isHi) "${session.score} / ${localizedQuestions.size} सही ($pct%)"
                            else "${session.score} / ${localizedQuestions.size} Correct ($pct%)",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isHi) {
                                if (passed) "शाबाश! आपका स्कोर रिपोर्ट में सहेजा गया।" else "अभ्यास जारी रखें! नीचे हर प्रश्न की व्याख्या देखें।"
                            } else {
                                if (passed) "Great job! Score saved to your report." else "Keep practicing! Review each explanation below."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                localizedQuestions.forEachIndexed { idx, q ->
                    val chosen = session.selectedAnswers[idx]
                    val correct = q.correctIndex.toInt()
                    val isRight = chosen == correct
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (isRight) SuccessEmerald.copy(alpha = 0.4f) else ErrorCoral.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${if (isHi) "प्र" else "Q"}${idx + 1}. ${q.prompt}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${if (isHi) "आपका उत्तर" else "Your answer"}: ${chosen?.let { q.options.getOrNull(it) } ?: if (isHi) "उत्तर नहीं दिया" else "Unanswered"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isRight) SuccessEmerald else ErrorCoral
                            )
                            Text(
                                text = "${if (isHi) "सही उत्तर" else "Correct answer"}: ${q.options.getOrNull(correct).orEmpty()}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = SuccessEmerald
                            )
                            if (q.explanation.isNotBlank()) {
                                Text(
                                    text = "${if (isHi) "व्याख्या" else "Explanation"}: ${q.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Button(
                    onClick = onClose,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(if (isHi) "पूर्ण" else "Done")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
        return
    }

    val currentQ = localizedQuestions[session.currentIndex]
    val chosen = session.selectedAnswers[session.currentIndex]

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Bar with live timer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onClose, modifier = Modifier.testTag("quiz_close_button")) {
                Icon(Icons.Outlined.Close, contentDescription = "Exit quiz")
            }
            Text(
                text = "Q ${session.currentIndex + 1} / ${session.questions.size}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Surface(
                color = if (remainingSeconds < 60) ErrorCoral.copy(alpha = 0.14f) else MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Outlined.Timer,
                        contentDescription = "Timer",
                        tint = if (remainingSeconds < 60) ErrorCoral else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "%02d:%02d".format(mins, secs),
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono),
                        color = if (remainingSeconds < 60) ErrorCoral else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { (session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1).toFloat() },
            color = ScholarTeal,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(6.dp)
                .clip(CircleShape)
        )

        // Question Palette strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(session.questions.indices.toList()) { idx ->
                val isCurrent = idx == session.currentIndex
                val isAnswered = idx in session.selectedAnswers
                Surface(
                    shape = CircleShape,
                    color = when {
                        isCurrent -> MaterialTheme.colorScheme.primary
                        isAnswered -> ScholarTeal.copy(alpha = 0.2f)
                        else -> MaterialTheme.colorScheme.surfaceContainer
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onNavigateQuestion(idx) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = currentQ.prompt,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(18.dp)
                )
            }

            currentQ.options.forEachIndexed { optIdx, optionText ->
                val selected = chosen == optIdx
                val letter = ('A' + optIdx).toString()
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        if (selected) 2.dp else 1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectAnswer(session.currentIndex, optIdx) }
                        .testTag("quiz_option_$optIdx")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        if (selected) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        Surface(
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onNavigateQuestion(session.currentIndex - 1) },
                    enabled = session.currentIndex > 0,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous")
                }
                if (session.currentIndex < session.questions.lastIndex) {
                    Button(
                        onClick = { onNavigateQuestion(session.currentIndex + 1) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(50.dp).testTag("quiz_next_button")
                    ) {
                        Text(if (isHi) "अगला" else "Next")
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Button(
                        onClick = onSubmit,
                        colors = ButtonDefaults.buttonColors(containerColor = ScholarTeal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(50.dp).testTag("quiz_submit_button")
                    ) {
                        Text(if (isHi) "टेस्ट जमा करें" else "Submit Test")
                    }
                }
            }
        }
    }
}
