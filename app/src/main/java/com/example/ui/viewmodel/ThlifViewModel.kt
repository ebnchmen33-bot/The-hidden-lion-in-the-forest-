package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CommunityPostEntity
import com.example.data.local.DownloadedChapterEntity
import com.example.data.local.LibraryEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.ProgressEntity
import com.example.data.local.ReadChapterEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.ThlifDatabase
import com.example.data.local.ThlifPrefs
import com.example.data.model.AppNotification
import com.example.data.model.AppTab
import com.example.data.model.ChapterItem
import com.example.data.model.CommunityClub
import com.example.data.model.CommunityPost
import com.example.data.model.LibraryShelf
import com.example.data.model.MangaComment
import com.example.data.model.MangaItem
import com.example.data.model.MangaSource
import com.example.data.model.NotificationKind
import com.example.data.model.OnlineUser
import com.example.data.model.PostCategory
import com.example.data.model.PostReply
import com.example.data.model.ReaderMode
import com.example.data.model.ReaderRankItem
import com.example.data.model.ReaderWidth
import com.example.data.model.ReadingStats
import com.example.data.model.UserSettings
import com.example.data.model.WorkerHealth
import com.example.data.remote.ThlifApiClient
import com.example.data.remote.ThlifCloudRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class LibraryMangaEntry(
    val manga: MangaItem,
    val shelf: LibraryShelf,
    val addedAtMillis: Long
)

data class ReportDialogState(
    val mangaId: String,
    val mangaTitle: String,
    val chapter: String = ""
)

data class ThlifUiState(
    val currentTab: AppTab = AppTab.EXPLORE,
    val settings: UserSettings = UserSettings(),
    val readingStats: ReadingStats = ReadingStats(),
    val totalReadFromDb: Int = 0,
    val searchHistory: List<String> = emptyList(),
    val onlineUser: OnlineUser? = null,
    val workerHealth: WorkerHealth = WorkerHealth(),

    // Explore catalog
    val isLoadingHome: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isSearching: Boolean = false,
    val homeError: String? = null,
    val trending: List<MangaItem> = emptyList(),
    val top10Global: List<MangaItem> = emptyList(),
    val popularJp: List<MangaItem> = emptyList(),
    val popularKr: List<MangaItem> = emptyList(),
    val catalog: List<MangaItem> = emptyList(),
    val isRefreshingHome: Boolean = false,
    val searchResults: List<MangaItem> = emptyList(),
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val originFilter: String = "ALL",
    val genreFilter: String = "ALL",
    val statusFilter: String = "ALL",
    val sortFilter: String = "POPULARITY_DESC",
    val catalogPage: Int = 1,

    // Sources
    val sources: List<MangaSource> = emptyList(),
    val activeSourceId: String = "ANILIST",
    val isLoadingSources: Boolean = false,
    val showSourcesDialog: Boolean = false,

    // Hub: Upcoming & Novels
    val upcoming: List<MangaItem> = emptyList(),
    val isLoadingUpcoming: Boolean = false,
    val reminderIds: Set<Int> = emptySet(),

    // Library / History / Downloads
    val library: List<LibraryMangaEntry> = emptyList(),
    val libraryShelfFilter: LibraryShelf = LibraryShelf.ALL,
    val librarySearch: String = "",
    val progressHistory: List<ProgressEntity> = emptyList(),
    val downloads: List<DownloadedChapterEntity> = emptyList(),

    // Community
    val communityPosts: List<CommunityPost> = emptyList(),
    val communityCategoryFilter: PostCategory = PostCategory.ALL,
    val clubs: List<CommunityClub> = emptyList(),
    val joinedClubs: Set<String> = emptySet(),
    val leaderboard: List<ReaderRankItem> = emptyList(),

    // Notifications
    val notifications: List<AppNotification> = emptyList(),
    val showNotificationsScreen: Boolean = false,
    val isRefreshingAnnouncements: Boolean = false,

    // Detail screen
    val activeDetailManga: MangaItem? = null,
    val detailChapters: List<ChapterItem> = emptyList(),
    val detailReadKeys: Set<String> = emptySet(),
    val isLoadingChapters: Boolean = false,
    val detailRelated: List<MangaItem> = emptyList(),
    val detailRecommendations: List<MangaItem> = emptyList(),
    val detailComments: List<MangaComment> = emptyList(),
    val isLoadingComments: Boolean = false,
    val isPostingComment: Boolean = false,

    // Reader screen
    val readerManga: MangaItem? = null,
    val readerChapter: ChapterItem? = null,
    val readerPages: List<String> = emptyList(),
    val isLoadingPages: Boolean = false,
    val readerError: String? = null,

    // Dialogs
    val surpriseManga: MangaItem? = null,
    val reportDialog: ReportDialogState? = null,
    val showAuthDialog: Boolean = false,
    val isAuthBusy: Boolean = false,
    val authError: String? = null,
    val showAdultConfirmDialog: Boolean = false,
    val showProfileEditDialog: Boolean = false,
    val showProfileStudio: Boolean = false,
    val showIntroReplay: Boolean = false,
    val settingsLoaded: Boolean = false,
    val anilistBanners: List<com.example.data.model.BannerPreset> = emptyList(),
    val isSyncingCloud: Boolean = false,

    // Snackbar feedback
    val snackbarMessage: String? = null
) {
    val unreadNotificationCount: Int
        get() = notifications.count { !it.isRead }

    val filteredExploreItems: List<MangaItem>
        get() {
            val sourceList = if (isSearchActive && searchQuery.isNotBlank()) searchResults else catalog
            return sourceList.filter { item ->
                val adultOk = settings.adultEnabled || !item.isAdult
                val originOk = originFilter == "ALL" || item.countryOfOrigin.equals(originFilter, ignoreCase = true)
                val genreOk = genreFilter == "ALL" || item.genres.any { it.equals(genreFilter, ignoreCase = true) }
                val statusOk = statusFilter == "ALL" || item.status.equals(statusFilter, ignoreCase = true)
                adultOk && originOk && genreOk && statusOk
            }
        }

    val filteredLibrary: List<LibraryMangaEntry>
        get() {
            val q = librarySearch.trim().lowercase()
            return library.filter { entry ->
                val shelfOk = libraryShelfFilter == LibraryShelf.ALL || entry.shelf == libraryShelfFilter
                val searchOk = q.isBlank() ||
                    entry.manga.displayTitle.lowercase().contains(q) ||
                    entry.manga.titleRomaji.lowercase().contains(q)
                shelfOk && searchOk
            }
        }

    val filteredPosts: List<CommunityPost>
        get() = if (communityCategoryFilter == PostCategory.ALL) communityPosts
        else communityPosts.filter { it.category == communityCategoryFilter }
}

class ThlifViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = ThlifDatabase.getInstance(application).dao()
    private val prefs = ThlifPrefs(application)
    private val api = ThlifApiClient()
    private val cloudRepo = ThlifCloudRepository(application)

    private val _uiState = MutableStateFlow(
        ThlifUiState(
            clubs = defaultClubs(),
            sources = listOf(
                MangaSource("ANILIST", "AniList", "ALL", isBuiltIn = true, badge = "رئيسي"),
                MangaSource("MANGADEX", "MangaDex", "MULTI", isBuiltIn = true, badge = "عربي + EN")
            )
        )
    )
    val uiState: StateFlow<ThlifUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var detailJob: Job? = null
    private var pagesJob: Job? = null

    init {
        observeLocalData()
        seedStarterCommunityAndWelcome()
        loadHomeCatalog()
        loadUpcoming()
        fetchSources()
        refreshAnnouncements(silent = true)
        checkWorkerHealth()
    }

    private fun observeLocalData() {
        viewModelScope.launch {
            prefs.settingsFlow.collect { s ->
                val prevAdult = _uiState.value.settings.adultEnabled
                _uiState.update { it.copy(settings = s, settingsLoaded = true) }
                if (prevAdult != s.adultEnabled) {
                    loadHomeCatalog()
                }
            }
        }
        viewModelScope.launch {
            prefs.searchHistoryFlow.collect { hist ->
                _uiState.update { it.copy(searchHistory = hist) }
            }
        }
        viewModelScope.launch {
            prefs.joinedClubsFlow.collect { joined ->
                _uiState.update { state ->
                    state.copy(
                        joinedClubs = joined,
                        clubs = state.clubs.map { it.copy(isJoined = it.id in joined) }
                    )
                }
            }
        }
        viewModelScope.launch {
            prefs.onlineUserFlow.collect { user ->
                _uiState.update { it.copy(onlineUser = user) }
            }
        }
        viewModelScope.launch {
            prefs.readingStatsFlow.collect { stats ->
                _uiState.update { state ->
                    val effectiveStats = stats.copy(
                        totalChaptersRead = maxOf(stats.totalChaptersRead, state.totalReadFromDb),
                        totalMinutesEstimated = maxOf(stats.totalChaptersRead, state.totalReadFromDb) * 6
                    )
                    state.copy(
                        readingStats = effectiveStats,
                        leaderboard = buildLeaderboard(effectiveStats, state.settings, state.onlineUser)
                    )
                }
            }
        }
        viewModelScope.launch {
            dao.observeTotalReadChapters().collect { count ->
                _uiState.update { state ->
                    val effective = state.readingStats.copy(
                        totalChaptersRead = maxOf(state.readingStats.totalChaptersRead, count),
                        totalMinutesEstimated = maxOf(state.readingStats.totalChaptersRead, count) * 6
                    )
                    state.copy(
                        totalReadFromDb = count,
                        readingStats = effective,
                        leaderboard = buildLeaderboard(effective, state.settings, state.onlineUser)
                    )
                }
            }
        }
        viewModelScope.launch {
            dao.observeLibrary().collect { entities ->
                val list = entities.map { it.toEntry() }
                _uiState.update { it.copy(library = list) }
            }
        }
        viewModelScope.launch {
            dao.observeProgress().collect { list ->
                _uiState.update { it.copy(progressHistory = list) }
            }
        }
        viewModelScope.launch {
            dao.observePosts().collect { entities ->
                val posts = entities.map { it.toModel() }
                _uiState.update { it.copy(communityPosts = posts) }
            }
        }
        viewModelScope.launch {
            dao.observeNotifications().collect { entities ->
                val items = entities.map { it.toModel() }
                _uiState.update { it.copy(notifications = items) }
            }
        }
        viewModelScope.launch {
            dao.observeDownloads().collect { list ->
                _uiState.update { it.copy(downloads = list) }
            }
        }
        viewModelScope.launch {
            dao.observeReminders().collect { list ->
                _uiState.update { it.copy(reminderIds = list.map { r -> r.mangaId }.toSet()) }
            }
        }
    }

    private fun seedStarterCommunityAndWelcome() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            dao.insertNotificationsIgnore(
                listOf(
                    NotificationEntity(
                        id = "welcome_thlif_2d",
                        kindKey = NotificationKind.SYSTEM.key,
                        title = "مرحباً بك في THLIF بحلّته الجديدة 2D",
                        message = "أضفنا قسم المجتمع، مركز الإشعارات، إحصائيات القراءة اليومية، وأعدنا ترتيب الإعدادات بالكامل.",
                        timeLabel = "الآن",
                        createdAtMillis = now,
                        isRead = false,
                        targetMangaId = null,
                        targetTabRoute = AppTab.COMMUNITY.route
                    ),
                    NotificationEntity(
                        id = "welcome_streak_tip",
                        kindKey = NotificationKind.STREAK.key,
                        title = "حدد هدفك اليومي للقراءة",
                        message = "يمكنك تخصيص عدد الفصول اليومي ومتابعة سلسلة الأيام المتتالية من تبويب المزيد أو الإعدادات.",
                        timeLabel = "نصيحة",
                        createdAtMillis = now - 120_000L,
                        isRead = false,
                        targetMangaId = null,
                        targetTabRoute = AppTab.HUB.route
                    )
                )
            )

            dao.insertPostsIgnore(
                listOf(
                    CommunityPostEntity(
                        id = "starter_post_1",
                        authorName = "فريق THLIF",
                        authorHandle = "izhpn",
                        authorBadge = "الإدارة",
                        categoryKey = PostCategory.NEWS.key,
                        mangaTag = "THLIF 2D",
                        mangaId = null,
                        content = "أهلاً بكم في قسم المجتمع الجديد! شاركونا مراجعاتكم وتوصياتكم لأفضل المانجا والمانهوا، وانضموا للأندية المتخصصة أو تابعوا المتصدرين.",
                        likes = 48,
                        isLiked = false,
                        isBookmarked = false,
                        hasSpoiler = false,
                        createdAtMillis = now - 300_000L,
                        timeLabel = "مثبّت",
                        repliesJson = JSONArray().put(
                            JSONObject()
                                .put("id", "r_starter_1")
                                .put("authorName", "أنس")
                                .put("content", "التصميم 2D الجديد والإعدادات المرتبة روعة الصراحة!")
                                .put("timeLabel", "منذ دقيقتين")
                        ).toString()
                    ),
                    CommunityPostEntity(
                        id = "starter_post_2",
                        authorName = "ريّان",
                        authorHandle = "rayan_reads",
                        authorBadge = "قارئ مخضرم",
                        categoryKey = PostCategory.RECOMMENDATION.key,
                        mangaTag = "Solo Leveling",
                        mangaId = 105398,
                        content = "لو تبحث عن مانهوا حماسية برسومات مبهرة ونظام تطوير سريع الإيقاع، ابدأ بـ Solo Leveling أو Omniscient Reader فوراً.",
                        likes = 31,
                        isLiked = false,
                        isBookmarked = false,
                        hasSpoiler = false,
                        createdAtMillis = now - 900_000L,
                        timeLabel = "منذ ساعة",
                        repliesJson = "[]"
                    ),
                    CommunityPostEntity(
                        id = "starter_post_3",
                        authorName = "لينا",
                        authorHandle = "lina_manga",
                        authorBadge = "ناقدة",
                        categoryKey = PostCategory.DISCUSSION.key,
                        mangaTag = "Berserk",
                        mangaId = 30002,
                        content = "برأيكم: ما هي أفضل مانجا سينين من ناحية بناء الشخصيات والعمق النفسي؟ أرشح Vagabond و Berserk و Monster.",
                        likes = 27,
                        isLiked = false,
                        isBookmarked = false,
                        hasSpoiler = false,
                        createdAtMillis = now - 1_800_000L,
                        timeLabel = "منذ ساعتين",
                        repliesJson = "[]"
                    )
                )
            )
        }
    }

    // Navigation
    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab, showNotificationsScreen = false) }
    }

    fun openNotifications() {
        _uiState.update { it.copy(showNotificationsScreen = true) }
    }

    fun closeNotifications() {
        _uiState.update { it.copy(showNotificationsScreen = false) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    // Explore & Catalog
    fun loadHomeCatalog() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHome = true, homeError = null) }
            if (state.activeSourceId == "MANGADEX") {
                val items = api.fetchMangaDexCatalog(allowAdult = state.settings.adultEnabled)
                _uiState.update {
                    it.copy(
                        isLoadingHome = false,
                        catalog = items,
                        trending = items.take(10),
                        catalogPage = 1,
                        homeError = if (items.isEmpty()) "تعذر جلب أعمال MangaDex حالياً" else null
                    )
                }
                return@launch
            }
            if (state.activeSourceId != "ANILIST") {
                val src = state.sources.firstOrNull { it.id == state.activeSourceId }
                if (src != null) {
                    val items = api.fetchSuwayomiSourceManga(src, page = 1)
                    _uiState.update {
                        it.copy(
                            isLoadingHome = false,
                            catalog = items,
                            trending = items.take(10),
                            catalogPage = 1,
                            homeError = if (items.isEmpty()) "تعذر جلب أعمال ${src.name} من Suwayomi حالياً" else null
                        )
                    }
                    return@launch
                }
            }
            val result = api.fetchHomeCatalog(state.settings.adultEnabled)
            result.onSuccess { bundle ->
                _uiState.update {
                    it.copy(
                        isLoadingHome = false,
                        isRefreshingHome = false,
                        trending = bundle.trending,
                        top10Global = bundle.top10Global.ifEmpty { bundle.trending.take(10) },
                        popularJp = bundle.popularJp,
                        popularKr = bundle.popularKr,
                        catalog = bundle.combined,
                        catalogPage = 1,
                        homeError = null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingHome = false,
                        isRefreshingHome = false,
                        homeError = err.message ?: "تعذر الاتصال بالخادم — تحقق من الإنترنت"
                    )
                }
            }
        }
    }

    fun refreshHomePull() {
        _uiState.update { it.copy(isRefreshingHome = true) }
        loadHomeCatalog()
    }

    fun toggleQuickBookmark(manga: MangaItem) {
        val existing = _uiState.value.library.firstOrNull { it.manga.id == manga.id }
        if (existing != null) {
            removeFromLibrary(manga.id)
        } else {
            setMangaShelf(manga, LibraryShelf.READING)
        }
    }

    fun loadMoreCatalog() {
        val state = _uiState.value
        if (state.isLoadingMore || state.activeSourceId == "MANGADEX") return
        val nextPage = state.catalogPage + 1
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            val extra = if (state.activeSourceId == "ANILIST") {
                api.fetchCatalogPage(
                    page = nextPage,
                    allowAdult = state.settings.adultEnabled,
                    genre = state.genreFilter,
                    sort = state.sortFilter
                )
            } else {
                val src = state.sources.firstOrNull { it.id == state.activeSourceId }
                if (src != null) api.fetchSuwayomiSourceManga(src, page = nextPage) else emptyList()
            }
            _uiState.update { cur ->
                val seen = LinkedHashMap<Int, MangaItem>()
                (cur.catalog + extra).forEach { seen.putIfAbsent(it.id, it) }
                cur.copy(
                    isLoadingMore = false,
                    catalog = seen.values.toList(),
                    catalogPage = nextPage
                )
            }
            if (extra.isEmpty()) showMessage("وصلت لنهاية القائمة الحالية")
        }
    }

    fun setOriginFilter(origin: String) {
        _uiState.update { it.copy(originFilter = origin) }
    }

    fun setGenreFilter(genre: String) {
        _uiState.update { it.copy(genreFilter = genre) }
        val state = _uiState.value
        if (state.activeSourceId == "ANILIST" && !state.isSearchActive && genre != "ALL") {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoadingHome = true) }
                val list = api.fetchCatalogPage(1, state.settings.adultEnabled, genre, state.sortFilter)
                _uiState.update {
                    it.copy(
                        isLoadingHome = false,
                        catalog = if (list.isNotEmpty()) list else it.catalog,
                        catalogPage = 1
                    )
                }
            }
        }
    }

    fun setStatusFilter(status: String) {
        _uiState.update { it.copy(statusFilter = status) }
    }

    fun setSortFilter(sort: String) {
        _uiState.update { it.copy(sortFilter = sort) }
        val state = _uiState.value
        if (state.activeSourceId == "ANILIST" && !state.isSearchActive) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoadingHome = true) }
                val list = api.fetchCatalogPage(1, state.settings.adultEnabled, state.genreFilter, sort)
                _uiState.update {
                    it.copy(
                        isLoadingHome = false,
                        catalog = if (list.isNotEmpty()) list else it.catalog,
                        catalogPage = 1
                    )
                }
            }
        }
    }

    fun toggleSearchBar() {
        _uiState.update { cur ->
            val next = !cur.isSearchActive
            if (!next) cur.copy(isSearchActive = false, searchQuery = "", searchResults = emptyList())
            else cur.copy(isSearchActive = true)
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query, isSearchActive = true) }
        if (query.isBlank()) {
            searchJob?.cancel()
            _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
        }
    }

    fun submitSearch(rawQuery: String = _uiState.value.searchQuery) {
        val q = rawQuery.trim()
        if (q.isBlank()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            prefs.addSearchQuery(q)
            _uiState.update { it.copy(searchQuery = q, isSearchActive = true, isSearching = true) }
            val allowAdult = _uiState.value.settings.adultEnabled
            val activeId = _uiState.value.activeSourceId
            val results = when (activeId) {
                "MANGADEX" -> api.fetchMangaDexCatalog(q, allowAdult)
                "ANILIST" -> api.searchManga(q, allowAdult)
                else -> {
                    val src = _uiState.value.sources.firstOrNull { it.id == activeId }
                    if (src != null) api.fetchSuwayomiSourceManga(src, page = 1, query = q) else emptyList()
                }
            }
            _uiState.update { it.copy(isSearching = false, searchResults = results) }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _uiState.update { it.copy(searchQuery = "", searchResults = emptyList(), isSearching = false) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            prefs.clearSearchHistory()
            showMessage("تم مسح سجل البحث")
        }
    }

    // Sources
    fun openSourcesDialog() {
        _uiState.update { it.copy(showSourcesDialog = true) }
        if (_uiState.value.sources.size <= 2 && !_uiState.value.isLoadingSources) {
            fetchSources()
        }
    }
    fun closeSourcesDialog() = _uiState.update { it.copy(showSourcesDialog = false) }

    fun fetchSources() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSources = true) }
            val list = api.fetchSuwayomiSources()
            _uiState.update { it.copy(sources = list, isLoadingSources = false) }
        }
    }

    fun selectSource(source: MangaSource) {
        _uiState.update {
            it.copy(
                activeSourceId = source.id,
                originFilter = "ALL",
                genreFilter = "ALL",
                statusFilter = "ALL",
                isSearchActive = false,
                searchQuery = "",
                searchResults = emptyList(),
                showSourcesDialog = false,
                currentTab = AppTab.EXPLORE
            )
        }
        loadHomeCatalog()
        showMessage("تم فتح مصدر ${source.name}")
    }

    fun toggleSourceDisabled(sourceId: String) {
        viewModelScope.launch {
            prefs.toggleDisabledSource(sourceId)
        }
    }

    fun restoreAllSources() {
        viewModelScope.launch {
            prefs.restoreAllSources()
            showMessage("تمت استعادة جميع المصادر المخفية")
        }
    }

    // Surprise Random Pick
    fun pickRandomManga() {
        val pool = _uiState.value.filteredExploreItems.ifEmpty { _uiState.value.catalog }
        if (pool.isEmpty()) {
            showMessage("جاري تحميل الأعمال، حاول بعد لحظة")
            return
        }
        val pick = pool.random()
        _uiState.update { it.copy(surpriseManga = pick) }
    }

    fun dismissSurprise() = _uiState.update { it.copy(surpriseManga = null) }

    // Upcoming & Reminders
    fun loadUpcoming() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingUpcoming = true) }
            val list = api.fetchUpcomingAndNovels()
            _uiState.update { it.copy(upcoming = list, isLoadingUpcoming = false) }
        }
    }

    fun toggleReminder(manga: MangaItem) {
        viewModelScope.launch {
            val active = manga.id in _uiState.value.reminderIds
            if (active) {
                dao.deleteReminder(manga.id)
                showMessage("تم إلغاء تذكير ${manga.displayTitle}")
            } else {
                dao.upsertReminder(
                    ReminderEntity(
                        mangaId = manga.id,
                        title = manga.displayTitle,
                        year = manga.startYear.takeIf { it > 0 }?.toString() ?: "قريباً",
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
                pushLocalNotification(
                    kind = NotificationKind.CHAPTER,
                    title = "تم تفعيل التذكير",
                    message = "سنُبقي ${manga.displayTitle} ضمن قائمة الأعمال المنتظرة.",
                    targetMangaId = manga.id
                )
                showMessage("تم تفعيل التذكير لـ ${manga.displayTitle}")
            }
        }
    }

    // Library
    fun setLibraryShelfFilter(shelf: LibraryShelf) {
        _uiState.update { it.copy(libraryShelfFilter = shelf) }
    }

    fun setLibrarySearch(query: String) {
        _uiState.update { it.copy(librarySearch = query) }
    }

    fun setMangaShelf(manga: MangaItem, shelf: LibraryShelf) {
        if (shelf == LibraryShelf.ALL) return
        viewModelScope.launch {
            dao.upsertLibraryItem(manga.toLibraryEntity(shelf))
            showMessage("أُضيف إلى «${shelf.label}»")
        }
    }

    fun removeFromLibrary(mangaId: Int) {
        viewModelScope.launch {
            dao.deleteLibraryItem(mangaId)
            showMessage("تمت إزالة العمل من مكتبتك")
        }
    }

    fun removeProgressEntry(mangaId: Int) {
        viewModelScope.launch {
            dao.deleteProgress(mangaId)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            dao.clearProgress()
            showMessage("تم مسح سجل القراءة")
        }
    }

    fun removeDownload(id: String) {
        viewModelScope.launch {
            dao.deleteDownload(id)
            showMessage("تم حذف بيانات التنزيل")
        }
    }

    fun clearDownloads() {
        viewModelScope.launch {
            dao.clearDownloads()
            showMessage("تم تفريغ قائمة التنزيلات")
        }
    }

    // Manga Detail
    fun openMangaDetail(manga: MangaItem) {
        if (manga.isAdult && !_uiState.value.settings.adultEnabled) {
            _uiState.update { it.copy(showAdultConfirmDialog = true) }
            return
        }
        detailJob?.cancel()
        _uiState.update {
            it.copy(
                activeDetailManga = manga,
                detailChapters = emptyList(),
                detailReadKeys = emptySet(),
                detailRelated = emptyList(),
                detailRecommendations = emptyList(),
                detailComments = emptyList(),
                isLoadingChapters = true,
                isLoadingComments = true
            )
        }
        detailJob = viewModelScope.launch {
            val readKeys = dao.getReadChapterKeys(manga.id).toSet()
            _uiState.update { it.copy(detailReadKeys = readKeys) }

            launch {
                val chapters = api.fetchChaptersForManga(manga)
                _uiState.update {
                    it.copy(
                        detailChapters = chapters.map { ch ->
                            val key = ch.id
                            ch.copy(isRead = key in readKeys || ch.number in readKeys)
                        },
                        isLoadingChapters = false
                    )
                }
            }
            launch {
                val (rel, recs) = api.fetchRelationsAndRecs(manga)
                _uiState.update { it.copy(detailRelated = rel, detailRecommendations = recs) }
            }
            launch {
                val comments = api.fetchOnlineComments(manga.id.toString())
                _uiState.update { it.copy(detailComments = comments, isLoadingComments = false) }
            }
        }
    }

    fun closeMangaDetail() {
        detailJob?.cancel()
        _uiState.update { it.copy(activeDetailManga = null) }
    }

    fun refreshDetailComments() {
        val manga = _uiState.value.activeDetailManga ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingComments = true) }
            val list = api.fetchOnlineComments(manga.id.toString())
            _uiState.update { it.copy(detailComments = list, isLoadingComments = false) }
        }
    }

    fun postComment(body: String) {
        val clean = body.trim()
        val manga = _uiState.value.activeDetailManga ?: return
        if (clean.isBlank()) {
            showMessage("اكتب تعليقاً أولاً")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isPostingComment = true) }
            val user = _uiState.value.onlineUser
            val s = _uiState.value.settings
            val display = user?.displayName ?: s.localDisplayName
            val uname = user?.username ?: s.localHandle
            val ok = api.postOnlineComment(manga.id.toString(), clean, display, uname, user?.token)
            if (ok) {
                showMessage("تم نشر تعليقك بنجاح")
                refreshDetailComments()
            } else {
                // Optimistic local fallback display with clear note
                val localComment = MangaComment(
                    id = "local_${UUID.randomUUID()}",
                    mangaId = manga.id.toString(),
                    author = display,
                    username = uname,
                    body = clean,
                    createdAt = "محلي • الآن",
                    isOwner = uname == "izhpn",
                    isOnline = false
                )
                _uiState.update { it.copy(detailComments = listOf(localComment) + it.detailComments) }
                showMessage("تعذر الوصول للخادم — حُفظ التعليق مؤقتاً في العرض")
            }
            _uiState.update { it.copy(isPostingComment = false) }
        }
    }

    fun toggleChapterRead(manga: MangaItem, chapter: ChapterItem) {
        viewModelScope.launch {
            val isNowRead = chapter.id !in _uiState.value.detailReadKeys
            if (isNowRead) {
                dao.markChapterRead(ReadChapterEntity(manga.id, chapter.id, System.currentTimeMillis()))
                prefs.recordChapterReadForStats()
            } else {
                dao.unmarkChapterRead(manga.id, chapter.id)
            }
            val newKeys = dao.getReadChapterKeys(manga.id).toSet()
            _uiState.update { cur ->
                cur.copy(
                    detailReadKeys = newKeys,
                    detailChapters = cur.detailChapters.map { ch ->
                        if (ch.id == chapter.id) ch.copy(isRead = isNowRead) else ch
                    }
                )
            }
        }
    }

    fun saveDownloadMetadata(manga: MangaItem, chapter: ChapterItem) {
        viewModelScope.launch {
            val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
            dao.upsertDownload(
                DownloadedChapterEntity(
                    id = "${manga.id}_${chapter.id}",
                    mangaId = manga.id,
                    mangaTitle = manga.displayTitle,
                    coverUrl = manga.coverUrl,
                    chapterNumber = chapter.number,
                    chapterTitle = chapter.title,
                    sourceName = chapter.sourceName,
                    pageCount = 0,
                    downloadedAtLabel = nowLabel,
                    savedAtMillis = System.currentTimeMillis()
                )
            )
            showMessage("تم حفظ الفصل ${chapter.number} في قائمة التنزيلات")
        }
    }

    // Reader
    fun openChapter(manga: MangaItem, chapter: ChapterItem) {
        pagesJob?.cancel()
        _uiState.update {
            it.copy(
                readerManga = manga,
                readerChapter = chapter,
                readerPages = emptyList(),
                isLoadingPages = true,
                readerError = null
            )
        }
        viewModelScope.launch {
            dao.upsertProgress(
                ProgressEntity(
                    mangaId = manga.id,
                    mangaTitle = manga.displayTitle,
                    coverUrl = manga.coverUrl,
                    chapterId = chapter.id,
                    chapterNumber = chapter.number,
                    chapterTitle = chapter.title,
                    scrollFraction = 0f,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            dao.markChapterRead(ReadChapterEntity(manga.id, chapter.id, System.currentTimeMillis()))
            prefs.recordChapterReadForStats()
            val stats = _uiState.value.readingStats
            if (_uiState.value.settings.notifyStreak && stats.chaptersReadToday + 1 == _uiState.value.settings.dailyChapterGoal) {
                pushLocalNotification(
                    kind = NotificationKind.STREAK,
                    title = "أنجزت هدف القراءة اليومي!",
                    message = "ممتاز! أكملت ${_uiState.value.settings.dailyChapterGoal} فصول اليوم.",
                    targetTab = AppTab.HUB
                )
            }
            // Refresh detail read state
            val newKeys = dao.getReadChapterKeys(manga.id).toSet()
            _uiState.update { cur ->
                cur.copy(
                    detailReadKeys = newKeys,
                    detailChapters = cur.detailChapters.map { ch ->
                        if (ch.id == chapter.id) ch.copy(isRead = true) else ch
                    }
                )
            }
        }
        loadPagesForChapter(chapter)
    }

    private fun loadPagesForChapter(chapter: ChapterItem) {
        pagesJob?.cancel()
        pagesJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPages = true, readerError = null) }
            val pages = api.fetchChapterPages(chapter, _uiState.value.settings.dataSaver)
            _uiState.update {
                it.copy(
                    isLoadingPages = false,
                    readerPages = pages,
                    readerError = if (pages.isEmpty()) "تعذر تحميل صفحات هذا الفصل حالياً. جرب إعادة المحاولة أو فصل آخر." else null
                )
            }
        }
    }

    fun retryLoadPages() {
        val ch = _uiState.value.readerChapter ?: return
        loadPagesForChapter(ch)
    }

    fun saveReaderProgress(scrollFraction: Float) {
        val manga = _uiState.value.readerManga ?: return
        val chapter = _uiState.value.readerChapter ?: return
        viewModelScope.launch {
            dao.upsertProgress(
                ProgressEntity(
                    mangaId = manga.id,
                    mangaTitle = manga.displayTitle,
                    coverUrl = manga.coverUrl,
                    chapterId = chapter.id,
                    chapterNumber = chapter.number,
                    chapterTitle = chapter.title,
                    scrollFraction = scrollFraction.coerceIn(0f, 1f),
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    fun openNextChapter() {
        val manga = _uiState.value.readerManga ?: return
        val cur = _uiState.value.readerChapter ?: return
        val sortedAsc = _uiState.value.detailChapters.sortedBy { it.numberValue }
        val idx = sortedAsc.indexOfFirst { it.id == cur.id }
        if (idx >= 0 && idx + 1 < sortedAsc.size) {
            openChapter(manga, sortedAsc[idx + 1])
        } else {
            showMessage("هذا أحدث فصل متوفر حالياً")
        }
    }

    fun openPrevChapter() {
        val manga = _uiState.value.readerManga ?: return
        val cur = _uiState.value.readerChapter ?: return
        val sortedAsc = _uiState.value.detailChapters.sortedBy { it.numberValue }
        val idx = sortedAsc.indexOfFirst { it.id == cur.id }
        if (idx > 0) {
            openChapter(manga, sortedAsc[idx - 1])
        } else {
            showMessage("هذا أول فصل متوفر")
        }
    }

    fun resumeFromProgress(progress: ProgressEntity) {
        val existing = _uiState.value.catalog.firstOrNull { it.id == progress.mangaId }
            ?: _uiState.value.library.firstOrNull { it.manga.id == progress.mangaId }?.manga
            ?: MangaItem(
                id = progress.mangaId,
                titleEn = progress.mangaTitle,
                coverUrl = progress.coverUrl,
                bannerUrl = progress.coverUrl
            )
        openMangaDetail(existing)
    }

    fun closeReader() {
        pagesJob?.cancel()
        _uiState.update { it.copy(readerManga = null, readerChapter = null, readerPages = emptyList(), readerError = null) }
    }

    // Community
    fun setCommunityCategory(cat: PostCategory) {
        _uiState.update { it.copy(communityCategoryFilter = cat) }
    }

    fun createPost(content: String, category: PostCategory, mangaTag: String, hasSpoiler: Boolean) {
        val clean = content.trim()
        if (clean.isBlank()) {
            showMessage("اكتب محتوى المنشور أولاً")
            return
        }
        viewModelScope.launch {
            val s = _uiState.value.settings
            val u = _uiState.value.onlineUser
            val id = "post_${UUID.randomUUID()}"
            dao.upsertPost(
                CommunityPostEntity(
                    id = id,
                    authorName = u?.displayName ?: s.localDisplayName,
                    authorHandle = u?.username ?: s.localHandle,
                    authorBadge = if (u?.username == "izhpn") "الإدارة" else "عضو نشط",
                    categoryKey = if (category == PostCategory.ALL) PostCategory.DISCUSSION.key else category.key,
                    mangaTag = mangaTag.trim(),
                    mangaId = null,
                    content = clean,
                    likes = 0,
                    isLiked = false,
                    isBookmarked = false,
                    hasSpoiler = hasSpoiler,
                    createdAtMillis = System.currentTimeMillis(),
                    timeLabel = "الآن",
                    repliesJson = "[]"
                )
            )
            if (s.notifyCommunity) {
                pushLocalNotification(
                    kind = NotificationKind.COMMUNITY,
                    title = "تم نشر مشاركتك في المجتمع",
                    message = clean.take(65),
                    targetTab = AppTab.COMMUNITY
                )
            }
            showMessage("تم نشر المنشور في المجتمع")
        }
    }

    fun togglePostLike(postId: String) {
        viewModelScope.launch {
            val post = _uiState.value.communityPosts.firstOrNull { it.id == postId } ?: return@launch
            val liked = !post.isLiked
            val updated = post.copy(isLiked = liked, likes = (post.likes + if (liked) 1 else -1).coerceAtLeast(0))
            dao.upsertPost(updated.toEntity())
        }
    }

    fun togglePostBookmark(postId: String) {
        viewModelScope.launch {
            val post = _uiState.value.communityPosts.firstOrNull { it.id == postId } ?: return@launch
            dao.upsertPost(post.copy(isBookmarked = !post.isBookmarked).toEntity())
            showMessage(if (!post.isBookmarked) "تم حفظ المنشور" else "تمت إزالة الحفظ")
        }
    }

    fun addPostReply(postId: String, content: String) {
        val clean = content.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            val post = _uiState.value.communityPosts.firstOrNull { it.id == postId } ?: return@launch
            val s = _uiState.value.settings
            val u = _uiState.value.onlineUser
            val newReply = PostReply(
                id = "rep_${UUID.randomUUID()}",
                authorName = u?.displayName ?: s.localDisplayName,
                content = clean,
                timeLabel = "الآن"
            )
            dao.upsertPost(post.copy(replies = post.replies + newReply).toEntity())
            showMessage("تمت إضافة الرد")
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            dao.deletePost(postId)
            showMessage("تم حذف المنشور")
        }
    }

    fun toggleClub(clubId: String) {
        viewModelScope.launch {
            val wasJoined = clubId in _uiState.value.joinedClubs
            prefs.toggleClub(clubId)
            val club = _uiState.value.clubs.firstOrNull { it.id == clubId }
            if (club != null) {
                showMessage(if (wasJoined) "غادرت ${club.name}" else "انضممت إلى ${club.name}")
            }
        }
    }

    // Notifications
    fun refreshAnnouncements(silent: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingAnnouncements = true) }
            val anns = api.fetchAnnouncements()
            if (anns.isNotEmpty() && _uiState.value.settings.notifyAnnouncements) {
                dao.insertNotificationsIgnore(anns.map { it.toEntity() })
            }
            _uiState.update { it.copy(isRefreshingAnnouncements = false) }
            if (!silent) {
                showMessage(if (anns.isNotEmpty()) "تم تحديث الإعلانات الرسمية (${anns.size})" else "لا توجد إعلانات جديدة حالياً")
            }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { dao.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            dao.markAllNotificationsRead()
            showMessage("تم تعليم كل الإشعارات كمقروءة")
        }
    }

    fun deleteNotification(id: String) {
        viewModelScope.launch { dao.deleteNotification(id) }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            dao.clearNotifications()
            showMessage("تم مسح جميع الإشعارات")
        }
    }

    fun openNotificationTarget(n: AppNotification) {
        markNotificationRead(n.id)
        _uiState.update { it.copy(showNotificationsScreen = false) }
        if (n.targetMangaId != null) {
            val found = _uiState.value.catalog.firstOrNull { it.id == n.targetMangaId }
                ?: _uiState.value.upcoming.firstOrNull { it.id == n.targetMangaId }
            if (found != null) {
                openMangaDetail(found)
                return
            }
        }
        if (n.targetTab != null) {
            selectTab(n.targetTab)
        }
    }

    private suspend fun pushLocalNotification(
        kind: NotificationKind,
        title: String,
        message: String,
        targetMangaId: Int? = null,
        targetTab: AppTab? = null
    ) {
        dao.upsertNotification(
            NotificationEntity(
                id = "local_${UUID.randomUUID()}",
                kindKey = kind.key,
                title = title,
                message = message,
                timeLabel = "الآن",
                createdAtMillis = System.currentTimeMillis(),
                isRead = false,
                targetMangaId = targetMangaId,
                targetTabRoute = targetTab?.route
            )
        )
    }

    // Reports
    fun openReportDialog(mangaId: String, mangaTitle: String, chapter: String = "") {
        _uiState.update { it.copy(reportDialog = ReportDialogState(mangaId, mangaTitle, chapter)) }
    }

    fun dismissReportDialog() = _uiState.update { it.copy(reportDialog = null) }

    fun submitReport(reason: String, details: String) {
        val dlg = _uiState.value.reportDialog ?: return
        viewModelScope.launch {
            val u = _uiState.value.onlineUser
            val reporter = u?.username ?: _uiState.value.settings.localHandle
            val ok = api.submitReport(dlg.mangaId, dlg.chapter, reason, details, reporter, u?.token)
            _uiState.update { it.copy(reportDialog = null) }
            showMessage(if (ok) "تم إرسال البلاغ لإدارة THLIF بنجاح" else "تعذر الإرسال للخادم — تحقق من الاتصال وحاول مجدداً")
        }
    }

    // Onboarding
    fun completeOnboarding() {
        viewModelScope.launch {
            prefs.setOnboardingDone(true)
            _uiState.update { it.copy(showIntroReplay = false) }
        }
    }

    fun replayOnboarding() {
        _uiState.update { it.copy(showIntroReplay = true) }
    }

    // Auth & Cloud Sync (Direct Google Sign-In + Firestore)
    fun openAuthDialog() = _uiState.update { it.copy(showAuthDialog = true, authError = null) }
    fun dismissAuthDialog() = _uiState.update { it.copy(showAuthDialog = false, authError = null) }
    fun setAuthError(msg: String?) = _uiState.update { it.copy(authError = msg, isAuthBusy = false) }

    fun onGoogleAuthenticated(user: OnlineUser, fromIntro: Boolean = false, silent: Boolean = false) {
        viewModelScope.launch {
            prefs.saveOnlineUser(user)
            if (fromIntro) prefs.setOnboardingDone(true)
            val s = _uiState.value.settings
            if (s.avatarUri.isBlank() && user.photoUrl.isNotBlank()) {
                prefs.saveProfileAppearance(
                    avatarUri = user.photoUrl,
                    bannerUri = s.bannerUri,
                    frameId = s.frameId,
                    frameColorHex = s.frameColorHex,
                    profileTitle = s.profileTitle
                )
            }
            _uiState.update {
                it.copy(
                    onlineUser = user,
                    showAuthDialog = false,
                    showIntroReplay = false,
                    isAuthBusy = false,
                    authError = null
                )
            }
            if (!silent) {
                showMessage("أهلاً بك يا ${user.displayName}!")
            }
            // Pull saved profile preferences from Firestore if signed into Firebase
            if (Firebase.auth.currentUser != null) {
                cloudRepo.loadProfile().onSuccess { remote ->
                    if (remote != null) {
                        val cur = _uiState.value.settings
                        prefs.saveProfileAppearance(
                            avatarUri = cur.avatarUri.ifBlank { remote.photoUrl.ifBlank { user.photoUrl } },
                            bannerUri = cur.bannerUri.ifBlank { remote.bannerUrl },
                            frameId = remote.frameId.ifBlank { cur.frameId },
                            frameColorHex = remote.frameColorHex.ifBlank { cur.frameColorHex },
                            profileTitle = remote.profileTitle.ifBlank { cur.profileTitle }
                        )
                    } else {
                        syncCloudLibrary(silent = true)
                    }
                }
            }
        }
    }

    fun logoutOnline() {
        viewModelScope.launch {
            prefs.saveOnlineUser(null)
            showMessage("تم تسجيل الخروج من حساب غوغل")
        }
    }

    fun syncCloudLibrary(silent: Boolean = false) {
        val user = _uiState.value.onlineUser
        if (user == null) {
            if (!silent) openAuthDialog()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingCloud = true) }
            val s = _uiState.value.settings
            val lib = _uiState.value.library
            val res = if (Firebase.auth.currentUser != null) {
                cloudRepo.upsertProfile(
                    displayName = user.displayName,
                    handle = user.username,
                    bio = s.localBio,
                    photoUrl = s.avatarUri.takeIf { it.startsWith("http") } ?: user.photoUrl,
                    bannerUrl = s.bannerUri.takeIf { !it.startsWith("/") },
                    frameId = s.frameId,
                    frameColorHex = s.frameColorHex,
                    profileTitle = s.profileTitle,
                    libraryIds = lib.map { it.manga.id.toString() }
                )
            } else {
                Result.failure(IllegalStateException("يرجى تسجيل الدخول بحساب غوغل"))
            }
            _uiState.update { it.copy(isSyncingCloud = false) }
            if (!silent) {
                showMessage(
                    if (res.isSuccess) "تمت مزامنة حسابك ومكتبتك (${lib.size} عمل) سحابياً"
                    else "تعذرت المزامنة حالياً — تحقق من الاتصال"
                )
            }
        }
    }

    // Worker Health
    fun checkWorkerHealth() {
        viewModelScope.launch {
            val h = api.checkWorkerHealth()
            _uiState.update { it.copy(workerHealth = h) }
        }
    }

    // Settings
    fun setAccentHex(hex: String) = viewModelScope.launch { prefs.setAccentHex(hex) }
    fun setComic2D(enabled: Boolean) = viewModelScope.launch { prefs.setComic2D(enabled) }
    fun setCardBorders(enabled: Boolean) = viewModelScope.launch { prefs.setCardBorders(enabled) }
    fun setSpeedlines(enabled: Boolean) = viewModelScope.launch { prefs.setSpeedlines(enabled) }
    fun setReaderMode(mode: ReaderMode) = viewModelScope.launch { prefs.setReaderMode(mode) }
    fun setReaderWidth(width: ReaderWidth) = viewModelScope.launch { prefs.setReaderWidth(width) }
    fun setDataSaver(enabled: Boolean) = viewModelScope.launch { prefs.setDataSaver(enabled) }
    fun setAutoNext(enabled: Boolean) = viewModelScope.launch { prefs.setAutoNext(enabled) }
    fun setKeepScreenOn(enabled: Boolean) = viewModelScope.launch { prefs.setKeepScreenOn(enabled) }
    fun setDefaultBrightness(v: Float) = viewModelScope.launch { prefs.setDefaultBrightness(v) }
    fun setWarmMode(enabled: Boolean) = viewModelScope.launch { prefs.setWarmMode(enabled) }
    fun setNotifyChapters(enabled: Boolean) = viewModelScope.launch { prefs.setNotifyChapters(enabled) }
    fun setNotifyAnnouncements(enabled: Boolean) = viewModelScope.launch { prefs.setNotifyAnnouncements(enabled) }
    fun setNotifyCommunity(enabled: Boolean) = viewModelScope.launch { prefs.setNotifyCommunity(enabled) }
    fun setNotifyStreak(enabled: Boolean) = viewModelScope.launch { prefs.setNotifyStreak(enabled) }
    fun setDailyGoal(goal: Int) = viewModelScope.launch { prefs.setDailyGoal(goal) }
    fun setPreferredLang(lang: String) = viewModelScope.launch { prefs.setPreferredLang(lang) }

    fun resetAppearanceDefaults() = viewModelScope.launch {
        prefs.resetAppearanceDefaults()
        showMessage("تمت استعادة المظهر الافتراضي 2D")
    }

    fun requestAdultToggle(enable: Boolean) {
        if (enable) {
            _uiState.update { it.copy(showAdultConfirmDialog = true) }
        } else {
            viewModelScope.launch {
                prefs.setAdultEnabled(false)
                showMessage("تم إيقاف وضع +18 وإخفاء الأعمال الحساسة")
            }
        }
    }

    fun confirmEnableAdult() {
        _uiState.update { it.copy(showAdultConfirmDialog = false) }
        viewModelScope.launch {
            prefs.setAdultEnabled(true)
            showMessage("تم تفعيل وضع +18")
        }
    }

    fun dismissAdultDialog() = _uiState.update { it.copy(showAdultConfirmDialog = false) }

    fun openProfileEditDialog() {
        if (_uiState.value.onlineUser == null) {
            showMessage("سجّل دخولك بحساب غوغل لتعديل اسمك وملفك")
            openAuthDialog()
            return
        }
        _uiState.update { it.copy(showProfileEditDialog = true) }
    }
    fun dismissProfileEditDialog() = _uiState.update { it.copy(showProfileEditDialog = false) }
    fun saveLocalProfile(name: String, handle: String, bio: String) {
        viewModelScope.launch {
            prefs.updateLocalProfile(name, handle, bio)
            _uiState.update { it.copy(showProfileEditDialog = false) }
            showMessage("تم حفظ الملف الشخصي")
        }
    }

    fun openProfileStudio() {
        if (_uiState.value.onlineUser == null) {
            showMessage("سجّل دخولك بحساب غوغل لتغيير الصورة والبنر والإطار")
            openAuthDialog()
            return
        }
        _uiState.update { it.copy(showProfileStudio = true) }
        if (_uiState.value.anilistBanners.isEmpty()) {
            viewModelScope.launch {
                val list = api.fetchAnimeBanners()
                if (list.isNotEmpty()) _uiState.update { it.copy(anilistBanners = list) }
            }
        }
    }

    fun closeProfileStudio() = _uiState.update { it.copy(showProfileStudio = false) }

    fun saveProfileAppearance(
        avatarUri: String,
        bannerUri: String,
        frameId: String,
        frameColorHex: String,
        profileTitle: String
    ) {
        viewModelScope.launch {
            prefs.saveProfileAppearance(avatarUri, bannerUri, frameId, frameColorHex, profileTitle)
            _uiState.update { it.copy(showProfileStudio = false) }
            val user = _uiState.value.onlineUser
            if (user != null && Firebase.auth.currentUser != null) {
                cloudRepo.upsertProfile(
                    displayName = user.displayName,
                    handle = user.username,
                    bio = _uiState.value.settings.localBio,
                    photoUrl = avatarUri.takeIf { it.startsWith("http") } ?: user.photoUrl,
                    bannerUrl = bannerUri.takeIf { !it.startsWith("/") },
                    frameId = frameId,
                    frameColorHex = frameColorHex,
                    profileTitle = profileTitle,
                    libraryIds = _uiState.value.library.map { it.manga.id.toString() }
                )
            }
            showMessage("تم حفظ الصورة والبنر والإطار بنجاح!")
        }
    }

    // Mappers & defaults
    private fun defaultClubs(): List<CommunityClub> = listOf(
        CommunityClub("club_action", "نادي الأكشن والشونين", "نقاشات أسبوعية حول ون بيس، جوجوتسو، ورجل المنشار.", 1420, "#9333EA", "شونين"),
        CommunityClub("club_manhwa", "عشاق المانهوا الكورية", "كل ما يخص Solo Leveling والأبراج والنظام.", 1980, "#0EA5E9", "مانهوا"),
        CommunityClub("club_seinen", "نادي السينين العميق", "مراجعات أدبية لـ Berserk و Monster و Vagabond.", 860, "#EF4444", "سينين"),
        CommunityClub("club_art", "رسامو THLIF 2D", "مشاركة الرسومات والأغلفة ونقد أسلوب الرسم.", 540, "#10B981", "فن"),
        CommunityClub("club_novels", "مقتبسات الروايات", "توقعاتنا لأعمال 2027–2030 المقتبسة من الروايات.", 615, "#F59E0B", "روايات")
    )

    private fun buildLeaderboard(
        stats: ReadingStats,
        settings: UserSettings,
        user: OnlineUser?
    ): List<ReaderRankItem> {
        val base = mutableListOf(
            ReaderRankItem(0, "طارق", "tariq_s", 142, 24, "أسطورة THLIF"),
            ReaderRankItem(0, "سارة", "sara_panels", 118, 19, "ناقدة ذهبية"),
            ReaderRankItem(0, "خالد", "khaled_kr", 96, 14, "صياد مانهوا"),
            ReaderRankItem(0, "مريم", "maryam_ink", 74, 10, "محبّة الحبر"),
            ReaderRankItem(
                rank = 0,
                name = user?.displayName ?: settings.localDisplayName,
                handle = user?.username ?: settings.localHandle,
                chaptersRead = stats.totalChaptersRead,
                streakDays = stats.streakDays,
                badge = "أنت",
                isCurrentUser = true
            )
        )
        return base.sortedByDescending { it.chaptersRead }
            .mapIndexed { idx, item -> item.copy(rank = idx + 1) }
    }

    private fun MangaItem.toLibraryEntity(shelf: LibraryShelf) = LibraryEntity(
        mangaId = id,
        titleEn = titleEn,
        titleRomaji = titleRomaji,
        countryOfOrigin = countryOfOrigin,
        status = status,
        averageScore = averageScore,
        popularity = popularity,
        genresCsv = genres.joinToString(","),
        description = description,
        coverUrl = coverUrl,
        bannerUrl = bannerUrl,
        siteUrl = siteUrl,
        isAdult = isAdult,
        sourceId = sourceId,
        sourceName = sourceName,
        mangadexId = mangadexId,
        suwayomiMangaId = suwayomiMangaId,
        suwayomiLang = suwayomiLang,
        shelf = shelf.key,
        addedAtMillis = System.currentTimeMillis()
    )

    private fun LibraryEntity.toEntry(): LibraryMangaEntry = LibraryMangaEntry(
        manga = MangaItem(
            id = mangaId,
            titleEn = titleEn,
            titleRomaji = titleRomaji,
            countryOfOrigin = countryOfOrigin,
            status = status,
            averageScore = averageScore,
            popularity = popularity,
            genres = genresCsv.split(",").filter { it.isNotBlank() },
            description = description,
            coverUrl = coverUrl,
            bannerUrl = bannerUrl,
            siteUrl = siteUrl,
            isAdult = isAdult,
            sourceId = sourceId,
            sourceName = sourceName,
            mangadexId = mangadexId,
            suwayomiMangaId = suwayomiMangaId,
            suwayomiLang = suwayomiLang
        ),
        shelf = LibraryShelf.entries.firstOrNull { it.key == shelf } ?: LibraryShelf.PLAN,
        addedAtMillis = addedAtMillis
    )

    private fun CommunityPostEntity.toModel(): CommunityPost {
        val replies = runCatching {
            val arr = JSONArray(repliesJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        PostReply(
                            id = o.optString("id"),
                            authorName = o.optString("authorName"),
                            content = o.optString("content"),
                            timeLabel = o.optString("timeLabel", "الآن")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
        return CommunityPost(
            id = id,
            authorName = authorName,
            authorHandle = authorHandle,
            authorBadge = authorBadge,
            category = PostCategory.entries.firstOrNull { it.key == categoryKey } ?: PostCategory.DISCUSSION,
            mangaTag = mangaTag,
            mangaId = mangaId,
            content = content,
            likes = likes,
            isLiked = isLiked,
            isBookmarked = isBookmarked,
            hasSpoiler = hasSpoiler,
            createdAtMillis = createdAtMillis,
            timeLabel = timeLabel,
            replies = replies
        )
    }

    private fun CommunityPost.toEntity(): CommunityPostEntity {
        val arr = JSONArray()
        replies.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("authorName", it.authorName)
                    .put("content", it.content)
                    .put("timeLabel", it.timeLabel)
            )
        }
        return CommunityPostEntity(
            id = id,
            authorName = authorName,
            authorHandle = authorHandle,
            authorBadge = authorBadge,
            categoryKey = category.key,
            mangaTag = mangaTag,
            mangaId = mangaId,
            content = content,
            likes = likes,
            isLiked = isLiked,
            isBookmarked = isBookmarked,
            hasSpoiler = hasSpoiler,
            createdAtMillis = createdAtMillis,
            timeLabel = timeLabel,
            repliesJson = arr.toString()
        )
    }

    private fun NotificationEntity.toModel() = AppNotification(
        id = id,
        kind = NotificationKind.entries.firstOrNull { it.key == kindKey } ?: NotificationKind.SYSTEM,
        title = title,
        message = message,
        timeLabel = timeLabel,
        createdAtMillis = createdAtMillis,
        isRead = isRead,
        targetMangaId = targetMangaId,
        targetTab = AppTab.entries.firstOrNull { it.route == targetTabRoute }
    )

    private fun AppNotification.toEntity() = NotificationEntity(
        id = id,
        kindKey = kind.key,
        title = title,
        message = message,
        timeLabel = timeLabel,
        createdAtMillis = createdAtMillis,
        isRead = isRead,
        targetMangaId = targetMangaId,
        targetTabRoute = targetTab?.route
    )
}
