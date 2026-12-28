package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Saved bookmark for an NCERT textbook or a specific chapter + PDF page.
 * Stored locally in SharedPreferences so existing Firestore schema & rules stay untouched.
 */
data class NcertBookmark(
    val key: String,
    val bookId: String,
    val bookTitle: String,
    val classLevel: Int,
    val languageCode: String,
    val chapterNumber: Int, // 0 = whole textbook bookmark
    val chapterTitle: String,
    val pageIndex: Int, // 0-based PDF page index
    val savedAtMs: Long,
)

object NcertBookmarkStore {
    private const val PREFS_NAME = "edusphere_ncert_bookmarks"
    private const val KEY_ITEMS = "bookmarks_json"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun keyForBook(bookId: String): String = "book:$bookId"

    fun keyForChapterPage(bookId: String, chapterNumber: Int): String =
        "ch:$bookId:$chapterNumber"

    fun listAll(context: Context): List<NcertBookmark> {
        val raw = prefs(context).getString(KEY_ITEMS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            val result = mutableListOf<NcertBookmark>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val key = obj.optString("key")
                val bookId = obj.optString("bookId")
                if (key.isBlank() || bookId.isBlank()) continue
                result.add(
                    NcertBookmark(
                        key = key,
                        bookId = bookId,
                        bookTitle = obj.optString("bookTitle"),
                        classLevel = obj.optInt("classLevel", 10),
                        languageCode = obj.optString("languageCode", "en"),
                        chapterNumber = obj.optInt("chapterNumber", 0),
                        chapterTitle = obj.optString("chapterTitle"),
                        pageIndex = obj.optInt("pageIndex", 0),
                        savedAtMs = obj.optLong("savedAtMs", 0L),
                    )
                )
            }
            result.sortedByDescending { it.savedAtMs }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun isBookmarked(context: Context, bookId: String, chapterNumber: Int = 0): Boolean {
        val targetKey = if (chapterNumber <= 0) keyForBook(bookId) else keyForChapterPage(bookId, chapterNumber)
        return listAll(context).any { it.key == targetKey }
    }

    fun getChapterBookmark(context: Context, bookId: String, chapterNumber: Int): NcertBookmark? {
        val targetKey = keyForChapterPage(bookId, chapterNumber)
        return listAll(context).firstOrNull { it.key == targetKey }
    }

    fun bookmarkedBookIds(context: Context): Set<String> =
        listAll(context).map { it.bookId }.toSet()

    fun toggleBookBookmark(
        context: Context,
        bookId: String,
        bookTitle: String,
        classLevel: Int,
        languageCode: String,
    ): Boolean {
        val key = keyForBook(bookId)
        val current = listAll(context).toMutableList()
        val idx = current.indexOfFirst { it.key == key }
        val nowBookmarked = if (idx >= 0) {
            current.removeAt(idx)
            false
        } else {
            current.add(
                0,
                NcertBookmark(
                    key = key,
                    bookId = bookId,
                    bookTitle = bookTitle,
                    classLevel = classLevel,
                    languageCode = languageCode,
                    chapterNumber = 0,
                    chapterTitle = "",
                    pageIndex = 0,
                    savedAtMs = System.currentTimeMillis()
                )
            )
            true
        }
        saveAll(context, current)
        return nowBookmarked
    }

    fun togglePageBookmark(
        context: Context,
        bookId: String,
        bookTitle: String,
        classLevel: Int,
        languageCode: String,
        chapterNumber: Int,
        chapterTitle: String,
        pageIndex: Int,
    ): Boolean {
        val key = keyForChapterPage(bookId, chapterNumber)
        val current = listAll(context).toMutableList()
        val existingIdx = current.indexOfFirst { it.key == key }
        val nowBookmarked = if (existingIdx >= 0 && current[existingIdx].pageIndex == pageIndex) {
            current.removeAt(existingIdx)
            false
        } else {
            if (existingIdx >= 0) current.removeAt(existingIdx)
            current.add(
                0,
                NcertBookmark(
                    key = key,
                    bookId = bookId,
                    bookTitle = bookTitle,
                    classLevel = classLevel,
                    languageCode = languageCode,
                    chapterNumber = chapterNumber,
                    chapterTitle = chapterTitle,
                    pageIndex = pageIndex,
                    savedAtMs = System.currentTimeMillis()
                )
            )
            true
        }
        saveAll(context, current)
        return nowBookmarked
    }

    fun getReadChapters(context: Context, bookId: String): Set<Int> {
        val raw = prefs(context).getString("read_$bookId", null).orEmpty()
        if (raw.isBlank()) return emptySet()
        return raw.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun markChapterRead(context: Context, bookId: String, chapterNumber: Int) {
        if (chapterNumber <= 0) return
        val current = getReadChapters(context, bookId).toMutableSet()
        current.add(chapterNumber)
        prefs(context).edit()
            .putString("read_$bookId", current.sorted().joinToString(","))
            .apply()
    }

    private fun saveAll(context: Context, items: List<NcertBookmark>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("key", item.key)
                    put("bookId", item.bookId)
                    put("bookTitle", item.bookTitle)
                    put("classLevel", item.classLevel)
                    put("languageCode", item.languageCode)
                    put("chapterNumber", item.chapterNumber)
                    put("chapterTitle", item.chapterTitle)
                    put("pageIndex", item.pageIndex)
                    put("savedAtMs", item.savedAtMs)
                }
            )
        }
        prefs(context).edit().putString(KEY_ITEMS, arr.toString()).apply()
    }
}
