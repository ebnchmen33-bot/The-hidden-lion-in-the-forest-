package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AppNotification
import com.example.data.model.NotificationKind
import com.example.ui.components.ChipPill
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.EmptyStatePanel
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentSky
import com.example.ui.theme.BgCard
import com.example.ui.theme.BgDeep
import com.example.ui.theme.InkBlack
import com.example.ui.theme.LocalThlifTokens
import com.example.ui.theme.StatusError
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ThlifUiState

@Composable
fun NotificationsScreen(
    state: ThlifUiState,
    onBack: () -> Unit,
    onRefreshAnnouncements: () -> Unit,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    onDelete: (String) -> Unit,
    onOpenNotification: (AppNotification) -> Unit
) {
    BackHandler(onBack = onBack)

    val tokens = LocalThlifTokens.current
    var filterKind by remember { mutableStateOf<NotificationKind?>(null) }
    val filtered = remember(state.notifications, filterKind) {
        if (filterKind == null) state.notifications else state.notifications.filter { it.kind == filterKind }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("notifications_screen")
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("notif_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("الإشعارات", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                    if (state.unreadNotificationCount > 0) {
                        Spacer(Modifier.width(8.dp))
                        ComicBadge(text = "${state.unreadNotificationCount} جديد", backgroundColor = StatusError, contentColor = Color.White)
                    }
                }
                Text("الإعلانات الرسمية، الفصول، والمجتمع", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            }
            IconButton(onClick = onRefreshAnnouncements) {
                Icon(Icons.Rounded.Refresh, contentDescription = "تحديث الإعلانات", tint = tokens.accent)
            }
        }

        // Quick Actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ComicButton(
                onClick = onMarkAllRead,
                backgroundColor = AccentEmerald,
                contentColor = InkBlack,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("تعليم الكل كمقروء", style = MaterialTheme.typography.labelMedium)
            }
            ComicButton(
                onClick = onClearAll,
                backgroundColor = BgCard,
                contentColor = TextSecondary,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("مسح", style = MaterialTheme.typography.labelMedium)
            }
        }

        // Filters
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { ChipPill("الكل (${state.notifications.size})", filterKind == null, { filterKind = null }) }
            items(NotificationKind.entries) { k ->
                ChipPill(
                    label = k.label,
                    selected = filterKind == k,
                    onClick = { filterKind = k }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                item(key = "empty") {
                    EmptyStatePanel(
                        title = "لا توجد إشعارات",
                        subtitle = "كل شيء هادئ الآن. سنُعلمك فور صدور إعلان جديد أو تفاعل في المجتمع.",
                        actionLabel = "جلب الإعلانات الرسمية",
                        onAction = onRefreshAnnouncements
                    )
                }
            } else {
                items(filtered, key = { it.id }) { n ->
                    val (icon, tint) = when (n.kind) {
                        NotificationKind.ANNOUNCEMENT -> Icons.Rounded.Campaign to AccentAmber
                        NotificationKind.CHAPTER -> Icons.Rounded.AutoStories to AccentSky
                        NotificationKind.COMMUNITY -> Icons.Rounded.Groups to tokens.accent
                        NotificationKind.STREAK -> Icons.Rounded.LocalFireDepartment to AccentEmerald
                        NotificationKind.SYSTEM -> Icons.Rounded.Notifications to tokens.accent
                    }
                    ComicPanel(
                        backgroundColor = if (n.isRead) BgCard.copy(alpha = 0.72f) else BgCard,
                        borderColor = if (n.isRead) InkBlack else tint,
                        onClick = { onOpenNotification(n) },
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(tint.copy(alpha = 0.2f))
                                    .border(1.5.dp, InkBlack, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(n.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, modifier = Modifier.weight(1f))
                                    if (!n.isRead) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(StatusError)
                                        )
                                    }
                                }
                                Text(n.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Spacer(Modifier.height(2.dp))
                                Text("${n.kind.label} • ${n.timeLabel}", style = MaterialTheme.typography.labelMedium, color = tint)
                            }
                            IconButton(onClick = { onDelete(n.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الإشعار", tint = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}
