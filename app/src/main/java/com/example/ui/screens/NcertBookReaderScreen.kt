package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.CourseLanguage
import com.example.data.FormulaBreakdown
import com.example.data.NcertBook
import com.example.data.NcertBookmarkStore
import com.example.data.NcertChapterContent
import com.example.data.NcertChapterGuide
import com.example.data.OfflinePdfBookManager
import com.example.ui.components.parseHexColor
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.ScholarTeal
import com.example.ui.theme.SuccessEmerald
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 100% In-App Offline Printed-Style NCERT PDF Book Reader.
 * - Default tab ("Book PDF"): Instantly renders a genuine multi-page printed textbook PDF
 *   with HorizontalPager page-flipping, pinch zoom, embedded diagrams, formulas & exercises.
 * - ZERO connection errors! Works completely offline.
 * - "Official PDF" tab: Optionally fetches & caches the official ncert.nic.in chapter PDF
 *   strictly inside the app, with 1-tap fallback to the offline textbook PDF.
 * - "Formulas" tab: Interactive formula cards with symbol meanings & Ask Doubt button.
 */
@Composable
fun NcertBookReaderScreen(
    book: NcertBook,
    language: CourseLanguage,
    initialChapter: Int = 1,
    initialPage: Int = 0,
    initialReaderTab: Int = 0,
    onBack: () -> Unit,
    onAskDoubt: (String) -> Unit = {},
    onOpenOfficialPortal: ((title: String, url: String) -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isHi = language == CourseLanguage.HINDI
    val chapters = remember(book.id) { NcertChapterContent.chaptersFor(book) }
    val accent = remember(book.accentHex) { parseHexColor(book.accentHex) }

    // Honest unavailable guard if a book has no verified chapters
    if (chapters.isEmpty()) {
        BackHandler { onBack() }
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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ncert_reader_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = if (isHi) "वापस" else "Back")
                    }
                    Text(
                        text = book.displayTitle(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(46.dp))
                    Text(
                        text = if (isHi) "वर्तमान में अनुपलब्ध" else "Currently Unavailable",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isHi) {
                            "इस पुस्तक के प्रत्यक्ष अध्याय PDF अभी सत्यापित नहीं हैं। कृपया आधिकारिक NCERT पोर्टल पर देखें।"
                        } else {
                            "Direct chapter PDFs are currently unavailable for this edition. You can view it on the official NCERT portal."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    if (onOpenOfficialPortal != null) {
                        Button(
                            onClick = { onOpenOfficialPortal(book.displayTitle(language), book.portalUrl()) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Outlined.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isHi) "आधिकारिक पोर्टल खोलें" else "Open Official Portal")
                        }
                    }
                }
            }
        }
        return
    }

    var selectedChapter by remember(book.id) {
        mutableIntStateOf(initialChapter.coerceIn(1, chapters.size.coerceAtLeast(1)))
    }
    // 0 = Book PDF, 1 = Solutions, 2 = Notes & Imp Qs, 3 = Formulas, 4 = Official PDF (toolbar shortcut)
    var readerTab by remember(book.id, initialReaderTab) {
        mutableIntStateOf(initialReaderTab.coerceIn(0, 4))
    }
    var isDownloading by remember { mutableStateOf(false) }
    var isSaved by remember(book.id, selectedChapter, language) {
        mutableStateOf(OfflinePdfBookManager.isBookOrChapterSaved(context, book.id, selectedChapter, language))
    }

    val currentGuide = chapters.getOrNull(selectedChapter - 1) ?: chapters.first()
    val savedChapterBm = remember(book.id, selectedChapter) {
        NcertBookmarkStore.getChapterBookmark(context, book.id, selectedChapter)
    }
    val startPage = remember(book.id, selectedChapter, initialPage) {
        if (selectedChapter == initialChapter && initialPage > 0) initialPage
        else savedChapterBm?.pageIndex ?: 0
    }

    BackHandler {
        if (readerTab != 0) readerTab = 0 else onBack()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Textbook Toolbar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ncert_reader_back")) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isHi) "वापस" else "Back"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = book.displayTitle(language),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isHi) {
                                "कक्षा ${book.classLevel} • अध्याय $selectedChapter/${chapters.size} • ऑफ़लाइन PDF तैयार"
                            } else {
                                "Class ${book.classLevel} • Ch $selectedChapter/${chapters.size} • Offline PDF Ready"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessEmerald,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }

                    // Download PDF only where officially permitted & available
                    if (book.isDirectPdf && book.allowDirectDownload) {
                        IconButton(
                            enabled = !isDownloading,
                            onClick = {
                                scope.launch {
                                    isDownloading = true
                                    try {
                                        OfflinePdfBookManager.tryDownloadOfficialChapterPdf(context, book, selectedChapter)
                                        val savedBook = OfflinePdfBookManager.downloadFullBookPdf(context, book, language)
                                        isSaved = true
                                        Toast.makeText(
                                            context,
                                            if (isHi) {
                                                "PDF ऐप में सेव हो गया (${savedBook.pageCount} पेज, ${OfflinePdfBookManager.formatSize(savedBook.sizeBytes)})"
                                            } else {
                                                "Saved offline in app (${savedBook.pageCount} pages, ${OfflinePdfBookManager.formatSize(savedBook.sizeBytes)})"
                                            },
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } catch (_: Exception) {
                                        Toast.makeText(
                                            context,
                                            if (isHi) "PDF सेव नहीं हो सका।" else "Could not save PDF.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } finally {
                                        isDownloading = false
                                    }
                                }
                            },
                            modifier = Modifier.testTag("reader_download_pdf_btn")
                        ) {
                            when {
                                isDownloading -> CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                                isSaved -> Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = if (isHi) "ऑफ़लाइन सेव" else "Saved offline",
                                    tint = SuccessEmerald
                                )
                                else -> Icon(
                                    Icons.Outlined.Download,
                                    contentDescription = if (isHi) "PDF डाउनलोड करें" else "Download PDF",
                                    tint = accent
                                )
                            }
                        }
                    }

                    // Quick Doubt button
                    IconButton(
                        onClick = {
                            val prompt = if (isHi) {
                                "कक्षा ${book.classLevel} ${book.subjectHi}, अध्याय ${currentGuide.number} (${currentGuide.titleHi}) के सभी मुख्य सूत्र और उदाहरण सरल भाषा में समझाएँ।"
                            } else {
                                "Explain Class ${book.classLevel} ${book.subject}, Chapter ${currentGuide.number} (${currentGuide.titleEn}) simply with every key formula and a solved example."
                            }
                            onAskDoubt(prompt)
                        },
                        modifier = Modifier.testTag("reader_ask_doubt_btn")
                    ) {
                        Icon(
                            Icons.Outlined.AutoAwesome,
                            contentDescription = if (isHi) "डाउट पूछें" else "Ask Doubt",
                            tint = ScholarTeal
                        )
                    }
                }

                // Chapter Selector Strip
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(chapters, key = { it.number }) { ch ->
                        FilterChip(
                            selected = selectedChapter == ch.number,
                            onClick = { selectedChapter = ch.number },
                            label = {
                                Text(
                                    text = if (isHi) "अध्याय ${ch.number}" else "Ch ${ch.number}",
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("ncert_ch_${ch.number}")
                        )
                    }
                }

                // 4 Main Tabs matching NCERT Hindi Books & Solutions: Book PDF | Solutions | Notes | Formulas
                val tabLabels = if (isHi) {
                    listOf("किताब PDF", "समाधान", "नोट्स", "सूत्र")
                } else {
                    listOf("Book PDF", "Solutions", "Notes", "Formulas")
                }
                val activeTabIdx = readerTab.coerceIn(0, 3)
                PrimaryTabRow(selectedTabIndex = activeTabIdx) {
                    tabLabels.forEachIndexed { idx, label ->
                        Tab(
                            selected = readerTab == idx,
                            onClick = { readerTab = idx },
                            text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("reader_tab_$idx")
                        )
                    }
                }
            }
        }

        // Body Content
        when (readerTab) {
            0 -> OfflineTextbookPdfTab(
                book = book,
                chapter = currentGuide,
                allChapters = chapters,
                initialPage = startPage,
                language = language,
                onAskDoubt = onAskDoubt,
                modifier = Modifier.weight(1f)
            )

            1 -> ChapterSolutionsView(
                book = book,
                guide = currentGuide,
                accent = accent,
                language = language,
                onAskDoubt = onAskDoubt,
                modifier = Modifier.weight(1f)
            )

            2 -> ChapterNotesAndQuestionsView(
                book = book,
                guide = currentGuide,
                accent = accent,
                language = language,
                onAskDoubt = onAskDoubt,
                modifier = Modifier.weight(1f)
            )

            4 -> OfficialNcertPdfTab(
                book = book,
                chapterNumber = selectedChapter,
                language = language,
                onFallbackToBookPdf = { readerTab = 0 },
                onOpenOfficialPortal = onOpenOfficialPortal,
                modifier = Modifier.weight(1f)
            )

            else -> ChapterFormulasVisualView(
                guide = currentGuide,
                accent = accent,
                language = language,
                onAskDoubt = onAskDoubt,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun OfflineTextbookPdfTab(
    book: NcertBook,
    chapter: NcertChapterGuide,
    allChapters: List<NcertChapterGuide>,
    initialPage: Int = 0,
    language: CourseLanguage,
    onAskDoubt: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isHi = language == CourseLanguage.HINDI
    var pdfFile by remember(book.id, chapter.number, language) { mutableStateOf<File?>(null) }
    var buildError by remember(book.id, chapter.number, language) { mutableStateOf<String?>(null) }

    LaunchedEffect(book.id, chapter.number, language) {
        pdfFile = null
        buildError = null
        try {
            val file = OfflinePdfBookManager.ensureChapterTextbookPdf(
                context = context,
                book = book,
                chapter = chapter,
                allChapters = allChapters,
                lang = language
            )
            pdfFile = file
        } catch (e: Exception) {
            buildError = if (isHi) {
                "किताब PDF तैयार करने में समस्या आई। कृपया पुनः प्रयास करें।"
            } else {
                "Could not prepare the offline PDF book. Please retry."
            }
        }
    }

    val readyFile = pdfFile
    when {
        readyFile != null -> LocalPdfBookPagerViewer(
            file = readyFile,
            language = language,
            initialPage = initialPage,
            bookmarkBook = book,
            bookmarkChapterNumber = chapter.number,
            bookmarkChapterTitle = chapter.title(language),
            modifier = modifier,
            onAskDoubt = {
                val prompt = if (isHi) {
                    "कक्षा ${book.classLevel} ${book.subjectHi}, अध्याय ${chapter.number} (${chapter.titleHi}) के महत्वपूर्ण प्रश्न और हर सूत्र समझाएँ।"
                } else {
                    "Explain Class ${book.classLevel} ${book.subject}, Chapter ${chapter.number} (${chapter.titleEn}) formulas and important questions."
                }
                onAskDoubt(prompt)
            }
        )

        buildError != null -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(40.dp))
                Text(buildError.orEmpty(), textAlign = TextAlign.Center)
            }
        }

        else -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator()
                Text(
                    text = if (isHi) "अध्याय ${chapter.number} की PDF किताब खुल रही है…" else "Opening Chapter ${chapter.number} PDF book…",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun OfficialNcertPdfTab(
    book: NcertBook,
    chapterNumber: Int,
    language: CourseLanguage,
    onFallbackToBookPdf: () -> Unit,
    onOpenOfficialPortal: ((title: String, url: String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isHi = language == CourseLanguage.HINDI
    var isLoading by remember(book.id, chapterNumber) { mutableStateOf(true) }
    var officialFile by remember(book.id, chapterNumber) { mutableStateOf<File?>(null) }
    var retryTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(book.id, chapterNumber, retryTick) {
        isLoading = true
        officialFile = null
        val file = OfflinePdfBookManager.tryDownloadOfficialChapterPdf(context, book, chapterNumber)
        officialFile = file
        isLoading = false
    }

    val loaded = officialFile
    when {
        isLoading -> Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                CircularProgressIndicator()
                Text(
                    text = if (isHi) "आधिकारिक NCERT PDF चेक किया जा रहा है…" else "Fetching official NCERT chapter PDF…",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                OutlinedButton(
                    onClick = onFallbackToBookPdf,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isHi) "ऑफ़लाइन किताब PDF खोलें" else "Open Offline Book PDF")
                }
            }
        }

        loaded != null -> LocalPdfBookPagerViewer(
            file = loaded,
            language = language,
            modifier = modifier
        )

        else -> Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Icon(
                    Icons.Outlined.CloudOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = if (isHi) "आधिकारिक सर्वर अभी उपलब्ध नहीं है" else "Official NCERT Server Unreachable",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isHi) {
                        "इस नेटवर्क पर ncert.nic.in का सीधा PDF अभी ब्लॉक/धीमा है। आप तुरंत हमारी ऑफ़लाइन किताब PDF (चित्र, सूत्र और उदाहरण सहित) पढ़ सकते हैं!"
                    } else {
                        "Direct access to ncert.nic.in isn't reachable on this network right now. Read our full offline textbook PDF (with diagrams, formulas & exercises) immediately!"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { retryTick++ },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isHi) "पुनः प्रयास" else "Retry")
                    }
                    Button(
                        onClick = onFallbackToBookPdf,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp).testTag("fallback_to_book_pdf_btn")
                    ) {
                        Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isHi) "किताब PDF खोलें" else "Open Book PDF")
                    }
                }
                if (onOpenOfficialPortal != null) {
                    OutlinedButton(
                        onClick = { onOpenOfficialPortal(book.displayTitle(language), book.portalUrl()) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isHi) "आधिकारिक NCERT पोर्टल खोलें" else "Open Official NCERT Portal")
                    }
                }
            }
        }
    }
}

