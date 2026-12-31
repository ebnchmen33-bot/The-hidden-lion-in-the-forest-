package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.AvatarFramesCatalog
import com.example.data.model.BannerPreset
import com.example.data.model.DEFAULT_BANNER_PRESETS
import com.example.data.model.FRAME_COLOR_PALETTE
import com.example.data.model.FrameCategory
import com.example.data.model.PROFILE_TITLES
import com.example.ui.components.ChipPill
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicSectionHeader
import com.example.ui.components.FramePreviewSwatch
import com.example.ui.components.ProfileBannerHeader
import com.example.ui.components.ThlifSegmentedTabs
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.BgCard
import com.example.ui.theme.BgDeep
import com.example.ui.theme.BgElevated
import com.example.ui.theme.BgSurface
import com.example.ui.theme.InkBlack
import com.example.ui.theme.LocalThlifTokens
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.accentColorFromHex
import com.example.ui.viewmodel.ThlifUiState
import java.io.File

@Composable
fun ProfileStudioScreen(
    state: ThlifUiState,
    onBack: () -> Unit,
    onSave: (avatarUri: String, bannerUri: String, frameId: String, frameColorHex: String, title: String) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val tokens = LocalThlifTokens.current
    val s = state.settings

    var avatarUri by remember { mutableStateOf(s.avatarUri) }
    var bannerUri by remember { mutableStateOf(s.bannerUri) }
    var frameId by remember { mutableStateOf(s.frameId) }
    var frameColorHex by remember { mutableStateOf(s.frameColorHex) }
    var profileTitle by remember { mutableStateOf(s.profileTitle) }

    var selectedCategoryIdx by remember { mutableStateOf(0) } // 0=Animated, 1=Colorable, 2=Classic
    val selectedCategory = when (selectedCategoryIdx) {
        0 -> FrameCategory.ANIMATED_3D
        1 -> FrameCategory.COLORABLE
        else -> FrameCategory.CLASSIC
    }
    var frameSearch by remember { mutableStateOf("") }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            copyPickedImageToInternal(context, uri, "custom_avatar")?.let { path ->
                avatarUri = path
            }
        }
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            copyPickedImageToInternal(context, uri, "custom_banner")?.let { path ->
                bannerUri = path
            }
        }
    }

    val filteredFrames = remember(selectedCategory, frameSearch) {
        val list = when (selectedCategory) {
            FrameCategory.ANIMATED_3D -> AvatarFramesCatalog.animatedFrames
            FrameCategory.COLORABLE -> AvatarFramesCatalog.colorableFrames
            FrameCategory.CLASSIC -> AvatarFramesCatalog.classicFrames
        }
        val q = frameSearch.trim()
        if (q.isBlank()) list else list.filter { it.name.contains(q, ignoreCase = true) }
    }

    val allBanners: List<BannerPreset> = remember(state.anilistBanners) {
        DEFAULT_BANNER_PRESETS + state.anilistBanners
    }

    val displayName = state.onlineUser?.displayName ?: s.localDisplayName
    val handle = state.onlineUser?.username ?: s.localHandle

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .testTag("profile_studio_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sleek Frosted Top Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgSurface.copy(alpha = 0.96f))
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("studio_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = TextPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("استوديو المظهر الشخصي", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("@$handle • تخصيص الصورة والبنر والإطارات", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    }
                    IconButton(
                        onClick = {
                            avatarUri = state.onlineUser?.photoUrl.orEmpty()
                            bannerUri = ""
                            frameId = "anim_sakura"
                            frameColorHex = "#8B5CF6"
                            profileTitle = "قارئ THLIF"
                        }
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "إعادة ضبط", tint = TextSecondary)
                    }
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.06f), thickness = 0.8.dp)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Live Luxury Banner + Avatar Preview
                item(key = "live_preview") {
                    ProfileBannerHeader(
                        displayName = displayName,
                        handle = handle,
                        profileTitle = profileTitle,
                        bio = s.localBio,
                        avatarUri = avatarUri,
                        bannerUri = bannerUri,
                        frameId = frameId,
                        frameColorHex = frameColorHex,
                        bannerHeight = 152.dp,
                        avatarSize = 92.dp
                    )
                }

                // Modern Twin Upload Action Tiles
                item(key = "photo_pickers") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudioMediaTile(
                            title = "تغيير الصورة",
                            subtitle = "من المعرض",
                            icon = Icons.Rounded.PhotoCamera,
                            accent = tokens.accent,
                            onClick = {
                                avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pick_avatar_btn")
                        )
                        StudioMediaTile(
                            title = "تغيير البنر",
                            subtitle = "صورة عريضة",
                            icon = Icons.Rounded.Image,
                            accent = AccentAmber,
                            onClick = {
                                bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pick_banner_btn")
                        )
                    }
                }

                // Curated & Live Manga/Anime Banners
                item(key = "banners_row") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ComicSectionHeader(
                            title = "خلفيات البنر",
                            subtitle = "${allBanners.size} خلفية عالية الجودة",
                            accentColor = AccentAmber
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(allBanners, key = { it.id }) { b ->
                                val isSelected = (b.url.isNotBlank() && bannerUri == b.url) || (b.url.isBlank() && bannerUri == b.id)
                                Box(
                                    modifier = Modifier
                                        .size(width = 156.dp, height = 82.dp)
                                        .then(
                                            if (isSelected) Modifier.shadow(
                                                12.dp, RoundedCornerShape(16.dp),
                                                ambientColor = tokens.accent.copy(alpha = 0.55f),
                                                spotColor = tokens.accent.copy(alpha = 0.55f)
                                            ) else Modifier
                                        )
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(
                                            width = if (isSelected) 1.8.dp else 0.8.dp,
                                            color = if (isSelected) tokens.accent else Color.White.copy(alpha = 0.10f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            bannerUri = if (b.url.isNotBlank()) b.url else b.id
                                        }
                                ) {
                                    if (b.url.isNotBlank()) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context).data(b.url).crossfade(true).build(),
                                            contentDescription = b.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(accentColorFromHex(b.startHex), accentColorFromHex(b.endHex))
                                                    )
                                                )
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                                                )
                                            )
                                            .padding(horizontal = 8.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = b.title,
                                            color = Color.White,
                                            fontSize = 10.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(tokens.accent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = tokens.onAccent, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Title Selector
                item(key = "title_selector") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ComicSectionHeader(
                            title = "لقب الحساب",
                            subtitle = "يظهر بجانب معرّفك",
                            accentColor = tokens.accent
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(PROFILE_TITLES) { t ->
                                ChipPill(
                                    label = t,
                                    selected = profileTitle == t,
                                    selectedColor = tokens.accent,
                                    selectedContentColor = tokens.onAccent,
                                    onClick = { profileTitle = t }
                                )
                            }
                        }
                    }
                }

                // Frames Gallery Header & Sleek Segmented Tabs
                item(key = "frames_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ComicSectionHeader(
                            title = "إطارات الصورة (102)",
                            subtitle = "إطارات ناعمة ومضيئة عالية الدقة",
                            accentColor = tokens.accent
                        )
                        ThlifSegmentedTabs(
                            tabs = listOf(
                                Triple("متحركة", Icons.Rounded.AutoAwesome, "frame_cat_animated"),
                                Triple("ملوّنة", Icons.Rounded.Palette, "frame_cat_colorable"),
                                Triple("كلاسيكية", Icons.Rounded.Person, "frame_cat_classic")
                            ),
                            selectedIndex = selectedCategoryIdx,
                            onSelect = { selectedCategoryIdx = it }
                        )

                        if (selectedCategory == FrameCategory.COLORABLE) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(BgCard)
                                    .border(0.8.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("لون الإطار المخصّص", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        items(FRAME_COLOR_PALETTE) { (hex, label) ->
                                            val isSel = frameColorHex.equals(hex, ignoreCase = true)
                                            val col = accentColorFromHex(hex)
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { frameColorHex = hex }
                                                    .padding(2.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .then(
                                                            if (isSel) Modifier.shadow(10.dp, CircleShape, ambientColor = col, spotColor = col)
                                                            else Modifier
                                                        )
                                                        .clip(CircleShape)
                                                        .background(col)
                                                        .border(
                                                            if (isSel) 2.dp else 1.dp,
                                                            if (isSel) Color.White else Color.White.copy(alpha = 0.16f),
                                                            CircleShape
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (isSel) {
                                                        Icon(
                                                            Icons.Rounded.Check,
                                                            contentDescription = label,
                                                            tint = if (hex == "#FFFFFF" || hex == "#FACC15" || hex == "#EAB308") InkBlack else Color.White,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                                Text(label, fontSize = 10.sp, color = TextSecondary)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = frameSearch,
                            onValueChange = { frameSearch = it },
                            placeholder = { Text("ابحث عن إطار (كرز، لهب، هالة، تاج...)", color = TextSecondary, fontSize = 13.sp) },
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
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 3-Column Frame Grid
                val rows = filteredFrames.chunked(3)
                items(rows.size, key = { "fr_row_${selectedCategory.key}_$it" }) { idx ->
                    val rowItems = rows[idx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { fr ->
                            FramePreviewSwatch(
                                frame = fr,
                                frameColorHex = frameColorHex,
                                selected = frameId == fr.id,
                                onClick = { frameId = fr.id },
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

        // Sleek Frosted Bottom Save Dock
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(BgSurface.copy(alpha = 0.96f))
                .navigationBarsPadding()
        ) {
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 0.8.dp)
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                ComicButton(
                    onClick = {
                        onSave(avatarUri, bannerUri, frameId, frameColorHex, profileTitle)
                    },
                    backgroundColor = tokens.accent,
                    contentColor = tokens.onAccent,
                    cornerRadius = 16.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("studio_save_btn")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("حفظ وتطبيق المظهر", style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

@Composable
private fun StudioMediaTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(BgCard)
            .border(0.9.dp, Color.White.copy(alpha = 0.09f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.16f))
                .border(0.9.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Column {
            Text(title, style = MaterialTheme.typography.labelLarge, color = TextPrimary, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = TextSecondary, maxLines = 1)
        }
    }
}

private fun copyPickedImageToInternal(context: Context, uri: Uri, prefix: String): String? {
    return runCatching {
        val dir = File(context.filesDir, "profile_media").apply { mkdirs() }
        dir.listFiles { f -> f.name.startsWith(prefix) }?.forEach { it.delete() }
        val outFile = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            outFile.outputStream().use { output -> input.copyTo(output) }
        } ?: return null
        outFile.absolutePath
    }.getOrNull()
}
