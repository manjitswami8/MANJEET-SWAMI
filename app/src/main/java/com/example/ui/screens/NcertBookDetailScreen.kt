package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.DownloadDone
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.CourseLanguage
import com.example.data.BookAvailability
import com.example.data.LinkCheckStatus
import com.example.data.NcertBook
import com.example.data.NcertBookCatalog
import com.example.data.NcertBookmark
import com.example.data.NcertBookmarkStore
import com.example.data.NcertChapterContent
import com.example.data.OfficialPortal
import com.example.data.OfflinePdfBookManager
import com.example.ui.components.parseHexColor
import com.example.ui.components.subjectIconFor
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.ScholarTeal
import com.example.ui.theme.SuccessEmerald
import kotlinx.coroutines.launch

enum class LibraryStudyMode(val readerTab: Int) {
    BOOKS(0),
    SOLUTIONS(1),
    NOTES(2),
    IMPORTANT_QS(2),
}

private val OfflineSavePurple = Color(0xFF6D28D9)
private val ReadOnlineGreen = Color(0xFF15803D)

/**
 * Student-friendly Textbook Detail & Chapter List screen matching the reference design:
 * - Textbook cover, official name, edition & reading progress bar.
 * - Every chapter card displays a clean progress bar + TWO clear pill buttons:
 *   Left (Purple): Offline Save / Saved inside EduSphere
 *   Right (Green): Read immediately inside EduSphere's white-paper PDF reader
 * - Official NCERT/ePathshala/DIKSHA sources kept as compact secondary references.
 */
