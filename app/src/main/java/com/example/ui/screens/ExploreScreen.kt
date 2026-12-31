package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.example.R
import com.example.data.local.ProgressEntity
import com.example.data.model.AppTab
import com.example.data.model.MangaItem
import com.example.ui.components.ChipPill
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.ComicSectionHeader
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MangaCarouselCard
import com.example.ui.components.MangaPosterCard
import com.example.ui.components.OnlineImage
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentSky
import com.example.ui.theme.BgCard
import com.example.ui.theme.BgElevated
import com.example.ui.theme.InkBlack
import com.example.ui.theme.LocalThlifTokens
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ThlifUiState

private val GENRE_OPTIONS = listOf(
    "ALL" to "الكل",
    "Action" to "أكشن",
    "Fantasy" to "فانتازيا",
    "Adventure" to "مغامرة",
    "Drama" to "دراما",
    "Romance" to "رومانسي",
    "Mystery" to "غموض",
    "Horror" to "رعب",
    "Sci-Fi" to "خيال علمي",
    "Sports" to "رياضة",
    "Comedy" to "كوميديا",
    "Psychological" to "نفسي"
)

private val SORT_OPTIONS = listOf(
    "POPULARITY_DESC" to "الأشهر",
    "TRENDING_DESC" to "الرائج",
    "SCORE_DESC" to "الأعلى تقييماً",
    "START_DATE_DESC" to "الأحدث"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    state: ThlifUiState,
    onMangaClick: (MangaItem) -> Unit,
    onResumeProgress: (ProgressEntity) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onClearSearch: () -> Unit,
    onClearSearchHistory: () -> Unit,
    onOriginChange: (String) -> Unit,
    onGenreChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSortChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRetryHome: () -> Unit,
    onRefreshHome: () -> Unit = onRetryHome,
    onQuickBookmark: (MangaItem) -> Unit = {},
    onOpenRandom: () -> Unit,
    onOpenSources: () -> Unit,
    onJumpToTab: (AppTab) -> Unit
) {
    val tokens = LocalThlifTokens.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val showScrollTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 2 }
    }
    val savedIds = state.library.map { it.manga.id }.toSet()
    val filteredItems = state.filteredExploreItems
    val top10List = state.top10Global.ifEmpty { state.trending.take(10) }
    val heroManga = top10List.firstOrNull() ?: state.trending.firstOrNull() ?: state.catalog.firstOrNull()

    var filtersExpanded by remember { mutableStateOf(false) }
    val activeFilterCount = listOf(
        state.originFilter != "ALL",
        state.genreFilter != "ALL",
        state.statusFilter != "ALL",
        state.sortFilter != "POPULARITY_DESC"
    ).count { it }

    val activeSourceLabel = remember(state.activeSourceId, state.sources) {
        when (state.activeSourceId) {
            "ANILIST" -> "AniList"
            "MANGADEX" -> "MangaDex"
            else -> state.sources.firstOrNull { it.id == state.activeSourceId }?.name ?: "Suwayomi"
        }
    }

    PullToRefreshBox(
        isRefreshing = state.isRefreshingHome,
        onRefresh = onRefreshHome,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("explore_screen"),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
        // Active Search Panel
        if (state.isSearchActive) {
            item(key = "search_bar") {
                ComicPanel(cornerRadius = 18.dp, contentPadding = PaddingValues(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text("ابحث بالعربية أو الإنجليزية...", color = TextSecondary, fontSize = 13.sp)
                            },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "بحث", tint = tokens.accent) },
                            trailingIcon = {
                                if (state.searchQuery.isNotBlank()) {
                                    IconButton(onClick = onClearSearch) {
                                        Icon(Icons.Rounded.Close, contentDescription = "مسح البحث", tint = TextSecondary)
                                    }
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSearchSubmit(state.searchQuery) }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = tokens.accent,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedContainerColor = BgElevated,
                                unfocusedContainerColor = BgElevated
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ComicButton(
                                onClick = { onSearchSubmit(state.searchQuery) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("بحث فوري", style = MaterialTheme.typography.labelLarge)
                            }
                            if (state.searchHistory.isNotEmpty()) {
                                ComicButton(
                                    onClick = onClearSearchHistory,
                                    backgroundColor = BgElevated,
                                    contentColor = TextSecondary
                                ) {
                                    Text("مسح السجل", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        if (state.searchHistory.isNotEmpty() && state.searchQuery.isBlank()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(state.searchHistory) { hist ->
                                    ChipPill(
                                        label = hist,
                                        selected = false,
                                        icon = Icons.Rounded.History,
                                        onClick = { onSearchSubmit(hist) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Luxury Hero Spotlight Banner (with Quick Bookmark & Random Pick)
        if (!state.isSearchActive) {
            item(key = "hero_banner") {
                HeroBannerCard(
                    heroManga = heroManga,
                    isHeroSaved = heroManga != null && heroManga.id in savedIds,
                    activeSourceLabel = activeSourceLabel,
                    onExploreHero = { heroManga?.let(onMangaClick) },
                    onQuickBookmark = { heroManga?.let(onQuickBookmark) },
                    onRandom = onOpenRandom
                )
            }

            // Live Global Top 10 Podium Carousel
            if (top10List.isNotEmpty() && state.activeSourceId == "ANILIST") {
                item(key = "top_10_global") {
                    Top10GlobalSection(
                        items = top10List,
                        savedIds = savedIds,
                        onMangaClick = onMangaClick
                    )
                }
            }

            // Continue Reading Strip
            if (state.progressHistory.isNotEmpty()) {
                item(key = "continue_reading") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ComicSectionHeader(
                            title = "أكمل قراءتك",
                            subtitle = "آخر الفصول المفتوحة"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(state.progressHistory.take(8), key = { it.mangaId }) { p ->
                                ComicPanel(
                                    cornerRadius = 16.dp,
                                    onClick = { onResumeProgress(p) },
                                    contentPadding = PaddingValues(10.dp),
                                    modifier = Modifier.width(232.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        OnlineImage(
                                            url = p.coverUrl,
                                            contentDescription = p.mangaTitle,
                                            modifier = Modifier
                                                .size(width = 50.dp, height = 68.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .border(0.8.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = p.mangaTitle,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = "الفصل ${p.chapterNumber}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = tokens.accent
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            val pct = (p.scrollFraction * 100).toInt().coerceIn(5, 100)
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(5.dp)
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(Color.White.copy(alpha = 0.10f))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(pct / 100f)
                                                        .height(5.dp)
                                                        .clip(RoundedCornerShape(999.dp))
                                                        .background(tokens.accent)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Trending Carousel
            if (state.trending.isNotEmpty()) {
                item(key = "trending_strip") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ComicSectionHeader(
                            title = "الأكثر رواجاً",
                            subtitle = "تحديث مباشر",
                            accentColor = AccentAmber
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(state.trending.take(12), key = { "tr_${it.id}" }) { manga ->
                                MangaCarouselCard(
                                    manga = manga,
                                    isSaved = manga.id in savedIds,
                                    onClick = { onMangaClick(manga) }
                                )
                            }
                        }
                    }
                }
            }

            // Korean Manhwa Spotlight
            if (state.popularKr.isNotEmpty() && state.activeSourceId == "ANILIST") {
                item(key = "kr_strip") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ComicSectionHeader(
                            title = "روائع المانهوا الكورية",
                            subtitle = "أعمال ملونة",
                            accentColor = AccentSky
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(state.popularKr.take(10), key = { "kr_${it.id}" }) { manga ->
                                MangaCarouselCard(
                                    manga = manga,
                                    isSaved = manga.id in savedIds,
                                    onClick = { onMangaClick(manga) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sleek Source Pill + Collapsible Filter Bar
        item(key = "catalog_filters") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ComicSectionHeader(
                    title = if (state.isSearchActive && state.searchQuery.isNotBlank()) {
                        "نتائج «${state.searchQuery}»"
                    } else {
                        "الكتالوج"
                    },
                    subtitle = "${filteredItems.size} عمل معروض",
                    trailing = {
                        IconButton(
                            onClick = onRetryHome,
                            modifier = Modifier.testTag("refresh_catalog_btn")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "تحديث الكتالوج", tint = TextSecondary)
                        }
                    }
                )

                // Single clean action bar: Source Selector + Filter Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Active Source Selector Pill
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BgElevated)
                            .border(0.9.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenSources)
                            .padding(horizontal = 12.dp)
                            .testTag("active_source_pill"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Public, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = activeSourceLabel,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "تغيير المصدر", tint = TextSecondary, modifier = Modifier.size(20.dp))
                    }

                    // Filter Toggle Pill
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (filtersExpanded || activeFilterCount > 0) tokens.accent.copy(alpha = 0.16f) else BgElevated
                            )
                            .border(
                                width = 0.9.dp,
                                color = if (filtersExpanded || activeFilterCount > 0) tokens.accent.copy(alpha = 0.45f)
                                else Color.White.copy(alpha = 0.09f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { filtersExpanded = !filtersExpanded }
                            .padding(horizontal = 14.dp)
                            .testTag("toggle_filters_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "تصفية",
                            tint = if (filtersExpanded || activeFilterCount > 0) tokens.accent else TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (activeFilterCount > 0) "فلاتر ($activeFilterCount)" else "فلاتر",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (filtersExpanded || activeFilterCount > 0) tokens.accent else TextPrimary,
                            maxLines = 1
                        )
                    }
                }

                // Collapsible filter drawer
                AnimatedVisibility(visible = filtersExpanded) {
                    ComicPanel(
                        cornerRadius = 16.dp,
                        backgroundColor = BgCard,
                        showShadow = false,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("الأصل والحالة", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item { ChipPill("الكل", state.originFilter == "ALL", { onOriginChange("ALL") }) }
                                item { ChipPill("مانجا يابانية", state.originFilter == "JP", { onOriginChange("JP") }) }
                                item { ChipPill("مانهوا كورية", state.originFilter == "KR", { onOriginChange("KR") }, selectedColor = AccentSky, selectedContentColor = InkBlack) }
                                item { ChipPill("مستمرة", state.statusFilter == "RELEASING", { onStatusChange(if (state.statusFilter == "RELEASING") "ALL" else "RELEASING") }, selectedColor = AccentEmerald, selectedContentColor = InkBlack) }
                                item { ChipPill("مكتملة", state.statusFilter == "FINISHED", { onStatusChange(if (state.statusFilter == "FINISHED") "ALL" else "FINISHED") }, selectedColor = AccentAmber, selectedContentColor = InkBlack) }
                            }
                            Text("التصنيف", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(GENRE_OPTIONS) { (code, label) ->
                                    ChipPill(
                                        label = label,
                                        selected = state.genreFilter == code,
                                        onClick = { onGenreChange(code) }
                                    )
                                }
                            }
                            if (!state.isSearchActive) {
                                Text("الترتيب", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(SORT_OPTIONS) { (code, label) ->
                                        ChipPill(
                                            label = label,
                                            selected = state.sortFilter == code,
                                            onClick = { onSortChange(code) },
                                            selectedColor = TextPrimary,
                                            selectedContentColor = InkBlack
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Loading / Error / Empty / 3-Column Grid
        when {
            state.isLoadingHome || state.isSearching -> {
                item(key = "loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = tokens.accent, strokeWidth = 2.6.dp)
                            Spacer(Modifier.height(10.dp))
                            Text("جاري جلب الأعمال...", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            state.homeError != null && filteredItems.isEmpty() -> {
                item(key = "error") {
                    EmptyStatePanel(
                        title = "تعذر تحميل الكتالوج",
                        subtitle = state.homeError,
                        actionLabel = "إعادة المحاولة",
                        onAction = onRetryHome
                    )
                }
            }
            filteredItems.isEmpty() -> {
                item(key = "empty") {
                    EmptyStatePanel(
                        title = "لا توجد أعمال مطابقة",
                        subtitle = "جرب تغيير الفلاتر أو البحث بكلمة أخرى.",
                        imageRes = R.drawable.img_empty_library,
                        actionLabel = "إعادة ضبط الفلاتر",
                        onAction = {
                            onOriginChange("ALL")
                            onGenreChange("ALL")
                            onStatusChange("ALL")
                            onClearSearch()
                        }
                    )
                }
            }
            else -> {
                val rows = filteredItems.chunked(3)
                items(rows.size, key = { "grid_row_$it" }) { rowIdx ->
                    val rowItems = rows[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { manga ->
                            MangaPosterCard(
                                manga = manga,
                                isSaved = manga.id in savedIds,
                                onClick = { onMangaClick(manga) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }

                if (!state.isSearchActive && state.activeSourceId != "MANGADEX") {
                    item(key = "load_more") {
                        ComicButton(
                            onClick = onLoadMore,
                            enabled = !state.isLoadingMore,
                            backgroundColor = BgElevated,
                            contentColor = TextPrimary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .testTag("load_more_btn")
                        ) {
                            if (state.isLoadingMore) {
                                CircularProgressIndicator(
                                    color = tokens.accent,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("جاري تحميل المزيد...", style = MaterialTheme.typography.labelLarge)
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("عرض المزيد", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
        }

        // Floating Scroll-to-Top pill
        AnimatedVisibility(
            visible = showScrollTop,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(14.dp, CircleShape, ambientColor = tokens.accent, spotColor = tokens.accent)
                    .clip(CircleShape)
                    .background(BgElevated.copy(alpha = 0.96f))
                    .border(1.2.dp, tokens.accent.copy(alpha = 0.7f), CircleShape)
                    .clickable {
                        scope.launch { listState.animateScrollToItem(0) }
                    }
                    .testTag("scroll_to_top_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "العودة للأعلى",
                    tint = tokens.accent,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
private fun Top10GlobalSection(
    items: List<MangaItem>,
    savedIds: Set<Int>,
    onMangaClick: (MangaItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ComicSectionHeader(
            title = "أفضل 10 في العالم",
            subtitle = "تتحدّث دورياً حسب قرّاء العالم",
            accentColor = AccentAmber
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(end = 6.dp)
        ) {
            itemsIndexed(items.take(10), key = { idx, m -> "top10_${idx}_${m.id}" }) { index, manga ->
                val rank = index + 1
                val rankColor = when (rank) {
                    1 -> Color(0xFFF5C451) // Champagne Gold
                    2 -> Color(0xFFDCE2EC) // Platinum Silver
                    3 -> Color(0xFFE08C53) // Warm Bronze
                    else -> Color(0xFF94A3B8)
                }
                val isSaved = manga.id in savedIds

                Box(
                    modifier = Modifier
                        .width(142.dp)
                        .clickable { onMangaClick(manga) }
                        .testTag("top10_card_$rank")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(176.dp)
                                .shadow(
                                    elevation = if (rank <= 3) 14.dp else 8.dp,
                                    shape = RoundedCornerShape(16.dp),
                                    ambientColor = if (rank <= 3) rankColor.copy(alpha = 0.35f) else Color.Black,
                                    spotColor = if (rank <= 3) rankColor.copy(alpha = 0.35f) else Color.Black
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    width = if (rank <= 3) 1.4.dp else 0.8.dp,
                                    color = if (rank <= 3) rankColor.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            OnlineImage(
                                url = manga.coverUrl,
                                contentDescription = manga.displayTitle,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0.55f to Color.Transparent,
                                            1f to Color(0xFF07090F).copy(alpha = 0.88f)
                                        )
                                    )
                            )
                            if (isSaved) {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmark,
                                    contentDescription = "محفوظ في المكتبة",
                                    tint = AccentAmber,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(7.dp)
                                        .size(18.dp)
                                )
                            }
                            Text(
                                text = "★ ${manga.scoreOutOfTen}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = rankColor,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                        Text(
                            text = manga.displayTitle,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Oversized sleek metallic rank numeral
                    Text(
                        text = "$rank",
                        fontSize = if (rank == 10) 40.sp else 48.sp,
                        fontWeight = FontWeight.Black,
                        color = rankColor,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = (-2).dp, y = (-26).dp)
                            .shadow(12.dp, CircleShape, ambientColor = rankColor.copy(alpha = 0.5f), spotColor = rankColor.copy(alpha = 0.5f))
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    heroManga: MangaItem?,
    isHeroSaved: Boolean,
    activeSourceLabel: String,
    onExploreHero: () -> Unit,
    onQuickBookmark: () -> Unit,
    onRandom: () -> Unit
) {
    val tokens = LocalThlifTokens.current
    ComicPanel(
        cornerRadius = 24.dp,
        backgroundColor = BgCard,
        borderColor = Color.White.copy(alpha = 0.10f),
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(222.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_manga_bg),
                contentDescription = "خلفية THLIF",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Rich luxury velvet vignette scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF090A10).copy(alpha = 0.94f),
                                Color(0xFF090A10).copy(alpha = 0.72f),
                                Color(0xFF090A10).copy(alpha = 0.38f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        ComicBadge(
                            text = activeSourceLabel,
                            backgroundColor = tokens.accent.copy(alpha = 0.24f),
                            contentColor = Color.White,
                            borderColor = tokens.accent.copy(alpha = 0.55f)
                        )
                        if (heroManga != null) {
                            ComicBadge(
                                text = "★ ${heroManga.scoreOutOfTen}",
                                backgroundColor = AccentAmber,
                                contentColor = InkBlack
                            )
                        }
                    }
                    Text(
                        text = heroManga?.displayTitle ?: "عالم المانجا والمانهوا",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 20.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = heroManga?.description?.ifBlank { "استكشف آلاف الفصول العربية والإنجليزية بأناقة وسرعة." }
                            ?: "استكشف آلاف الفصول العربية والإنجليزية بأناقة وسرعة.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Color(0xFFD6DAE6),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ComicButton(
                            onClick = onExploreHero,
                            cornerRadius = 14.dp,
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("hero_read_btn")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("ابدأ القراءة", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                        if (heroManga != null) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isHeroSaved) AccentAmber.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.14f)
                                    )
                                    .border(
                                        0.9.dp,
                                        if (isHeroSaved) AccentAmber.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.22f),
                                        CircleShape
                                    )
                                    .clickable(onClick = onQuickBookmark)
                                    .testTag("hero_bookmark_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isHeroSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = if (isHeroSaved) "إزالة من المكتبة" else "حفظ سريع في المكتبة",
                                    tint = if (isHeroSaved) AccentAmber else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(0.9.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                                .clickable(onClick = onRandom)
                                .testTag("hero_random_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = "ترشيح عشوائي",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                if (heroManga != null && heroManga.coverUrl.isNotBlank()) {
                    Spacer(Modifier.width(12.dp))
                    OnlineImage(
                        url = heroManga.coverUrl,
                        contentDescription = heroManga.displayTitle,
                        modifier = Modifier
                            .size(width = 98.dp, height = 148.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                            .clickable(onClick = onExploreHero)
                    )
                }
            }
        }
    }
}
