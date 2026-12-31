package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppTab
import com.example.data.remote.attemptAutoSignIn
import com.example.data.remote.signOutGoogle
import com.example.ui.components.ComicSpeedlineBackdrop
import com.example.ui.components.FramedAvatar
import com.example.ui.components.ThlifLogoMark
import com.example.ui.screens.AdultConfirmDialog
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.IntroOnboardingScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MangaDetailScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnlineAuthDialog
import com.example.ui.screens.ProfileEditDialog
import com.example.ui.screens.ProfileStudioScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.ReportDialog
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SourcesDialog
import com.example.ui.screens.SurpriseMangaDialog
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.BgCard
import com.example.ui.theme.BgSurface
import com.example.ui.theme.LocalThlifTokens
import com.example.ui.theme.StatusError
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ThlifTheme
import com.example.ui.viewmodel.ThlifViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: ThlifViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()

            ThlifTheme(
                accentHex = state.settings.accentHex,
                comic2DEnabled = state.settings.comic2DEnabled,
                showCardBorders = state.settings.showCardBorders,
                speedlinesEnabled = state.settings.speedlinesEnabled
            ) {
                ThlifAppRoot(vm = vm)
            }
        }
    }
}

@Composable
private fun ThlifAppRoot(vm: ThlifViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val tokens = LocalThlifTokens.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    // Silent startup Google session check
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = { user -> vm.onGoogleAuthenticated(user, silent = true) },
            onUnauthenticated = { }
        )
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearSnackbar()
    }

    val showIntro = (state.settingsLoaded && !state.settings.onboardingDone) || state.showIntroReplay

    BackHandler(enabled = state.showIntroReplay) {
        vm.completeOnboarding()
    }

    // When on non-Explore main tab and no overlay is open, back returns to Explore
    BackHandler(
        enabled = !showIntro &&
            state.currentTab != AppTab.EXPLORE &&
            state.readerChapter == null &&
            state.activeDetailManga == null &&
            !state.showNotificationsScreen &&
            !state.showProfileStudio
    ) {
        vm.selectTab(AppTab.EXPLORE)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ComicSpeedlineBackdrop {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    ThlifTopBar(
                        unreadCount = state.unreadNotificationCount,
                        isSearchActive = state.isSearchActive,
                        isLoggedIn = state.onlineUser != null,
                        avatarUri = state.settings.avatarUri,
                        frameId = state.settings.frameId,
                        frameColorHex = state.settings.frameColorHex,
                        onLogoClick = { vm.selectTab(AppTab.EXPLORE) },
                        onSearchClick = {
                            if (state.currentTab != AppTab.EXPLORE) vm.selectTab(AppTab.EXPLORE)
                            vm.toggleSearchBar()
                        },
                        onNotificationsClick = vm::openNotifications,
                        onProfileClick = vm::openProfileStudio
                    )
                },
                bottomBar = {
                    ThlifBottomBar(
                        currentTab = state.currentTab,
                        onSelectTab = vm::selectTab
                    )
                },
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = BgCard,
                            contentColor = TextPrimary,
                            actionColor = tokens.accent,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Crossfade(targetState = state.currentTab, label = "tab_crossfade") { tab ->
                        when (tab) {
                            AppTab.EXPLORE -> ExploreScreen(
                                state = state,
                                onMangaClick = vm::openMangaDetail,
                                onResumeProgress = vm::resumeFromProgress,
                                onSearchQueryChange = vm::updateSearchQuery,
                                onSearchSubmit = vm::submitSearch,
                                onClearSearch = vm::clearSearch,
                                onClearSearchHistory = vm::clearSearchHistory,
                                onOriginChange = vm::setOriginFilter,
                                onGenreChange = vm::setGenreFilter,
                                onStatusChange = vm::setStatusFilter,
                                onSortChange = vm::setSortFilter,
                                onLoadMore = vm::loadMoreCatalog,
                                onRetryHome = vm::loadHomeCatalog,
                                onRefreshHome = vm::refreshHomePull,
                                onQuickBookmark = vm::toggleQuickBookmark,
                                onOpenRandom = vm::pickRandomManga,
                                onOpenSources = vm::openSourcesDialog,
                                onJumpToTab = vm::selectTab
                            )

                            AppTab.LIBRARY -> LibraryScreen(
                                state = state,
                                onMangaClick = vm::openMangaDetail,
                                onShelfChange = vm::setLibraryShelfFilter,
                                onLibrarySearchChange = vm::setLibrarySearch,
                                onResumeProgress = vm::resumeFromProgress,
                                onRemoveProgress = vm::removeProgressEntry,
                                onClearHistory = vm::clearHistory,
                                onRemoveDownload = vm::removeDownload,
                                onClearDownloads = vm::clearDownloads,
                                onJumpToExplore = { vm.selectTab(AppTab.EXPLORE) }
                            )

                            AppTab.COMMUNITY -> CommunityScreen(
                                state = state,
                                onCategoryChange = vm::setCommunityCategory,
                                onCreatePost = vm::createPost,
                                onToggleLike = vm::togglePostLike,
                                onToggleBookmark = vm::togglePostBookmark,
                                onAddReply = vm::addPostReply,
                                onDeletePost = vm::deletePost,
                                onToggleClub = vm::toggleClub,
                                onRequireAuth = {
                                    vm.showMessage("سجّل دخولك بحساب غوغل أولاً للنشر في المجتمع")
                                    vm.openAuthDialog()
                                }
                            )

                            AppTab.HUB -> HubScreen(
                                state = state,
                                onMangaClick = vm::openMangaDetail,
                                onToggleReminder = vm::toggleReminder,
                                onSelectMoodGenre = vm::setGenreFilter,
                                onRandomPick = vm::pickRandomManga
                            )

                            AppTab.SETTINGS -> SettingsScreen(
                                state = state,
                                onOpenProfileEdit = vm::openProfileEditDialog,
                                onOpenStudio = vm::openProfileStudio,
                                onOpenAuth = vm::openAuthDialog,
                                onLogout = {
                                    signOutGoogle(credentialManager, scope) {
                                        vm.logoutOnline()
                                    }
                                },
                                onSyncCloud = vm::syncCloudLibrary,
                                onSetAccentHex = vm::setAccentHex,
                                onSetComic2D = vm::setComic2D,
                                onSetCardBorders = vm::setCardBorders,
                                onSetSpeedlines = vm::setSpeedlines,
                                onResetAppearance = vm::resetAppearanceDefaults,
                                onSetReaderMode = vm::setReaderMode,
                                onSetReaderWidth = vm::setReaderWidth,
                                onSetDataSaver = vm::setDataSaver,
                                onSetAutoNext = vm::setAutoNext,
                                onSetKeepScreenOn = vm::setKeepScreenOn,
                                onSetBrightness = vm::setDefaultBrightness,
                                onSetWarmMode = vm::setWarmMode,
                                onSetPreferredLang = vm::setPreferredLang,
                                onClearDownloads = vm::clearDownloads,
                                onClearHistory = vm::clearHistory,
                                onSetNotifyChapters = vm::setNotifyChapters,
                                onSetNotifyAnnouncements = vm::setNotifyAnnouncements,
                                onSetNotifyCommunity = vm::setNotifyCommunity,
                                onSetNotifyStreak = vm::setNotifyStreak,
                                onSetDailyGoal = vm::setDailyGoal,
                                onToggleAdult = vm::requestAdultToggle,
                                onOpenSources = vm::openSourcesDialog,
                                onRestoreSources = vm::restoreAllSources,
                                onCheckWorkerHealth = vm::checkWorkerHealth,
                                onOpenReport = { vm.openReportDialog("general", "تطبيق THLIF العام") },
                                onReplayIntro = vm::replayOnboarding,
                                onShowMessage = vm::showMessage
                            )
                        }
                    }
                }
            }
        }

        // Full-Screen Notifications Overlay
        AnimatedVisibility(
            visible = state.showNotificationsScreen,
            enter = fadeIn() + slideInVertically { it / 6 },
            exit = fadeOut() + slideOutVertically { it / 6 }
        ) {
            NotificationsScreen(
                state = state,
                onBack = vm::closeNotifications,
                onRefreshAnnouncements = { vm.refreshAnnouncements(silent = false) },
                onMarkAllRead = vm::markAllNotificationsRead,
                onClearAll = vm::clearAllNotifications,
                onDelete = vm::deleteNotification,
                onOpenNotification = vm::openNotificationTarget
            )
        }

        // Full-Screen Manga Details Overlay
        val detailManga = state.activeDetailManga
        AnimatedVisibility(
            visible = detailManga != null,
            enter = fadeIn() + slideInVertically { it / 5 },
            exit = fadeOut() + slideOutVertically { it / 5 }
        ) {
            if (detailManga != null) {
                MangaDetailScreen(
                    manga = detailManga,
                    state = state,
                    onBack = vm::closeMangaDetail,
                    onOpenManga = vm::openMangaDetail,
                    onOpenChapter = vm::openChapter,
                    onSetShelf = vm::setMangaShelf,
                    onRemoveShelf = vm::removeFromLibrary,
                    onToggleChapterRead = vm::toggleChapterRead,
                    onDownloadChapter = vm::saveDownloadMetadata,
                    onPostComment = vm::postComment,
                    onRefreshComments = vm::refreshDetailComments,
                    onOpenReport = { id, title -> vm.openReportDialog(id, title) }
                )
            }
        }

        // Full-Screen Native Reader Overlay
        val readerManga = state.readerManga
        val readerChapter = state.readerChapter
        AnimatedVisibility(
            visible = readerManga != null && readerChapter != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            if (readerManga != null && readerChapter != null) {
                ReaderScreen(
                    manga = readerManga,
                    chapter = readerChapter,
                    state = state,
                    onClose = vm::closeReader,
                    onPrevChapter = vm::openPrevChapter,
                    onNextChapter = vm::openNextChapter,
                    onSelectChapter = { ch -> vm.openChapter(readerManga, ch) },
                    onRetry = vm::retryLoadPages,
                    onSaveProgress = vm::saveReaderProgress
                )
            }
        }

        // Modals & Dialogs
        if (state.showSourcesDialog) {
            SourcesDialog(
                sources = state.sources,
                activeSourceId = state.activeSourceId,
                disabledSourceIds = state.settings.disabledSourceIds,
                adultEnabled = state.settings.adultEnabled,
                isLoading = state.isLoadingSources,
                onDismiss = vm::closeSourcesDialog,
                onSelect = vm::selectSource,
                onToggleDisabled = vm::toggleSourceDisabled,
                onRefresh = vm::fetchSources
            )
        }

        if (state.showAuthDialog) {
            OnlineAuthDialog(
                initialError = state.authError,
                onDismiss = vm::dismissAuthDialog,
                onGoogleSuccess = { user -> vm.onGoogleAuthenticated(user) }
            )
        }

        state.reportDialog?.let { dlg ->
            ReportDialog(
                report = dlg,
                onDismiss = vm::dismissReportDialog,
                onSubmit = vm::submitReport
            )
        }

        state.surpriseManga?.let { surprise ->
            SurpriseMangaDialog(
                manga = surprise,
                onDismiss = vm::dismissSurprise,
                onPickAnother = vm::pickRandomManga,
                onOpen = {
                    vm.dismissSurprise()
                    vm.openMangaDetail(surprise)
                }
            )
        }

        if (state.showAdultConfirmDialog) {
            AdultConfirmDialog(
                onConfirm = vm::confirmEnableAdult,
                onDismiss = vm::dismissAdultDialog
            )
        }

        if (state.showProfileEditDialog) {
            ProfileEditDialog(
                currentName = state.settings.localDisplayName,
                currentHandle = state.settings.localHandle,
                currentBio = state.settings.localBio,
                onDismiss = vm::dismissProfileEditDialog,
                onSave = vm::saveLocalProfile
            )
        }

        // Full-Screen 3D Avatar, Banner & 102-Frame Studio Overlay (Gated by Google Sign-In)
        AnimatedVisibility(
            visible = state.showProfileStudio,
            enter = fadeIn() + slideInVertically { it / 6 },
            exit = fadeOut() + slideOutVertically { it / 6 }
        ) {
            ProfileStudioScreen(
                state = state,
                onBack = vm::closeProfileStudio,
                onSave = vm::saveProfileAppearance
            )
        }

        // Cinematic First-Launch Intro / Onboarding Overlay
        AnimatedVisibility(
            visible = showIntro,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            IntroOnboardingScreen(
                liveManga = state.top10Global.ifEmpty { state.trending },
                onFinishGuest = vm::completeOnboarding,
                onGoogleSuccess = { user ->
                    vm.onGoogleAuthenticated(user, fromIntro = true)
                }
            )
        }
    }
}

