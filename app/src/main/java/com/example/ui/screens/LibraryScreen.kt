package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ProgressEntity
import com.example.data.model.AppTab
import com.example.data.model.LibraryShelf
import com.example.data.model.MangaItem
import com.example.ui.components.ChipPill
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.ComicSectionHeader
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MangaPosterCard
import com.example.ui.components.OnlineImage
import com.example.ui.components.ThlifSegmentedTabs
import com.example.ui.theme.BgElevated
import com.example.ui.theme.LocalThlifTokens
import com.example.ui.theme.StatusError
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ThlifUiState

@Composable
fun LibraryScreen(
    state: ThlifUiState,
    onMangaClick: (MangaItem) -> Unit,
    onShelfChange: (LibraryShelf) -> Unit,
    onLibrarySearchChange: (String) -> Unit,
    onResumeProgress: (ProgressEntity) -> Unit,
    onRemoveProgress: (Int) -> Unit,
    onClearHistory: () -> Unit,
    onRemoveDownload: (String) -> Unit,
    onClearDownloads: () -> Unit,
    onJumpToExplore: () -> Unit
) {
    val tokens = LocalThlifTokens.current
    var subTab by remember { mutableIntStateOf(0) } // 0=Library, 1=History, 2=Downloads

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("library_screen"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            ComicSectionHeader(
                title = "مكتبتي وسجلي",
                subtitle = "${state.library.size} محفوظ • ${state.progressHistory.size} سجل • ${state.downloads.size} تنزيل"
            )
        }

        // Sleek Segmented Sub-tabs
        item(key = "subtabs") {
            ThlifSegmentedTabs(
                tabs = listOf(
                    Triple("المكتبة", Icons.Rounded.Bookmark, "lib_tab_shelf"),
                    Triple("السجل", Icons.Rounded.History, "lib_tab_history"),
                    Triple("التنزيلات", Icons.Rounded.DownloadDone, "lib_tab_downloads")
                ),
                selectedIndex = subTab,
                onSelect = { subTab = it }
            )
        }

        when (subTab) {
            0 -> {
                item(key = "shelf_filters") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = state.librarySearch,
                            onValueChange = onLibrarySearchChange,
                            placeholder = { Text("ابحث داخل مكتبتك...", color = TextSecondary) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = tokens.accent) },
                            trailingIcon = {
                                if (state.librarySearch.isNotBlank()) {
                                    IconButton(onClick = { onLibrarySearchChange("") }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "مسح", tint = TextSecondary)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = tokens.accent,
                                unfocusedBorderColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.08f),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedContainerColor = BgElevated,
                                unfocusedContainerColor = BgElevated
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(LibraryShelf.entries) { shelf ->
                                val count = if (shelf == LibraryShelf.ALL) state.library.size
                                else state.library.count { it.shelf == shelf }
                                ChipPill(
                                    label = "${shelf.label} ($count)",
                                    selected = state.libraryShelfFilter == shelf,
                                    onClick = { onShelfChange(shelf) }
                                )
                            }
                        }
                    }
                }

                val list = state.filteredLibrary
                if (list.isEmpty()) {
                    item(key = "empty_lib") {
                        EmptyStatePanel(
                            title = "مكتبتك فارغة حالياً",
                            subtitle = "احفظ المانجا والمانهوا المفضلة لديك وقسّمها إلى رفوف (أقرأه حالياً، أريد قراءته، مكتمل، مفضلة).",
                            imageRes = R.drawable.img_empty_library,
                            actionLabel = "استكشف الأعمال الآن",
                            onAction = onJumpToExplore
                        )
                    }
                } else {
                    val rows = list.chunked(3)
                    items(rows.size, key = { "lib_row_$it" }) { idx ->
                        val rowItems = rows[idx]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { entry ->
                                MangaPosterCard(
                                    manga = entry.manga,
                                    isSaved = true,
                                    badgeOverride = entry.shelf.label.take(8),
                                    onClick = { onMangaClick(entry.manga) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(3 - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            1 -> {
                if (state.progressHistory.isEmpty()) {
                    item(key = "empty_hist") {
                        EmptyStatePanel(
                            title = "لا يوجد سجل قراءة بعد",
                            subtitle = "بمجرد فتح أي فصل داخل القارئ سيظهر هنا تلقائياً لتكمل منه بسرعة.",
                            imageRes = R.drawable.img_empty_library,
                            actionLabel = "تصفح الأعمال",
                            onAction = onJumpToExplore
                        )
                    }
                } else {
                    item(key = "clear_hist") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            ComicButton(
                                onClick = onClearHistory,
                                backgroundColor = StatusError,
                                contentColor = TextPrimary,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("مسح السجل بالكامل", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    items(state.progressHistory, key = { "hist_${it.mangaId}" }) { p ->
                        ComicPanel(
                            onClick = { onResumeProgress(p) },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OnlineImage(
                                    url = p.coverUrl,
                                    contentDescription = p.mangaTitle,
                                    modifier = Modifier
                                        .size(width = 52.dp, height = 72.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = p.mangaTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "الفصل ${p.chapterNumber} • ${p.chapterTitle}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    val pct = (p.scrollFraction * 100).toInt().coerceIn(5, 100)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(BgElevated)
                                                .border(0.8.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(pct / 100f)
                                                    .height(8.dp)
                                                    .background(tokens.accent)
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        ComicBadge(text = "$pct%")
                                    }
                                }
                                IconButton(onClick = { onRemoveProgress(p.mangaId) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف من السجل", tint = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                if (state.downloads.isEmpty()) {
                    item(key = "empty_dl") {
                        EmptyStatePanel(
                            title = "قائمة التنزيلات فارغة",
                            subtitle = "اضغط على أيقونة الحفظ بجانب أي فصل في صفحة تفاصيل العمل للاحتفاظ به في هذه القائمة.",
                            imageRes = R.drawable.img_empty_library
                        )
                    }
                } else {
                    item(key = "clear_dl") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            ComicButton(
                                onClick = onClearDownloads,
                                backgroundColor = StatusError,
                                contentColor = TextPrimary,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("تفريغ التنزيلات", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    items(state.downloads, key = { "dl_${it.id}" }) { d ->
                        ComicPanel(contentPadding = PaddingValues(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OnlineImage(
                                    url = d.coverUrl,
                                    contentDescription = d.mangaTitle,
                                    modifier = Modifier
                                        .size(width = 48.dp, height = 66.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = d.mangaTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "الفصل ${d.chapterNumber} • ${d.sourceName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.accent
                                    )
                                    Text(
                                        text = d.downloadedAtLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }
                                IconButton(onClick = { onRemoveDownload(d.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف التنزيل", tint = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
