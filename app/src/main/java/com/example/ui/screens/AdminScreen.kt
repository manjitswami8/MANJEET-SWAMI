package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Chapter
import com.example.data.ContentStatus
import com.example.data.EducationBoard
import com.example.data.Quiz
import com.example.data.QuizQuestion
import com.example.data.QuizType
import com.example.data.Subject
import com.example.ui.components.ContentStatusBadge
import com.example.ui.theme.ScholarTeal

@Composable
fun AdminScreen(
    boards: List<EducationBoard>,
    cloudSubjects: List<Subject>,
    cloudChapters: List<Chapter>,
    cloudQuizzes: List<Quiz>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSeedStarterCatalog: () -> Unit,
    onSaveBoard: (EducationBoard) -> Unit,
    onDeleteBoard: (String) -> Unit,
    onSaveSubject: (Subject) -> Unit,
    onDeleteSubject: (String) -> Unit,
    onSaveChapter: (Chapter) -> Unit,
    onDeleteChapter: (String) -> Unit,
    onSaveQuiz: (Quiz, QuizQuestion?) -> Unit,
    onDeleteQuiz: (String) -> Unit,
) {
    BackHandler { onBack() }
    val tabs = listOf("Overview", "Boards", "Subjects", "Chapters", "Quizzes")
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Close Admin Panel")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Admin Dashboard", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Dynamic Cloud Curriculum Manager", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 16.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) },
                    modifier = Modifier.testTag("admin_tab_${label.lowercase()}")
                )
            }
        }

        when (selectedTab) {
            0 -> AdminOverviewTab(
                boardCount = boards.size,
                subjectCount = cloudSubjects.size,
                chapterCount = cloudChapters.size,
                quizCount = cloudQuizzes.size,
                verifiedChapters = cloudChapters.count { it.contentStatus == ContentStatus.OFFICIAL_SYLLABUS.name },
                isBusy = isBusy,
                onSeedStarterCatalog = onSeedStarterCatalog
            )
            1 -> AdminBoardsTab(boards = boards, isBusy = isBusy, onSave = onSaveBoard, onDelete = onDeleteBoard)
            2 -> AdminSubjectsTab(boards = boards, subjects = cloudSubjects, isBusy = isBusy, onSave = onSaveSubject, onDelete = onDeleteSubject)
            3 -> AdminChaptersTab(boards = boards, chapters = cloudChapters, isBusy = isBusy, onSave = onSaveChapter, onDelete = onDeleteChapter)
            4 -> AdminQuizzesTab(boards = boards, quizzes = cloudQuizzes, isBusy = isBusy, onSave = onSaveQuiz, onDelete = onDeleteQuiz)
        }
    }
}

