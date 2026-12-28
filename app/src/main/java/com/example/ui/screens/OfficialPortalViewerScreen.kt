package com.example.ui.screens

import android.annotation.SuppressLint
import android.net.http.SslError
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.core.CourseLanguage
import com.example.data.NcertBookCatalog
import com.example.data.NcertBookCatalog.LinkPreflightResult
import com.example.ui.theme.SuccessEmerald

private enum class PortalViewState {
    PREFLIGHT_CHECKING,
    READY_WEBVIEW,
    CERT_DATE_INVALID,
    UNAVAILABLE,
}

/**
 * In-app viewer strictly limited to verified official HTTPS NCERT government portals:
 * ncert.nic.in, epathshala.ncert.gov.in (and epathshala.nic.in), and diksha.gov.in.
 *
 * Performs a strict TLS pre-flight check before instantiating Chromium WebView so
 * invalid/expired/date-mismatched certificates (net_error -201) never trigger repeated
 * failing Chromium handshakes, while strictly enforcing handler?.cancel() on SSL errors.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun OfficialPortalViewerScreen(
    title: String,
    url: String,
    language: CourseLanguage,
    onBack: () -> Unit,
) {
    val isHi = language == CourseLanguage.HINDI
    val isSafeInitialUrl = remember(url) { NcertBookCatalog.isAllowedNcertUrl(url) }
    val hostLabel = remember(url) { url.removePrefix("https://").substringBefore("/") }

    var viewState by remember(url) {
        mutableStateOf(if (isSafeInitialUrl) PortalViewState.PREFLIGHT_CHECKING else PortalViewState.UNAVAILABLE)
    }
    var pageLoading by remember(url) { mutableStateOf(true) }
    var retryTick by remember(url) { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // Pre-flight HTTPS handshake check before creating WebView
    LaunchedEffect(url, retryTick) {
        if (!isSafeInitialUrl) {
            viewState = PortalViewState.UNAVAILABLE
            pageLoading = false
            return@LaunchedEffect
        }
        viewState = PortalViewState.PREFLIGHT_CHECKING
        pageLoading = true
        viewState = when (NcertBookCatalog.preflightOfficialUrl(url)) {
            LinkPreflightResult.VERIFIED_LIVE -> PortalViewState.READY_WEBVIEW
            LinkPreflightResult.CERT_DATE_ERROR -> PortalViewState.CERT_DATE_INVALID
            LinkPreflightResult.UNREACHABLE -> PortalViewState.UNAVAILABLE
        }
    }

    // Properly stop and destroy WebView when leaving the screen or switching state
    DisposableEffect(viewState) {
        onDispose {
            if (viewState == PortalViewState.READY_WEBVIEW) {
                webViewRef?.stopLoading()
                webViewRef?.destroy()
                webViewRef = null
            }
        }
    }

    BackHandler { onBack() }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("portal_viewer_back")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isHi) "वापस" else "Back"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Public,
                                contentDescription = null,
                                tint = SuccessEmerald,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = hostLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessEmerald,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            if (isSafeInitialUrl) {
                                retryTick++
                            }
                        },
                        modifier = Modifier.testTag("portal_viewer_reload")
                    ) {
                        Icon(
                            Icons.Outlined.Refresh,
                            contentDescription = if (isHi) "पुनः लोड" else "Reload"
                        )
                    }
                }
                if (viewState == PortalViewState.READY_WEBVIEW && pageLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        }

        when (viewState) {
            PortalViewState.PREFLIGHT_CHECKING -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = if (isHi) "सुरक्षित HTTPS कनेक्शन जाँचा जा रहा है…"
                            else "Verifying secure HTTPS connection…",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            PortalViewState.CERT_DATE_INVALID -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(46.dp)
                        )
                        Text(
                            text = if (isHi) "सुरक्षा प्रमाणपत्र की तिथि मेल नहीं खा रही"
                            else "SSL Certificate Date Mismatch",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isHi) {
                                "सुरक्षा कारणों से $hostLabel अभी नहीं खोला जा सका क्योंकि डिवाइस की तारीख़/समय या वेबसाइट का प्रमाणपत्र मान्य सीमा से बाहर है। कृपया अपने फ़ोन की तारीख़ और समय को Automatic सेट करें या EduSphere की ऑफ़लाइन किताब PDF पढ़ें।"
                            } else {
                                "For your security, $hostLabel could not be opened because its SSL certificate date does not match your device clock. Please verify Automatic Date & Time is enabled, or read EduSphere's built-in offline study PDFs."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = onBack,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(if (isHi) "वापस जाएँ" else "Back to Books")
                            }
                            Button(
                                onClick = { retryTick++ },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isHi) "पुनः प्रयास" else "Retry")
                            }
                        }
                    }
                }
            }

            PortalViewState.UNAVAILABLE -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            Icons.Outlined.CloudOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(46.dp)
                        )
                        Text(
                            text = if (isHi) "आधिकारिक पोर्टल अभी उपलब्ध नहीं है" else "Currently Unavailable",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isHi) {
                                "आधिकारिक वेबसाइट ($hostLabel) इस नेटवर्क पर अभी उपलब्ध नहीं है। आप बिना इंटरनेट के EduSphere की ऑफ़लाइन पुस्तकें और अध्याय तुरंत पढ़ सकते हैं!"
                            } else {
                                "The official portal ($hostLabel) isn't reachable on this network right now. You can read every chapter offline right inside EduSphere!"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onBack,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(if (isHi) "ऑफ़लाइन किताबें पढ़ें" else "Read Offline Books")
                            }
                            if (isSafeInitialUrl) {
                                OutlinedButton(
                                    onClick = { retryTick++ },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isHi) "पुनः प्रयास" else "Retry")
                                }
                            }
                        }
                    }
                }
            }

            PortalViewState.READY_WEBVIEW -> {
                AndroidView(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false
                            settings.allowFileAccess = false
                            settings.allowContentAccess = false
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                ): Boolean {
                                    val nextUrl = request?.url?.toString().orEmpty()
                                    return !NcertBookCatalog.isAllowedNcertUrl(nextUrl)
                                }

                                override fun onPageFinished(view: WebView?, pageUrl: String?) {
                                    pageLoading = false
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?,
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        view?.stopLoading()
                                        pageLoading = false
                                        viewState = PortalViewState.UNAVAILABLE
                                    }
                                }

                                override fun onReceivedSslError(
                                    view: WebView?,
                                    handler: SslErrorHandler?,
                                    error: SslError?,
                                ) {
                                    handler?.cancel()
                                    view?.stopLoading()
                                    pageLoading = false
                                    val primary = error?.primaryError
                                    viewState = if (
                                        primary == SslError.SSL_DATE_INVALID ||
                                        primary == SslError.SSL_EXPIRED ||
                                        primary == SslError.SSL_NOTYETVALID
                                    ) {
                                        PortalViewState.CERT_DATE_INVALID
                                    } else {
                                        PortalViewState.UNAVAILABLE
                                    }
                                }
                            }
                            webViewRef = this
                            loadUrl(url)
                        }
                    }
                )
            }
        }
    }
}
