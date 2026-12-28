package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.R
import com.example.data.NcertChapterContent
import com.example.data.SavedDoubtNote
import com.example.data.SavedDoubtNotes
import com.example.data.TutorMessage
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.ScholarTeal
import com.example.viewmodel.TutorStreamState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun decodeScaledBitmapFromUri(context: Context, uri: Uri, maxDim: Int = 1280): Bitmap? = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
        sample *= 2
    }
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
} catch (_: Exception) {
    null
}

private fun createTempScanUri(context: Context): Uri {
    val dir = File(context.cacheDir, "doubt_scans").apply { mkdirs() }
    val file = File(dir, "scan_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

@Composable
fun AiTutorScreen(
    boardName: String,
    classLevel: Int,
    languageCode: String,
    messages: List<TutorMessage>,
    streamState: TutorStreamState,
    prefillPrompt: String?,
    onPrefillConsumed: () -> Unit,
    onLanguageChange: (String) -> Unit,
    onSendPrompt: (String, Bitmap?) -> Unit,
    onClearError: () -> Unit,
    onClearHistory: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isHi = languageCode == "hi"
    var input by remember { mutableStateOf("") }
    var pendingBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var showSavedNotes by remember { mutableStateOf(false) }
    var savedNotes by remember { mutableStateOf(SavedDoubtNotes.listNotes(context)) }
    var openNote by remember { mutableStateOf<SavedDoubtNote?>(null) }
    val listState = rememberLazyListState()

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            scope.launch {
                val bmp = withContext(Dispatchers.IO) { decodeScaledBitmapFromUri(context, uri) }
                if (bmp != null) {
                    pendingBitmap = bmp
                } else {
                    Toast.makeText(
                        context,
                        if (isHi) "फोटो पढ़ा नहीं जा सका। कृपया फिर से कोशिश करें।" else "Could not read photo. Please retry.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = withContext(Dispatchers.IO) { decodeScaledBitmapFromUri(context, uri) }
                if (bmp != null) {
                    pendingBitmap = bmp
                } else {
                    Toast.makeText(
                        context,
                        if (isHi) "इमेज लोड नहीं हो सकी।" else "Could not load selected image.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    fun launchCameraScan() {
        try {
            val uri = createTempScanUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                if (isHi) "कैमरा उपलब्ध नहीं है। गैलरी से फोटो चुनें।" else "Camera unavailable. Pick a question image from gallery.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun launchGalleryPick() {
        galleryLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    LaunchedEffect(prefillPrompt) {
        if (!prefillPrompt.isNullOrBlank()) {
            onSendPrompt(prefillPrompt, null)
            onPrefillConsumed()
        }
    }

    LaunchedEffect(messages.size, streamState) {
        val target = messages.size + (if (streamState is TutorStreamState.Streaming || streamState is TutorStreamState.Loading) 1 else 0)
        if (target > 0 && !showSavedNotes) {
            listState.animateScrollToItem((target - 1).coerceAtLeast(0))
        }
    }

    if (showSavedNotes) {
        BackHandler {
            if (openNote != null) openNote = null else showSavedNotes = false
        }
        SavedDoubtNotesView(
            notes = savedNotes,
            openNote = openNote,
            isHi = isHi,
            onSelectNote = { openNote = it },
            onBack = { if (openNote != null) openNote = null else showSavedNotes = false },
            onShare = { SavedDoubtNotes.shareNoteText(context, it) },
            onDelete = { note ->
                SavedDoubtNotes.deleteNote(context, note.fileName)
                savedNotes = SavedDoubtNotes.listNotes(context)
                if (openNote?.fileName == note.fileName) openNote = null
            }
        )
        return
    }

    val quickPrompts = remember(languageCode, classLevel) {
        if (isHi) {
            listOf(
                "द्विघात समीकरण के सूत्र व हर संकेत का अर्थ उदाहरण सहित समझाएँ",
                "ओम का नियम (V = I × R) और एक हल किया प्रश्न लिखें",
                "प्रकाश संश्लेषण का समीकरण और चित्र आधारित बिंदु बताएँ",
                "pH स्केल क्या है? उदाहरण सहित समझाएँ",
            )
        } else {
            listOf(
                "Explain quadratic formula & every symbol with a solved example",
                "Explain Ohm's Law (V = I × R) with one solved numerical",
                "Write Photosynthesis equation & key diagram labels",
                "Explain pH scale with examples of acids and bases",
            )
        }
    }

    val isSending = streamState is TutorStreamState.Loading || streamState is TutorStreamState.Streaming

    Column(modifier = Modifier.fillMaxSize()) {
        // Doubt Solver Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_ai_tutor)
                } else null
                AsyncImage(
                    model = R.drawable.img_ai_tutor,
                    contentDescription = "EduSphere Doubt Solver",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(40.dp).clip(CircleShape)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHi) "डाउट सॉल्वर" else "Doubt Solver",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isHi) "स्कैन करें • सूत्र समझें • .txt सेव करें" else "Scan • Formulas • Save .txt",
                        style = MaterialTheme.typography.labelSmall,
                        color = ScholarTeal,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
                FilterChip(
                    selected = false,
                    onClick = {
                        savedNotes = SavedDoubtNotes.listNotes(context)
                        openNote = null
                        showSavedNotes = true
                    },
                    label = { Text(if (isHi) "नोट्स (${savedNotes.size})" else "Notes (${savedNotes.size})", maxLines = 1) },
                    modifier = Modifier.testTag("doubt_saved_notes_btn")
                )
                FilterChip(
                    selected = isHi,
                    onClick = { onLanguageChange(if (isHi) "en" else "hi") },
                    label = { Text(if (isHi) "हिंदी" else "EN") },
                    modifier = Modifier.testTag("tutor_lang_toggle")
                )
                if (messages.isNotEmpty()) {
                    IconButton(onClick = onClearHistory, modifier = Modifier.testTag("tutor_clear_button")) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Clear chat")
                    }
                }
            }
        }

        // Chat Feed
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty() && streamState is TutorStreamState.Idle) {
                item {
                    // Hero Scan Card
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = RoyalNavy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(SaffronAmber.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.DocumentScanner,
                                        contentDescription = null,
                                        tint = SaffronAmber,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isHi) "प्रश्न स्कैन करें, तुरंत हल पाएँ" else "Scan Any Question, Get Instant Answer",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (isHi) "हर सूत्र, चित्र और चरण-दर-चरण हल इसी ऐप में"
                                        else "Step-by-step steps, formulas explained & visual diagrams",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { launchCameraScan() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SaffronAmber,
                                        contentColor = RoyalNavy
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("scan_camera_btn")
                                ) {
                                    Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isHi) "कैमरा स्कैन" else "Scan Photo", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { launchGalleryPick() },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("scan_gallery_btn")
                                ) {
                                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isHi) "गैलरी फोटो" else "Pick Image", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id.ifBlank { "${it.role}_${it.text.hashCode()}" } }) { msg ->
                val isUser = msg.role == "user"
                DoubtMessageBubble(
                    isUser = isUser,
                    text = msg.text,
                    isHi = isHi,
                    onSaveTxt = if (!isUser) {
                        {
                            val saved = SavedDoubtNotes.saveNote(
                                context = context,
                                titleHint = msg.text.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty(),
                                body = msg.text
                            )
                            savedNotes = SavedDoubtNotes.listNotes(context)
                            Toast.makeText(
                                context,
                                if (isHi) "सॉल्यूशन .txt फ़ाइल में सेव हुआ!" else "Saved as ${saved.fileName}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else null,
                    onShareTxt = if (!isUser) {
                        {
                            val saved = SavedDoubtNotes.saveNote(
                                context = context,
                                titleHint = msg.text.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty(),
                                body = msg.text
                            )
                            savedNotes = SavedDoubtNotes.listNotes(context)
                            SavedDoubtNotes.shareNoteText(context, saved)
                        }
                    } else null
                )
            }

            when (streamState) {
                is TutorStreamState.Loading -> {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = ScholarTeal
                                )
                                Text(
                                    text = if (isHi) "प्रश्न पढ़ा जा रहा है और सूत्र सहित हल बन रहा है…" else "Reading question & solving step by step…",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
                is TutorStreamState.Streaming -> {
                    item {
                        DoubtMessageBubble(
                            isUser = false,
                            text = streamState.partialText,
                            isHi = isHi,
                            onSaveTxt = null,
                            onShareTxt = null
                        )
                    }
                }
                is TutorStreamState.Error -> {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                Text(
                                    text = streamState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onClearError) {
                                    Text("OK")
                                }
                            }
                        }
                    }
                }
                TutorStreamState.Idle -> Unit
            }
        }

        // Quick prompt chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !isSending) { onSendPrompt(prompt, null) }
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 260.dp).padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Scanned Image Preview Strip
        val attached = pendingBitmap
        if (attached != null) {
            Surface(
                color = ScholarTeal.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, ScholarTeal.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        bitmap = attached.asImageBitmap(),
                        contentDescription = "Scanned question preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHi) "प्रश्न फोटो तैयार है!" else "Question photo ready!",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = ScholarTeal
                        )
                        Text(
                            text = if (isHi) "सीधे भेजें बटन दबाएँ या कुछ और लिखें" else "Tap Send for step-by-step answer & formulas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { pendingBitmap = null }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Remove photo")
                    }
                }
            }
        }

        // Bottom Composer with Camera + Gallery + Send
        Surface(
            tonalElevation = 3.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { launchCameraScan() },
                    enabled = !isSending,
                    modifier = Modifier.testTag("composer_camera_btn")
                ) {
                    Icon(Icons.Outlined.CameraAlt, contentDescription = "Scan with camera", tint = ScholarTeal)
                }
                IconButton(
                    onClick = { launchGalleryPick() },
                    enabled = !isSending,
                    modifier = Modifier.testTag("composer_gallery_btn")
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = "Pick question image", tint = MaterialTheme.colorScheme.primary)
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { if (it.length <= 2000) input = it },
                    placeholder = {
                        Text(
                            if (isHi) "प्रश्न लिखें या स्कैन करें…" else "Type or scan a question…",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).testTag("tutor_input_field")
                )
                val canSend = (input.isNotBlank() || pendingBitmap != null) && !isSending
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (canSend) ScholarTeal else MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                        .clickable(enabled = canSend) {
                            val toSend = input.trim()
                            val bmp = pendingBitmap
                            input = ""
                            pendingBitmap = null
                            onSendPrompt(toSend, bmp)
                        }
                        .testTag("tutor_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send doubt",
                        tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DoubtMessageBubble(
    isUser: Boolean,
    text: String,
    isHi: Boolean,
    onSaveTxt: (() -> Unit)?,
    onShareTxt: (() -> Unit)?,
) {
    val diagramRes = remember(text, isUser) {
        if (!isUser && text.length > 60) NcertChapterContent.diagramForDoubtTopic(text) else null
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            modifier = if (isUser) Modifier.widthIn(max = 300.dp) else Modifier.fillMaxWidth(0.95f)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isUser) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    FormattedDoubtText(text = text)

                    // Relevant inline visual diagram
                    if (diagramRes != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Image(
                                    painter = painterResource(diagramRes),
                                    contentDescription = "Visual explanation diagram",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                )
                                Text(
                                    text = if (isHi) "संबंधित चित्र सहायक" else "Visual Concept Reference",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Save / Share as .txt file
                    if (onSaveTxt != null && onShareTxt != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onSaveTxt,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("save_doubt_txt_btn")
                            ) {
                                Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isHi) ".txt सेव करें" else "Save .txt", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onShareTxt,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("share_doubt_txt_btn")
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isHi) "शेयर" else "Share", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormattedDoubtText(text: String) {
    val lines = remember(text) { text.split("\n") }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        lines.forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) {
                Spacer(Modifier.height(2.dp))
            } else {
                val isHeading = trimmed.startsWith("#") ||
                    (trimmed.startsWith("**") && trimmed.contains(":**")) ||
                    Regex("^\\d+\\.\\s*\\*\\*").containsMatchIn(trimmed)
                val clean = trimmed.replace("**", "").removePrefix("### ").removePrefix("## ").removePrefix("# ")
                val isFormulaLine = !isHeading &&
                    (clean.contains("=") || clean.contains("→") || clean.contains("√") || clean.contains("²")) &&
                    clean.length <= 120
                when {
                    isHeading -> {
                        Text(
                            text = clean,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ScholarTeal,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    isFormulaLine -> {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = clean,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    else -> {
                        Text(
                            text = clean,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedDoubtNotesView(
    notes: List<SavedDoubtNote>,
    openNote: SavedDoubtNote?,
    isHi: Boolean,
    onSelectNote: (SavedDoubtNote) -> Unit,
    onBack: () -> Unit,
    onShare: (SavedDoubtNote) -> Unit,
    onDelete: (SavedDoubtNote) -> Unit,
) {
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("saved_notes_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (openNote != null) openNote.fileName else if (isHi) "सेव किए गए डाउट नोट्स (.txt)" else "Saved Doubt Notes (.txt)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isHi) "इसी ऐप में ऑफ़लाइन सुरक्षित" else "Stored offline inside EduSphere",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (openNote != null) {
                    IconButton(onClick = { onShare(openNote) }) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share note")
                    }
                }
            }
        }

        if (openNote != null) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = openNote.content,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = JetBrainsMono,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else if (notes.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(44.dp), tint = ScholarTeal)
                    Text(
                        text = if (isHi) "अभी कोई .txt नोट सेव नहीं है" else "No saved .txt solutions yet",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isHi) "किसी भी उत्तर के नीचे '.txt सेव करें' बटन दबाएँ।" else "Tap 'Save .txt' under any doubt solution to read it offline anytime.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notes, key = { it.fileName }) { note ->
                    val dateStr = remember(note.timestampMs) {
                        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(note.timestampMs))
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectNote(note) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Outlined.Description, contentDescription = null, tint = ScholarTeal)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${note.fileName} • $dateStr",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onDelete(note) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}
