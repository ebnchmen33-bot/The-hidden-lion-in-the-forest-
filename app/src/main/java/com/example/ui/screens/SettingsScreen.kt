package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ReaderMode
import com.example.data.model.ReaderWidth
import com.example.ui.components.ChipPill
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.ComicSectionHeader
import com.example.ui.components.ProfileBannerHeader
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentPink
import com.example.ui.theme.AccentPresets
import com.example.ui.theme.AccentSky
import com.example.ui.theme.BgCard
import com.example.ui.theme.BgElevated
import com.example.ui.theme.InkBlack
import com.example.ui.theme.LocalThlifTokens
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ThlifUiState

@Composable
fun SettingsScreen(
    state: ThlifUiState,
    onOpenProfileEdit: () -> Unit,
    onOpenStudio: () -> Unit = {},
    onOpenAuth: () -> Unit,
    onLogout: () -> Unit,
    onSyncCloud: () -> Unit,
    onSetAccentHex: (String) -> Unit,
    onSetComic2D: (Boolean) -> Unit,
    onSetCardBorders: (Boolean) -> Unit,
    onSetSpeedlines: (Boolean) -> Unit,
    onResetAppearance: () -> Unit,
    onSetReaderMode: (ReaderMode) -> Unit,
    onSetReaderWidth: (ReaderWidth) -> Unit,
    onSetDataSaver: (Boolean) -> Unit,
    onSetAutoNext: (Boolean) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetBrightness: (Float) -> Unit,
    onSetWarmMode: (Boolean) -> Unit,
    onSetPreferredLang: (String) -> Unit,
    onClearDownloads: () -> Unit,
    onClearHistory: () -> Unit,
    onSetNotifyChapters: (Boolean) -> Unit,
    onSetNotifyAnnouncements: (Boolean) -> Unit,
    onSetNotifyCommunity: (Boolean) -> Unit,
    onSetNotifyStreak: (Boolean) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onToggleAdult: (Boolean) -> Unit,
    onOpenSources: () -> Unit,
    onRestoreSources: () -> Unit,
    onCheckWorkerHealth: () -> Unit,
    onOpenReport: () -> Unit,
    onReplayIntro: () -> Unit = {},
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalThlifTokens.current
    val s = state.settings
    var query by remember { mutableStateOf("") }

    // Collapsible sections — cleanly organized instead of messy flat list
    var expandedSection by remember { mutableStateOf<String?>("appearance") }
    fun isVisible(keywords: String): Boolean {
        val q = query.trim()
        return q.isBlank() || keywords.contains(q, ignoreCase = true)
    }
    fun isOpen(key: String): Boolean = query.isNotBlank() || expandedSection == key
    fun toggle(key: String) {
        expandedSection = if (expandedSection == key) null else key
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            ComicSectionHeader(
                title = "الإعدادات المنظمة",
                subtitle = "مقسّمة في 8 فئات واضحة وسهلة الوصول"
            )
        }

        // Settings Search Bar
        item(key = "settings_search") {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث في الإعدادات (مثلاً: لون، قارئ، إشعارات، +18)...", color = TextSecondary, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = tokens.accent) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.accent,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = BgElevated,
                    unfocusedContainerColor = BgElevated
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_search_input")
            )
        }

        // 1. Account & Cloud Sync
        if (isVisible("الحساب الملف الشخصي تسجيل دخول مزامنة سحابية account sync")) {
            item(key = "sec_account") {
                SettingsCategoryCard(
                    title = "1. الحساب والمزامنة السحابية",
                    subtitle = state.onlineUser?.let { "متصل: ${it.displayName} (@${it.username})" } ?: "ملف محلي: ${s.localDisplayName}",
                    icon = Icons.Rounded.AccountCircle,
                    accent = tokens.accent,
                    expanded = isOpen("account"),
                    onToggle = { toggle("account") }
                ) {
                    ProfileBannerHeader(
                        displayName = state.onlineUser?.displayName ?: s.localDisplayName,
                        handle = state.onlineUser?.username ?: s.localHandle,
                        profileTitle = s.profileTitle,
                        bio = s.localBio,
                        avatarUri = s.avatarUri,
                        bannerUri = s.bannerUri,
                        frameId = s.frameId,
                        frameColorHex = s.frameColorHex,
                        bannerHeight = 112.dp,
                        avatarSize = 72.dp
                    )
                    Spacer(Modifier.height(10.dp))
                    val isSignedIn = state.onlineUser != null
                    ComicButton(
                        onClick = onOpenStudio,
                        backgroundColor = if (isSignedIn) AccentPink else BgElevated,
                        contentColor = if (isSignedIn) Color.White else TextSecondary,
                        borderColor = if (isSignedIn) AccentPink.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.14f),
                        enableGlow = isSignedIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_studio_btn")
                    ) {
                        Icon(
                            imageVector = if (isSignedIn) Icons.Rounded.Palette else Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isSignedIn) "استوديو البنر والإطارات" else "استوديو المظهر (يتطلب تسجيل الدخول)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ComicButton(
                            onClick = onOpenProfileEdit,
                            backgroundColor = BgElevated,
                            contentColor = if (isSignedIn) TextPrimary else TextSecondary,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (!isSignedIn) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                            }
                            Text("تعديل الاسم", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                        if (!isSignedIn) {
                            ComicButton(
                                onClick = onOpenAuth,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_google_signin_btn")
                            ) {
                                Text("دخول غوغل", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                            }
                        } else {
                            ComicButton(
                                onClick = onSyncCloud,
                                enabled = !state.isSyncingCloud,
                                backgroundColor = AccentEmerald,
                                contentColor = InkBlack,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (state.isSyncingCloud) "مزامنة..." else "مزامنة الآن", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    if (state.onlineUser != null) {
                        Spacer(Modifier.height(6.dp))
                        ComicButton(
                            onClick = onLogout,
                            backgroundColor = StatusError.copy(alpha = 0.16f),
                            contentColor = StatusError,
                            borderColor = StatusError.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("تسجيل الخروج من غوغل", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // 2. 2D Appearance & Colors (with White preset!)
        if (isVisible("المظهر اللون 2d حدود خلفية بنفسجي ابيض سماوي appearance theme color")) {
            item(key = "sec_appearance") {
                SettingsCategoryCard(
                    title = "2. المظهر 2D والألوان",
                    subtitle = "تخصيص لون التطبيق وستايل الكوميكس",
                    icon = Icons.Rounded.Palette,
                    accent = AccentPink,
                    expanded = isOpen("appearance"),
                    onToggle = { toggle("appearance") }
                ) {
                    Text("لون التمييز الأساسي", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(AccentPresets) { preset ->
                            val isSelected = s.accentHex.equals(preset.hex, ignoreCase = true)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSetAccentHex(preset.hex) }
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(preset.color)
                                        .border(if (isSelected) 2.5.dp else 1.dp, if (isSelected) Color.White else Color.White.copy(alpha = 0.14f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = "اللون المختار",
                                            tint = if (preset.hex == "#FFFFFF" || preset.hex == "#F59E0B") InkBlack else Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(preset.label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            }
                        }
                    }
                    SettingsDivider()
                    SettingsSwitchRow("تفعيل أسلوب الكوميكس 2D", "حدود حبر سوداء وظلال حادة واضحة", s.comic2DEnabled, onSetComic2D)
                    SettingsSwitchRow("إظهار حدود البطاقات والأغلفة", "إطار واضح حول كل بطاقة مانجا", s.showCardBorders, onSetCardBorders)
                    SettingsSwitchRow("خطوط السرعة ونقاط الهافتون", "خلفية 2D مستوحاة من صفحات المانجا", s.speedlinesEnabled, onSetSpeedlines)
                    Spacer(Modifier.height(8.dp))
                    ComicButton(
                        onClick = onResetAppearance,
                        backgroundColor = BgElevated,
                        contentColor = TextPrimary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("استعادة المظهر الافتراضي", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // 3. Reader & Performance
        if (isVisible("القارئ ويب تون صفحات سطوع توفير البيانات لغة الفصول reader performance")) {
            item(key = "sec_reader") {
                SettingsCategoryCard(
                    title = "3. القارئ والأداء",
                    subtitle = s.readerMode.label,
                    icon = Icons.Rounded.MenuBook,
                    accent = AccentSky,
                    expanded = isOpen("reader"),
                    onToggle = { toggle("reader") }
                ) {
                    Text("وضع القراءة الافتراضي", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReaderMode.entries.forEach { mode ->
                            ChipPill(
                                label = if (mode == ReaderMode.WEBTOON) "ويب تون عمودي" else "صفحات منفصلة",
                                selected = s.readerMode == mode,
                                onClick = { onSetReaderMode(mode) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("عرض الصفحة", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReaderWidth.entries.forEach { w ->
                            ChipPill(
                                label = w.label,
                                selected = s.readerWidth == w,
                                onClick = { onSetReaderWidth(w) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("اللغة المفضلة للفصول", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChipPill("العربية", s.preferredChapterLang == "ar", { onSetPreferredLang("ar") }, modifier = Modifier.weight(1f))
                        ChipPill("الإنجليزية", s.preferredChapterLang == "en", { onSetPreferredLang("en") }, modifier = Modifier.weight(1f))
                        ChipPill("الكل", s.preferredChapterLang == "all", { onSetPreferredLang("all") }, modifier = Modifier.weight(1f))
                    }
                    SettingsDivider()
                    SettingsSwitchRow("وضع توفير البيانات", "جلب صور مضغوطة لتسريع القراءة", s.dataSaver, onSetDataSaver)
                    SettingsSwitchRow("الانتقال التلقائي للفصل التالي", "زر سريع عند نهاية الفصل", s.autoNextChapter, onSetAutoNext)
                    SettingsSwitchRow("إبقاء الشاشة مضاءة أثناء القراءة", "يمنع انطفاء الشاشة في القارئ", s.keepScreenOn, onSetKeepScreenOn)
                    SettingsSwitchRow("وضع حماية العين الدافئ", "طبقة دافئة مريحة للقراءة الليلية", s.warmEyeCareDefault, onSetWarmMode)
                    Spacer(Modifier.height(6.dp))
                    Text("السطوع الافتراضي للقارئ: ${(s.defaultBrightness * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Slider(
                        value = s.defaultBrightness,
                        onValueChange = onSetBrightness,
                        valueRange = 0.25f..1f,
                        colors = SliderDefaults.colors(thumbColor = tokens.accent, activeTrackColor = tokens.accent)
                    )
                }
            }
        }

        // 4. Downloads & Storage
        if (isVisible("التنزيلات التخزين السجل حذف ذاكرة storage downloads history")) {
            item(key = "sec_storage") {
                SettingsCategoryCard(
                    title = "4. التنزيلات والتخزين",
                    subtitle = "${state.downloads.size} تنزيل • ${state.progressHistory.size} في السجل",
                    icon = Icons.Rounded.Download,
                    accent = AccentEmerald,
                    expanded = isOpen("storage"),
                    onToggle = { toggle("storage") }
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ComicButton(
                            onClick = onClearHistory,
                            backgroundColor = BgElevated,
                            contentColor = TextPrimary,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("مسح السجل", style = MaterialTheme.typography.labelLarge)
                        }
                        ComicButton(
                            onClick = onClearDownloads,
                            backgroundColor = StatusError.copy(alpha = 0.22f),
                            contentColor = StatusError,
                            borderColor = StatusError,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("تفريغ التنزيلات", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // 5. Notifications & Daily Reading Goal
        if (isVisible("الاشعارات تنبيهات الهدف اليومي فصول مجتمع notifications goal")) {
            item(key = "sec_notifications") {
                SettingsCategoryCard(
                    title = "5. الإشعارات والهدف اليومي",
                    subtitle = "الهدف اليومي: ${s.dailyChapterGoal} فصول",
                    icon = Icons.Rounded.Notifications,
                    accent = AccentAmber,
                    expanded = isOpen("notifications"),
                    onToggle = { toggle("notifications") }
                ) {
                    SettingsSwitchRow("إشعارات الفصول الجديدة", "تنبيه عند صدور فصل لأعمالك المنتظرة", s.notifyChapters, onSetNotifyChapters)
                    SettingsSwitchRow("الإعلانات الرسمية من الإدارة", "مزامنة إعلانات Worker تلقائياً", s.notifyAnnouncements, onSetNotifyAnnouncements)
                    SettingsSwitchRow("إشعارات المجتمع والردود", "تنبيه عند نشر مشاركة أو تفاعل جديد", s.notifyCommunity, onSetNotifyCommunity)
                    SettingsSwitchRow("تذكير الهدف وسلسلة القراءة", "تهنئة عند إكمال هدفك اليومي", s.notifyStreak, onSetNotifyStreak)
                    SettingsDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("هدف القراءة اليومي", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("عدد الفصول المستهدفة يومياً", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onSetDailyGoal(s.dailyChapterGoal - 1) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "تقليل الهدف", tint = TextPrimary)
                            }
                            ComicBadge(text = "${s.dailyChapterGoal}", backgroundColor = AccentAmber, contentColor = InkBlack)
                            IconButton(onClick = { onSetDailyGoal(s.dailyChapterGoal + 1) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "زيادة الهدف", tint = TextPrimary)
                            }
                        }
                    }
                }
            }
        }

        // 6. Privacy & +18 Safety
        if (isVisible("الخصوصية الامان 18 بالغين محتوى حساس privacy safety adult")) {
            item(key = "sec_privacy") {
                SettingsCategoryCard(
                    title = "6. الخصوصية والأمان (+18)",
                    subtitle = if (s.adultEnabled) "وضع +18 مفعّل" else "مقفل وآمن افتراضياً",
                    icon = Icons.Rounded.Shield,
                    accent = StatusError,
                    expanded = isOpen("privacy"),
                    onToggle = { toggle("privacy") }
                ) {
                    SettingsSwitchRow(
                        title = "إظهار أعمال +18",
                        subtitle = "يتطلب تأكيداً صريحاً للعمر قبل التفعيل",
                        checked = s.adultEnabled,
                        onCheckedChange = onToggleAdult
                    )
                }
            }
        }

        // 7. Sources & Worker Health
        if (isVisible("المصادر الخادم سوامي فحص الاتصال sources server worker health")) {
            item(key = "sec_sources") {
                SettingsCategoryCard(
                    title = "7. المصادر وحالة الخادم",
                    subtitle = "${state.sources.size} مصدر • ${if (state.workerHealth.ok) "Worker متصل" else "فحص متاح"}",
                    icon = Icons.Rounded.Public,
                    accent = AccentSky,
                    expanded = isOpen("sources"),
                    onToggle = { toggle("sources") }
                ) {
                    ComicPanel(backgroundColor = BgElevated, contentPadding = PaddingValues(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (state.workerHealth.ok) Icons.Rounded.CloudDone else Icons.Rounded.CloudSync,
                                contentDescription = null,
                                tint = if (state.workerHealth.ok) StatusSuccess else AccentAmber
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("حالة خادم THLIF Worker + D1", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(state.workerHealth.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ComicButton(onClick = onCheckWorkerHealth, backgroundColor = AccentSky, contentColor = InkBlack, modifier = Modifier.weight(1f)) {
                            Text("فحص الاتصال", style = MaterialTheme.typography.labelLarge)
                        }
                        ComicButton(onClick = onOpenSources, modifier = Modifier.weight(1f)) {
                            Text("دليل المصادر", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    if (s.disabledSourceIds.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        ComicButton(
                            onClick = onRestoreSources,
                            backgroundColor = BgElevated,
                            contentColor = TextPrimary,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("استعادة المصادر المخفية (${s.disabledSourceIds.size})", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // 8. About, Support & Official Social Links
        if (isVisible("حول التطبيق الدعم تيك توك انستغرام تيليجرام بلاغ about support social")) {
            item(key = "sec_about") {
                SettingsCategoryCard(
                    title = "8. حول THLIF والدعم الرسمي",
                    subtitle = "حساباتنا الرسمية وخدمة البلاغات",
                    icon = Icons.Rounded.Info,
                    accent = AccentEmerald,
                    expanded = isOpen("about"),
                    onToggle = { toggle("about") }
                ) {
                    Text(
                        "THLIF — منصة عربية للمانجا والمانهوا بأسلوب 2D عصري. النسخة 2.0 (Android Native).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    SocialLinkRow(
                        platform = "TikTok",
                        handle = "@izhpn",
                        url = "https://www.tiktok.com/@izhpn?_r=1&_t=ZS-9BwzfCv4zAa",
                        context = context,
                        onCopied = { onShowMessage("تم نسخ حساب @izhpn") }
                    )
                    SocialLinkRow(
                        platform = "Instagram",
                        handle = "@x2fof",
                        url = "https://www.instagram.com/x2fof/",
                        context = context,
                        onCopied = { onShowMessage("تم نسخ حساب @x2fof") }
                    )
                    SocialLinkRow(
                        platform = "Telegram",
                        handle = "@hakemo911",
                        url = "https://t.me/hakemo911",
                        context = context,
                        onCopied = { onShowMessage("تم نسخ حساب @hakemo911") }
                    )
                    Spacer(Modifier.height(10.dp))
                    ComicButton(
                        onClick = onReplayIntro,
                        backgroundColor = BgElevated,
                        contentColor = TextPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_replay_intro_btn")
                    ) {
                        Icon(Icons.Rounded.Slideshow, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("إعادة عرض المقدمة التعريفية", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.height(8.dp))
                    ComicButton(
                        onClick = onOpenReport,
                        backgroundColor = StatusError,
                        contentColor = Color.White,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.BugReport, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("إرسال بلاغ أو اقتراح للإدارة", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCategoryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    ComicPanel(
        cornerRadius = 18.dp,
        backgroundColor = BgCard,
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.16f))
                        .border(0.9.dp, accent.copy(alpha = 0.30f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                    Text(subtitle, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "طي القسم" else "توسيع القسم",
                    tint = TextSecondary
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    content = content
                )
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val tokens = LocalThlifTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = tokens.onAccent,
                checkedTrackColor = tokens.accent,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = BgElevated
            )
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(color = Color.White.copy(alpha = 0.07f), thickness = 0.8.dp, modifier = Modifier.padding(vertical = 6.dp))
}

@Composable
private fun SocialLinkRow(
    platform: String,
    handle: String,
    url: String,
    context: Context,
    onCopied: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(BgElevated)
            .border(0.8.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(platform, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(handle, style = MaterialTheme.typography.labelMedium, color = LocalThlifTokens.current.accent)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ComicButton(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText(platform, handle))
                    onCopied()
                },
                backgroundColor = BgCard,
                contentColor = TextPrimary,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("نسخ", style = MaterialTheme.typography.labelMedium)
            }
            ComicButton(
                onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("فتح", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
