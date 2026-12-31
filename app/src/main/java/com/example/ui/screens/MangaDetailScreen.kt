package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChapterItem
import com.example.data.model.LibraryShelf
import com.example.data.model.MangaItem
import com.example.ui.components.ChipPill
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.ComicSectionHeader
import com.example.ui.components.ComicSpeechBubble
import com.example.ui.components.MangaCarouselCard
import com.example.ui.components.OnlineImage
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentSky
import com.example.ui.theme.BgDeep
import com.example.ui.theme.BgElevated
import com.example.ui.theme.InkBlack
import com.example.ui.theme.LocalThlifTokens
import com.example.ui.theme.StatusError
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ThlifUiState

@Composable
fun MangaDetailScreen(
    manga: MangaItem,
    state: ThlifUiState,
    onBack: () -> Unit,
    onOpenManga: (MangaItem) -> Unit,
    onOpenChapter: (MangaItem, ChapterItem) -> Unit,
    onSetShelf: (MangaItem, LibraryShelf) -> Unit,
    onRemoveShelf: (Int) -> Unit,
    onToggleChapterRead: (MangaItem, ChapterItem) -> Unit,
    onDownloadChapter: (MangaItem, ChapterItem) -> Unit,
    onPostComment: (String) -> Unit,
    onRefreshComments: () -> Unit,
    onOpenReport: (String, String) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val tokens = LocalThlifTokens.current
    val savedEntry = state.library.firstOrNull { it.manga.id == manga.id }
    var langFilter by remember(manga.id) { mutableStateOf("ALL") }
    var sortDesc by remember(manga.id) { mutableStateOf(true) }
    var commentDraft by remember(manga.id) { mutableStateOf("") }
    var showAllChapters by remember(manga.id) { mutableStateOf(false) }

    val visibleChapters = remember(state.detailChapters, langFilter, sortDesc) {
        val filtered = when (langFilter) {
            "AR" -> state.detailChapters.filter { it.language.startsWith("ar", ignoreCase = true) }
            "EN" -> state.detailChapters.filter { it.language.startsWith("en", ignoreCase = true) }
            else -> state.detailChapters
        }
        if (sortDesc) filtered.sortedByDescending { it.numberValue } else filtered.sortedBy { it.numberValue }
    }
    val arCount = remember(state.detailChapters) { state.detailChapters.count { it.language.startsWith("ar", ignoreCase = true) } }
    val enCount = remember(state.detailChapters) { state.detailChapters.count { it.language.startsWith("en", ignoreCase = true) } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .testTag("manga_detail_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Hero Banner
            item(key = "hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(276.dp)
                ) {
                    OnlineImage(
                        url = manga.bannerUrl.ifBlank { manga.coverUrl },
                        contentDescription = manga.displayTitle,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF0B0C12).copy(alpha = 0.55f),
                                        Color(0xFF0B0C12).copy(alpha = 0.85f),
                                        BgDeep
                                    )
                                )
                            )
                    )
                    // Floating Top Controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.65f))
                                .border(1.5.dp, InkBlack, RoundedCornerShape(12.dp))
                                .testTag("detail_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "أقرأ حالياً «${manga.displayTitle}» على تطبيق THLIF!\n${manga.siteUrl}"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "مشاركة العمل"))
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .border(1.5.dp, InkBlack, RoundedCornerShape(12.dp))
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "مشاركة", tint = Color.White)
                            }
                            IconButton(
                                onClick = { onOpenReport(manga.id.toString(), manga.displayTitle) },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .border(1.5.dp, InkBlack, RoundedCornerShape(12.dp))
                            ) {
                                Icon(Icons.Rounded.Flag, contentDescription = "إبلاغ", tint = AccentAmber)
                            }
                        }
                    }

                    // Cover + Title Overlay
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        OnlineImage(
                            url = manga.coverUrl,
                            contentDescription = manga.displayTitle,
                            modifier = Modifier
                                .size(width = 104.dp, height = 152.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(2.5.dp, InkBlack, RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ComicBadge(text = manga.originLabel, backgroundColor = if (manga.countryOfOrigin == "KR") AccentSky else tokens.accent, contentColor = if (manga.countryOfOrigin == "KR") InkBlack else tokens.onAccent)
                                ComicBadge(text = manga.statusLabel, backgroundColor = AccentEmerald, contentColor = InkBlack)
                            }
                            Text(
                                text = manga.displayTitle,
                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp, lineHeight = 25.sp),
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${manga.scoreOutOfTen}/10", color = AccentAmber, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                if (manga.startYear > 0) {
                                    Text(" • ${manga.startYear}", color = TextSecondary, fontSize = 13.sp)
                                }
                            }
                            if (manga.author.isNotBlank()) {
                                Text("المؤلف: ${manga.author}", color = TextSecondary, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Primary Action & Library Shelves
            item(key = "actions") {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val firstToRead = remember(state.detailChapters) {
                        state.detailChapters.minByOrNull { it.numberValue }
                    }
                    ComicButton(
                        onClick = { if (firstToRead != null) onOpenChapter(manga, firstToRead) },
                        enabled = firstToRead != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_reading_btn")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (firstToRead != null) "ابدأ القراءة — الفصل ${firstToRead.number}" else if (state.isLoadingChapters) "جاري البحث عن الفصول..." else "لا توجد فصول مباشرة حالياً",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }

                    Text("أضف إلى رف في مكتبتك:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LibraryShelf.entries.filter { it != LibraryShelf.ALL }) { shelf ->
                            val active = savedEntry?.shelf == shelf
                            ChipPill(
                                label = shelf.label,
                                selected = active,
                                onClick = { onSetShelf(manga, shelf) }
                            )
                        }
                        if (savedEntry != null) {
                            item {
                                ChipPill(
                                    label = "إزالة",
                                    selected = false,
                                    icon = Icons.Rounded.BookmarkRemove,
                                    onClick = { onRemoveShelf(manga.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Bio & Genres
            item(key = "bio") {
                ComicPanel(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("القصة والنبذة", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = manga.description.ifBlank { "عمل مميز متوفر عبر THLIF. ابدأ باستعراض الفصول أدناه." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        if (manga.genres.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(manga.genres) { g ->
                                    ComicBadge(text = g, backgroundColor = BgElevated, contentColor = tokens.accent)
                                }
                            }
                        }
                    }
                }
            }

            // Chapters Header & Language Filter
            item(key = "chapters_header") {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ComicSectionHeader(
                        title = "الفصول (${state.detailChapters.size})",
                        subtitle = "عربي: $arCount • إنجليزي: $enCount",
                        trailing = {
                            IconButton(onClick = { sortDesc = !sortDesc }) {
                                Icon(Icons.Rounded.SwapVert, contentDescription = "عكس الترتيب", tint = tokens.accent)
                            }
                        }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChipPill("الكل (${state.detailChapters.size})", langFilter == "ALL", { langFilter = "ALL" })
                        ChipPill("عربي ($arCount)", langFilter == "AR", { langFilter = "AR" }, selectedColor = AccentEmerald, selectedContentColor = InkBlack)
                        ChipPill("EN ($enCount)", langFilter == "EN", { langFilter = "EN" }, selectedColor = AccentSky, selectedContentColor = InkBlack)
                    }
                }
            }

            when {
                state.isLoadingChapters -> {
                    item(key = "ch_loading") {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = tokens.accent)
                        }
                    }
                }
                visibleChapters.isEmpty() -> {
                    item(key = "ch_empty") {
                        ComicPanel(modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(
                                "لا توجد فصول مطابقة لهذا الفلتر حالياً. جرّب اختيار لغة أخرى.",
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                else -> {
                    val displayed = if (showAllChapters) visibleChapters else visibleChapters.take(30)
                    items(displayed, key = { it.id }) { ch ->
                        ComicPanel(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            backgroundColor = if (ch.isRead) BgElevated.copy(alpha = 0.65f) else tokens.panelColor,
                            onClick = { onOpenChapter(manga, ch) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "الفصل ${ch.number}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (ch.isRead) TextSecondary else TextPrimary
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        ComicBadge(
                                            text = ch.language.uppercase(),
                                            backgroundColor = if (ch.language.startsWith("ar", true)) AccentEmerald else AccentSky,
                                            contentColor = InkBlack
                                        )
                                    }
                                    Text(
                                        text = ch.title.ifBlank { ch.sourceName },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onDownloadChapter(manga, ch) }) {
                                    Icon(Icons.Rounded.Download, contentDescription = "حفظ للتنزيلات", tint = TextSecondary)
                                }
                                IconButton(onClick = { onToggleChapterRead(manga, ch) }) {
                                    Icon(
                                        imageVector = if (ch.isRead) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = if (ch.isRead) "مقروء" else "تحديد كمقروء",
                                        tint = if (ch.isRead) AccentEmerald else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                    if (!showAllChapters && visibleChapters.size > 30) {
                        item(key = "show_all_ch") {
                            ComicButton(
                                onClick = { showAllChapters = true },
                                backgroundColor = BgElevated,
                                contentColor = TextPrimary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp)
                            ) {
                                Text("عرض جميع الفصول (${visibleChapters.size})", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Related & Recommendations
            if (state.detailRelated.isNotEmpty()) {
                item(key = "related") {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ComicSectionHeader(title = "أعمال مرتبطة / أجزاء أخرى", accentColor = AccentSky)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(state.detailRelated, key = { "rel_${it.id}" }) { rel ->
                                MangaCarouselCard(
                                    manga = rel,
                                    badgeOverride = rel.relationBadge.ifBlank { null },
                                    onClick = { onOpenManga(rel) }
                                )
                            }
                        }
                    }
                }
            }

            if (state.detailRecommendations.isNotEmpty()) {
                item(key = "recs") {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ComicSectionHeader(title = "مقترحات مشابهة", accentColor = AccentAmber)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(state.detailRecommendations, key = { "rec_${it.id}" }) { rec ->
                                MangaCarouselCard(manga = rec, onClick = { onOpenManga(rec) })
                            }
                        }
                    }
                }
            }

            // Online Comments Section (fixed cleanly — no duplicate listeners!)
            item(key = "comments_section") {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ComicSectionHeader(
                        title = "التعليقات (${state.detailComments.size})",
                        subtitle = "متصلة مباشرة بخادم THLIF D1",
                        trailing = {
                            IconButton(onClick = onRefreshComments) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "تحديث التعليقات", tint = tokens.accent)
                            }
                        }
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it },
                            placeholder = { Text("اكتب تعليقك عن هذا العمل...", color = TextSecondary, fontSize = 13.sp) },
                            singleLine = false,
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = tokens.accent,
                                unfocusedBorderColor = InkBlack,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedContainerColor = BgElevated,
                                unfocusedContainerColor = BgElevated
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        ComicButton(
                            onClick = {
                                if (commentDraft.isNotBlank()) {
                                    onPostComment(commentDraft)
                                    commentDraft = ""
                                }
                            },
                            enabled = !state.isPostingComment
                        ) {
                            if (state.isPostingComment) {
                                CircularProgressIndicator(color = tokens.onAccent, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "إرسال التعليق", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    if (state.isLoadingComments) {
                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = tokens.accent, modifier = Modifier.size(24.dp))
                        }
                    } else if (state.detailComments.isEmpty()) {
                        Text("كن أول من يكتب تعليقاً على هذا العمل!", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    } else {
                        state.detailComments.forEach { c ->
                            ComicSpeechBubble(accentStripColor = if (c.isOwner) AccentAmber else tokens.accent) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(c.author, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        if (c.isOwner) {
                                            Spacer(Modifier.width(6.dp))
                                            ComicBadge(text = "المؤسس", backgroundColor = AccentAmber, contentColor = InkBlack)
                                        }
                                        Spacer(Modifier.weight(1f))
                                        Text(c.createdAt, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                    }
                                    Text(c.body, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
