package com.muvipattern.studio.ui.browser

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.muvipattern.studio.ui.Destination
import com.muvipattern.studio.ui.StudioViewModel
import com.muvipattern.studio.ui.settings.SettingsCategory
import com.muvipattern.studio.ui.settings.SettingsTarget
import com.muvipattern.studio.ui.theme.LiquidGlassPreset
import com.muvipattern.studio.ui.theme.Studio
import com.muvipattern.studio.ui.theme.liquidGlassChrome
import org.json.JSONArray
import java.io.ByteArrayInputStream

// Modern Chrome 131 User-Agents without `; wv)` so TikTok, Instagram & YouTube serve full web experiences
private const val MOBILE_UA =
    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
private const val DESKTOP_UA =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

private data class QuickSite(val name: String, val url: String, val tint: Color)

private val QUICK_SITES = listOf(
    QuickSite("YouTube", "https://m.youtube.com", Color(0xFFFF0033)),
    QuickSite("TikTok", "https://www.tiktok.com", Color(0xFF111111)),
    QuickSite("Instagram", "https://www.instagram.com", Color(0xFFE1306C)),
    QuickSite("Facebook", "https://m.facebook.com", Color(0xFF1877F2)),
    QuickSite("SoundCloud", "https://soundcloud.com", Color(0xFFFF5500)),
    QuickSite("X / Twitter", "https://x.com", Color(0xFF1D9BF0)),
    QuickSite("Reddit", "https://www.reddit.com", Color(0xFFFF4500)),
    QuickSite("Vimeo", "https://vimeo.com", Color(0xFF1AB7EA)),
    QuickSite("Bandcamp", "https://bandcamp.com", Color(0xFF629AA9)),
)

private enum class BrowserSheet { TABS, BOOKMARKS, HISTORY, SEARCH_ENGINE, DOWNLOAD_PICKER, CENTER_MENU, TOOLS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserTab(vm: StudioViewModel, bottomPadding: PaddingValues) {
    val controller = vm.browser
    val tab = controller.activeTab
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val isDark = Studio.colors.dark
    val headerBackdrop = rememberLayerBackdrop()

    var addressText by remember(tab.id) { mutableStateOf(tab.url) }
    LaunchedEffect(tab.url) { addressText = tab.url }

    var showMenu by remember { mutableStateOf(false) }
    var activeSheet by remember { mutableStateOf<BrowserSheet?>(null) }
    var findOpen by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }
    var fullscreenView by remember { mutableStateOf<View?>(null) }
    var showOmnibox by remember(tab.id) { mutableStateOf(true) }
    LaunchedEffect(tab.url) {
        if (tab.url.isBlank()) showOmnibox = true
    }

