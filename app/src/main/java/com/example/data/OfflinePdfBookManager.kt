package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.core.CourseLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class DownloadedPdfBook(
    val fileName: String,
    val title: String,
    val bookId: String,
    val chapterNumber: Int, // 0 = full book PDF
    val sizeBytes: Long,
    val pageCount: Int,
    val isOfficialNcert: Boolean,
    val timestampMs: Long,
    val file: File,
)

/**
 * Permanent, zero-permission in-app PDF textbook generator & offline download store.
 * Every PDF is stored strictly inside context.filesDir/downloaded_books/ so students
 * can download and read authentic printed-style textbook PDFs completely offline
 * without ever leaving EduSphere.
 */
object OfflinePdfBookManager {

    private const val DIR_NAME = "downloaded_books"
    private const val PAGE_WIDTH = 595 // Standard A4-like textbook proportion (pt)
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    private fun booksDir(context: Context): File =
        File(context.filesDir, DIR_NAME).apply { mkdirs() }

    private fun safeFile(context: Context, rawName: String): File? {
        val base = booksDir(context).canonicalFile
        val clean = rawName.replace(Regex("[^a-zA-Z0-9._\\-]"), "_")
        val target = File(base, clean).canonicalFile
        return if (target.path.startsWith(base.path + File.separator)) target else null
    }

    private fun chapterFileName(bookId: String, chapterNumber: Int, lang: CourseLanguage): String =
        "${bookId}_ch${chapterNumber}_${lang.code}.pdf"

    private fun fullBookFileName(bookId: String, lang: CourseLanguage): String =
        "${bookId}_full_${lang.code}.pdf"

    private fun officialFileName(bookId: String, chapterNumber: Int): String =
        "${bookId}_official_ch${chapterNumber}.pdf"

    fun getDownloadedChapterFile(
        context: Context,
        bookId: String,
        chapterNumber: Int,
        lang: CourseLanguage,
    ): File? {
        // Prefer official downloaded PDF if saved, else built-in textbook PDF for active language
        val official = safeFile(context, officialFileName(bookId, chapterNumber))
        if (official != null && official.exists() && official.length() > 1024L) return official
        val local = safeFile(context, chapterFileName(bookId, chapterNumber, lang))
        if (local != null && local.exists() && local.length() > 1024L) return local
        return null
    }

    fun isBookOrChapterSaved(
        context: Context,
        bookId: String,
        chapterNumber: Int,
        lang: CourseLanguage,
    ): Boolean {
        val full = safeFile(context, fullBookFileName(bookId, lang))
        if (full != null && full.exists() && full.length() > 1024L) return true
        return getDownloadedChapterFile(context, bookId, chapterNumber, lang) != null
    }

    /**
     * Generates a crisp, multi-page offline printed-style PDF textbook for a single chapter.
     * Runs safely on Dispatchers.IO with zero network dependency.
     */
    suspend fun ensureChapterTextbookPdf(
        context: Context,
        book: NcertBook,
        chapter: NcertChapterGuide,
        allChapters: List<NcertChapterGuide>,
        lang: CourseLanguage,
        forceRegenerate: Boolean = false,
    ): File = withContext(Dispatchers.IO) {
        val file = safeFile(context, chapterFileName(book.id, chapter.number, lang))
            ?: throw IllegalStateException("Invalid PDF path")
        if (!forceRegenerate && file.exists() && file.length() > 2048L) {
            return@withContext file
        }
        renderPdfDocument(
            context = context,
            targetFile = file,
            book = book,
            chaptersToPrint = listOf(chapter),
            tocChapters = allChapters,
            lang = lang,
            isFullBook = false
        )
        file
    }