@Composable
private fun ThlifTopBar(
    unreadCount: Int,
    isSearchActive: Boolean,
    isLoggedIn: Boolean,
    avatarUri: String,
    frameId: String,
    frameColorHex: String,
    onLogoClick: () -> Unit,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val tokens = LocalThlifTokens.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgSurface.copy(alpha = 0.94f))
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onLogoClick)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .testTag("top_logo_btn")
            ) {
                ThlifLogoMark(dotColor = AccentAmber)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "THLIF",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.6.sp
                        ),
                        color = TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "مانجا • مانهوا",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                        color = tokens.accent,
                        maxLines = 1
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(onClick = onSearchClick, modifier = Modifier.testTag("top_search_btn")) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "بحث",
                        tint = if (isSearchActive) tokens.accent else TextPrimary
                    )
                }
                Box(contentAlignment = Alignment.Center) {
                    IconButton(onClick = onNotificationsClick, modifier = Modifier.testTag("top_notifications_btn")) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "الإشعارات",
                            tint = if (unreadCount > 0) tokens.accent else TextPrimary
                        )
                    }
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-7).dp, y = 7.dp)
                                .size(17.dp)
                                .clip(CircleShape)
                                .background(StatusError)
                                .border(1.5.dp, BgSurface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(Modifier.width(2.dp))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onProfileClick)
                        .testTag("top_profile_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    FramedAvatar(
                        avatarUri = avatarUri,
                        frameId = frameId,
                        frameColorHex = frameColorHex,
                        avatarSize = 28.dp,
                        animate = true
                    )
                }
            }
        }
        HorizontalDivider(color = Color.White.copy(alpha = 0.06f), thickness = 0.8.dp)
    }
}

@Composable
private fun ThlifBottomBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val tokens = LocalThlifTokens.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgSurface.copy(alpha = 0.96f))
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = Color.White.copy(alpha = 0.07f), thickness = 0.8.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val icon = when (tab) {
                    AppTab.EXPLORE -> if (selected) Icons.Rounded.Explore else Icons.Outlined.Explore
                    AppTab.LIBRARY -> if (selected) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder
                    AppTab.COMMUNITY -> if (selected) Icons.Rounded.Forum else Icons.Outlined.Forum
                    AppTab.HUB -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
                    AppTab.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
                }
                val pillShape = RoundedCornerShape(14.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .padding(horizontal = 2.dp)
                        .then(
                            if (selected) Modifier.border(0.9.dp, tokens.accent.copy(alpha = 0.48f), pillShape)
                            else Modifier
                        )
                        .clip(pillShape)
                        .background(
                            if (selected) tokens.accent.copy(alpha = 0.20f) else Color.Transparent
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = tokens.accent.copy(alpha = 0.2f)),
                            onClick = { onSelectTab(tab) }
                        )
                        .testTag("nav_${tab.route}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = if (selected) tokens.accent else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        color = if (selected) TextPrimary else TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
