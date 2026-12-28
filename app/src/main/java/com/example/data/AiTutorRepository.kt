package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "AiTutorRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_IMAGE_DIM = 1024

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiTutorRepository {

    private fun buildSystemInstruction(
        boardName: String,
        classLevel: Int,
        medium: String,
        languageCode: String,
    ): Content = content {
        val langNote = if (languageCode == "hi") {
            "Respond clearly in Hindi (Devanagari script) using simple, student-friendly language. Keep mathematical formulas, symbols, and SI units crisp and accurate."
        } else {
            "Respond clearly in simple, encouraging English suitable for an Indian school student. Keep mathematical formulas, symbols, and SI units crisp and accurate."
        }
        val sections = if (languageCode == "hi") {
            """
            1. **पहचाना गया प्रश्न:** (Write the question clearly; if an image is attached, carefully transcribe the printed or handwritten question.)
            2. **मुख्य सूत्र व अर्थ:** (Write every formula used and explain what EACH symbol/variable stands for with its SI unit.)
            3. **चरण-दर-चरण हल:** (Show Given -> Formula -> Substitution -> Calculation cleanly step by step.)
            4. **अंतिम उत्तर:** (State the final answer clearly with unit.)
            5. **त्वरित रिवीजन टिप:** (One short memory trick or diagram tip.)
            """.trimIndent()
        } else {
            """
            1. **Question:** (Restate the question clearly; if a photo is attached, carefully read the printed or handwritten question.)
            2. **Formulas & Symbols Explained:** (List every formula used and explain what EACH symbol/variable means with SI units.)
            3. **Step-by-Step Solution:** (Show Given -> Formula -> Substitution -> Calculation cleanly.)
            4. **Final Answer:** (Box/highlight the final answer clearly with unit.)
            5. **Quick Tip:** (One short exam tip or visual cue.)
            """.trimIndent()
        }
        text(
            """
            You are EduSphere Doubt Solver & AI Tutor, a friendly, accurate personal teacher for Indian school students.
            Student Profile: Board = $boardName, Class = $classLevel, Medium = $medium.
            $langNote
            Always structure academic problem solutions using these neat mobile-friendly sections:
            $sections
            Rules:
            - Explain every single formula — never skip symbol meanings.
            - If the question is handwritten/blurry, note any uncertainty politely and still solve the readable parts.
            - Never invent fake official exam circulars or fake previous-year question numbers. Label extra questions as "Practice Questions".
            - Stay strictly safe, encouraging, and educational for students aged 6-18.
            """.trimIndent()
        )
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content,
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemInstruction
    )

    private fun scaleBitmapSafely(src: Bitmap): Bitmap {
        val w = src.width.coerceAtLeast(1)
        val h = src.height.coerceAtLeast(1)
        val largest = maxOf(w, h)
        if (largest <= MAX_IMAGE_DIM) return src
        val ratio = MAX_IMAGE_DIM.toFloat() / largest.toFloat()
        val targetW = (w * ratio).toInt().coerceAtLeast(1)
        val targetH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, targetW, targetH, true)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    suspend fun streamReply(
        prompt: String,
        historyMessages: List<TutorMessage>,
        boardName: String,
        classLevel: Int,
        medium: String,
        languageCode: String,
        questionBitmap: Bitmap? = null,
        onChunk: (accumulatedText: String) -> Unit,
    ): String {
        val sysInstruction = buildSystemInstruction(boardName, classLevel, medium, languageCode)
        val primaryModel by lazy {
            createModel("gemini-4-hydrogen", ThinkingLevel.LOW, sysInstruction)
        }
        val fallbackModel by lazy {
            createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, sysInstruction)
        }

        val scaledBitmap = questionBitmap?.let { scaleBitmapSafely(it) }
        val userContent: Content = content("user") {
            if (scaledBitmap != null) {
                image(scaledBitmap)
            }
            text(prompt)
        }

        val history: List<Content> = historyMessages.takeLast(12).map { msg ->
            val role = if (msg.role == "model") "model" else "user"
            content(role) { text(msg.text) }
        }

        suspend fun runAttempt(model: GenerativeModel): String {
            val buffer = StringBuilder()
            val flow = if (scaledBitmap != null) {
                model.generateContentStream(userContent)
            } else {
                val chat = model.startChat(history = history)
                chat.sendMessageStream(prompt)
            }
            flow.collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            return buffer.toString()
        }

        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { runAttempt(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model transient error; falling back to gemini-3.5-flash-lite", e)
        }

        return withTimeout(FALLBACK_TIMEOUT_MS) { runAttempt(fallbackModel) }
    }
}
