package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.CourseLanguage
import com.example.data.BookAvailability
import com.example.data.DownloadedPdfBook
import com.example.data.NcertBook
import com.example.data.NcertBookCatalog
import com.example.data.NcertBookmarkStore
import com.example.data.NcertChapterContent
import com.example.data.OfficialPortal
import com.example.data.OfflinePdfBookManager
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.parseHexColor
import com.example.ui.components.subjectIconFor
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ScholarTeal
import com.example.ui.theme.SuccessEmerald

private val ClassBadgeColors = mapOf(
    12 to Color(0xFFEA580C),
    11 to Color(0xFF7C3AED),
    10 to Color(0xFFDC2626),
    9 to Color(0xFF16A34A),
    8 to Color(0xFF4F46E5),
    7 to Color(0xFF0F766E),
    6 to Color(0xFF2563EB),
    5 to Color(0xFFDB2777),
    4 to Color(0xFF6D28D9),
    3 to Color(0xFF15803D),
    2 to Color(0xFF1D4ED8),
    1 to Color(0xFF0891B2),
)

/**
 * Student-friendly NCERT Books Library matching the user's reference interface:
 * 1) Library Home: 2-column colorful Class 12 → Class 1 grid + quick Downloads / Formulas / Doubt tiles.
 * 2) Inside a Class: Subject-grouped 2-column vertical textbook cover grid.
 * 3) Inside a Textbook: Chapter list with reading progress + Save Offline (purple) & Read (green) buttons.
 */