@Composable
fun NcertBookDetailScreen(
    book: NcertBook,
    language: CourseLanguage,
    isBookSavedOffline: Boolean,
    studyMode: LibraryStudyMode = LibraryStudyMode.BOOKS,
    onBack: () -> Unit,
    onOpenChapter: (chapterNumber: Int, initialPage: Int, readerTab: Int) -> Unit,
    onOpenOfficialPortal: (title: String, url: String) -> Unit,
    onDownloadBookChanged: () -> Unit,
    onBookmarksChanged: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isHi = language == CourseLanguage.HINDI
    val accent = remember(book.accentHex) { parseHexColor(book.accentHex) }

    val allChapters = remember(book.id) { NcertChapterContent.chaptersFor(book) }
    var chapterQuery by remember(book.id) { mutableStateOf("") }
    var isBookmarked by remember(book.id) { mutableStateOf(NcertBookmarkStore.isBookmarked(context, book.id, 0)) }
    var readTick by remember(book.id) { mutableIntStateOf(0) }
    var downloadTick by remember(book.id) { mutableIntStateOf(0) }
    var busyChapter by remember(book.id) { mutableStateOf<Int?>(null) }
    var isDownloadingFull by remember { mutableStateOf(false) }
    var savedFullBook by remember(book.id, isBookSavedOffline) { mutableStateOf(isBookSavedOffline) }

    val readChapters = remember(book.id, readTick) {
        NcertBookmarkStore.getReadChapters(context, book.id)
    }
    val chapterBookmarks = remember(book.id, readTick) {
        NcertBookmarkStore.listAll(context)
            .filter { it.bookId == book.id && it.chapterNumber > 0 }
            .associateBy { it.chapterNumber }
    }
    var linkStatus by remember(book.id) { mutableStateOf(LinkCheckStatus.UNKNOWN) }

    // Check official link silently in background for optional badge only
    LaunchedEffect(book.id) {
        linkStatus = if (book.availability == BookAvailability.CURRENTLY_UNAVAILABLE) {
            LinkCheckStatus.UNAVAILABLE
        } else {
            val ok = NcertBookCatalog.checkOfficialLinkReachable(book.officialBookLink())
            if (ok) LinkCheckStatus.VERIFIED_LIVE else LinkCheckStatus.UNAVAILABLE
        }
    }

    val filteredChapters = remember(allChapters, chapterQuery, language) {
        val q = chapterQuery.trim().lowercase()
        if (q.isBlank()) allChapters
        else allChapters.filter { ch ->
            ch.titleEn.lowercase().contains(q) ||
                ch.titleHi.lowercase().contains(q) ||
                "chapter ${ch.number}".contains(q) ||
                "अध्याय ${ch.number}".contains(q) ||
                ch.number.toString() == q
        }
    }

    val progressFraction = if (allChapters.isEmpty()) 0f
    else (readChapters.size.toFloat() / allChapters.size.toFloat()).coerceIn(0f, 1f)

    BackHandler { onBack() }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top App Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("book_detail_back")) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (isHi) "वापस" else "Back"
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHi) "कक्षा ${book.classLevel} • ${book.displaySubject(language)}"
                        else "Class ${book.classLevel} • ${book.displaySubject(language)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = book.displayTitle(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = {
                        isBookmarked = NcertBookmarkStore.toggleBookBookmark(
                            context = context,
                            bookId = book.id,
                            bookTitle = book.displayTitle(language),
                            classLevel = book.classLevel,
                            languageCode = language.code
                        )
                        onBookmarksChanged()
                        Toast.makeText(
                            context,
                            if (isBookmarked) {
                                if (isHi) "पुस्तक बुकमार्क की गई" else "Bookmarked textbook"
                            } else {
                                if (isHi) "बुकमार्क हटाया गया" else "Bookmark removed"
                            },
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.testTag("book_detail_bookmark")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isHi) "बुकमार्क" else "Bookmark textbook",
                        tint = if (isBookmarked) SaffronAmber else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Compact Book Header + Cover + Progress Bar
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(78.dp)
                                    .height(106.dp)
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
                                                listOf(accent.copy(alpha = 0.55f), accent.copy(alpha = 0.94f))
                                            )
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .width(6.dp)
                                        .height(106.dp)
                                        .background(Color.Black.copy(alpha = 0.28f))
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(start = 8.dp, end = 5.dp, top = 8.dp, bottom = 8.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "NCERT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.88f),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = subjectIconFor(book.subject),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Text(
                                        text = if (book.bookCode.isNotBlank()) book.bookCode.uppercase() else "C${book.classLevel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = book.displayTitle(language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = book.displayEdition(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LinkStatusBadge(
                                    availability = book.availability,
                                    status = linkStatus,
                                    language = language
                                )
                            }
                        }

                        // Overall Reading Progress Bar
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isHi) "अध्ययन प्रगति (${readChapters.size}/${allChapters.size} अध्याय)"
                                    else "Reading Progress (${readChapters.size}/${allChapters.size} chapters)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${(progressFraction * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ReadOnlineGreen
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progressFraction },
                                color = ReadOnlineGreen,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                            )
                        }

                        // Save Complete Book Offline Button
                        Button(
                            enabled = !isDownloadingFull && allChapters.isNotEmpty(),
                            onClick = {
                                scope.launch {
                                    isDownloadingFull = true
                                    try {
                                        if (book.isDirectPdf) {
                                            OfflinePdfBookManager.tryDownloadOfficialChapterPdf(context, book, 1)
                                        }
                                        val saved = OfflinePdfBookManager.downloadFullBookPdf(context, book, language)
                                        savedFullBook = true
                                        downloadTick++
                                        onDownloadBookChanged()
                                        Toast.makeText(
                                            context,
                                            if (isHi) "पूरी किताब ऑफ़लाइन सेव (${saved.pageCount} पेज)"
                                            else "Full book saved offline (${saved.pageCount} pages)",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } catch (_: Exception) {
                                        Toast.makeText(
                                            context,
                                            if (isHi) "PDF सेव नहीं हो सका।" else "Could not save offline PDF.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } finally {
                                        isDownloadingFull = false
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (savedFullBook) ReadOnlineGreen else OfflineSavePurple,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("detail_save_full_book_btn")
                        ) {
                            when {
                                isDownloadingFull -> CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                savedFullBook -> Icon(Icons.Outlined.DownloadDone, contentDescription = null, modifier = Modifier.size(18.dp))
                                else -> Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (savedFullBook) {
                                    if (isHi) "पूरी किताब ऑफ़लाइन सेव है" else "Full Book Saved Offline"
                                } else {
                                    if (isHi) "पूरी किताब ऑफ़लाइन डाउनलोड करें" else "Download Complete Book Offline"
                                },
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Chapter Search + Section Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isHi) "अध्याय की सूची (${allChapters.size})"
                        else "Chapters (${allChapters.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (allChapters.size > 3) {
                        OutlinedTextField(
                            value = chapterQuery,
                            onValueChange = { chapterQuery = it },
                            placeholder = {
                                Text(if (isHi) "अध्याय खोजें…" else "Search chapters…")
                            },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            trailingIcon = {
                                if (chapterQuery.isNotEmpty()) {
                                    IconButton(onClick = { chapterQuery = "" }) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("detail_chapter_search")
                        )
                    }
                }
            }

            // Chapter Cards with Reference-Style Dual Pill Buttons: Offline Save (Purple) | Read (Green)
            items(filteredChapters, key = { it.number }) { ch ->
                val savedBm: NcertBookmark? = chapterBookmarks[ch.number]
                val isRead = ch.number in readChapters
                val isChSaved = remember(book.id, ch.number, language, downloadTick, savedFullBook) {
                    savedFullBook || OfflinePdfBookManager.getDownloadedChapterFile(context, book.id, ch.number, language) != null
                }
                val isChBusy = busyChapter == ch.number

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().testTag("detail_chapter_${ch.number}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isHi) "अध्याय ${ch.number} : ${ch.title(language)}"
                                else "Ch ${ch.number} : ${ch.title(language)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isRead) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = if (isHi) "पढ़ा गया" else "Read",
                                    tint = ReadOnlineGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Thin Chapter Status Bar (matches reference screenshot!)
                        LinearProgressIndicator(
                            progress = { if (isRead) 1f else if (isChSaved) 0.35f else 0.04f },
                            color = if (isRead) ReadOnlineGreen else OfflineSavePurple,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                        )

                        if (savedBm != null) {
                            Text(
                                text = if (isHi) "बुकमार्क पेज: ${savedBm.pageIndex + 1}"
                                else "Saved bookmark: Page ${savedBm.pageIndex + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SaffronAmber,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Dual Pill Buttons: Offline Download (Purple) | Read Now (Green)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                enabled = !isChBusy,
                                onClick = {
                                    scope.launch {
                                        busyChapter = ch.number
                                        try {
                                            if (book.isDirectPdf) {
                                                OfflinePdfBookManager.tryDownloadOfficialChapterPdf(context, book, ch.number)
                                            }
                                            OfflinePdfBookManager.ensureChapterTextbookPdf(
                                                context = context,
                                                book = book,
                                                chapter = ch,
                                                allChapters = allChapters,
                                                lang = language
                                            )
                                            downloadTick++
                                            onDownloadBookChanged()
                                            Toast.makeText(
                                                context,
                                                if (isHi) "अध्याय ${ch.number} ऑफ़लाइन सेव हो गया"
                                                else "Chapter ${ch.number} saved offline",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } catch (_: Exception) {
                                            Toast.makeText(
                                                context,
                                                if (isHi) "सेव नहीं हो सका।" else "Could not save offline.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } finally {
                                            busyChapter = null
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isChSaved) Color(0xFF4C1D95) else OfflineSavePurple,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(24.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("ch_save_offline_${ch.number}")
                            ) {
                                when {
                                    isChBusy -> CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    isChSaved -> Icon(Icons.Outlined.DownloadDone, contentDescription = null, modifier = Modifier.size(16.dp))
                                    else -> Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (isChSaved) {
                                        if (isHi) "ऑफ़लाइन सेव है" else "Saved Offline"
                                    } else {
                                        if (isHi) "ऑफ़लाइन पढ़ें" else "Save Offline"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Button(
                                onClick = {
                                    NcertBookmarkStore.markChapterRead(context, book.id, ch.number)
                                    readTick++
                                    onOpenChapter(ch.number, savedBm?.pageIndex ?: 0, studyMode.readerTab)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ReadOnlineGreen,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(24.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("ch_read_now_${ch.number}")
                            ) {
                                Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = when (studyMode) {
                                        LibraryStudyMode.SOLUTIONS -> if (isHi) "समाधान" else "Solutions"
                                        LibraryStudyMode.NOTES -> if (isHi) "नोट्स" else "Notes"
                                        LibraryStudyMode.IMPORTANT_QS -> if (isHi) "प्रश्न" else "Imp Qs"
                                        LibraryStudyMode.BOOKS -> if (isHi) "पढ़ें" else "Read"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Compact Optional Official Source Footer (never blocks reading!)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isHi) "वैकल्पिक आधिकारिक NCERT स्रोत" else "Optional Official NCERT Sources",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isHi) {
                                "ऊपर दिए गए सभी अध्याय सीधे इसी ऐप में बिना इंटरनेट खुलते हैं। अतिरिक्त संदर्भ के लिए सरकारी पोर्टल खोल सकते हैं:"
                            } else {
                                "Every chapter above opens offline inside EduSphere. For original government publications, tap a portal below:"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OfficialPortal.entries.forEach { portal ->
                                OutlinedButton(
                                    onClick = {
                                        onOpenOfficialPortal(
                                            if (isHi) portal.labelHi else portal.label,
                                            portal.url
                                        )
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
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

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun LinkStatusBadge(
    availability: BookAvailability,
    status: LinkCheckStatus,
    language: CourseLanguage,
) {
    val isHi = language == CourseLanguage.HINDI
    val (label, tint, icon) = when {
        availability == BookAvailability.DIRECT_PDF && status == LinkCheckStatus.VERIFIED_LIVE -> Triple(
            if (isHi) "आधिकारिक PDF सत्यापित" else "Official PDF Verified",
            SuccessEmerald,
            Icons.Outlined.Verified
        )
        availability == BookAvailability.DIRECT_PDF -> Triple(
            if (isHi) "ऑफ़लाइन + NCERT कोड" else "Offline + NCERT Code",
            SuccessEmerald,
            Icons.Outlined.Verified
        )
        availability == BookAvailability.CURRENTLY_UNAVAILABLE -> Triple(
            if (isHi) "ऑफ़लाइन अध्ययन गाइड" else "Offline Study Guide",
            ScholarTeal,
            Icons.Outlined.MenuBook
        )
        else -> Triple(
            if (isHi) "ऑफ़लाइन अध्ययन पुस्तक" else "Offline Study Book",
            ScholarTeal,
            Icons.Outlined.MenuBook
        )
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = tint.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tint,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
