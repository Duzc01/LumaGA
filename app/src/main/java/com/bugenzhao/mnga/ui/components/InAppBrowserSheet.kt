package com.bugenzhao.mnga.ui.components

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Step back through the WebView's own history first; dismiss the browser sheet
 * once at the root page so the underlying route stays intact until the next back.
 */
internal fun handleInAppBrowserBack(
    canGoBack: () -> Boolean,
    goBack: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (canGoBack()) {
        goBack()
    } else {
        onDismiss()
    }
}

/**
 * In-app WebView browser overlay for external links.
 * Intercepts system back presses so WebView history unwinds first and then the
 * overlay closes without leaking the back event to the underlying screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InAppBrowserSheet(uri: Uri, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val webView = remember { WebView(context) }
    var currentUrl by remember(uri) { mutableStateOf(uri.toString()) }
    var canGoBack by remember(uri) { mutableStateOf(false) }

    val navigateBack: () -> Unit = {
        handleInAppBrowserBack(
            canGoBack = webView::canGoBack,
            goBack = webView::goBack,
            onDismiss = onDismiss,
        )
    }

    // Intercept system back before NavHost so closing follows the page stack:
    // WebView history -> dismiss WebView -> previous in-app screen.
    BackHandler(enabled = true, onBack = navigateBack)

    DisposableEffect(webView) {
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                if (!url.isNullOrBlank()) currentUrl = url
                canGoBack = view?.canGoBack() == true
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                if (!url.isNullOrBlank()) currentUrl = url
                canGoBack = view?.canGoBack() == true
            }

            override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                if (!url.isNullOrBlank()) currentUrl = url
                canGoBack = view?.canGoBack() == true
            }
        }
        onDispose {
            webView.stopLoading()
            webView.webViewClient = WebViewClient()
            webView.destroy()
        }
    }

    LaunchedEffect(webView, uri) {
        currentUrl = uri.toString()
        canGoBack = false
        webView.loadUrl(uri.toString())
    }

    val activeUri = remember(currentUrl, uri) {
        runCatching { Uri.parse(currentUrl) }.getOrNull() ?: uri
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        activeUri.host ?: uri.host ?: "",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    if (canGoBack) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = null)
                        }
                    }
                    IconButton(onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, activeUri))
                        }
                        onDismiss()
                    }) {
                        Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
                    }
                },
            )
        },
    ) { padding ->
        AndroidView(
            factory = { webView },
            modifier = Modifier.fillMaxSize().padding(padding),
        )
    }
}