@Composable
fun LearnScreen(
    activeClassLevel: Int,
    language: CourseLanguage,
    onLanguageChange: (CourseLanguage) -> Unit,
    onOpenBoardClassSheet: () -> Unit,
    onAskDoubt: (String) -> Unit,
) {
    val context = LocalContext.current
    val isHi = language == CourseLanguage.HINDI

    // null = show colorful 2-column Class 12–1 grid home
    var openedClass by remember { mutableStateOf<Int?>(null) }
    var studyMode by remember { mutableStateOf(LibraryStudyMode.BOOKS) }
    var selectedSubjectFilter by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var bookmarkedOnly by remember { mutableStateOf(false) }

    // Sub-screen navigation inside Books tab
    var detailBook by remember { mutableStateOf<NcertBook?>(null) }
    var readerTarget by remember { mutableStateOf<Pair<Triple<NcertBook, Int, Int>, Int>?>(null) }
    var portalTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var openFormulaHub by remember { mutableStateOf(false) }
    var openDownloads by remember { mutableStateOf(false) }
    var viewingDownloaded by remember { mutableStateOf<DownloadedPdfBook?>(null) }

    var downloadedList by remember { mutableStateOf(OfflinePdfBookManager.listDownloadedBooks(context)) }
    var bookmarkTick by remember { mutableIntStateOf(0) }
    val bookmarkedIds = remember(bookmarkTick) { NcertBookmarkStore.bookmarkedBookIds(context) }

    fun refreshDownloads() {
        downloadedList = OfflinePdfBookManager.listDownloadedBooks(context)
    }

    val activePortal = portalTarget
    val activeDownloaded = viewingDownloaded
    val activeReader = readerTarget
    val activeDetail = detailBook

    when {
        activePortal != null -> {
            OfficialPortalViewerScreen(
                title = activePortal.first,
                url = activePortal.second,
                language = language,
                onBack = { portalTarget = null }
            )
        }

        activeDownloaded != null -> {
            BackHandler { viewingDownloaded = null }
            DownloadedPdfReaderScreen(
                title = activeDownloaded.title,
                file = activeDownloaded.file,
                language = language,
                onBack = { viewingDownloaded = null }
            )
        }

        activeReader != null -> {
            val (book, chNum, pageIdx) = activeReader.first
            val tabIdx = activeReader.second
            NcertBookReaderScreen(
                book = book,
                language = language,
                initialChapter = chNum,
                initialPage = pageIdx,
                initialReaderTab = tabIdx,
                onBack = {
                    refreshDownloads()
                    bookmarkTick++
                    readerTarget = null
                },
                onAskDoubt = onAskDoubt,
                onOpenOfficialPortal = { title, url ->
                    portalTarget = title to url
                }
            )
        }

        activeDetail != null -> {
            NcertBookDetailScreen(
                book = activeDetail,
                language = language,
                isBookSavedOffline = downloadedList.any { it.bookId == activeDetail.id && it.chapterNumber == 0 },
                studyMode = studyMode,
                onBack = {
                    bookmarkTick++
                    refreshDownloads()
                    detailBook = null
                },
                onOpenChapter = { chNum, pageIdx, readerTab ->
                    readerTarget = Triple(activeDetail, chNum, pageIdx) to readerTab
                },
                onOpenOfficialPortal = { title, url ->
                    portalTarget = title to url
                },
                onDownloadBookChanged = { refreshDownloads() },
                onBookmarksChanged = { bookmarkTick++ }
            )
        }

        openDownloads -> {
            BackHandler { openDownloads = false }
            DownloadedBooksShelfScreen(
                downloads = downloadedList,
                language = language,
                onBack = { openDownloads = false },
                onOpen = { viewingDownloaded = it },
                onDelete = { item ->
                    OfflinePdfBookManager.deleteDownloadedBook(context, item.fileName)
                    refreshDownloads()
                }
            )
        }

        openFormulaHub -> {
            BackHandler { openFormulaHub = false }
            FormulaHubScreen(
                language = language,
                onBack = { openFormulaHub = false },
                onAskDoubt = { prompt ->
                    openFormulaHub = false
                    onAskDoubt(prompt)
                }
            )
        }

        // Mode 2: Inside a selected Class OR Search OR Saved Books → 2-Column Textbook Cover Grid!
        openedClass != null || searchQuery.isNotBlank() || bookmarkedOnly -> {
            val cls = openedClass
            BackHandler {
                when {
                    bookmarkedOnly -> bookmarkedOnly = false
                    searchQuery.isNotBlank() -> searchQuery = ""
                    else -> {
                        openedClass = null
                        selectedSubjectFilter = null
                        studyMode = LibraryStudyMode.BOOKS
                    }
                }
            }

            val availableSubjects = remember(cls, language) {
                if (cls == null) NcertBookCatalog.subjectsAcrossAll(language)
                else NcertBookCatalog.subjectsFor(cls, language)
            }
            val effectiveSubject = if (selectedSubjectFilter != null && availableSubjects.any { it.first == selectedSubjectFilter }) {
                selectedSubjectFilter
            } else {
                null
            }
            val filteredBooks = remember(cls, language, effectiveSubject, searchQuery, bookmarkedOnly, bookmarkedIds) {
                NcertBookCatalog.searchBooks(
                    classLevel = cls,
                    language = language,
                    subjectFilter = effectiveSubject,
                    query = searchQuery,
                    bookmarkedOnly = bookmarkedOnly,
                    bookmarkedIds = bookmarkedIds
                )
            }
            val groupedBySubject = remember(filteredBooks) {
                filteredBooks.groupBy { it.subject }
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // Header bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                bookmarkedOnly = false
                                searchQuery = ""
                                openedClass = null
                                selectedSubjectFilter = null
                                studyMode = LibraryStudyMode.BOOKS
                            },
                            modifier = Modifier.testTag("class_books_back")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = if (isHi) "वापस" else "Back")
                        }
                        Text(
                            text = when {
                                bookmarkedOnly -> if (isHi) "बुकमार्क पुस्तकें" else "Saved Textbooks"
                                cls != null && studyMode == LibraryStudyMode.SOLUTIONS ->
                                    if (isHi) "कक्षा $cls • NCERT समाधान" else "Class $cls • Solutions"
                                cls != null && studyMode == LibraryStudyMode.NOTES ->
                                    if (isHi) "कक्षा $cls • रिवीज़न नोट्स" else "Class $cls • Revision Notes"
                                cls != null && studyMode == LibraryStudyMode.IMPORTANT_QS ->
                                    if (isHi) "कक्षा $cls • महत्वपूर्ण प्रश्न" else "Class $cls • Important Qs"
                                cls != null -> if (isHi) "कक्षा $cls की किताबें" else "Class $cls Books"
                                else -> if (isHi) "खोज परिणाम" else "Search Results"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        LanguageTogglePill(
                            language = language,
                            onLanguageChange = {
                                onLanguageChange(it)
                                selectedSubjectFilter = null
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(if (isHi) "किताब या अध्याय खोजें…" else "Search books or chapters…")
                            },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("class_books_search")
                        )
                    }

                    // Dynamic Subject Filter Chips (ONLY subjects available for this class & language)
                    if (availableSubjects.isNotEmpty()) {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = effectiveSubject == null,
                                        onClick = { selectedSubjectFilter = null },
                                        label = { Text(if (isHi) "सभी विषय" else "All Subjects", maxLines = 1) }
                                    )
                                }
                                items(availableSubjects, key = { "sub_${it.first}" }) { (en, hi) ->
                                    FilterChip(
                                        selected = effectiveSubject == en,
                                        onClick = {
                                            selectedSubjectFilter = if (effectiveSubject == en) null else en
                                        },
                                        label = { Text(if (isHi) hi else en, maxLines = 1) }
                                    )
                                }
                            }
                        }
                    }

                    if (filteredBooks.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                                    Text(
                                        text = if (isHi) "कोई पुस्तक नहीं मिली" else "No matching textbooks found",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                        groupedBySubject.forEach { (subjectKey, booksInSubject) ->
                            val first = booksInSubject.first()
                            val subjectTitle = first.displaySubject(language)
                            val subjectAccent = parseHexColor(first.accentHex)

                            item(key = "subhdr_$subjectKey") {
                                Text(
                                    text = "$subjectTitle (${booksInSubject.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = subjectAccent,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }

                            // 2-Column Textbook Cover Grid rows!
                            val rows = booksInSubject.chunked(2)
                            items(rows.size, key = { "row_${subjectKey}_$it" }) { rowIdx ->
                                val pair = rows[rowIdx]
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    pair.forEach { book ->
                                        TextbookCoverGridCard(
                                            book = book,
                                            language = language,
                                            showClassTag = cls == null,
                                            isBookmarked = book.id in bookmarkedIds,
                                            onOpen = { detailBook = book },
                                            onToggleBookmark = {
                                                val nowSaved = NcertBookmarkStore.toggleBookBookmark(
                                                    context = context,
                                                    bookId = book.id,
                                                    bookTitle = book.displayTitle(language),
                                                    classLevel = book.classLevel,
                                                    languageCode = language.code
                                                )
                                                bookmarkTick++
                                                Toast.makeText(
                                                    context,
                                                    if (nowSaved) {
                                                        if (isHi) "बुकमार्क किया गया" else "Saved to bookmarks"
                                                    } else {
                                                        if (isHi) "बुकमार्क हटाया गया" else "Removed from bookmarks"
                                                    },
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(14.dp)) }
                }
            }
        }

        // Mode 1: Library Home — Reference-Style Colorful Class 12 → Class 1 Grid!
        else -> {
            val classesDesc = remember { (12 downTo 1).toList() }
            val classRows = remember { classesDesc.chunked(2) }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header: "NCERT Books" + Hindi/English Toggle
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHi) "NCERT पुस्तकें" else "NCERT Books",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isHi) "कक्षा 1 से 12 • सभी विषय व अध्याय ऑफ़लाइन पढ़ें"
                                else "Classes 1–12 • Read all chapters offline",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        LanguageTogglePill(
                            language = language,
                            onLanguageChange = {
                                onLanguageChange(it)
                                selectedSubjectFilter = null
                            }
                        )
                    }
                }

                // Search bar (jumps straight to matching textbook cover grid!)
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(if (isHi) "किताब या अध्याय का नाम खोजें…" else "Search by book or chapter name…")
                        },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("ncert_library_search")
                    )
                }

                // NCERT Hindi Books & Solutions Style 2-Column Study Hub Tiles
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LibraryQuickTile(
                                icon = Icons.Rounded.MenuBook,
                                title = if (isHi) "NCERT किताबें" else "NCERT Books",
                                accent = Color(0xFF1D4ED8),
                                tag = "hub_tile_books",
                                onClick = {
                                    studyMode = LibraryStudyMode.BOOKS
                                    openedClass = activeClassLevel.coerceIn(1, 12)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            LibraryQuickTile(
                                icon = Icons.Outlined.Lightbulb,
                                title = if (isHi) "NCERT समाधान" else "Solutions",
                                accent = Color(0xFF16A34A),
                                tag = "hub_tile_solutions",
                                onClick = {
                                    studyMode = LibraryStudyMode.SOLUTIONS
                                    openedClass = activeClassLevel.coerceIn(1, 12)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LibraryQuickTile(
                                icon = Icons.Outlined.Description,
                                title = if (isHi) "रिवीज़न नोट्स" else "Revision Notes",
                                accent = Color(0xFF7C3AED),
                                tag = "hub_tile_notes",
                                onClick = {
                                    studyMode = LibraryStudyMode.NOTES
                                    openedClass = activeClassLevel.coerceIn(1, 12)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            LibraryQuickTile(
                                icon = Icons.Outlined.StarOutline,
                                title = if (isHi) "महत्वपूर्ण प्रश्न" else "Important Qs",
                                accent = SaffronAmber,
                                tag = "hub_tile_important_qs",
                                onClick = {
                                    studyMode = LibraryStudyMode.IMPORTANT_QS
                                    openedClass = activeClassLevel.coerceIn(1, 12)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LibraryQuickTile(
                                icon = Icons.Outlined.FolderOpen,
                                title = if (isHi) "डाउनलोड (${downloadedList.size})" else "Downloads (${downloadedList.size})",
                                accent = SuccessEmerald,
                                tag = "open_downloaded_pdfs_card",
                                onClick = {
                                    refreshDownloads()
                                    openDownloads = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                            LibraryQuickTile(
                                icon = Icons.Rounded.Bookmark,
                                title = if (isHi) "बुकमार्क (${bookmarkedIds.size})" else "Saved (${bookmarkedIds.size})",
                                accent = Color(0xFFDB2777),
                                tag = "open_bookmarked_books_card",
                                onClick = { bookmarkedOnly = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = RoyalNavy,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { openFormulaHub = true }
                                .testTag("open_formula_hub_card")
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Brush.horizontalGradient(listOf(RoyalNavy, Color(0xFF1A4B78))))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Functions, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(22.dp))
                                    Text(
                                        text = if (isHi) "सूत्र पुस्तिका" else "Formula Hub",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ScholarTeal,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onAskDoubt("") }
                                .testTag("open_doubt_scanner_card")
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Brush.horizontalGradient(listOf(ScholarTeal, Color(0xFF0E7490))))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                    Text(
                                        text = if (isHi) "डाउट स्कैन" else "Scan Doubt",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Section Title: Class 1 to 12 Books (matching reference screenshot!)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHi) "कक्षा 1 से 12 की किताबें" else "Classes 1 to 12 Textbooks",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = if (isHi) "आपकी: कक्षा $activeClassLevel" else "Active: Class $activeClassLevel",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Vibrant 2-Column Class Tile Grid (12 → 1)
                items(classRows.size, key = { "clsrow_$it" }) { rowIdx ->
                    val pair = classRows[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { cls ->
                            val badgeColor = ClassBadgeColors[cls] ?: RoyalNavy
                            val bookCount = remember(cls, language) {
                                NcertBookCatalog.booksFor(cls, language).size
                            }
                            val isActive = cls == activeClassLevel
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isActive) 1.8.dp else 1.dp,
                                    color = if (isActive) badgeColor else MaterialTheme.colorScheme.outlineVariant
                                ),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        selectedSubjectFilter = null
                                        openedClass = cls
                                    }
                                    .testTag("class_grid_card_$cls")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 18.dp, horizontal = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(badgeColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$cls",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Text(
                                        text = if (isHi) "कक्षा $cls की किताबें" else "Class $cls Books",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isHi) "$bookCount पुस्तकें" else "$bookCount textbooks",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Official NCERT Government Sources Footer
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Outlined.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (isHi) "आधिकारिक NCERT स्रोत" else "Official NCERT Sources",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OfficialPortal.entries.forEach { portal ->
                                    OutlinedButton(
                                        onClick = {
                                            portalTarget = (if (isHi) portal.labelHi else portal.label) to portal.url
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("official_portal_${portal.name.lowercase()}")
                                    ) {
                                        Text(
                                            text = if (isHi) portal.labelHi else portal.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun LibraryQuickTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TextbookCoverGridCard(
    book: NcertBook,
    language: CourseLanguage,
    showClassTag: Boolean,
    isBookmarked: Boolean,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isHi = language == CourseLanguage.HINDI
    val accent = parseHexColor(book.accentHex)
    val chCount = remember(book.id) { NcertChapterContent.chapterCountFor(book) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpen)
            .testTag("ncert_book_${book.id}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Vertical Printed Textbook Cover
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.76f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent)
            ) {
                Image(
                    painter = painterResource(NcertChapterContent.diagramForSubject(book.subject)),
                    contentDescription = book.displayTitle(language),
                    contentScale = ContentScale.Crop,
                    alpha = 0.28f,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(accent.copy(alpha = 0.45f), accent.copy(alpha = 0.94f))
                            )
                        )
                )
                // Book Spine shadow
                Box(
                    modifier = Modifier
                        .width(8.dp)
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.26f))
                        .align(Alignment.CenterStart)
                )
                // Bookmark button top-right (48dp touch target!)
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.align(Alignment.TopEnd).testTag("bookmark_book_${book.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isHi) "बुकमार्क" else "Bookmark",
                        tint = if (isBookmarked) SaffronGold else Color.White.copy(alpha = 0.9f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 14.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "NCERT • ${book.classLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = subjectIconFor(book.subject),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = book.displaySubject(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.92f),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (book.bookCode.isNotBlank()) book.bookCode.uppercase() else "STUDY",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.SemiBold
                        )
                        if (book.availability == BookAvailability.DIRECT_PDF) {
                            Icon(
                                Icons.Outlined.Verified,
                                contentDescription = "Verified NCERT code",
                                tint = Color(0xFFBBF7D0),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Book Name & Chapter Count underneath cover
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (showClassTag) {
                    Text(
                        text = if (isHi) "कक्षा ${book.classLevel}" else "Class ${book.classLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = book.displayTitle(language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isHi) "$chCount अध्याय • ऑफ़लाइन" else "$chCount ch • Offline",
                    style = MaterialTheme.typography.labelSmall,
                    color = SuccessEmerald,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun DownloadedBooksShelfScreen(
    downloads: List<DownloadedPdfBook>,
    language: CourseLanguage,
    onBack: () -> Unit,
    onOpen: (DownloadedPdfBook) -> Unit,
    onDelete: (DownloadedPdfBook) -> Unit,
) {
    val isHi = language == CourseLanguage.HINDI
    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("downloads_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = if (isHi) "वापस" else "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHi) "डाउनलोड की गई किताबें (PDF)" else "Downloaded Books (PDF)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isHi) "इसी ऐप के अंदर सुरक्षित • बिना इंटरनेट पढ़ें"
                        else "Saved privately inside EduSphere • 100% offline",
                        style = MaterialTheme.typography.labelSmall,
                        color = SuccessEmerald
                    )
                }
            }
        }

        if (downloads.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                    Text(
                        text = if (isHi) "अभी कोई PDF डाउनलोड नहीं की गई है" else "No downloaded PDF books yet",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isHi) "किसी भी अध्याय के 'ऑफ़लाइन पढ़ें' बटन को दबाएँ — वह यहीं सेव होकर बिना इंटरनेट खुलेगा।"
                        else "Tap Save Offline on any chapter to store its PDF right here for 100% offline reading.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(downloads, key = { it.fileName }) { item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpen(item) }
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
                                    .background(MaterialTheme.colorScheme.errorContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        append(if (item.isOfficialNcert) "Official NCERT" else "Companion Study PDF")
                                        append(" • ${item.pageCount}p • ${OfflinePdfBookManager.formatSize(item.sizeBytes)}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDelete(item) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete PDF", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}