    fun sendToDownloader(targetUrl: String) {
        if (targetUrl.isBlank()) return
        vm.loadLink(targetUrl)
        vm.navigate(Destination.DOWNLOADS)
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Content layer captured into headerBackdrop for iOS-style Liquid Glass omnibox
        Column(Modifier.fillMaxSize().layerBackdrop(headerBackdrop)) {
            if (tab.url.isNotBlank() && showOmnibox) {
                Spacer(Modifier.height(if (findOpen) 118.dp else 64.dp))
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (tab.url.isBlank()) {
                    BrowserHomePage(
                        controller = controller,
                        onOpenUrl = { url -> tab.navigate(url, controller.searchEngine) },
                        onOpenBookmarks = { activeSheet = BrowserSheet.BOOKMARKS },
                        onOpenHistory = { activeSheet = BrowserSheet.HISTORY },
                        onOpenSearchEngine = { activeSheet = BrowserSheet.SEARCH_ENGINE },
                        onOpenTabs = { activeSheet = BrowserSheet.TABS },
                        onOpenMenu = { activeSheet = BrowserSheet.CENTER_MENU },
                        onBackOrExit = {
                            if (tab.canGoBack) tab.webView?.goBack()
                            else vm.navigate(Destination.HOME)
                        },
                        onForward = { tab.webView?.goForward() },
                        onHomeOrExit = { vm.navigate(Destination.HOME) },
                    )
                } else {
                    key(tab.id) {
                        BrowserWebView(
                            tab = tab,
                            adBlockEnabled = controller.adBlockEnabled,
                            forceDarkWeb = controller.forceDarkWeb,
                            onScrollToggleChrome = { visible -> showOmnibox = visible },
                            onRecordHistory = { title, pageUrl -> controller.recordHistory(title, pageUrl, tab.incognito) },
                            onInterceptDownload = { dlUrl ->
                                tab.addDetectedMedia(dlUrl, Uri.parse(dlUrl).lastPathSegment ?: "Download")
                                activeSheet = BrowserSheet.DOWNLOAD_PICKER
                            },
                            onOpenPopup = { popupUrl -> controller.newTab(incognito = tab.incognito, initialUrl = popupUrl) },
                            onEnterFullscreen = { view -> fullscreenView = view },
                            onExitFullscreen = { fullscreenView = null },
                        )
                    }
                }
            }
        }

        // Floating Liquid Glass Omnibox + Toolbar (shown when browsing web pages; auto-hides on scroll for full-screen content)
        if (tab.url.isNotBlank() && showOmnibox) Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .liquidGlassChrome(
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                    preset = LiquidGlassPreset.Overlay,
                    backdrop = headerBackdrop,
                    tint = if (tab.incognito) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceContainerLow,
                    isDark = isDark,
                )
                .padding(top = 6.dp, bottom = 6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                IconButton(
                    onClick = {
                        if (tab.canGoBack) tab.webView?.goBack() else if (tab.url.isNotBlank()) tab.goHome()
                    },
                    enabled = tab.canGoBack || tab.url.isNotBlank(),
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = { tab.webView?.goForward() },
                    enabled = tab.canGoForward,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = "Forward", modifier = Modifier.size(18.dp))
                }

                // Modern Address / Search Pill
                Surface(
                    shape = RoundedCornerShape(100),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f),
                    modifier = Modifier.weight(1f).heightIn(min = 42.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val icon = when {
                            tab.incognito -> Icons.Outlined.VisibilityOff
                            tab.url.startsWith("https://") -> Icons.Filled.Lock
                            tab.url.startsWith("http://") -> Icons.Outlined.LockOpen
                            else -> Icons.Outlined.Search
                        }
                        Icon(
                            icon,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = if (tab.url.startsWith("https://")) Studio.colors.success else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (addressText.isEmpty()) {
                                Text(
                                    "Search or enter URL",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                            BasicTextField(
                                value = addressText,
                                onValueChange = { addressText = it },
                                singleLine = true,
                                textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                keyboardActions = KeyboardActions(onGo = {
                                    focus.clearFocus()
                                    tab.navigate(addressText, controller.searchEngine)
                                }),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (addressText.isNotEmpty()) {
                            IconButton(
                                onClick = { addressText = "" },
                                modifier = Modifier.size(22.dp),
                            ) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear", modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }

                if (tab.url.isNotBlank()) {
                    IconButton(
                        onClick = { if (tab.loading) tab.webView?.stopLoading() else tab.webView?.reload() },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            if (tab.loading) Icons.Outlined.Close else Icons.Outlined.Refresh,
                            contentDescription = if (tab.loading) "Stop" else "Reload",
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }

                // Tab Switcher Badge Button
                IconButton(onClick = { activeSheet = BrowserSheet.TABS }, modifier = Modifier.size(36.dp)) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        border = BorderStroke(1.75.dp, MaterialTheme.colorScheme.onSurface),
                        color = Color.Transparent,
                        modifier = Modifier.size(20.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                "${controller.tabs.size}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                // Overflow Menu
                Box {
                    IconButton(onClick = { showMenu = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Outlined.MoreVert, contentDescription = "Browser menu", modifier = Modifier.size(19.dp))
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Home") },
                            leadingIcon = { Icon(Icons.Outlined.Home, null) },
                            onClick = { showMenu = false; tab.goHome() },
                        )
                        DropdownMenuItem(
                            text = { Text("New private tab") },
                            leadingIcon = { Icon(Icons.Outlined.VisibilityOff, null) },
                            onClick = { showMenu = false; controller.newTab(incognito = true) },
                        )
                        DropdownMenuItem(
                            text = { Text(if (controller.isBookmarked(tab.url)) "Remove bookmark" else "Bookmark page") },
                            leadingIcon = { Icon(if (controller.isBookmarked(tab.url)) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder, null) },
                            enabled = tab.url.isNotBlank(),
                            onClick = {
                                showMenu = false
                                controller.toggleBookmark(tab.title, tab.url)
                                vm.say(if (controller.isBookmarked(tab.url)) "Bookmarked" else "Bookmark removed")
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Bookmarks (${controller.bookmarks.size})") },
                            leadingIcon = { Icon(Icons.Outlined.BookmarkBorder, null) },
                            onClick = { showMenu = false; activeSheet = BrowserSheet.BOOKMARKS },
                        )
                        DropdownMenuItem(
                            text = { Text("History") },
                            leadingIcon = { Icon(Icons.Outlined.History, null) },
                            onClick = { showMenu = false; activeSheet = BrowserSheet.HISTORY },
                        )
                        DropdownMenuItem(
                            text = { Text("Ad & Tracker Shield: ${if (controller.adBlockEnabled) "On" else "Off"}") },
                            leadingIcon = { Icon(Icons.Outlined.Shield, null) },
                            onClick = {
                                showMenu = false
                                controller.toggleAdBlock()
                                tab.webView?.reload()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(if (tab.desktopMode) "Mobile site" else "Desktop site") },
                            leadingIcon = { Icon(Icons.Outlined.DesktopWindows, null) },
                            enabled = tab.url.isNotBlank(),
                            onClick = {
                                showMenu = false
                                tab.desktopMode = !tab.desktopMode
                                tab.webView?.settings?.userAgentString = if (tab.desktopMode) DESKTOP_UA else MOBILE_UA
                                tab.webView?.reload()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Dark web pages: ${if (controller.forceDarkWeb) "On" else "Off"}") },
                            leadingIcon = { Icon(Icons.Outlined.DarkMode, null) },
                            onClick = {
                                showMenu = false
                                controller.toggleForceDarkWeb()
                                tab.webView?.reload()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Find in page") },
                            leadingIcon = { Icon(Icons.Outlined.FindInPage, null) },
                            enabled = tab.url.isNotBlank(),
                            onClick = { showMenu = false; findOpen = !findOpen },
                        )
                        DropdownMenuItem(
                            text = { Text("Search engine (${controller.searchEngine.label})") },
                            leadingIcon = { Icon(Icons.Outlined.Search, null) },
                            onClick = { showMenu = false; activeSheet = BrowserSheet.SEARCH_ENGINE },
                        )
                        if (tab.url.isNotBlank()) {
                            DropdownMenuItem(
                                text = { Text("Copy link") },
                                leadingIcon = { Icon(Icons.Outlined.ContentCopy, null) },
                                onClick = {
                                    showMenu = false
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("URL", tab.url))
                                    vm.say("Link copied")
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Share") },
                                leadingIcon = { Icon(Icons.Outlined.Share, null) },
                                onClick = {
                                    showMenu = false
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, tab.url)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share link"))
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Open in external browser") },
                                leadingIcon = { Icon(Icons.AutoMirrored.Outlined.OpenInNew, null) },
                                onClick = {
                                    showMenu = false
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(tab.url))) }
                                },
                            )
                        }
                    }
                }
            }

            if (tab.loading && tab.progress > 0f && tab.progress < 1f) {
                LinearProgressIndicator(
                    progress = { tab.progress },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(2.dp),
                )
            }

            AnimatedVisibility(visible = findOpen) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Outlined.FindInPage, null, modifier = Modifier.size(18.dp))
                    Surface(
                        shape = RoundedCornerShape(100),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier.weight(1f),
                    ) {
                        BasicTextField(
                            value = findQuery,
                            onValueChange = { q ->
                                findQuery = q
                                if (q.isNotBlank()) tab.webView?.findAllAsync(q) else tab.webView?.clearMatches()
                            },
                            singleLine = true,
                            textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                    IconButton(onClick = { tab.webView?.findNext(false) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.KeyboardArrowUp, "Previous match", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { tab.webView?.findNext(true) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.KeyboardArrowDown, "Next match", modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = {
                            findOpen = false
                            findQuery = ""
                            tab.webView?.clearMatches()
                        },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(Icons.Outlined.Close, "Close find", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Compact floating pill when omnibox is auto-hidden in fullscreen web browsing
        if (tab.url.isNotBlank() && !showOmnibox) {
            Surface(
                shape = RoundedCornerShape(100),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 12.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { if (tab.canGoBack) tab.webView?.goBack() else tab.goHome() },
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { showOmnibox = true }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Outlined.Search, contentDescription = "Show address bar", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { tab.goHome() }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Outlined.Home, contentDescription = "Browser home", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Floating Download Action Pill when video/media is visible or detected in the browser
        val showDownloadButton = tab.url.isNotBlank() && (
            tab.mediaPlaying ||
                tab.detectedMedia.isNotEmpty() ||
                tab.url.contains("tiktok.com") ||
                tab.url.contains("youtube.com") ||
                tab.url.contains("instagram.com") ||
                tab.url.contains("facebook.com") ||
                tab.url.contains("fb.watch")
            )
        if (showDownloadButton) {
            Surface(
                onClick = {
                    if (tab.detectedMedia.isEmpty()) sendToDownloader(tab.url)
                    else activeSheet = BrowserSheet.DOWNLOAD_PICKER
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 20.dp)
                    .size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (tab.detectedMedia.isNotEmpty()) {
                        BadgedBox(badge = { Badge { Text("${tab.detectedMedia.size}") } }) {
                            Icon(Icons.Filled.Download, contentDescription = "Download", modifier = Modifier.size(20.dp))
                        }
                    } else {
                        Icon(Icons.Filled.Download, contentDescription = "Download", modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Fullscreen WebChrome video overlay
        fullscreenView?.let { fsView ->
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                AndroidView(factory = { fsView }, modifier = Modifier.fillMaxSize())
            }
        }
    }

    // Bottom Sheets
    when (activeSheet) {
        BrowserSheet.TABS -> ModalBottomSheet(onDismissRequest = { activeSheet = null }) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Tabs (${controller.tabs.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Row {
                        TextButton(onClick = { controller.newTab(incognito = true); activeSheet = null }) {
                            Icon(Icons.Outlined.VisibilityOff, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Private")
                        }
                        TextButton(onClick = { controller.newTab(incognito = false); activeSheet = null }) {
                            Icon(Icons.Outlined.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New tab")
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(max = 380.dp)) {
                    itemsIndexed(controller.tabs, key = { _, t -> t.id }) { index, item ->
                        val selected = index == controller.activeIndex
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable {
                                controller.selectTab(index)
                                activeSheet = null
                            },
                        ) {
                            Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (item.incognito) Icons.Outlined.VisibilityOff else Icons.Outlined.Public,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        item.title.ifBlank { "New Tab" },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                    if (item.url.isNotBlank()) {
                                        Text(
                                            item.url,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                IconButton(onClick = { controller.closeTab(index) }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Close tab", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }

        BrowserSheet.BOOKMARKS -> ModalBottomSheet(onDismissRequest = { activeSheet = null }) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("Bookmarks", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (controller.bookmarks.isEmpty()) {
                    Text(
                        "No bookmarks yet. Open the menu on any page and tap Bookmark page.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.heightIn(max = 380.dp)) {
                        items(controller.bookmarks, key = { it.id }) { b ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable {
                                    tab.navigate(b.url, controller.searchEngine)
                                    activeSheet = null
                                }.padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.Bookmark, null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(b.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                                    Text(b.url, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { controller.removeBookmark(b.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove bookmark", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }

        BrowserSheet.HISTORY -> ModalBottomSheet(onDismissRequest = { activeSheet = null }) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (controller.history.isNotEmpty()) {
                        TextButton(onClick = { controller.clearHistory() }) { Text("Clear all") }
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (controller.history.isEmpty()) {
                    Text(
                        "No browsing history yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.heightIn(max = 380.dp)) {
                        items(controller.history, key = { it.id }) { h ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable {
                                    tab.navigate(h.url, controller.searchEngine)
                                    activeSheet = null
                                }.padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Outlined.History, null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(h.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                                    Text(h.url, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }

        BrowserSheet.SEARCH_ENGINE -> ModalBottomSheet(onDismissRequest = { activeSheet = null }) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("Search engine", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                SearchEngine.entries.forEach { engine ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable {
                            controller.chooseSearchEngine(engine)
                            activeSheet = null
                        }.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = controller.searchEngine == engine, onClick = {
                            controller.chooseSearchEngine(engine)
                            activeSheet = null
                        })
                        Spacer(Modifier.width(8.dp))
                        Text(engine.label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }

        BrowserSheet.DOWNLOAD_PICKER -> ModalBottomSheet(onDismissRequest = { activeSheet = null }) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("Download with MUVI", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                val showPageDownload = tab.detectedMedia.isEmpty() && !isBareSocialHome(tab.url)
                if (showPageDownload) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable {
                            activeSheet = null
                            sendToDownloader(tab.url)
                        },
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Download, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Download current page", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Text(tab.url, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                if (tab.detectedMedia.isNotEmpty()) {
                    if (showPageDownload) Spacer(Modifier.height(14.dp))
                    Text("Detected media streams (${tab.detectedMedia.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(max = 260.dp)) {
                        items(tab.detectedMedia, key = { it.url }) { item ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable {
                                    activeSheet = null
                                    if (item.permalinkUrl.isNotBlank()) {
                                        sendToDownloader(item.permalinkUrl)
                                    } else {
                                        val ref = item.refererUrl.ifBlank { tab.url }
                                        val ua = if (tab.desktopMode) DESKTOP_UA else MOBILE_UA
                                        val cookies = CookieManager.getInstance().getCookie(ref.ifBlank { item.url })
                                        vm.engine.enqueueBrowserMedia(
                                            title = item.label,
                                            streamUrl = item.url,
                                            referer = ref,
                                            userAgent = ua,
                                            cookies = cookies,
                                            space = vm.targetSpace(ref, null),
                                        )
                                        vm.say("Added to Downloads", "View") { vm.navigate(Destination.DOWNLOADS) }
                                    }
                                },
                            ) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Download, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                                        Text(
                                            item.permalinkUrl.ifBlank { item.url },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }

        BrowserSheet.CENTER_MENU -> ModalBottomSheet(
            onDismissRequest = { activeSheet = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = null,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Row 1: Bookmarks (Teal), History (Amber), Downloads (Blue), Themes (Pink), Tools (Purple)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    MenuCircleItem("Bookmarks", Icons.Filled.Bookmark, Color(0xFF00C49A)) {
                        activeSheet = BrowserSheet.BOOKMARKS
                    }
                    MenuCircleItem("History", Icons.Outlined.Schedule, Color(0xFFFFC107)) {
                        activeSheet = BrowserSheet.HISTORY
                    }
                    MenuCircleItem("Downloads", Icons.Filled.Download, Color(0xFF448AFF)) {
                        activeSheet = null
                        vm.navigate(Destination.DOWNLOADS)
                    }
                    MenuCircleItem("Themes", Icons.Outlined.Checkroom, Color(0xFFFF4081)) {
                        activeSheet = null
                        vm.openSettings(SettingsTarget(SettingsCategory.APPEARANCE))
                    }
                    MenuCircleItem("Tools", Icons.Outlined.Build, Color(0xFF8B5CF6)) {
                        activeSheet = BrowserSheet.TOOLS
                    }
                }

                // Row 2: Add to Bookmarks, Night, Refresh, Share (+ 1 spacer)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val hasPage = tab.url.isNotBlank()
                    val isBookmarked = controller.isBookmarked(tab.url)
                    MenuOutlineItem(
                        label = if (isBookmarked) "Bookmarked" else "Add to\nBookmarks",
                        icon = if (isBookmarked) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        enabled = hasPage,
                    ) {
                        controller.toggleBookmark(tab.title, tab.url)
                        vm.say(if (controller.isBookmarked(tab.url)) "Added to Bookmarks" else "Removed from Bookmarks")
                        activeSheet = null
                    }
                    MenuOutlineItem(
                        label = if (controller.forceDarkWeb) "Night On" else "Night",
                        icon = Icons.Outlined.DarkMode,
                        enabled = true,
                    ) {
                        controller.toggleForceDarkWeb()
                        tab.webView?.reload()
                        activeSheet = null
                    }
                    MenuOutlineItem(
                        label = "Refresh",
                        icon = Icons.Outlined.Refresh,
                        enabled = hasPage,
                    ) {
                        tab.webView?.reload()
                        activeSheet = null
                    }
                    MenuOutlineItem(
                        label = "Share",
                        icon = Icons.Outlined.Share,
                        enabled = true,
                    ) {
                        activeSheet = null
                        val shareText = tab.url.ifBlank { "https://github.com/muvipattern/MUVI" }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share"))
                    }
                    Spacer(Modifier.weight(1f))
                }

                HorizontalDivider(color = Studio.colors.separator)

                // Footer: Settings | Collapse (v) | Exit Browser
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = {
                        activeSheet = null
                        vm.navigate(Destination.SETTINGS)
                    }) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings", modifier = Modifier.size(24.dp))
                    }
                    IconButton(onClick = { activeSheet = null }) {
                        Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Close", modifier = Modifier.size(26.dp))
                    }
                    IconButton(onClick = {
                        activeSheet = null
                        vm.navigate(Destination.HOME)
                    }) {
                        Icon(Icons.Outlined.PowerSettingsNew, contentDescription = "Exit Browser", modifier = Modifier.size(24.dp))
                    }
                }
            }
        }

        BrowserSheet.TOOLS -> ModalBottomSheet(onDismissRequest = { activeSheet = null }) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Browser Tools", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Surface(
                    onClick = {
                        controller.toggleAdBlock()
                        tab.webView?.reload()
                        activeSheet = null
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Shield, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text("Ad & Tracker Shield", modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                        Switch(checked = controller.adBlockEnabled, onCheckedChange = { controller.toggleAdBlock(); tab.webView?.reload() })
                    }
                }
                Surface(
                    onClick = {
                        tab.desktopMode = !tab.desktopMode
                        tab.webView?.settings?.userAgentString = if (tab.desktopMode) DESKTOP_UA else MOBILE_UA
                        tab.webView?.reload()
                        activeSheet = null
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.DesktopWindows, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text("Desktop Site", modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                        Switch(checked = tab.desktopMode, onCheckedChange = null)
                    }
                }
                Surface(
                    onClick = {
                        activeSheet = null
                        controller.newTab(incognito = true)
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.VisibilityOff, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text("New Private Tab", fontWeight = FontWeight.Medium)
                    }
                }
                Surface(
                    onClick = { activeSheet = BrowserSheet.SEARCH_ENGINE },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Search, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text("Search Engine (${controller.searchEngine.label})", fontWeight = FontWeight.Medium)
                    }
                }
                if (tab.url.isNotBlank()) {
                    Surface(
                        onClick = { activeSheet = null; findOpen = true },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.FindInPage, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text("Find in Page", fontWeight = FontWeight.Medium)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }

        null -> Unit
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.MenuCircleItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier.size(48.dp).clip(CircleShape).background(color),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Text(label, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.MenuOutlineItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val alpha = if (enabled) 1f else 0.38f
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
            modifier = Modifier.size(26.dp),
        )
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
            textAlign = TextAlign.Center,
            lineHeight = 14.sp,
            maxLines = 2,
        )
    }
}

private data class DialTile(
    val name: String,
    val badge: String,
    val bg: Color,
    val fg: Color,
    val url: String? = null,
    val folderItems: List<QuickSite>? = null,
)

private val SPEED_DIAL_ROWS: List<List<DialTile>> = listOf(
    listOf(
        DialTile("FB", "f", Color(0xFF1877F2), Color.White, "https://m.facebook.com"),
        DialTile("Google", "G", Color(0xFFFFFFFF), Color(0xFF4285F4), "https://www.google.com"),
        DialTile("Youtube", "▶", Color(0xFFFF0000), Color.White, "https://m.youtube.com"),
        DialTile("Twitter", "𝕏", Color(0xFF1DA1F2), Color.White, "https://x.com"),
        DialTile("TikTok", "♪", Color(0xFF111111), Color.White, "https://www.tiktok.com"),
    ),
    listOf(
        DialTile("Wiki", "W", Color(0xFFF5F5F5), Color(0xFF111111), "https://en.m.wikipedia.org"),
        DialTile("Insta", "◎", Color(0xFFE1306C), Color.White, "https://www.instagram.com"),
        DialTile("Music", "☁", Color(0xFFFF5500), Color.White, "https://soundcloud.com"),
        DialTile("Yahoo", "Y", Color(0xFF6001D2), Color.White, "https://www.yahoo.com"),
        DialTile("Reddit", "R", Color(0xFFFF4500), Color.White, "https://www.reddit.com"),
    ),
    listOf(
        DialTile("IMDb", "IMDb", Color(0xFFF5C518), Color(0xFF111111), "https://m.imdb.com"),
        DialTile(
            "Music &...", "", Color(0xFFF2F2F7), Color(0xFF111111),
            folderItems = listOf(
                QuickSite("YouTube", "https://m.youtube.com", Color(0xFFFF0033)),
                QuickSite("SoundCloud", "https://soundcloud.com", Color(0xFFFF5500)),
                QuickSite("Bandcamp", "https://bandcamp.com", Color(0xFF629AA9)),
                QuickSite("Vimeo", "https://vimeo.com", Color(0xFF1AB7EA)),
            ),
        ),
        DialTile(
            "Social", "", Color(0xFFF2F2F7), Color(0xFF111111),
            folderItems = listOf(
                QuickSite("TikTok", "https://www.tiktok.com", Color(0xFF111111)),
                QuickSite("Instagram", "https://www.instagram.com", Color(0xFFE1306C)),
                QuickSite("Facebook", "https://m.facebook.com", Color(0xFF1877F2)),
                QuickSite("X / Twitter", "https://x.com", Color(0xFF1D9BF0)),
            ),
        ),
        DialTile(
            "Sports", "", Color(0xFFF2F2F7), Color(0xFF111111),
            folderItems = listOf(
                QuickSite("Goal", "https://www.goal.com", Color(0xFF0A1D2C)),
                QuickSite("BBC Sport", "https://www.bbc.com/sport", Color(0xFF111111)),
                QuickSite("ESPN", "https://www.espn.com", Color(0xFFD00000)),
                QuickSite("Reddit", "https://www.reddit.com/r/sports", Color(0xFFFF4500)),
            ),
        ),
        DialTile(
            "Shopping", "", Color(0xFFF2F2F7), Color(0xFF111111),
            folderItems = listOf(
                QuickSite("Amazon", "https://www.amazon.com", Color(0xFFFF9900)),
                QuickSite("eBay", "https://www.ebay.com", Color(0xFF0064D2)),
                QuickSite("AliExpress", "https://m.aliexpress.com", Color(0xFFE62E04)),
                QuickSite("Etsy", "https://www.etsy.com", Color(0xFFF16521)),
            ),
        ),
    ),
)

private val TOPSITES = listOf(
    DialTile("BBC", "BBC", Color(0xFF111111), Color.White, "https://www.bbc.com"),
    DialTile("Goal", "GOAL", Color(0xFF0A1D2C), Color.White, "https://www.goal.com"),
    DialTile("YouTube", "▶", Color(0xFFFF0000), Color.White, "https://m.youtube.com"),
    DialTile("TikTok", "♪", Color(0xFF111111), Color.White, "https://www.tiktok.com"),
    DialTile("Instagram", "◎", Color(0xFFE1306C), Color.White, "https://www.instagram.com"),
    DialTile("Amazon", "a", Color(0xFF232F3E), Color(0xFFFF9900), "https://www.amazon.com"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BrowserHomePage(
    controller: BrowserController,
    onOpenUrl: (String) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSearchEngine: () -> Unit,
    onOpenTabs: () -> Unit,
    onOpenMenu: () -> Unit,
    onBackOrExit: () -> Unit,
    onForward: () -> Unit,
    onHomeOrExit: () -> Unit,
) {
    val tab = controller.activeTab
    val focus = LocalFocusManager.current
    var searchDraft by remember { mutableStateOf("") }
    var openFolder by remember { mutableStateOf<DialTile?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Exact Search or Enter URL Outlined Pill Bar
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .clickable(onClick = onOpenSearchEngine),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                controller.searchEngine.label.take(1),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF4285F4),
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (searchDraft.isEmpty()) {
                                Text(
                                    "Search or Enter URL",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            BasicTextField(
                                value = searchDraft,
                                onValueChange = { searchDraft = it },
                                singleLine = true,
                                textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                keyboardActions = KeyboardActions(onGo = {
                                    focus.clearFocus()
                                    if (searchDraft.isNotBlank()) onOpenUrl(searchDraft)
                                }),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        IconButton(
                            onClick = {
                                focus.clearFocus()
                                if (searchDraft.isNotBlank()) onOpenUrl(searchDraft)
                            },
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(Icons.Outlined.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // 5-Column Speed Dial Grid (exact 3 rows x 5 cols)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SPEED_DIAL_ROWS.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            row.forEach { tile ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            if (tile.folderItems != null) openFolder = tile
                                            else tile.url?.let(onOpenUrl)
                                        }
                                        .padding(vertical = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    if (tile.folderItems != null) {
                                        // 2x2 Folder Icon Tile
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                            modifier = Modifier.size(50.dp),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                                                    tile.folderItems.take(2).forEach { sub ->
                                                        Box(
                                                            modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(5.dp)).background(sub.tint),
                                                            contentAlignment = Alignment.Center,
                                                        ) {
                                                            Text(sub.name.take(1), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                        }
                                                    }
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                                                    tile.folderItems.drop(2).take(2).forEach { sub ->
                                                        Box(
                                                            modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(5.dp)).background(sub.tint),
                                                            contentAlignment = Alignment.Center,
                                                        ) {
                                                            Text(sub.name.take(1), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = tile.bg,
                                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                            modifier = Modifier.size(50.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    tile.badge,
                                                    fontSize = if (tile.badge.length > 2) 12.sp else 22.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = tile.fg,
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        tile.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Topsites Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(16.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0xFFFFB300)),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Topsites",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = onOpenMenu, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Outlined.MoreVert, contentDescription = "More", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    TOPSITES.chunked(3).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { site ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { site.url?.let(onOpenUrl) }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier.size(24.dp).clip(RoundedCornerShape(6.dp)).background(site.bg),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            site.badge.take(2),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = site.fg,
                                        )
                                    }
                                    Text(
                                        site.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Most Visited Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(16.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0xFFFFB300)),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Most Visited",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = onOpenHistory, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Outlined.MoreVert, contentDescription = "History", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (controller.history.isEmpty()) {
                        Text(
                            "Sites you visit frequently will appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        controller.history.take(6).chunked(3).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { entry ->
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onOpenUrl(entry.url) }
                                            .padding(vertical = 6.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(Icons.Outlined.Public, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                        Text(
                                            entry.title.ifBlank { entry.url },
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        }

        // Centered Circular Heart (Bookmarks) button above Bottom Bar
        Box(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                onClick = onOpenBookmarks,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                shadowElevation = 2.dp,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Outlined.FavoriteBorder,
                        contentDescription = "Bookmarks",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        // Full-Page Browser Bottom Navigation Bar (<  >  ≡  [1]  ⌂)
        HorizontalDivider(color = Studio.colors.separator)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBackOrExit) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onForward, enabled = tab.canGoForward) {
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = "Forward", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onOpenMenu) {
                Icon(Icons.Outlined.Menu, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onSurface)
            }
            IconButton(onClick = onOpenTabs) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.75.dp, MaterialTheme.colorScheme.onSurface),
                    color = Color.Transparent,
                    modifier = Modifier.size(20.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("${controller.tabs.size}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            IconButton(onClick = onHomeOrExit) {
                Icon(Icons.Outlined.Home, contentDescription = "Home", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }

    // Folder Sheet when tapping a 2x2 Speed Dial folder
    openFolder?.let { folder ->
        ModalBottomSheet(onDismissRequest = { openFolder = null }) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(folder.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    folder.folderItems.orEmpty().forEach { site ->
                        Column(
                            modifier = Modifier.width(72.dp).clip(RoundedCornerShape(14.dp)).clickable {
                                openFolder = null
                                onOpenUrl(site.url)
                            }.padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(site.tint),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(site.name.take(1), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Text(site.name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun BrowserWebView(
    tab: BrowserTabState,
    adBlockEnabled: Boolean,
    forceDarkWeb: Boolean,
    onScrollToggleChrome: (Boolean) -> Unit,
    onRecordHistory: (String, String) -> Unit,
    onInterceptDownload: (String) -> Unit,
    onOpenPopup: (String) -> Unit,
    onEnterFullscreen: (View) -> Unit,
    onExitFullscreen: () -> Unit,
) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                setOnScrollChangeListener { _, _, scrollY, _, oldScrollY ->
                    val dy = scrollY - oldScrollY
                    if (dy > 24 && scrollY > 80) onScrollToggleChrome(false)
                    else if (dy < -24 || scrollY <= 16) onScrollToggleChrome(true)
                }
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true // Required by TikTok, Instagram & modern web apps
                    databaseEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    builtInZoomControls = true
                    displayZoomControls = false
                    allowContentAccess = true
                    javaScriptCanOpenWindowsAutomatically = true
                    setSupportMultipleWindows(true)
                    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                    userAgentString = if (tab.desktopMode) DESKTOP_UA else MOBILE_UA
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        isAlgorithmicDarkeningAllowed = forceDarkWeb
                    }
                }
                CookieManager.getInstance().setAcceptCookie(true)
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                addJavascriptInterface(
                    object {
                        @JavascriptInterface
                        fun onMediaState(playing: Boolean, mediaUrl: String?, permalinkUrl: String?, titleHint: String?) {
                            post {
                                tab.mediaPlaying = playing
                                if (playing && !mediaUrl.isNullOrBlank() && mediaUrl.startsWith("http")) {
                                    val cleanTitle = titleHint?.trim()?.takeIf { it.isNotBlank() }
                                        ?: Uri.parse(mediaUrl).lastPathSegment?.takeIf { it.isNotBlank() }
                                        ?: "Video stream"
                                    tab.addDetectedMedia(
                                        mediaUrl = mediaUrl,
                                        label = cleanTitle,
                                        refererUrl = url ?: tab.url,
                                        permalinkUrl = permalinkUrl?.takeIf { it.startsWith("http") }.orEmpty(),
                                    )
                                }
                            }
                        }
                    },
                    "MuviBrowserBridge",
                )

                val injectPlaybackMonitor = { view: WebView? ->
                    view?.evaluateJavascript(
                        """
                        (function(){
                          function findPermalink(el){
                            var cur = el;
                            for (var step = 0; step < 8 && cur; step++) {
                              if (cur.querySelectorAll) {
                                var links = cur.querySelectorAll('a[href]');
                                for (var j = 0; j < links.length; j++) {
                                  var href = links[j].href || '';
                                  if (href.indexOf('/video/') !== -1 || href.indexOf('/reel/') !== -1 || href.indexOf('/watch') !== -1 || href.indexOf('/status/') !== -1) {
                                    return href;
                                  }
                                }
                              }
                              cur = cur.parentElement;
                            }
                            return '';
                          }
                          function report(){
                            var els = document.querySelectorAll('video,audio');
                            var activeSrc = '';
                            var permalink = '';
                            var titleHint = '';
                            var hasMedia = false;
                            for (var i = 0; i < els.length; i++) {
                              var el = els[i];
                              var r = el.getBoundingClientRect ? el.getBoundingClientRect() : null;
                              var visible = r && r.height > 60 && r.bottom > 0 && r.top < window.innerHeight;
                              if ((!el.paused && !el.ended && el.readyState > 1) || (visible && (el.currentSrc || el.src || el.readyState >= 1))) {
                                hasMedia = true;
                                activeSrc = el.currentSrc || el.src || '';
                                permalink = findPermalink(el);
                                titleHint = document.title || '';
                                break;
                              }
                            }
                            if (window.MuviBrowserBridge) {
                              window.MuviBrowserBridge.onMediaState(hasMedia, activeSrc, permalink, titleHint);
                            }
                          }
                          function dismissSocialNags(){
                            var h = location.hostname || '';
                            if (h.indexOf('tiktok.com') !== -1 || h.indexOf('instagram.com') !== -1 || h.indexOf('facebook.com') !== -1) {
                              var btns = document.querySelectorAll('button,a,[role="button"]');
                              for (var i = 0; i < btns.length; i++) {
                                var txt = (btns[i].innerText || '').trim().toLowerCase();
                                if (txt === 'not now' || txt === 'continue on web' || txt === 'stay on web') {
                                  btns[i].click();
                                }
                              }
                            }
                          }
                          if (!window.__muviMediaHooked) {
                            window.__muviMediaHooked = true;
                            ['playing', 'play', 'pause', 'ended', 'emptied', 'loadeddata', 'scroll'].forEach(function(evt){
                              document.addEventListener(evt, function(){ setTimeout(report, 100); }, true);
                            });
                            if (window.MutationObserver) {
                              new MutationObserver(function(){ setTimeout(function(){ report(); dismissSocialNags(); }, 250); })
                                .observe(document.documentElement || document.body, { childList: true, subtree: true });
                            }
                          }
                          report();
                          dismissSocialNags();
                        })();
                        """.trimIndent(),
                        null,
                    )
                }

                webChromeClient = object : WebChromeClient() {
                    private var customCallback: CustomViewCallback? = null

                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        tab.progress = newProgress / 100f
                    }

                    override fun onReceivedTitle(view: WebView?, title: String?) {
                        if (!title.isNullOrBlank()) tab.title = title
                    }

                    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                        customCallback = callback
                        if (view != null) {
                            view.layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                            onEnterFullscreen(view)
                        }
                    }

                    override fun onHideCustomView() {
                        customCallback?.onCustomViewHidden()
                        customCallback = null
                        onExitFullscreen()
                    }

                    override fun onCreateWindow(view: WebView?, isDialog: Boolean, isUserGesture: Boolean, resultMsg: Message?): Boolean {
                        val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                        val popupWebView = WebView(context).apply {
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(v: WebView?, req: WebResourceRequest?): Boolean {
                                    val u = req?.url?.toString().orEmpty()
                                    if ((u.startsWith("http://") || u.startsWith("https://")) && !isAppHijackUrl(u, req?.url?.host)) {
                                        onOpenPopup(u)
                                    }
                                    destroy()
                                    return true
                                }
                            }
                        }
                        transport.webView = popupWebView
                        resultMsg.sendToTarget()
                        return true
                    }
                }

                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                        val reqUrl = request?.url?.toString() ?: return false
                        val host = request.url?.host
                        if (reqUrl.startsWith("http://") || reqUrl.startsWith("https://")) {
                            // Block TikTok/social AppsFlyer onelink.me & app-store redirects after scrolling
                            if (isAppHijackUrl(reqUrl, host)) return true
                            return false
                        }
                        // Prevent TikTok / Instagram / YouTube intent:// or custom schemes from crashing WebView with ERR_UNKNOWN_URL_SCHEME
                        if (reqUrl.startsWith("intent://")) {
                            runCatching {
                                val parsed = Intent.parseUri(reqUrl, Intent.URI_INTENT_SCHEME)
                                val fallback = parsed.getStringExtra("browser_fallback_url")
                                if (!fallback.isNullOrBlank() && (fallback.startsWith("http://") || fallback.startsWith("https://"))) {
                                    view?.loadUrl(fallback)
                                }
                            }
                        }
                        return true
                    }

                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        tab.loading = true
                        tab.mediaPlaying = false
                        tab.blockedAdsCount = 0
                        tab.detectedMedia.clear()
                        if (!url.isNullOrBlank()) tab.url = url
                        tab.canGoBack = view?.canGoBack() == true
                        tab.canGoForward = view?.canGoForward() == true
                    }

                    override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                        super.doUpdateVisitedHistory(view, url, isReload)
                        if (!url.isNullOrBlank() && url != tab.url) {
                            tab.url = url
                            tab.detectedMedia.clear()
                            onRecordHistory(tab.title, url)
                        }
                        injectPlaybackMonitor(view)
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        tab.loading = false
                        tab.progress = 1f
                        if (!url.isNullOrBlank()) {
                            tab.url = url
                            onRecordHistory(tab.title, url)
                        }
                        tab.canGoBack = view?.canGoBack() == true
                        tab.canGoForward = view?.canGoForward() == true
                        injectPlaybackMonitor(view)

                        view?.evaluateJavascript(
                            """
                            (function(){
                              var out = [];
                              document.querySelectorAll('video,audio,source').forEach(function(el){
                                var s = el.currentSrc || el.src;
                                if (s && s.startsWith('http')) out.push(s);
                              });
                              return JSON.stringify(out);
                            })();
                            """.trimIndent()
                        ) { raw ->
                            runCatching {
                                val cleaned = raw?.trim()?.removeSurrounding("\"")?.replace("\\\"", "\"")?.replace("\\\\", "\\") ?: return@runCatching
                                if (cleaned.startsWith("[")) {
                                    val arr = JSONArray(cleaned)
                                    for (i in 0 until arr.length()) {
                                        val u = arr.optString(i)
                                        if (u.startsWith("http")) {
                                            val name = Uri.parse(u).lastPathSegment?.takeIf { it.isNotBlank() } ?: "Media stream"
                                            tab.addDetectedMedia(u, name)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                        val reqUrl = request?.url?.toString()
                        val host = request?.url?.host
                        if (adBlockEnabled && isAdOrTrackerHost(host)) {
                            view?.post { tab.blockedAdsCount++ }
                            return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                        }
                        if (!reqUrl.isNullOrBlank() && looksLikeMediaUrl(reqUrl)) {
                            val name = Uri.parse(reqUrl).lastPathSegment?.takeIf { it.isNotBlank() } ?: "Video stream"
                            val pageReferer = tab.url
                            view?.post { tab.addDetectedMedia(reqUrl, name, refererUrl = pageReferer) }
                        }
                        return super.shouldInterceptRequest(view, request)
                    }
                }

                setDownloadListener { downloadUrl, _, _, _, _ ->
                    if (!downloadUrl.isNullOrBlank()) {
                        onInterceptDownload(downloadUrl)
                    }
                }

                tab.webView = this
                if (tab.url.isNotBlank()) loadUrl(tab.url)
            }
        },
        update = { view ->
            tab.webView = view
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                view.settings.isAlgorithmicDarkeningAllowed = forceDarkWeb
            }
        },
    )
}

private fun isAppHijackUrl(url: String, host: String?): Boolean {
    val h = host?.lowercase().orEmpty()
    val u = url.lowercase()
    return h.endsWith(".onelink.me") ||
        h == "onelink.me" ||
        h.endsWith(".app.link") ||
        h == "app.link" ||
        (h == "play.google.com" && u.contains("/store/apps")) ||
        u.contains("af_dp=snssdk") ||
        u.contains("af_dp=tiktok") ||
        u.contains("af_dp=instagram") ||
        u.contains("af_dp=fb") ||
        u.startsWith("fb://") ||
        u.startsWith("fbapi://") ||
        u.startsWith("fb-messenger://") ||
        u.startsWith("instagram://")
}

private fun isBareSocialHome(url: String): Boolean {
    val clean = url.trim().lowercase().substringBefore('?').trimEnd('/')
    return clean == "https://www.tiktok.com" ||
        clean == "https://tiktok.com" ||
        clean == "https://m.tiktok.com" ||
        clean == "https://www.instagram.com" ||
        clean == "https://instagram.com" ||
        clean == "https://m.facebook.com" ||
        clean == "https://www.facebook.com" ||
        clean == "https://facebook.com"
}
