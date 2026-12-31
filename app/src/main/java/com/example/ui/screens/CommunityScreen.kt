package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CommunityPost
import com.example.data.model.PostCategory
import com.example.ui.components.ChipPill
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.ComicSpeechBubble
import com.example.ui.components.FramedAvatar
import com.example.ui.components.ThlifSegmentedTabs
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentSky
import com.example.ui.theme.BgCard
import com.example.ui.theme.BgElevated
import com.example.ui.theme.InkBlack
import com.example.ui.theme.LocalThlifTokens
import com.example.ui.theme.StatusError
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.accentColorFromHex
import com.example.ui.viewmodel.ThlifUiState

@Composable
fun CommunityScreen(
    state: ThlifUiState,
    onCategoryChange: (PostCategory) -> Unit,
    onCreatePost: (String, PostCategory, String, Boolean) -> Unit,
    onToggleLike: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onAddReply: (String, String) -> Unit,
    onDeletePost: (String) -> Unit,
    onToggleClub: (String) -> Unit,
    onRequireAuth: () -> Unit = {}
) {
    val tokens = LocalThlifTokens.current
    var communityTab by remember { mutableIntStateOf(0) } // 0=Feed, 1=Clubs, 2=Leaderboard
    var showCreateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("community_screen"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Community 2D Banner
        item(key = "banner") {
            ComicPanel(
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_community_banner),
                        contentDescription = "مجتمع THLIF",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF0B0C12).copy(alpha = 0.90f),
                                        Color(0xFF0B0C12).copy(alpha = 0.55f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            ComicBadge(
                                text = "قسم المجتمع الجديد",
                                backgroundColor = AccentAmber,
                                contentColor = InkBlack
                            )
                            Text(
                                text = "مجتمع قرّاء THLIF",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = "نقاشات، مراجعات، أندية، ولوحة المتصدرين.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE2E8F0)
                            )
                        }
                        ComicButton(
                            onClick = { showCreateDialog = true },
                            modifier = Modifier.testTag("new_post_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("منشور", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Sleek Segmented Sub-Tabs
        item(key = "subtabs") {
            ThlifSegmentedTabs(
                tabs = listOf(
                    Triple("المنشورات", Icons.Rounded.ChatBubbleOutline, "community_tab_feed"),
                    Triple("الأندية", Icons.Rounded.Groups, "community_tab_clubs"),
                    Triple("المتصدرون", Icons.Rounded.EmojiEvents, "community_tab_leaderboard")
                ),
                selectedIndex = communityTab,
                onSelect = { communityTab = it }
            )
        }

        when (communityTab) {
            0 -> {
                item(key = "cat_filters") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PostCategory.entries) { cat ->
                            ChipPill(
                                label = cat.label,
                                selected = state.communityCategoryFilter == cat,
                                onClick = { onCategoryChange(cat) }
                            )
                        }
                    }
                }

                items(state.filteredPosts, key = { it.id }) { post ->
                    CommunityPostCard(
                        post = post,
                        canDelete = post.authorHandle == state.settings.localHandle ||
                            post.authorHandle == state.onlineUser?.username,
                        onToggleLike = { onToggleLike(post.id) },
                        onToggleBookmark = { onToggleBookmark(post.id) },
                        onAddReply = { txt -> onAddReply(post.id, txt) },
                        onDelete = { onDeletePost(post.id) }
                    )
                }
            }

            1 -> {
                items(state.clubs, key = { it.id }) { club ->
                    val accent = accentColorFromHex(club.accentHex)
                    ComicPanel(cornerRadius = 16.dp, contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accent)
                                    .border(0.9.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = club.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    ComicBadge(text = club.tag, backgroundColor = accent.copy(alpha = 0.25f), contentColor = accent, borderColor = accent)
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(club.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
                                Text(
                                    "${club.memberCount + if (club.isJoined) 1 else 0} عضو",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            ComicButton(
                                onClick = { onToggleClub(club.id) },
                                backgroundColor = if (club.isJoined) BgElevated else accent,
                                contentColor = if (club.isJoined) TextPrimary else Color.White,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (club.isJoined) "منضم ✓" else "انضمام",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }

            2 -> {
                item(key = "lb_intro") {
                    ComicPanel(backgroundColor = BgCard, contentPadding = PaddingValues(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FramedAvatar(
                                avatarUri = state.settings.avatarUri,
                                frameId = state.settings.frameId,
                                frameColorHex = state.settings.frameColorHex,
                                avatarSize = 52.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ترتيبك يرتفع مع كل فصل تقرأه!",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "مجموع قراءتك الحالي: ${state.readingStats.totalChaptersRead} فصل • سلسلة ${state.readingStats.streakDays} يوم",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                items(state.leaderboard, key = { "${it.rank}_${it.handle}" }) { item ->
                    val rankColor = when (item.rank) {
                        1 -> AccentAmber
                        2 -> Color(0xFFE2E8F0)
                        3 -> Color(0xFFFB923C)
                        else -> tokens.accent
                    }
                    ComicPanel(
                        backgroundColor = if (item.isCurrentUser) tokens.accent.copy(alpha = 0.16f) else BgCard,
                        borderColor = if (item.isCurrentUser) tokens.accent.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.07f),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(rankColor)
                                    .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${item.rank}",
                                    color = if (item.rank in 1..3) InkBlack else Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Spacer(Modifier.width(6.dp))
                                    ComicBadge(text = item.badge, backgroundColor = if (item.isCurrentUser) tokens.accent else BgElevated, contentColor = if (item.isCurrentUser) tokens.onAccent else TextSecondary)
                                }
                                Text("@${item.handle}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "${item.chaptersRead} فصل",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AccentEmerald
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(14.dp))
                                    Text("${item.streakDays}ي", style = MaterialTheme.typography.labelMedium, color = AccentAmber)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreatePostDialog(
            onDismiss = { showCreateDialog = false },
            onSubmit = { content, category, tag, spoiler ->
                onCreatePost(content, category, tag, spoiler)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CommunityPostCard(
    post: CommunityPost,
    canDelete: Boolean,
    onToggleLike: () -> Unit,
    onToggleBookmark: () -> Unit,
    onAddReply: (String) -> Unit,
    onDelete: () -> Unit
) {
    val tokens = LocalThlifTokens.current
    var spoilerRevealed by remember { mutableStateOf(!post.hasSpoiler) }
    var showReplies by remember { mutableStateOf(false) }
    var replyText by remember { mutableStateOf("") }

    val badgeColor = when (post.category) {
        PostCategory.NEWS -> AccentAmber
        PostCategory.REVIEW -> AccentSky
        PostCategory.RECOMMENDATION -> AccentEmerald
        PostCategory.SPOILER -> StatusError
        else -> tokens.accent
    }

    ComicSpeechBubble(accentStripColor = badgeColor) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(badgeColor.copy(alpha = 0.25f))
                        .border(1.dp, badgeColor.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = post.authorName.take(1),
                        color = TextPrimary,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(post.authorName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Spacer(Modifier.width(6.dp))
                        ComicBadge(text = post.authorBadge, backgroundColor = badgeColor, contentColor = if (badgeColor == AccentAmber || badgeColor == AccentSky || badgeColor == AccentEmerald) InkBlack else Color.White)
                    }
                    Text("@${post.authorHandle} • ${post.timeLabel}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                }
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف المنشور", tint = TextSecondary)
                    }
                }
            }

            if (post.mangaTag.isNotBlank()) {
                ComicBadge(text = "# ${post.mangaTag}", backgroundColor = BgElevated, contentColor = tokens.accent, borderColor = tokens.accent.copy(alpha = 0.25f))
            }

            if (!spoilerRevealed) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(StatusError.copy(alpha = 0.16f))
                        .border(1.5.dp, StatusError, RoundedCornerShape(12.dp))
                        .clickable { spoilerRevealed = true }
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, tint = StatusError, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("تحذير حرق — اضغط لإظهار المحتوى", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else {
                Text(
                    text = post.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.07f), thickness = 0.8.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onToggleLike) {
                        Icon(
                            imageVector = if (post.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "إعجاب",
                            tint = if (post.isLiked) StatusError else TextSecondary
                        )
                    }
                    Text(
                        text = post.likes.toString(),
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(onClick = { showReplies = !showReplies }) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubbleOutline,
                            contentDescription = "الردود",
                            tint = if (showReplies) tokens.accent else TextSecondary
                        )
                    }
                    Text(
                        text = post.replies.size.toString(),
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (post.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "حفظ المنشور",
                        tint = if (post.isBookmarked) AccentAmber else TextSecondary
                    )
                }
            }

            if (showReplies) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(BgElevated)
                        .border(0.8.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    post.replies.forEach { rep ->
                        Column {
                            Text(
                                "${rep.authorName} • ${rep.timeLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.accent
                            )
                            Text(rep.content, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = replyText,
                            onValueChange = { replyText = it },
                            placeholder = { Text("اكتب رداً...", color = TextSecondary, fontSize = 12.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = tokens.accent,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.10f),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                if (replyText.isNotBlank()) {
                                    onAddReply(replyText)
                                    replyText = ""
                                }
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "إرسال الرد", tint = tokens.accent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreatePostDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, PostCategory, String, Boolean) -> Unit
) {
    val tokens = LocalThlifTokens.current
    var content by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(PostCategory.DISCUSSION) }
    var hasSpoiler by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgCard,
        title = { Text("إنشاء منشور جديد", color = TextPrimary, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PostCategory.entries.filter { it != PostCategory.ALL }) { cat ->
                        ChipPill(
                            label = cat.label,
                            selected = category == cat,
                            onClick = { category = cat }
                        )
                    }
                }
                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text("اسم المانجا/المانهوا (اختياري)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.accent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("شاركنا رأيك أو توصيتك...") },
                    minLines = 3,
                    maxLines = 6,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.accent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { hasSpoiler = !hasSpoiler }
                ) {
                    Checkbox(
                        checked = hasSpoiler,
                        onCheckedChange = { hasSpoiler = it },
                        colors = CheckboxDefaults.colors(checkedColor = StatusError)
                    )
                    Text("يحتوي على حرق للأحداث", color = TextPrimary, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            ComicButton(onClick = { onSubmit(content, category, tag, hasSpoiler) }) {
                Text("نشر", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = TextSecondary) }
        }
    )
}
