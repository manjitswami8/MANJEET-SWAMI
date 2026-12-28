package com.example.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SavedDoubtNote(
    val fileName: String,
    val title: String,
    val content: String,
    val timestampMs: Long,
)

/**
 * Zero-permission in-app storage for saved AI Doubt solutions as real .txt files
 * strictly confined inside context.filesDir/doubt_notes/.
 */
object SavedDoubtNotes {
    private const val DIR_NAME = "doubt_notes"

    private fun notesDir(context: Context): File =
        File(context.filesDir, DIR_NAME).apply { mkdirs() }

    private fun safeChild(context: Context, fileName: String): File? {
        val base = notesDir(context).canonicalFile
        val cleanName = fileName.replace(Regex("[^a-zA-Z0-9._\\-]"), "_")
        val target = File(base, cleanName).canonicalFile
        return if (target.path.startsWith(base.path + File.separator)) target else null
    }

    fun saveNote(
        context: Context,
        titleHint: String,
        body: String,
    ): SavedDoubtNote {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val shortTitle = titleHint
            .replace(Regex("[^a-zA-Z0-9\\u0900-\\u097F ]"), "")
            .trim()
            .take(36)
            .ifBlank { "Doubt Solution" }
        val fileName = "EduSphere_${stamp}.txt"
        val header = buildString {
            appendLine("EduSphere — Saved Doubt Solution")
            appendLine("Date: ${SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())}")
            appendLine("Topic: $shortTitle")
            appendLine("----------------------------------------")
            appendLine()
            append(body.trim())
            appendLine()
        }
        val file = safeChild(context, fileName)
            ?: throw IllegalStateException("Invalid note path")
        file.writeText(header, Charsets.UTF_8)
        return SavedDoubtNote(
            fileName = file.name,
            title = shortTitle,
            content = header,
            timestampMs = file.lastModified()
        )
    }

    fun listNotes(context: Context): List<SavedDoubtNote> {
        val dir = notesDir(context)
        return dir.listFiles { f -> f.isFile && f.extension.equals("txt", ignoreCase = true) }
            .orEmpty()
            .sortedByDescending { it.lastModified() }
            .mapNotNull { file ->
                try {
                    val text = file.readText(Charsets.UTF_8)
                    val topicLine = text.lineSequence()
                        .firstOrNull { it.startsWith("Topic:") }
                        ?.removePrefix("Topic:")
                        ?.trim()
                        .orEmpty()
                        .ifBlank { file.nameWithoutExtension }
                    SavedDoubtNote(
                        fileName = file.name,
                        title = topicLine,
                        content = text,
                        timestampMs = file.lastModified()
                    )
                } catch (_: Exception) {
                    null
                }
            }
    }

    fun deleteNote(context: Context, fileName: String): Boolean {
        val file = safeChild(context, fileName) ?: return false
        return if (file.exists()) file.delete() else false
    }

    fun shareNoteText(context: Context, note: SavedDoubtNote) {
        val file = safeChild(context, note.fileName) ?: return
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, note.title)
            putExtra(Intent.EXTRA_TEXT, note.content)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Solution (.txt)"))
    }
}