/**
 * Full-screen swipeable offline PDF book viewer using native Android PdfRenderer + HorizontalPager.
 * Looks and feels like flipping through a real printed offline textbook.
 */
@Composable
fun LocalPdfBookPagerViewer(
    file: File,
    language: CourseLanguage,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    bookmarkBook: NcertBook? = null,
    bookmarkChapterNumber: Int = 0,
    bookmarkChapterTitle: String = "",
    onAskDoubt: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val isHi = language == CourseLanguage.HINDI
    val scope = rememberCoroutineScope()
    val pageCount = remember(file.absolutePath, file.lastModified()) {
        OfflinePdfBookManager.readPdfPageCount(file)
    }
    val safeStart = remember(file.absolutePath, initialPage, pageCount) {
        initialPage.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
    }
    val pagerState = rememberPagerState(initialPage = safeStart, pageCount = { pageCount.coerceAtLeast(1) })
    var zoomScale by remember(file.absolutePath) { mutableFloatStateOf(1f) }
    var nightMode by remember { mutableStateOf(false) }
    var savedBookmarkPage by remember(bookmarkBook?.id, bookmarkChapterNumber) {
        mutableStateOf(
            if (bookmarkBook != null && bookmarkChapterNumber > 0) {
                NcertBookmarkStore.getChapterBookmark(context, bookmarkBook.id, bookmarkChapterNumber)?.pageIndex
            } else {
                null
            }
        )
    }

    LaunchedEffect(pagerState.currentPage) {
        zoomScale = 1f
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Printed-book desk background with horizontal page-turn pager
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(if (nightMode) Color(0xFF0F172A) else MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = zoomScale <= 1.05f,
                modifier = Modifier.fillMaxSize().testTag("pdf_book_pager")
            ) { pageIndex ->
                PdfRenderedPage(
                    file = file,
                    pageIndex = pageIndex,
                    zoomScale = if (pagerState.currentPage == pageIndex) zoomScale else 1f,
                    nightMode = nightMode,
                    onZoomChange = { next -> zoomScale = next.coerceIn(1f, 3f) },
                    isHi = isHi
                )
            }
        }

        // Authentic bottom page-turn bar with Day/Night reading mode toggle
        Surface(
            tonalElevation = 4.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { nightMode = !nightMode },
                        modifier = Modifier.testTag("pdf_night_mode_btn")
                    ) {
                        Icon(
                            imageVector = if (nightMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = if (isHi) "दिन/रात मोड" else "Toggle day/night reading mode",
                            tint = if (nightMode) SaffronAmber else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { zoomScale = (zoomScale - 0.35f).coerceAtLeast(1f) },
                        modifier = Modifier.testTag("pdf_zoom_out")
                    ) {
                        Icon(Icons.Outlined.ZoomOut, contentDescription = "Zoom out")
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                if (pagerState.currentPage > 0) {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            }
                        },
                        enabled = pagerState.currentPage > 0,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("pdf_prev_page")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous page", modifier = Modifier.size(18.dp))
                    }

                    Text(
                        text = "${pagerState.currentPage + 1} / $pageCount",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                if (pagerState.currentPage < pageCount - 1) {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        enabled = pagerState.currentPage < pageCount - 1,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("pdf_next_page")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Next page", modifier = Modifier.size(18.dp))
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (bookmarkBook != null && bookmarkChapterNumber > 0) {
                        val isThisPageSaved = savedBookmarkPage == pagerState.currentPage
                        IconButton(
                            onClick = {
                                val nowSaved = NcertBookmarkStore.togglePageBookmark(
                                    context = context,
                                    bookId = bookmarkBook.id,
                                    bookTitle = bookmarkBook.displayTitle(language),
                                    classLevel = bookmarkBook.classLevel,
                                    languageCode = language.code,
                                    chapterNumber = bookmarkChapterNumber,
                                    chapterTitle = bookmarkChapterTitle,
                                    pageIndex = pagerState.currentPage
                                )
                                savedBookmarkPage = if (nowSaved) pagerState.currentPage else null
                                Toast.makeText(
                                    context,
                                    if (nowSaved) {
                                        if (isHi) "पेज ${pagerState.currentPage + 1} बुकमार्क हुआ"
                                        else "Bookmarked page ${pagerState.currentPage + 1}"
                                    } else {
                                        if (isHi) "पेज बुकमार्क हटाया गया"
                                        else "Page bookmark removed"
                                    },
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier.testTag("pdf_bookmark_page_btn")
                        ) {
                            Icon(
                                imageVector = if (isThisPageSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isHi) "पेज बुकमार्क करें" else "Bookmark page",
                                tint = if (isThisPageSaved) SaffronAmber else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = { zoomScale = (zoomScale + 0.35f).coerceAtMost(3f) },
                        modifier = Modifier.testTag("pdf_zoom_in")
                    ) {
                        Icon(Icons.Outlined.ZoomIn, contentDescription = "Zoom in")
                    }
                    if (onAskDoubt != null) {
                        IconButton(onClick = onAskDoubt, modifier = Modifier.testTag("pdf_bar_doubt_btn")) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = "Ask Doubt", tint = ScholarTeal)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfRenderedPage(
    file: File,
    pageIndex: Int,
    zoomScale: Float,
    nightMode: Boolean = false,
    onZoomChange: (Float) -> Unit,
    isHi: Boolean,
) {
    var pageBitmap by remember(file.absolutePath, file.lastModified(), pageIndex) {
        mutableStateOf<Bitmap?>(null)
    }

    LaunchedEffect(file.absolutePath, file.lastModified(), pageIndex) {
        val rendered = withContext(Dispatchers.IO) {
            try {
                ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        val idx = pageIndex.coerceIn(0, (renderer.pageCount - 1).coerceAtLeast(0))
                        renderer.openPage(idx).use { page ->
                            val targetW = 1200
                            val ratio = targetW.toFloat() / page.width.coerceAtLeast(1)
                            val targetH = (page.height * ratio).toInt().coerceIn(500, 2200)
                            val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                            bmp.eraseColor(AndroidColor.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            bmp
                        }
                    }
                }
            } catch (_: Exception) {
                null
            }
        }
        pageBitmap = rendered
    }

    val invertMatrix = remember {
        ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    -0.88f, 0f, 0f, 0f, 232f,
                    0f, -0.88f, 0f, 0f, 235f,
                    0f, 0f, -0.85f, 0f, 240f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(pageIndex) {
                detectTransformGestures { _, _, zoom, _ ->
                    if (zoom != 1f) {
                        onZoomChange(zoomScale * zoom)
                    }
                }
            }
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        val bmp = pageBitmap
        if (bmp != null) {
            Surface(
                color = if (nightMode) Color(0xFF1E293B) else Color.White,
                shadowElevation = 6.dp,
                border = BorderStroke(0.8.dp, if (nightMode) Color(0xFF334155) else Color(0xFFCBD5E1)),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = zoomScale
                        scaleY = zoomScale
                    }
            ) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = if (isHi) "किताब पृष्ठ ${pageIndex + 1}" else "Book page ${pageIndex + 1}",
                    contentScale = ContentScale.FillWidth,
                    colorFilter = if (nightMode) invertMatrix else null,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Box(
                modifier = Modifier.fillMaxWidth().height(420.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun ChapterFormulasVisualView(
    guide: NcertChapterGuide,
    accent: Color,
    language: CourseLanguage,
    onAskDoubt: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isHi = language == CourseLanguage.HINDI
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Image(
                    painter = painterResource(guide.diagramRes),
                    contentDescription = guide.diagramCaption(language),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                )
                Text(
                    text = guide.diagramCaption(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Outlined.Functions, contentDescription = null, tint = accent)
            Text(
                text = if (isHi) "अध्याय ${guide.number} के सभी सूत्र" else "Chapter ${guide.number} Formulas & Symbols",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        guide.formulas.forEach { formula ->
            FormulaExplanationCard(formula = formula, accent = accent, language = language)
        }

        Button(
            onClick = {
                val prompt = if (isHi) {
                    "अध्याय \"${guide.titleHi}\" के हर सूत्र को उदाहरण सहित आसान भाषा में समझाओ।"
                } else {
                    "Explain every formula in \"${guide.titleEn}\" with symbol meanings and one solved numerical each."
                }
                onAskDoubt(prompt)
            },
            colors = ButtonDefaults.buttonColors(containerColor = ScholarTeal),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (isHi) "हर सूत्र को AI से समझें" else "Explain Every Formula Step-by-Step")
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun FormulaExplanationCard(
    formula: FormulaBreakdown,
    accent: Color,
    language: CourseLanguage,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Functions, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                }
                Text(
                    text = formula.name(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = formula.expression,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMono,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
            Text(
                text = formula.variables(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DownloadedPdfReaderScreen(
    title: String,
    file: File,
    language: CourseLanguage,
    onBack: () -> Unit,
) {
    val isHi = language == CourseLanguage.HINDI
    BackHandler { onBack() }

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("downloaded_pdf_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = if (isHi) "वापस" else "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isHi) "ऑफ़लाइन डाउनलोड की गई किताब • ऐप के अंदर सेव"
                        else "Downloaded offline PDF • Saved inside EduSphere",
                        style = MaterialTheme.typography.labelSmall,
                        color = SuccessEmerald,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Icon(
                    Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = SuccessEmerald,
                    modifier = Modifier.padding(end = 12.dp).size(20.dp)
                )
            }
        }
        LocalPdfBookPagerViewer(
            file = file,
            language = language,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ChapterSolutionsView(
    book: NcertBook,
    guide: NcertChapterGuide,
    accent: Color,
    language: CourseLanguage,
    onAskDoubt: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isHi = language == CourseLanguage.HINDI
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = if (isHi) "अध्याय ${guide.number} • NCERT समाधान" else "Chapter ${guide.number} • Step-by-Step Solutions",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accent
        )

        // Worked Solved Example Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isHi) "हल किया गया मुख्य उदाहरण" else "Solved Textbook Example",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = guide.solvedProblem(language),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = guide.solvedSteps(language),
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = JetBrainsMono,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Exercise Questions with Instant Step-by-Step Solution Action
        Text(
            text = if (isHi) "अभ्यास प्रश्न और हल" else "Exercise Questions & Answers",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        guide.importantQs(language).forEachIndexed { idx, q ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isHi) "प्रश्न ${idx + 1}. $q" else "Q${idx + 1}. $q",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedButton(
                        onClick = {
                            val prompt = if (isHi) {
                                "कक्षा ${book.classLevel} ${book.subjectHi}, अध्याय ${guide.number} (${guide.titleHi}) से इस प्रश्न का पूरा चरण-दर-चरण हल लिखें:\n$q"
                            } else {
                                "Write a complete step-by-step NCERT solution for Class ${book.classLevel} ${book.subject}, Chapter ${guide.number} (${guide.titleEn}):\n$q"
                            }
                            onAskDoubt(prompt)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp), tint = ScholarTeal)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isHi) "पूरा हल देखें" else "View Full Solution")
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun ChapterNotesAndQuestionsView(
    book: NcertBook,
    guide: NcertChapterGuide,
    accent: Color,
    language: CourseLanguage,
    onAskDoubt: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isHi = language == CourseLanguage.HINDI
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = if (isHi) "अध्याय ${guide.number} • रिवीज़न नोट्स" else "Chapter ${guide.number} • Revision Notes",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accent
        )

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isHi) "अध्याय का सारांश" else "Quick Summary",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
                Text(text = guide.summary(language), style = MaterialTheme.typography.bodyMedium)
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isHi) "मुख्य बिंदु और परिभाषाएँ" else "Key Concepts & Points",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                guide.concepts(language).forEachIndexed { idx, pt ->
                    Text(
                        text = "${idx + 1}. $pt",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SuccessEmerald.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isHi) "याद रखने योग्य बातें" else "Exam Revision Checklist",
                    style = MaterialTheme.typography.labelLarge,
                    color = SuccessEmerald,
                    fontWeight = FontWeight.Bold
                )
                Text(text = guide.revision(language), style = MaterialTheme.typography.bodyMedium)
            }
        }

        Text(
            text = if (isHi) "महत्वपूर्ण परीक्षा प्रश्न" else "Important Exam Questions",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        guide.importantQs(language).forEachIndexed { idx, q ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isHi) "प्र ${idx + 1}. $q" else "Q${idx + 1}. $q",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        Button(
            onClick = {
                val prompt = if (isHi) {
                    "कक्षा ${book.classLevel} ${book.subjectHi}, अध्याय ${guide.number} (${guide.titleHi}) के संक्षिप्त रिवीज़न नोट्स और 5 महत्वपूर्ण बोर्ड प्रश्न उत्तर सहित दें।"
                } else {
                    "Provide crisp revision notes and 5 important exam questions with answers for Class ${book.classLevel} ${book.subject}, Chapter ${guide.number} (${guide.titleEn})."
                }
                onAskDoubt(prompt)
            },
            colors = ButtonDefaults.buttonColors(containerColor = ScholarTeal),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (isHi) "और महत्वपूर्ण प्रश्न व नोट्स पाएँ" else "Get More Notes & Important Qs")
        }
        Spacer(Modifier.height(10.dp))
    }
}
