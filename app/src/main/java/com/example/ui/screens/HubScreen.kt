package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MangaItem
import com.example.ui.components.ChipPill
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.ComicSectionHeader
import com.example.ui.components.MangaCarouselCard
import com.example.ui.components.OnlineImage
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentPink
import com.example.ui.theme.AccentSky
import com.example.ui.theme.BgElevated
import com.example.ui.theme.InkBlack
import com.example.ui.theme.LocalThlifTokens
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ThlifUiState

private val MOODS = listOf(
    "Action" to "حماس وقتال",
    "Mystery" to "غموض وألغاز",
    "Fantasy" to "عوالم سحرية",
    "Comedy" to "ضحك وخفة",
    "Psychological" to "نفسي عميق",
    "Sports" to "تحدي رياضي"
)

@Composable
fun HubScreen(
    state: ThlifUiState,
    onMangaClick: (MangaItem) -> Unit,
    onToggleReminder: (MangaItem) -> Unit,
    onSelectMoodGenre: (String) -> Unit,
    onRandomPick: () -> Unit
) {
    val tokens = LocalThlifTokens.current
    val stats = state.readingStats
    val goal = state.settings.dailyChapterGoal.coerceAtLeast(1)
    val goalProgress = (stats.chaptersReadToday.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    var selectedMood by remember { mutableStateOf("Action") }
    var rankingOrigin by remember { mutableStateOf("ALL") }

    val rankedPool = remember(state.catalog, state.popularJp, state.popularKr, rankingOrigin) {
        val base = when (rankingOrigin) {
            "JP" -> state.popularJp
            "KR" -> state.popularKr
            else -> state.catalog
        }
        base.sortedByDescending { it.averageScore }.take(10)
    }

    val moodPool = remember(state.catalog, selectedMood) {
        state.catalog.filter { it.genres.any { g -> g.equals(selectedMood, ignoreCase = true) } }.take(10)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("hub_screen"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Section 1: Reading Stats & Daily Goal Ring
        item(key = "stats_goal") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ComicSectionHeader(
                    title = "إحصائياتي وهدفي اليومي",
                    subtitle = "أقسام إضافية تساعدك على تتبّع تقدمك",
                    accentColor = AccentEmerald
                )
                ComicPanel(cornerRadius = 20.dp, contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 2D Bold Progress Ring
                        Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 10.dp.toPx()
                                drawCircle(
                                    color = InkBlack,
                                    style = Stroke(width = stroke + 4.dp.toPx())
                                )
                                drawCircle(
                                    color = BgElevated,
                                    style = Stroke(width = stroke)
                                )
                                drawArc(
                                    color = tokens.accent,
                                    startAngle = -90f,
                                    sweepAngle = goalProgress * 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "${stats.chaptersReadToday}/$goal",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text("اليوم", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatRow(
                                icon = Icons.Rounded.LocalFireDepartment,
                                tint = AccentAmber,
                                label = "سلسلة القراءة",
                                value = "${stats.streakDays} يوم"
                            )
                            StatRow(
                                icon = Icons.Rounded.AutoStories,
                                tint = AccentSky,
                                label = "إجمالي الفصول",
                                value = "${stats.totalChaptersRead} فصل"
                            )
                            StatRow(
                                icon = Icons.Rounded.Schedule,
                                tint = AccentEmerald,
                                label = "الوقت التقديري",
                                value = "${stats.totalMinutesEstimated} دقيقة"
                            )
                        }
                    }
                }
            }
        }

        // Section 2: Mood Discovery
        item(key = "mood_discovery") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ComicSectionHeader(
                    title = "اختر حسب مزاجك اليوم",
                    subtitle = "اكتشف عملاً يناسب حالتك الآن",
                    accentColor = AccentPink,
                    trailing = {
                        ComicButton(
                            onClick = onRandomPick,
                            backgroundColor = AccentPink,
                            contentColor = Color.White,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("فاجئني", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MOODS) { (genre, label) ->
                        ChipPill(
                            label = label,
                            selected = selectedMood == genre,
                            selectedColor = AccentPink,
                            selectedContentColor = Color.White,
                            onClick = {
                                selectedMood = genre
                                onSelectMoodGenre(genre)
                            }
                        )
                    }
                }
                if (moodPool.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(moodPool, key = { "mood_${it.id}" }) { manga ->
                            MangaCarouselCard(manga = manga, onClick = { onMangaClick(manga) })
                        }
                    }
                }
            }
        }

        // Section 3: Top Rankings
        item(key = "rankings") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ComicSectionHeader(
                    title = "أعلى الأعمال تقييماً",
                    subtitle = "قائمة القمة العالمية",
                    accentColor = AccentAmber
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipPill("الكل", rankingOrigin == "ALL", { rankingOrigin = "ALL" }, selectedColor = AccentAmber, selectedContentColor = InkBlack)
                    ChipPill("مانجا JP", rankingOrigin == "JP", { rankingOrigin = "JP" }, selectedColor = tokens.accent, selectedContentColor = tokens.onAccent)
                    ChipPill("مانهوا KR", rankingOrigin == "KR", { rankingOrigin = "KR" }, selectedColor = AccentSky, selectedContentColor = InkBlack)
                }
                if (rankedPool.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(rankedPool.size, key = { "rank_${rankedPool[it].id}" }) { idx ->
                            MangaCarouselCard(
                                manga = rankedPool[idx],
                                rankNumber = idx + 1,
                                onClick = { onMangaClick(rankedPool[idx]) }
                            )
                        }
                    }
                }
            }
        }

        // Section 4: Upcoming 2027-2030 & Novel Adaptations
        item(key = "upcoming_header") {
            ComicSectionHeader(
                title = "القادمة 2027–2030 ومقتبسات الروايات",
                subtitle = "فعّل جرس التذكير لأي عمل منتظر",
                accentColor = AccentSky
            )
        }

        if (state.isLoadingUpcoming) {
            item(key = "up_loading") {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AccentSky)
                }
            }
        } else {
            items(state.upcoming.take(15), key = { "up_${it.id}" }) { manga ->
                val hasReminder = manga.id in state.reminderIds
                ComicPanel(
                    onClick = { onMangaClick(manga) },
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OnlineImage(
                            url = manga.coverUrl,
                            contentDescription = manga.displayTitle,
                            modifier = Modifier
                                .size(width = 56.dp, height = 78.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.5.dp, InkBlack, RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (manga.isNovelAdaptation) {
                                    ComicBadge(text = "مقتبس من رواية", backgroundColor = AccentAmber, contentColor = InkBlack)
                                }
                                ComicBadge(
                                    text = manga.startYear.takeIf { it > 0 }?.toString() ?: "قريباً",
                                    backgroundColor = AccentSky,
                                    contentColor = InkBlack
                                )
                            }
                            Text(
                                text = manga.displayTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val staffLine = buildString {
                                if (manga.author.isNotBlank()) append("المؤلف: ${manga.author}")
                                if (manga.artist.isNotBlank() && manga.artist != manga.author) {
                                    if (isNotEmpty()) append(" • ")
                                    append("الرسام: ${manga.artist}")
                                }
                            }.ifBlank { manga.originLabel }
                            Text(
                                text = staffLine,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onToggleReminder(manga) }) {
                            Icon(
                                imageVector = if (hasReminder) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                contentDescription = if (hasReminder) "إلغاء التذكير" else "تفعيل التذكير",
                                tint = if (hasReminder) AccentAmber else TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(tint.copy(alpha = 0.2f))
                    .border(1.dp, InkBlack, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold), color = TextPrimary)
    }
}
