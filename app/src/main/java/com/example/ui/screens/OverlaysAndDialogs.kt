package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.model.MangaItem
import com.example.data.model.MangaSource
import com.example.data.model.OnlineUser
import com.example.data.remote.onGoogleSignInClicked
import com.example.ui.components.ChipPill
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.OnlineImage
import com.example.ui.components.ThlifLogoMark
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
import com.example.ui.viewmodel.ReportDialogState

@Composable
fun SourcesDialog(
    sources: List<MangaSource>,
    activeSourceId: String,
    disabledSourceIds: Set<String>,
    adultEnabled: Boolean,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSelect: (MangaSource) -> Unit,
    onToggleDisabled: (String) -> Unit,
    onRefresh: () -> Unit = {}
) {
    val tokens = LocalThlifTokens.current
    var search by remember { mutableStateOf("") }
    var langFilter by remember { mutableStateOf("ALL") }

    val filtered = remember(sources, search, langFilter, adultEnabled) {
        sources.filter { s ->
            val adultOk = adultEnabled || !s.isNsfw
            val qOk = search.isBlank() || s.name.contains(search, ignoreCase = true)
            val lOk = when (langFilter) {
                "AR" -> s.lang.startsWith("AR", ignoreCase = true) || s.isBuiltIn
                "EN" -> s.lang.startsWith("EN", ignoreCase = true) || s.isBuiltIn
                else -> true
            }
            adultOk && qOk && lOk
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgCard,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = tokens.accent)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("المصادر الموحّدة", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("${filtered.size} مصدر بدون تكرار", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    }
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "تحديث المصادر", tint = tokens.accent)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("ابحث عن مصدر...", color = TextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.accent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.10f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = BgElevated,
                        unfocusedContainerColor = BgElevated
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipPill("الكل", langFilter == "ALL", { langFilter = "ALL" })
                    ChipPill("عربي", langFilter == "AR", { langFilter = "AR" }, selectedColor = AccentEmerald, selectedContentColor = InkBlack)
                    ChipPill("EN", langFilter == "EN", { langFilter = "EN" }, selectedColor = AccentSky, selectedContentColor = InkBlack)
                }
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = tokens.accent, strokeWidth = 2.5.dp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtered, key = { it.id }) { src ->
                            val isDisabled = src.id in disabledSourceIds
                            val isActive = src.id == activeSourceId
                            ComicPanel(
                                backgroundColor = if (isActive) tokens.accent.copy(alpha = 0.14f) else BgElevated,
                                borderColor = if (isActive) tokens.accent.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.06f),
                                showShadow = false,
                                cornerRadius = 14.dp,
                                onClick = { if (!isDisabled) onSelect(src) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = src.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isDisabled) TextSecondary else TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            ComicBadge(
                                                text = src.badge.ifBlank { src.lang },
                                                backgroundColor = if (src.isBuiltIn) AccentEmerald.copy(alpha = 0.2f) else tokens.accent.copy(alpha = 0.18f),
                                                contentColor = if (src.isBuiltIn) AccentEmerald else tokens.accent,
                                                borderColor = if (src.isBuiltIn) AccentEmerald.copy(alpha = 0.4f) else tokens.accent.copy(alpha = 0.35f)
                                            )
                                            if (src.isNsfw) {
                                                ComicBadge(text = "+18", backgroundColor = StatusError.copy(alpha = 0.2f), contentColor = StatusError, borderColor = StatusError.copy(alpha = 0.4f))
                                            }
                                        }
                                    }
                                    if (isActive) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = "المصدر النشط",
                                            tint = tokens.accent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    if (!src.isBuiltIn) {
                                        IconButton(onClick = { onToggleDisabled(src.id) }) {
                                            Icon(
                                                imageVector = if (isDisabled) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                contentDescription = if (isDisabled) "إظهار المصدر" else "إخفاء المصدر",
                                                tint = if (isDisabled) StatusError else TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            ComicButton(onClick = onDismiss, backgroundColor = BgElevated, contentColor = TextPrimary) {
                Text("إغلاق", style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}

@Composable
fun OnlineAuthDialog(
    initialError: String? = null,
    onDismiss: () -> Unit,
    onGoogleSuccess: (OnlineUser) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isBusy by remember { mutableStateOf(false) }
    var error by remember(initialError) { mutableStateOf(initialError) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgCard,
        shape = RoundedCornerShape(26.dp),
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(BgElevated)
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    ThlifLogoMark(dotColor = AccentAmber)
                }
                Text(
                    text = "تسجيل الدخول بحساب غوغل",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "تصفح واقرأ المانجا بحرية دون تسجيل دخول. عند تسجيل الدخول بحساب غوغل يمكنك تخصيص البنر والصورة والاسم والإطارات ومزامنة مكتبتك سحابياً.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
                GoogleSignInPillButton(
                    isLoading = isBusy,
                    label = "المتابعة بحساب غوغل",
                    onClick = {
                        error = null
                        isBusy = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = { user ->
                                isBusy = false
                                onGoogleSuccess(user)
                            },
                            onAuthError = { msg ->
                                isBusy = false
                                error = msg
                            },
                            onAuthCancelled = {
                                isBusy = false
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_google_signin_btn")
                )
                if (!error.isNullOrBlank()) {
                    Text(
                        text = error.orEmpty(),
                        color = StatusError,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("لاحقاً", color = TextSecondary)
            }
        }
    )
}

@Composable
fun ReportDialog(
    report: ReportDialogState,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    val tokens = LocalThlifTokens.current
    val reasons = listOf("فصل لا يفتح", "ترجمة خاطئة", "صفحات ناقصة", "محتوى مخالف", "اقتراح تحسين")
    var selectedReason by remember { mutableStateOf(reasons.first()) }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgCard,
        shape = RoundedCornerShape(24.dp),
        title = { Text("إبلاغ عن: ${report.mangaTitle}", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                reasons.forEach { r ->
                    ChipPill(
                        label = r,
                        selected = selectedReason == r,
                        onClick = { selectedReason = r },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("تفاصيل إضافية (اختياري)") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.accent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = BgElevated,
                        unfocusedContainerColor = BgElevated
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            ComicButton(onClick = { onSubmit(selectedReason, details) }, backgroundColor = StatusError, contentColor = Color.White) {
                Text("إرسال البلاغ", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = TextSecondary) }
        }
    )
}

@Composable
fun SurpriseMangaDialog(
    manga: MangaItem,
    onDismiss: () -> Unit,
    onPickAnother: () -> Unit,
    onOpen: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgCard,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = AccentAmber)
                Spacer(Modifier.width(8.dp))
                Text("ترشيح THLIF العشوائي", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OnlineImage(
                    url = manga.coverUrl,
                    contentDescription = manga.displayTitle,
                    modifier = Modifier
                        .size(width = 140.dp, height = 200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                )
                Text(
                    text = manga.displayTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ComicBadge(text = "★ ${manga.scoreOutOfTen}", backgroundColor = AccentAmber, contentColor = InkBlack)
                    ComicBadge(text = manga.originLabel, backgroundColor = AccentSky.copy(alpha = 0.22f), contentColor = AccentSky, borderColor = AccentSky.copy(alpha = 0.45f))
                }
                Text(
                    text = manga.description.take(140).ifBlank { "اضغط فتح لاستعراض الفصول." },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 3,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            ComicButton(onClick = onOpen) { Text("فتح العمل", style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = {
            TextButton(onClick = onPickAnother) { Text("اختيار آخر", color = AccentAmber) }
        }
    )
}

@Composable
fun AdultConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgCard,
        shape = RoundedCornerShape(24.dp),
        title = { Text("تأكيد العمر (+18)", color = StatusError, style = MaterialTheme.typography.titleLarge) },
        text = {
            Text(
                "هذا الوضع يُظهر أعمالاً ومصادر مخصصة للبالغين فقط. هل تؤكد أن عمرك 18 عاماً أو أكثر؟",
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            ComicButton(onClick = onConfirm, backgroundColor = StatusError, contentColor = Color.White) {
                Text("نعم، عمري +18", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = TextSecondary) }
        }
    )
}

@Composable
fun ProfileEditDialog(
    currentName: String,
    currentHandle: String,
    currentBio: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    val tokens = LocalThlifTokens.current
    var name by remember { mutableStateOf(currentName) }
    var handle by remember { mutableStateOf(currentHandle) }
    var bio by remember { mutableStateOf(currentBio) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgCard,
        shape = RoundedCornerShape(24.dp),
        title = { Text("تعديل بيانات الملف", color = TextPrimary, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("الاسم الظاهر") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.accent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = BgElevated,
                        unfocusedContainerColor = BgElevated
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it },
                    label = { Text("المعرّف (@)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.accent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = BgElevated,
                        unfocusedContainerColor = BgElevated
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("نبذة عنك") },
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.accent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = BgElevated,
                        unfocusedContainerColor = BgElevated
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            ComicButton(onClick = { onSave(name, handle, bio) }) {
                Text("حفظ", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = TextSecondary) }
        }
    )
}