    /**
     * Generates and permanently saves a complete multi-chapter offline textbook PDF inside the app.
     */
    suspend fun downloadFullBookPdf(
        context: Context,
        book: NcertBook,
        lang: CourseLanguage,
    ): DownloadedPdfBook = withContext(Dispatchers.IO) {
        val chapters = NcertChapterContent.chaptersFor(book)
        if (chapters.isEmpty()) {
            throw IllegalStateException("No study chapters available to save offline")
        }
        val file = safeFile(context, fullBookFileName(book.id, lang))
            ?: throw IllegalStateException("Invalid PDF path")
        // Print cover + up to 14 chapters covering core syllabus notes & formulas
        val subset = chapters.take(14)
        renderPdfDocument(
            context = context,
            targetFile = file,
            book = book,
            chaptersToPrint = subset,
            tocChapters = chapters,
            lang = lang,
            isFullBook = true
        )
        val pages = readPdfPageCount(file)
        DownloadedPdfBook(
            fileName = file.name,
            title = "${book.displayTitle(lang)} (Class ${book.classLevel})",
            bookId = book.id,
            chapterNumber = 0,
            sizeBytes = file.length(),
            pageCount = pages,
            isOfficialNcert = false,
            timestampMs = file.lastModified(),
            file = file
        )
    }