@Composable
private fun AdminOverviewTab(
    boardCount: Int,
    subjectCount: Int,
    chapterCount: Int,
    quizCount: Int,
    verifiedChapters: Int,
    isBusy: Boolean,
    onSeedStarterCatalog: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminStatCard("Boards", "$boardCount", Modifier.weight(1f))
                AdminStatCard("Cloud Subjects", "$subjectCount", Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminStatCard("Cloud Chapters", "$chapterCount", Modifier.weight(1f))
                AdminStatCard("Cloud Quizzes", "$quizCount", Modifier.weight(1f))
            }
        }
        item {
            AdminStatCard("Official Verified Chapters", "$verifiedChapters / $chapterCount", Modifier.fillMaxWidth())
        }
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ScholarTeal.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, ScholarTeal.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Initialize Cloud Curriculum", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "One-tap sync writes all 5 Indian education boards, CBSE Class 10 core subjects, starter chapters, and practice quizzes to Cloud Firestore so you can edit or expand them dynamically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onSeedStarterCatalog,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_seed_catalog_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Icon(Icons.Outlined.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Sync Starter Catalog to Cloud")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AdminBoardsTab(
    boards: List<EducationBoard>,
    isBusy: Boolean,
    onSave: (EducationBoard) -> Unit,
    onDelete: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("India") }
    var description by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add / Update Education Board", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Board Name (e.g. Maharashtra Board)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Short Code (e.g. MSBSHSE)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = region, onValueChange = { region = it }, label = { Text("Region / State") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Official URL (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (name.isNotBlank() && code.isNotBlank()) {
                                onSave(
                                    EducationBoard(
                                        id = code.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_"),
                                        name = name.trim(),
                                        code = code.trim().uppercase(),
                                        region = region.trim().ifBlank { "India" },
                                        description = description.trim(),
                                        officialUrl = url.trim(),
                                        verified = true
                                    )
                                )
                                name = ""; code = ""; description = ""; url = ""
                            }
                        },
                        enabled = !isBusy && name.isNotBlank() && code.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_board_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Board")
                    }
                }
            }
        }
        items(boards, key = { it.id }) { board ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${board.name} (${board.code})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(board.region, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDelete(board.id) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete board", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSubjectsTab(
    boards: List<EducationBoard>,
    subjects: List<Subject>,
    isBusy: Boolean,
    onSave: (Subject) -> Unit,
    onDelete: (String) -> Unit,
) {
    var boardId by remember { mutableStateOf(boards.firstOrNull()?.id ?: "cbse") }
    var classText by remember { mutableStateOf("10") }
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var stream by remember { mutableStateOf("Core") }
    var note by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add / Update Subject", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = boardId, onValueChange = { boardId = it }, label = { Text("Board ID (e.g. cbse)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = classText, onValueChange = { classText = it.filter(Char::isDigit).take(2) }, label = { Text("Class (1-12)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code (e.g. PHY)") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Subject Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = stream, onValueChange = { stream = it }, label = { Text("Stream (Core/Science/Commerce/Arts)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Syllabus Overview") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            val cls = classText.toIntOrNull()?.coerceIn(1, 12) ?: 10
                            if (name.isNotBlank() && code.isNotBlank()) {
                                onSave(
                                    Subject(
                                        boardId = boardId.trim().lowercase().ifBlank { "cbse" },
                                        classLevel = cls.toLong(),
                                        name = name.trim(),
                                        code = code.trim().uppercase(),
                                        stream = stream.trim().ifBlank { "Core" },
                                        accentHex = "#0F766E",
                                        chapterCount = 0L,
                                        verified = true,
                                        syllabusNote = note.trim()
                                    )
                                )
                                name = ""; code = ""; note = ""
                            }
                        },
                        enabled = !isBusy && name.isNotBlank() && code.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_subject_button")
                    ) {
                        Text("Save Subject")
                    }
                }
            }
        }
        items(subjects, key = { it.id }) { sub ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${sub.name} (Cl ${sub.classLevel} • ${sub.boardId.uppercase()})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(sub.stream, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDelete(sub.id) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete subject", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminChaptersTab(
    boards: List<EducationBoard>,
    chapters: List<Chapter>,
    isBusy: Boolean,
    onSave: (Chapter) -> Unit,
    onDelete: (String) -> Unit,
) {
    var boardId by remember { mutableStateOf(boards.firstOrNull()?.id ?: "cbse") }
    var classText by remember { mutableStateOf("10") }
    var subjectId by remember { mutableStateOf("cbse_c10_math") }
    var chNumber by remember { mutableStateOf("1") }
    var title by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var pdfUrl by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(ContentStatus.OFFICIAL_SYLLABUS.name) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Publish Chapter, Notes & PDF", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = boardId, onValueChange = { boardId = it }, label = { Text("Board ID") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = classText, onValueChange = { classText = it.filter(Char::isDigit).take(2) }, label = { Text("Class") }, singleLine = true, modifier = Modifier.weight(0.7f))
                        OutlinedTextField(value = chNumber, onValueChange = { chNumber = it.filter(Char::isDigit).take(3) }, label = { Text("Ch #") }, singleLine = true, modifier = Modifier.weight(0.6f))
                    }
                    OutlinedTextField(value = subjectId, onValueChange = { subjectId = it }, label = { Text("Subject ID (e.g. cbse_c10_math)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Chapter Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Detailed Study Notes") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pdfUrl, onValueChange = { pdfUrl = it }, label = { Text("PDF URL (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ContentStatus.entries.forEach { st ->
                            FilterChip(
                                selected = status == st.name,
                                onClick = { status = st.name },
                                label = { Text(st.label) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank() && summary.isNotBlank()) {
                                val cls = classText.toIntOrNull()?.coerceIn(1, 12) ?: 10
                                val num = chNumber.toIntOrNull()?.coerceIn(1, 200) ?: 1
                                onSave(
                                    Chapter(
                                        subjectId = subjectId.trim(),
                                        boardId = boardId.trim().lowercase().ifBlank { "cbse" },
                                        classLevel = cls.toLong(),
                                        chapterNumber = num.toLong(),
                                        title = title.trim(),
                                        summary = summary.trim(),
                                        detailedNotes = notes.trim(),
                                        pdfUrl = pdfUrl.trim(),
                                        pdfTitle = if (pdfUrl.isNotBlank()) "${title.trim()} PDF" else "",
                                        contentStatus = status
                                    )
                                )
                                title = ""; summary = ""; notes = ""; pdfUrl = ""
                            }
                        },
                        enabled = !isBusy && title.isNotBlank() && summary.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_chapter_button")
                    ) {
                        Text("Publish Chapter")
                    }
                }
            }
        }
        items(chapters, key = { it.id }) { ch ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Ch ${ch.chapterNumber}: ${ch.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${ch.boardId.uppercase()} • Cl ${ch.classLevel} • ${ch.subjectId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        ContentStatusBadge(ch.contentStatus)
                    }
                    IconButton(onClick = { onDelete(ch.id) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete chapter", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminQuizzesTab(
    boards: List<EducationBoard>,
    quizzes: List<Quiz>,
    isBusy: Boolean,
    onSave: (Quiz, QuizQuestion?) -> Unit,
    onDelete: (String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var boardId by remember { mutableStateOf(boards.firstOrNull()?.id ?: "cbse") }
    var classText by remember { mutableStateOf("10") }
    var subjectId by remember { mutableStateOf("cbse_c10_math") }
    var duration by remember { mutableStateOf("15") }
    var qPrompt by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var explanation by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Create Quiz / Mock Exam", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Quiz Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = boardId, onValueChange = { boardId = it }, label = { Text("Board ID") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = classText, onValueChange = { classText = it.filter(Char::isDigit).take(2) }, label = { Text("Class") }, singleLine = true, modifier = Modifier.weight(0.7f))
                        OutlinedTextField(value = duration, onValueChange = { duration = it.filter(Char::isDigit).take(3) }, label = { Text("Mins") }, singleLine = true, modifier = Modifier.weight(0.7f))
                    }
                    OutlinedTextField(value = subjectId, onValueChange = { subjectId = it }, label = { Text("Subject ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(4.dp))
                    Text("First MCQ Question", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = qPrompt, onValueChange = { qPrompt = it }, label = { Text("Question prompt") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Correct:", style = MaterialTheme.typography.labelMedium)
                        listOf("A", "B", "C", "D").forEachIndexed { idx, lbl ->
                            FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text(lbl) })
                        }
                    }
                    OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Answer explanation") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                val cls = classText.toIntOrNull()?.coerceIn(1, 12) ?: 10
                                val mins = duration.toIntOrNull()?.coerceIn(1, 180) ?: 15
                                val firstQ = if (qPrompt.isNotBlank() && optA.isNotBlank() && optB.isNotBlank() && optC.isNotBlank() && optD.isNotBlank()) {
                                    QuizQuestion(
                                        prompt = qPrompt.trim(),
                                        options = listOf(optA, optB, optC, optD),
                                        correctIndex = correctIdx.toLong(),
                                        explanation = explanation.trim(),
                                        orderIndex = 0L
                                    )
                                } else null
                                onSave(
                                    Quiz(
                                        title = title.trim(),
                                        boardId = boardId.trim().lowercase().ifBlank { "cbse" },
                                        classLevel = cls.toLong(),
                                        subjectId = subjectId.trim(),
                                        quizType = QuizType.MOCK_TEST.name,
                                        durationMinutes = mins.toLong(),
                                        questionCount = 0L,
                                        contentStatus = ContentStatus.SAMPLE_CONTENT.name
                                    ),
                                    firstQ
                                )
                                title = ""; qPrompt = ""; optA = ""; optB = ""; optC = ""; optD = ""; explanation = ""
                            }
                        },
                        enabled = !isBusy && title.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_quiz_button")
                    ) {
                        Text("Publish Quiz")
                    }
                }
            }
        }
        items(quizzes, key = { it.id }) { quiz ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(quiz.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${quiz.boardId.uppercase()} • Cl ${quiz.classLevel} • ${quiz.questionCount} Qs", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDelete(quiz.id) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete quiz", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
