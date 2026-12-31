package com.example.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.model.ChapterItem
import com.example.data.model.MangaItem
import com.example.data.model.ReaderMode
import com.example.data.model.ReaderWidth
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.BgCard
import com.example.ui.theme.InkBlack
import com.example.ui.theme.LocalThlifTokens
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ThlifUiState
import kotlinx.coroutines.delay

@Composable
fun ReaderScreen(
    manga: MangaItem,
    chapter: ChapterItem,
    state: ThlifUiState,
    onClose: () -> Unit,
    onPrevChapter: () -> Unit,
    onNextChapter: () -> Unit,
    onSelectChapter: (ChapterItem) -> Unit,
    onRetry: () -> Unit,
    onSaveProgress: (Float) -> Unit
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val tokens = LocalThlifTokens.current
    val settings = state.settings
    var controlsVisible by remember { mutableStateOf(true) }
    var mode by remember { mutableStateOf(settings.readerMode) }
    var brightness by remember { mutableFloatStateOf(settings.defaultBrightness) }
    var warmEyeCare by remember { mutableStateOf(settings.warmEyeCareDefault) }
    var autoScroll by remember { mutableStateOf(false) }
    var showChapterMenu by remember { mutableStateOf(false) }
    var showDisplayMenu by remember { mutableStateOf(false) }

    // Keep screen on when reading
    DisposableEffect(settings.keepScreenOn) {
        val window = (context as? Activity)?.window
        if (settings.keepScreenOn) window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    val listState = rememberLazyListState()
    val pages = state.readerPages
    val pagerState = rememberPagerState(pageCount = { pages.size.coerceAtLeast(1) })

    // Auto-scroll loop for Webtoon mode
    LaunchedEffect(autoScroll, mode, pages.size) {
        while (autoScroll && mode == ReaderMode.WEBTOON && pages.isNotEmpty()) {
            listState.scrollBy(2.8f)
            delay(16L)
        }
    }

    // Track scroll fraction and save progress periodically
    val scrollFraction by remember(pages.size, mode) {
        derivedStateOf {
            if (pages.isEmpty()) 0f
            else if (mode == ReaderMode.PAGED) (pagerState.currentPage + 1f) / pages.size
            else {
                val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                ((last + 1f) / pages.size).coerceIn(0f, 1f)
            }
        }
    }

    LaunchedEffect(scrollFraction) {
        if (scrollFraction > 0.05f) {
            delay(800L)
            onSaveProgress(scrollFraction)
        }
    }

    val contentWidthFraction = if (settings.readerWidth == ReaderWidth.STANDARD) 0.90f else 1f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("reader_screen")
    ) {
        when {
            state.isLoadingPages -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = tokens.accent, strokeWidth = 3.dp)
                        Spacer(Modifier.height(12.dp))
                        Text("جاري تحميل صفحات الفصل ${chapter.number}...", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            state.readerError != null || pages.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ComicPanel(contentPadding = PaddingValues(20.dp)) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("تعذر تحميل الصفحات", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(
                                state.readerError ?: "لم يتم العثور على صور لهذا الفصل.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ComicButton(onClick = onRetry) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("إعادة المحاولة", style = MaterialTheme.typography.labelLarge)
                                }
                                ComicButton(onClick = onClose, backgroundColor = BgCard, contentColor = TextPrimary) {
                                    Text("رجوع", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
            mode == ReaderMode.WEBTOON -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { controlsVisible = !controlsVisible },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    itemsIndexed(pages, key = { idx, url -> "${chapter.id}_${idx}_$url" }) { idx, pageUrl ->
                        SubcomposeAsyncImage(
                            model = ImageRequest.Builder(context).data(pageUrl).crossfade(true).build(),
                            contentDescription = "صفحة ${idx + 1}",
                            contentScale = ContentScale.FillWidth,
                            loading = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(340.dp)
                                        .background(Color(0xFF10121C)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("صفحة ${idx + 1} / ${pages.size}", color = TextSecondary, fontSize = 12.sp)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(contentWidthFraction)
                        )
                    }
                    item(key = "chapter_end") {
                        ComicPanel(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentPadding = PaddingValues(18.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("نهاية الفصل ${chapter.number}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    ComicButton(onClick = onPrevChapter, backgroundColor = BgCard, contentColor = TextPrimary, modifier = Modifier.weight(1f)) {
                                        Text("السابق", style = MaterialTheme.typography.labelLarge)
                                    }
                                    ComicButton(onClick = onNextChapter, modifier = Modifier.weight(1f)) {
                                        Text("الفصل التالي", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { controlsVisible = !controlsVisible }
                ) { pageIdx ->
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        SubcomposeAsyncImage(
                            model = ImageRequest.Builder(context).data(pages[pageIdx]).crossfade(true).build(),
                            contentDescription = "صفحة ${pageIdx + 1}",
                            contentScale = ContentScale.Fit,
                            loading = { CircularProgressIndicator(color = tokens.accent) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Brightness & Warm Eye-Care Filter Overlay
        if (brightness < 0.99f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = (1f - brightness).coerceIn(0f, 0.72f)))
            )
        }
        if (warmEyeCare) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFFB74D).copy(alpha = 0.14f))
            )
        }

        // Floating Top Bar
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0B0C12).copy(alpha = 0.94f))
                    .border(width = 1.dp, color = InkBlack)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("reader_close_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "إغلاق القارئ", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(manga.displayTitle, color = Color.White, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("الفصل ${chapter.number} • ${chapter.language.uppercase()}", color = tokens.accent, style = MaterialTheme.typography.labelMedium)
                }
                Box {
                    ComicButton(
                        onClick = { showChapterMenu = true },
                        backgroundColor = BgCard,
                        contentColor = TextPrimary,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("فصول", style = MaterialTheme.typography.labelMedium)
                    }
                    DropdownMenu(
                        expanded = showChapterMenu,
                        onDismissRequest = { showChapterMenu = false },
                        modifier = Modifier.background(BgCard)
                    ) {
                        state.detailChapters.take(40).forEach { ch ->
                            DropdownMenuItem(
                                text = { Text("الفصل ${ch.number} (${ch.language.uppercase()})", color = if (ch.id == chapter.id) tokens.accent else TextPrimary) },
                                onClick = {
                                    showChapterMenu = false
                                    onSelectChapter(ch)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Floating Bottom Controls
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0B0C12).copy(alpha = 0.94f))
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (showDisplayMenu) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BgCard)
                            .border(1.5.dp, InkBlack, RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("سطوع القارئ: ${(brightness * 100).toInt()}%", color = TextPrimary, style = MaterialTheme.typography.labelMedium)
                        Slider(
                            value = brightness,
                            onValueChange = { brightness = it },
                            valueRange = 0.25f..1f,
                            colors = SliderDefaults.colors(thumbColor = tokens.accent, activeTrackColor = tokens.accent)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ComicButton(
                                onClick = { warmEyeCare = !warmEyeCare },
                                backgroundColor = if (warmEyeCare) AccentAmber else Color(0xFF1E233C),
                                contentColor = if (warmEyeCare) InkBlack else TextPrimary,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.WbSunny, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("حماية العين", style = MaterialTheme.typography.labelMedium)
                            }
                            ComicButton(
                                onClick = { mode = if (mode == ReaderMode.WEBTOON) ReaderMode.PAGED else ReaderMode.WEBTOON },
                                backgroundColor = Color(0xFF1E233C),
                                contentColor = TextPrimary,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (mode == ReaderMode.WEBTOON) "وضع الصفحات" else "وضع عمودي", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onPrevChapter) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "الفصل السابق", tint = Color.White)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ComicBadge(text = "${(scrollFraction * 100).toInt()}%", backgroundColor = tokens.accent, contentColor = tokens.onAccent)
                        IconButton(onClick = { showDisplayMenu = !showDisplayMenu }) {
                            Icon(Icons.Rounded.Brightness6, contentDescription = "إعدادات العرض", tint = if (showDisplayMenu) tokens.accent else Color.White)
                        }
                        if (mode == ReaderMode.WEBTOON) {
                            IconButton(onClick = { autoScroll = !autoScroll }) {
                                Icon(
                                    imageVector = if (autoScroll) Icons.Rounded.Pause else Icons.Rounded.AutoMode,
                                    contentDescription = "تمرير تلقائي",
                                    tint = if (autoScroll) AccentAmber else Color.White
                                )
                            }
                        }
                    }
                    IconButton(onClick = onNextChapter) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "الفصل التالي", tint = Color.White)
                    }
                }
            }
        }
    }
}
