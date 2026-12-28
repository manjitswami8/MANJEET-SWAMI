package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TextDecrease
import androidx.compose.material.icons.outlined.TextIncrease
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.CourseLanguage
import com.example.core.HindiCurriculumCatalog
import com.example.core.VisualExample
import com.example.core.eduStringsFor
import com.example.core.visualExampleFor
import com.example.data.Chapter
import com.example.data.EducationBoard
import com.example.data.Quiz
import com.example.data.Subject
import com.example.ui.components.ContentStatusBadge
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.parseHexColor
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.ScholarTeal
import com.example.ui.theme.SuccessEmerald

@Composable
fun EbookChapterReaderView(
    chapter: Chapter,
    subject: Subject,
    board: EducationBoard?,
    language: CourseLanguage,
    chapterPosition: Int,
    totalChaptersInSubject: Int,
    hasPrevious: Boolean,
    hasNext: Boolean,
    completed: Boolean,
    bookmarked: Boolean,
    matchingQuiz: Quiz?,
    onLanguageChange: (CourseLanguage) -> Unit,
    onBack: () -> Unit,
    onPrevChapter: () -> Unit,
    onNextChapter: () -> Unit,
    onToggleComplete: (Boolean) -> Unit,
    onToggleBookmark: () -> Unit,
    onAskTutor: (String) -> Unit,
    onStartQuiz: (Quiz) -> Unit,
) {
    val context = LocalContext.current
    val s = eduStringsFor(language)
    val boardLabel = board?.let { HindiCurriculumCatalog.boardName(it, language) } ?: "CBSE"
    val subjectLabel = HindiCurriculumCatalog.subjectName(subject, language)
    val displayChapter = remember(chapter, subjectLabel, boardLabel, language) {
        HindiCurriculumCatalog.localizeChapter(chapter, subjectLabel, boardLabel, language)
    }
    val visual = remember(displayChapter, language) {
        visualExampleFor(displayChapter, language)
    }
    val accent = parseHexColor(subject.accentHex)

    val tabs = listOf(s.readerTabBook, s.readerTabExamples, s.readerTabRevision)
    var selectedTab by remember(chapter.id) { mutableIntStateOf(0) }
    var textSizeSp by remember { mutableIntStateOf(16) }
    val scrollState = rememberScrollState()
    val estimatedMinutes = remember(displayChapter) {
        val wordCount = (displayChapter.detailedNotes + displayChapter.solvedExamples).split(" ").size
        (wordCount / 40).coerceIn(5, 20)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top E-Book Toolbar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("chapter_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$subjectLabel • ${s.chapterShort} ${displayChapter.chapterNumber}/$totalChaptersInSubject",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = displayChapter.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    LanguageTogglePill(
                        language = language,
                        onLanguageChange = onLanguageChange,
                        modifier = Modifier.padding(end = 2.dp)
                    )
                    IconButton(onClick = onToggleBookmark, modifier = Modifier.testTag("chapter_bookmark_button")) {
                        Icon(
                            imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (bookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                // Thin E-Book chapter progress bar
                LinearProgressIndicator(
                    progress = { (chapterPosition.toFloat() / totalChaptersInSubject.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    color = accent,
                    trackColor = accent.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth().height(3.dp)
                )
            }
        }

        // Tabs for E-Book / Examples / Revision & PDF
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("chapter_tab_$idx")
                )
            }
        }

        // Main Reading Canvas (E-Book page aesthetic)
        Column(
            modifier = Modifier
                .weight(1f)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Textbook Cover Header Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(accent.copy(alpha = 0.18f), accent.copy(alpha = 0.05f))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = accent
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.AutoStories,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "$boardLabel • ${s.classPrefix} ${displayChapter.classLevel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "$estimatedMinutes ${s.readTimeSuffix}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Text(
                                text = "${s.chapterShort} ${displayChapter.chapterNumber}: ${displayChapter.title}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ContentStatusBadge(displayChapter.contentStatus, language = language)
                                // Font size reader control (A- / A+)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { textSizeSp = (textSizeSp - 2).coerceAtLeast(14) },
                                        modifier = Modifier.testTag("reader_font_decrease")
                                    ) {
                                        Icon(
                                            Icons.Outlined.TextDecrease,
                                            contentDescription = "Smaller text",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = "${textSizeSp}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { textSizeSp = (textSizeSp + 2).coerceAtMost(22) },
                                        modifier = Modifier.testTag("reader_font_increase")
                                    ) {
                                        Icon(
                                            Icons.Outlined.TextIncrease,
                                            contentDescription = "Larger text",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    // 1. Overview Page
                    EbookSectionCard(
                        title = s.chapterSummary,
                        accent = accent,
                        body = displayChapter.summary,
                        bodySizeSp = textSizeSp
                    )

                    // 2. Visual Example Diagram Card (prominently right inside the E-Book page!)
                    VisualDiagramCard(
                        heading = s.visualExampleHeading,
                        visual = visual,
                        accent = accent,
                        bodySizeSp = textSizeSp
                    )

                    // 3. Key Topics Covered
                    if (displayChapter.topics.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = s.topicsCovered,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                displayChapter.topics.forEachIndexed { idx, topic ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(accent.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${idx + 1}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = topic,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontSize = textSizeSp.sp,
                                                lineHeight = (textSizeSp + 8).sp
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Formulas & Definitions Highlight Box
                    if (displayChapter.definitionsAndFormulas.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        tint = SaffronAmber,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = s.definitionsFormulas,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                displayChapter.definitionsAndFormulas.forEach { line ->
                                    Text(
                                        text = "• $line",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = if (language == CourseLanguage.ENGLISH) JetBrainsMono else MaterialTheme.typography.bodyMedium.fontFamily,
                                            fontSize = (textSizeSp - 1).sp,
                                            lineHeight = (textSizeSp + 7).sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // 5. Full E-Book Study Notes
                    EbookSectionCard(
                        title = s.detailedNotes,
                        accent = accent,
                        body = displayChapter.detailedNotes,
                        bodySizeSp = textSizeSp
                    )
                }

                1 -> {
                    // Examples Tab: Visual diagram + Solved examples + Practice questions
                    VisualDiagramCard(
                        heading = s.visualExampleHeading,
                        visual = visual,
                        accent = accent,
                        bodySizeSp = textSizeSp
                    )
                    EbookSectionCard(
                        title = s.solvedExamples,
                        accent = ScholarTeal,
                        body = displayChapter.solvedExamples,
                        bodySizeSp = textSizeSp
                    )
                    if (displayChapter.importantQuestions.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = s.importantQuestions,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                displayChapter.importantQuestions.forEachIndexed { idx, q ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "${if (language == CourseLanguage.HINDI) "प्र" else "Q"}${idx + 1}. $q",
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontSize = textSizeSp.sp,
                                                lineHeight = (textSizeSp + 8).sp
                                            ),
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // Revision & Official Textbook Portal PDF Tab
                    EbookSectionCard(
                        title = s.quickRevision,
                        accent = SaffronAmber,
                        body = displayChapter.revisionNotes,
                        bodySizeSp = textSizeSp
                    )
                    if (matchingQuiz != null) {
                        Button(
                            onClick = { onStartQuiz(matchingQuiz) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("chapter_start_quiz_button")
                        ) {
                            Icon(Icons.Outlined.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${s.practiceQuizPrefix}: ${HindiCurriculumCatalog.localizeQuizTitle(matchingQuiz, language)}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.PictureAsPdf,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(30.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = displayChapter.pdfTitle.ifBlank { s.officialPdfHeading },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (displayChapter.pdfUrl.startsWith("https://")) displayChapter.pdfUrl else s.noPdfAttached,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    onAskTutor(
                                        if (language == CourseLanguage.HINDI) {
                                            "अध्याय \"${displayChapter.title}\" के सभी मुख्य सूत्र और उदाहरण सरल भाषा में समझाओ।"
                                        } else {
                                            "Explain every key formula and example from \"${displayChapter.title}\" step by step."
                                        }
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (language == CourseLanguage.HINDI) "इसी ऐप में सूत्र व हल देखें"
                                    else "Study Formulas & Solutions In-App"
                                )
                            }
                        }
                    }
                }
            }

            // Friendly AI Tutor Shortcut Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ScholarTeal.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, ScholarTeal.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        val prompt = if (language == CourseLanguage.HINDI) {
                            "$boardLabel कक्षा ${displayChapter.classLevel} $subjectLabel के अध्याय '${displayChapter.title}' को सरल हिन्दी में उदाहरण और 3 अभ्यास प्रश्नों के साथ समझाइए।"
                        } else {
                            "Explain $boardLabel Class ${displayChapter.classLevel} $subjectLabel chapter '${displayChapter.title}' in simple language with 1 visual analogy, 1 solved example, and 3 practice questions."
                        }
                        onAskTutor(prompt)
                    }
                    .testTag("chapter_ask_tutor_button")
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
                            .background(ScholarTeal.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = ScholarTeal)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.askTutorTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ScholarTeal
                        )
                        Text(
                            text = s.askTutorSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
        }

        // Bottom E-Book Navigation Bar (Prev | Mark Done | Next)
        Surface(
            tonalElevation = 4.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPrevChapter,
                    enabled = hasPrevious,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier.height(48.dp).testTag("ebook_prev_chapter")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.prevChapter, modifier = Modifier.size(18.dp))
                }
                Button(
                    onClick = { onToggleComplete(!completed) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (completed) SuccessEmerald else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("mark_chapter_complete_button")
                ) {
                    Icon(
                        imageVector = if (completed) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (completed) s.chapterCompleted else s.markComplete,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onNextChapter,
                    enabled = hasNext,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier.height(48.dp).testTag("ebook_next_chapter")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = s.nextChapter, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun VisualDiagramCard(
    heading: String,
    visual: VisualExample,
    accent: Color,
    bodySizeSp: Int,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(visual.drawableRes)
    } else null

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = visual.figureLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = heading,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                AsyncImage(
                    model = visual.drawableRes,
                    contentDescription = visual.title,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(14.dp))
                )
            }
            Text(
                text = visual.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = visual.caption,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = (bodySizeSp - 1).sp,
                    lineHeight = (bodySizeSp + 6).sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EbookSectionCard(
    title: String,
    accent: Color,
    body: String,
    bodySizeSp: Int,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Outlined.MenuBook,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = bodySizeSp.sp,
                    lineHeight = (bodySizeSp + 9).sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