    /**
     * Attempts to download an official HTTPS ncert.nic.in chapter PDF directly inside the app's
     * private storage. Returns null gracefully if unreachable so callers never fail harshly.
     */
    suspend fun tryDownloadOfficialChapterPdf(
        context: Context,
        book: NcertBook,
        chapterNumber: Int,
    ): File? = withContext(Dispatchers.IO) {
        if (!book.isDirectPdf || chapterNumber <= 0) return@withContext null
        val target = safeFile(context, officialFileName(book.id, chapterNumber)) ?: return@withContext null
        if (target.exists() && target.length() > 2048L) return@withContext target

        var currentUrl = book.chapterPdfUrl(chapterNumber)
        var conn: HttpURLConnection? = null
        var redirects = 0
        try {
            while (true) {
                if (!NcertBookCatalog.isAllowedNcertUrl(currentUrl)) return@withContext null
                val nextConn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 18_000
                    instanceFollowRedirects = false
                    setRequestProperty("User-Agent", "Mozilla/5.0 EduSphere Android")
                }
                conn = nextConn
                val code = nextConn.responseCode
                if (code in 300..399) {
                    val location = nextConn.getHeaderField("Location")
                    nextConn.disconnect()
                    conn = null
                    if (location.isNullOrBlank() || redirects >= 5) return@withContext null
                    currentUrl = URL(URL(currentUrl), location).toString()
                    redirects++
                    continue
                }
                if (code !in 200..299) return@withContext null
                val tmp = safeFile(context, "${target.name}.tmp") ?: return@withContext null
                nextConn.inputStream.use { input ->
                    tmp.outputStream().use { output -> input.copyTo(output) }
                }
                val magic = tmp.inputStream().use { ins ->
                    val buf = ByteArray(4)
                    ins.read(buf)
                    String(buf)
                }
                if (!magic.startsWith("%PDF")) {
                    tmp.delete()
                    return@withContext null
                }
                if (target.exists()) target.delete()
                tmp.renameTo(target)
                return@withContext target
            }
        } catch (_: Exception) {
            return@withContext null
        } finally {
            conn?.disconnect()
        }
        null
    }

    fun listDownloadedBooks(context: Context): List<DownloadedPdfBook> {
        val dir = booksDir(context)
        return dir.listFiles { f -> f.isFile && f.extension.equals("pdf", ignoreCase = true) && f.length() > 1024L }
            .orEmpty()
            .sortedByDescending { it.lastModified() }
            .map { file ->
                val name = file.nameWithoutExtension
                val isOfficial = "_official_ch" in name
                val isFull = "_full_" in name
                val bookId = when {
                    isOfficial -> name.substringBefore("_official_ch")
                    isFull -> name.substringBefore("_full_")
                    "_ch" in name -> name.substringBefore("_ch")
                    else -> name
                }
                val chapterNumber = when {
                    isOfficial -> name.substringAfter("_official_ch").toIntOrNull() ?: 1
                    isFull -> 0
                    "_ch" in name -> name.substringAfter("_ch").substringBefore("_").toIntOrNull() ?: 1
                    else -> 0
                }
                val label = when {
                    isOfficial -> "${bookId.uppercase()} • Official Ch $chapterNumber"
                    isFull -> "${bookId.replace('_', ' ').uppercase()} • Complete Book"
                    chapterNumber > 0 -> "${bookId.replace('_', ' ').uppercase()} • Chapter $chapterNumber"
                    else -> file.nameWithoutExtension
                }
                DownloadedPdfBook(
                    fileName = file.name,
                    title = label,
                    bookId = bookId,
                    chapterNumber = chapterNumber,
                    sizeBytes = file.length(),
                    pageCount = readPdfPageCount(file),
                    isOfficialNcert = isOfficial,
                    timestampMs = file.lastModified(),
                    file = file
                )
            }
    }

    fun deleteDownloadedBook(context: Context, fileName: String): Boolean {
        val target = safeFile(context, fileName) ?: return false
        return if (target.exists()) target.delete() else false
    }

    fun readPdfPageCount(file: File): Int = try {
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { it.pageCount.coerceAtLeast(1) }
        }
    } catch (_: Exception) {
        1
    }

    fun formatSize(bytes: Long): String = when {
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> "${(bytes / 1024f).toInt().coerceAtLeast(1)} KB"
        else -> String.format("%.1f MB", bytes / (1024f * 1024f))
    }

    // =========================================================================
    // Printed Offline-Style Textbook PDF Renderer (using android.graphics.pdf)
    // =========================================================================

    private fun renderPdfDocument(
        context: Context,
        targetFile: File,
        book: NcertBook,
        chaptersToPrint: List<NcertChapterGuide>,
        tocChapters: List<NcertChapterGuide>,
        lang: CourseLanguage,
        isFullBook: Boolean,
    ) {
        val isHi = lang == CourseLanguage.HINDI
        val accent = try {
            Color.parseColor(book.accentHex)
        } catch (_: Exception) {
            Color.rgb(29, 78, 216)
        }
        val lightAccent = Color.argb(26, Color.red(accent), Color.green(accent), Color.blue(accent))
        val paperBorder = Color.rgb(203, 213, 225)
        val inkDark = Color.rgb(15, 23, 42)
        val inkMuted = Color.rgb(71, 85, 105)
        val totalPages = 1 + chaptersToPrint.size * 2

        val pdf = PdfDocument()
        var pageNum = 1

        try {
            // ---------------- Page 1: Printed Textbook Cover Page ----------------
            run {
                val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
                val page = pdf.startPage(info)
                val canvas = page.canvas
                canvas.drawColor(Color.WHITE)

                // Outer textbook frame
                val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = accent
                    strokeWidth = 3f
                }
                canvas.drawRect(22f, 22f, PAGE_WIDTH - 22f, PAGE_HEIGHT - 22f, framePaint)
                framePaint.strokeWidth = 0.8f
                canvas.drawRect(28f, 28f, PAGE_WIDTH - 28f, PAGE_HEIGHT - 28f, framePaint)

                // Top header band
                val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
                canvas.drawRect(28f, 28f, PAGE_WIDTH - 28f, 240f, bandPaint)

                // Gold accent stripe
                val stripePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(245, 158, 11) }
                canvas.drawRect(28f, 240f, PAGE_WIDTH - 28f, 249f, stripePaint)

                // Class & Curriculum badge
                drawWrappedText(
                    canvas = canvas,
                    text = if (isHi) "कक्षा ${book.classLevel}  •  NCERT पाठ्य-पुस्तक संस्करण"
                    else "CLASS ${book.classLevel}  •  NCERT TEXTBOOK EDITION",
                    x = 50f,
                    y = 66f,
                    width = PAGE_WIDTH - 100,
                    size = 13f,
                    color = Color.argb(230, 255, 255, 255),
                    bold = true
                )
                drawWrappedText(
                    canvas = canvas,
                    text = book.displayTitle(lang),
                    x = 50f,
                    y = 104f,
                    width = PAGE_WIDTH - 100,
                    size = 26f,
                    color = Color.WHITE,
                    bold = true
                )
                drawWrappedText(
                    canvas = canvas,
                    text = if (isFullBook) {
                        if (isHi) "${book.subjectHi} • संपूर्ण ऑफ़लाइन पुस्तक (${tocChapters.size} अध्याय)"
                        else "${book.subject} • Complete Offline Textbook (${tocChapters.size} Chapters)"
                    } else {
                        val ch = chaptersToPrint.first()
                        if (isHi) "अध्याय ${ch.number}: ${ch.titleHi}"
                        else "Chapter ${ch.number}: ${ch.titleEn}"
                    },
                    x = 50f,
                    y = 186f,
                    width = PAGE_WIDTH - 100,
                    size = 14f,
                    color = Color.rgb(254, 243, 199),
                    bold = false
                )

                // Embedded Cover Illustration
                val coverBmp = decodeDiagram(context, NcertChapterContent.diagramForSubject(book.subject))
                if (coverBmp != null) {
                    val imgRect = RectF(50f, 276f, PAGE_WIDTH - 50f, 444f)
                    drawRoundedBitmap(canvas, coverBmp, imgRect, accent)
                    coverBmp.recycle()
                }

                // Table of Contents box (just like a real printed book!)
                var y = 472f
                drawWrappedText(
                    canvas = canvas,
                    text = if (isHi) "विषय-सूची (CONTENTS)" else "TABLE OF CONTENTS",
                    x = 50f,
                    y = y,
                    width = PAGE_WIDTH - 100,
                    size = 13f,
                    color = accent,
                    bold = true
                )
                y += 22f
                val rulePaint = Paint().apply { color = accent; strokeWidth = 1.4f }
                canvas.drawLine(50f, y, PAGE_WIDTH - 50f, y, rulePaint)
                y += 10f

                val maxTocRows = 13
                tocChapters.take(maxTocRows).forEach { item ->
                    val marker = if (!isFullBook && item.number == chaptersToPrint.first().number) "► " else ""
                    val rowText = if (isHi) {
                        "$marker अध्याय ${item.number}.  ${item.titleHi}"
                    } else {
                        "$marker Chapter ${item.number}.  ${item.titleEn}"
                    }
                    val rowHeight = drawWrappedText(
                        canvas = canvas,
                        text = rowText,
                        x = 54f,
                        y = y,
                        width = PAGE_WIDTH - 150,
                        size = 10.5f,
                        color = if (marker.isNotEmpty()) accent else inkDark,
                        bold = marker.isNotEmpty()
                    )
                    val targetPageLabel = if (isFullBook) {
                        val pos = chaptersToPrint.indexOfFirst { it.number == item.number }
                        if (pos >= 0) "p.${2 + pos * 2}" else "—"
                    } else {
                        if (item.number == chaptersToPrint.first().number) "p.2" else "App"
                    }
                    drawWrappedText(
                        canvas = canvas,
                        text = targetPageLabel,
                        x = PAGE_WIDTH - 92f,
                        y = y,
                        width = 42,
                        size = 10f,
                        color = inkMuted,
                        bold = false
                    )
                    y += maxOf(rowHeight, 16f) + 4f
                }

                // Cover footer
                drawFooter(
                    canvas = canvas,
                    pageNum = pageNum,
                    totalPages = totalPages,
                    label = if (isHi) "EduSphere ऑफ़लाइन पाठ्य-पुस्तक • बिना इंटरनेट पढ़ें"
                    else "EduSphere Offline Textbook Edition • Read Anytime Without Internet",
                    inkMuted = inkMuted
                )
                pdf.finishPage(page)
                pageNum++
            }

            // ---------------- Printed Chapter Pages (2 Rich Pages per Chapter) ----------------
            chaptersToPrint.forEach { chapter ->
                // --- Chapter Page A: Heading, Summary, Diagram, Key Concepts ---
                run {
                    val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
                    val page = pdf.startPage(info)
                    val canvas = page.canvas
                    canvas.drawColor(Color.WHITE)
                    drawRunningHeader(
                        canvas = canvas,
                        left = book.displayTitle(lang),
                        right = if (isHi) "कक्षा ${book.classLevel} • अध्याय ${chapter.number}"
                        else "Class ${book.classLevel} • Chapter ${chapter.number}",
                        accent = accent,
                        inkMuted = inkMuted
                    )

                    var y = 66f
                    // Chapter Badge + Title Block
                    val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
                    val badgeRect = RectF(MARGIN, y, MARGIN + 128f, y + 24f)
                    canvas.drawRoundRect(badgeRect, 5f, 5f, badgePaint)
                    drawWrappedText(
                        canvas = canvas,
                        text = if (isHi) "अध्याय ${chapter.number}" else "CHAPTER ${chapter.number}",
                        x = MARGIN + 14f,
                        y = y + 5f,
                        width = 110,
                        size = 11f,
                        color = Color.WHITE,
                        bold = true
                    )
                    y += 34f
                    y += drawWrappedText(
                        canvas = canvas,
                        text = chapter.title(lang),
                        x = MARGIN,
                        y = y,
                        width = (PAGE_WIDTH - MARGIN * 2).toInt(),
                        size = 20f,
                        color = inkDark,
                        bold = true
                    ) + 10f

                    // Shaded Introduction box
                    val introBox = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 92f)
                    val boxFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = lightAccent }
                    val boxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        color = accent
                        strokeWidth = 1f
                    }
                    canvas.drawRoundRect(introBox, 8f, 8f, boxFill)
                    canvas.drawRoundRect(introBox, 8f, 8f, boxStroke)
                    drawWrappedText(
                        canvas = canvas,
                        text = if (isHi) "परिचय (Introduction)" else "Introduction & Overview",
                        x = MARGIN + 12f,
                        y = y + 10f,
                        width = (PAGE_WIDTH - MARGIN * 2 - 24).toInt(),
                        size = 11f,
                        color = accent,
                        bold = true
                    )
                    drawWrappedText(
                        canvas = canvas,
                        text = chapter.summary(lang),
                        x = MARGIN + 12f,
                        y = y + 29f,
                        width = (PAGE_WIDTH - MARGIN * 2 - 24).toInt(),
                        size = 11f,
                        color = inkDark,
                        bold = false
                    )
                    y += 108f

                    // Embedded Textbook Figure + Caption
                    val bmp = decodeDiagram(context, chapter.diagramRes)
                    if (bmp != null) {
                        val figRect = RectF(MARGIN + 10f, y, PAGE_WIDTH - MARGIN - 10f, y + 210f)
                        drawRoundedBitmap(canvas, bmp, figRect, paperBorder)
                        bmp.recycle()
                        y += 218f
                        y += drawWrappedText(
                            canvas = canvas,
                            text = "Fig. ${chapter.number}.1 — ${chapter.diagramCaption(lang)}",
                            x = MARGIN + 10f,
                            y = y,
                            width = (PAGE_WIDTH - MARGIN * 2 - 20).toInt(),
                            size = 10f,
                            color = inkMuted,
                            bold = true
                        ) + 16f
                    }

                    // Section 1: Key Concepts
                    y += drawSectionHeading(
                        canvas = canvas,
                        title = if (isHi) "${chapter.number}.1  मुख्य अवधारणाएँ और बिंदु"
                        else "${chapter.number}.1  Key Concepts & Notes",
                        y = y,
                        accent = accent
                    )
                    chapter.concepts(lang).forEachIndexed { idx, point ->
                        val h = drawWrappedText(
                            canvas = canvas,
                            text = "${idx + 1}.  $point",
                            x = MARGIN + 10f,
                            y = y,
                            width = (PAGE_WIDTH - MARGIN * 2 - 20).toInt(),
                            size = 11.5f,
                            color = inkDark,
                            bold = false
                        )
                        y += h + 10f
                    }

                    y += 8f
                    // Quick study note box at bottom
                    val noteHeight = 96f
                    if (y + noteHeight < PAGE_HEIGHT - 54f) {
                        val noteRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + noteHeight)
                        val noteFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(240, 253, 250) }
                        val noteStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            style = Paint.Style.STROKE
                            color = Color.rgb(15, 118, 110)
                            strokeWidth = 1f
                        }
                        canvas.drawRoundRect(noteRect, 8f, 8f, noteFill)
                        canvas.drawRoundRect(noteRect, 8f, 8f, noteStroke)
                        drawWrappedText(
                            canvas = canvas,
                            text = if (isHi) "अध्याय सारांश / त्वरित दोहराव" else "Points to Remember",
                            x = MARGIN + 12f,
                            y = y + 10f,
                            width = (PAGE_WIDTH - MARGIN * 2 - 24).toInt(),
                            size = 11f,
                            color = Color.rgb(15, 118, 110),
                            bold = true
                        )
                        drawWrappedText(
                            canvas = canvas,
                            text = chapter.revision(lang),
                            x = MARGIN + 12f,
                            y = y + 29f,
                            width = (PAGE_WIDTH - MARGIN * 2 - 24).toInt(),
                            size = 10.5f,
                            color = inkDark,
                            bold = false
                        )
                    }

                    drawFooter(
                        canvas = canvas,
                        pageNum = pageNum,
                        totalPages = totalPages,
                        label = book.displayTitle(lang),
                        inkMuted = inkMuted
                    )
                    pdf.finishPage(page)
                    pageNum++
                }

                // --- Chapter Page B: Formulas & Symbols, Worked Example, Exercise ---
                run {
                    val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
                    val page = pdf.startPage(info)
                    val canvas = page.canvas
                    canvas.drawColor(Color.WHITE)
                    drawRunningHeader(
                        canvas = canvas,
                        left = book.displayTitle(lang),
                        right = if (isHi) "सूत्र एवं अभ्यास • अध्याय ${chapter.number}"
                        else "Formulas & Exercise • Ch ${chapter.number}",
                        accent = accent,
                        inkMuted = inkMuted
                    )

                    var y = 66f
                    y += drawSectionHeading(
                        canvas = canvas,
                        title = if (isHi) "${chapter.number}.2  महत्वपूर्ण सूत्र और संकेतों का अर्थ"
                        else "${chapter.number}.2  Key Formulas & Symbol Guide",
                        y = y,
                        accent = accent
                    )

                    chapter.formulas.forEach { f ->
                        val cardH = 82f
                        val rect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + cardH)
                        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(248, 250, 252) }
                        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            style = Paint.Style.STROKE
                            color = accent
                            strokeWidth = 1f
                        }
                        canvas.drawRoundRect(rect, 7f, 7f, fill)
                        canvas.drawRoundRect(rect, 7f, 7f, stroke)
                        val leftBar = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
                        canvas.drawRect(MARGIN, y + 4f, MARGIN + 5f, y + cardH - 4f, leftBar)

                        drawWrappedText(
                            canvas = canvas,
                            text = f.name(lang),
                            x = MARGIN + 14f,
                            y = y + 8f,
                            width = (PAGE_WIDTH - MARGIN * 2 - 26).toInt(),
                            size = 11f,
                            color = accent,
                            bold = true
                        )
                        drawWrappedText(
                            canvas = canvas,
                            text = f.expression,
                            x = MARGIN + 14f,
                            y = y + 26f,
                            width = (PAGE_WIDTH - MARGIN * 2 - 26).toInt(),
                            size = 13f,
                            color = inkDark,
                            bold = true,
                            mono = true
                        )
                        drawWrappedText(
                            canvas = canvas,
                            text = f.variables(lang),
                            x = MARGIN + 14f,
                            y = y + 49f,
                            width = (PAGE_WIDTH - MARGIN * 2 - 26).toInt(),
                            size = 10f,
                            color = inkMuted,
                            bold = false
                        )
                        y += cardH + 12f
                    }

                    // Worked Example Box
                    y += 8f
                    y += drawSectionHeading(
                        canvas = canvas,
                        title = if (isHi) "${chapter.number}.3  हल किया गया उदाहरण"
                        else "${chapter.number}.3  Solved Example",
                        y = y,
                        accent = Color.rgb(180, 83, 9)
                    )
                    val exH = 190f
                    val exRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + exH)
                    val exFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 251, 235) }
                    val exStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        color = Color.rgb(217, 119, 6)
                        strokeWidth = 1.1f
                    }
                    canvas.drawRoundRect(exRect, 8f, 8f, exFill)
                    canvas.drawRoundRect(exRect, 8f, 8f, exStroke)
                    var exY = y + 12f
                    exY += drawWrappedText(
                        canvas = canvas,
                        text = (if (isHi) "प्रश्न: " else "Example: ") + chapter.solvedProblem(lang),
                        x = MARGIN + 12f,
                        y = exY,
                        width = (PAGE_WIDTH - MARGIN * 2 - 24).toInt(),
                        size = 11.5f,
                        color = inkDark,
                        bold = true
                    ) + 10f
                    drawWrappedText(
                        canvas = canvas,
                        text = (if (isHi) "हल:\n" else "Solution:\n") + chapter.solvedSteps(lang),
                        x = MARGIN + 12f,
                        y = exY,
                        width = (PAGE_WIDTH - MARGIN * 2 - 24).toInt(),
                        size = 10.5f,
                        color = inkDark,
                        bold = false,
                        mono = true
                    )
                    y += exH + 18f

                    // Textbook Exercise Section
                    y += drawSectionHeading(
                        canvas = canvas,
                        title = if (isHi) "अभ्यास प्रश्न (Exercise ${chapter.number}.1)"
                        else "EXERCISE ${chapter.number}.1",
                        y = y,
                        accent = accent
                    )
                    chapter.importantQs(lang).forEachIndexed { idx, q ->
                        val h = drawWrappedText(
                            canvas = canvas,
                            text = "Q${idx + 1}.  $q",
                            x = MARGIN + 10f,
                            y = y,
                            width = (PAGE_WIDTH - MARGIN * 2 - 20).toInt(),
                            size = 11.5f,
                            color = inkDark,
                            bold = false
                        )
                        y += h + 12f
                    }

                    // Bottom ruled margin tip
                    val tipY = PAGE_HEIGHT - 102f
                    if (y < tipY) {
                        val tipLine = Paint().apply { color = paperBorder; strokeWidth = 1f }
                        canvas.drawLine(MARGIN, tipY, PAGE_WIDTH - MARGIN, tipY, tipLine)
                        drawWrappedText(
                            canvas = canvas,
                            text = if (isHi) "टिप: किसी भी अभ्यास प्रश्न का हल पाने के लिए EduSphere के 'डाउट' टैब में फोटो स्कैन करें।"
                            else "Study Tip: Scan any exercise question inside EduSphere's Doubt tab for instant step-by-step help.",
                            x = MARGIN,
                            y = tipY + 10f,
                            width = (PAGE_WIDTH - MARGIN * 2).toInt(),
                            size = 10f,
                            color = inkMuted,
                            bold = false
                        )
                    }

                    drawFooter(
                        canvas = canvas,
                        pageNum = pageNum,
                        totalPages = totalPages,
                        label = book.displayTitle(lang),
                        inkMuted = inkMuted
                    )
                    pdf.finishPage(page)
                    pageNum++
                }
            }

            val tmp = safeFile(context, "${targetFile.name}.tmp")
                ?: throw IllegalStateException("Temp PDF path invalid")
            tmp.outputStream().use { out -> pdf.writeTo(out) }
            if (targetFile.exists()) targetFile.delete()
            tmp.renameTo(targetFile)
        } finally {
            pdf.close()
        }
    }

    private fun decodeDiagram(context: Context, resId: Int): Bitmap? = try {
        val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
        BitmapFactory.decodeResource(context.resources, resId, opts)
    } catch (_: Exception) {
        null
    }

    private fun drawRoundedBitmap(canvas: Canvas, bmp: Bitmap, dst: RectF, borderColor: Int) {
        val srcRatio = bmp.width.toFloat() / bmp.height.coerceAtLeast(1)
        val dstRatio = dst.width() / dst.height().coerceAtLeast(1f)
        val srcRect = if (srcRatio > dstRatio) {
            val cropW = (bmp.height * dstRatio).toInt()
            val left = (bmp.width - cropW) / 2
            Rect(left, 0, left + cropW, bmp.height)
        } else {
            val cropH = (bmp.width / dstRatio).toInt()
            val top = (bmp.height - cropH) / 2
            Rect(0, top, bmp.width, top + cropH)
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(bmp, srcRect, dst, paint)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = borderColor
            strokeWidth = 1f
        }
        canvas.drawRect(dst, stroke)
    }

    private fun drawRunningHeader(
        canvas: Canvas,
        left: String,
        right: String,
        accent: Int,
        inkMuted: Int,
    ) {
        drawWrappedText(canvas, left, MARGIN, 24f, 300, 9.5f, inkMuted, bold = true)
        drawWrappedText(canvas, right, PAGE_WIDTH - MARGIN - 180f, 24f, 180, 9.5f, accent, bold = true)
        val line = Paint().apply { color = accent; strokeWidth = 1f }
        canvas.drawLine(MARGIN, 44f, PAGE_WIDTH - MARGIN, 44f, line)
    }

    private fun drawFooter(
        canvas: Canvas,
        pageNum: Int,
        totalPages: Int,
        label: String,
        inkMuted: Int,
    ) {
        val line = Paint().apply { color = Color.rgb(203, 213, 225); strokeWidth = 0.8f }
        canvas.drawLine(MARGIN, PAGE_HEIGHT - 44f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 44f, line)
        drawWrappedText(canvas, label, MARGIN, PAGE_HEIGHT - 36f, 380, 9f, inkMuted, bold = false)
        drawWrappedText(
            canvas,
            "$pageNum / $totalPages",
            PAGE_WIDTH - MARGIN - 60f,
            PAGE_HEIGHT - 36f,
            60,
            9.5f,
            inkMuted,
            bold = true
        )
    }

    private fun drawSectionHeading(
        canvas: Canvas,
        title: String,
        y: Float,
        accent: Int,
    ): Float {
        val h = drawWrappedText(canvas, title, MARGIN, y, (PAGE_WIDTH - MARGIN * 2).toInt(), 13.5f, accent, bold = true)
        val rule = Paint().apply { color = accent; strokeWidth = 1.2f }
        canvas.drawLine(MARGIN, y + h + 3f, PAGE_WIDTH - MARGIN, y + h + 3f, rule)
        return h + 14f
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Int,
        size: Float,
        color: Int,
        bold: Boolean,
        mono: Boolean = false,
    ): Float {
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = size
            typeface = when {
                mono -> Typeface.create(Typeface.MONOSPACE, if (bold) Typeface.BOLD else Typeface.NORMAL)
                bold -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                else -> Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
        }
        val safeW = width.coerceAtLeast(24)
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, safeW)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1.12f)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return layout.height.toFloat()
    }
}
