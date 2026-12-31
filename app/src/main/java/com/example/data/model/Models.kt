package com.example.data.model

import androidx.compose.runtime.Immutable

enum class AppTab(val route: String, val label: String) {
    EXPLORE("explore", "استكشاف"),
    LIBRARY("library", "مكتبتي"),
    COMMUNITY("community", "المجتمع"),
    HUB("hub", "المزيد"),
    SETTINGS("settings", "الإعدادات")
}

enum class LibraryShelf(val key: String, val label: String) {
    ALL("ALL", "الكل"),
    READING("READING", "أقرأه حالياً"),
    PLAN("PLAN", "أريد قراءته"),
    COMPLETED("COMPLETED", "مكتمل"),
    FAVORITE("FAVORITE", "مفضلة")
}

enum class ReaderMode(val key: String, val label: String) {
    WEBTOON("webtoon", "عمودي متواصل (ويب تون)"),
    PAGED("paged", "صفحات منفصلة")
}

enum class ReaderWidth(val key: String, val label: String) {
    FULL("full", "عرض كامل للشاشة"),
    STANDARD("standard", "متوسط مريح")
}

enum class NotificationKind(val key: String, val label: String) {
    CHAPTER("chapter", "فصل جديد"),
    ANNOUNCEMENT("announcement", "إعلان رسمي"),
    COMMUNITY("community", "المجتمع"),
    STREAK("streak", "هدف القراءة"),
    SYSTEM("system", "النظام")
}

enum class PostCategory(val key: String, val label: String) {
    ALL("ALL", "الكل"),
    DISCUSSION("DISCUSSION", "نقاش"),
    REVIEW("REVIEW", "مراجعة"),
    RECOMMENDATION("RECOMMENDATION", "توصية"),
    NEWS("NEWS", "خبر"),
    SPOILER("SPOILER", "حرق")
}

@Immutable
data class MangaItem(
    val id: Int,
    val titleEn: String,
    val titleRomaji: String = "",
    val countryOfOrigin: String = "JP",
    val status: String = "RELEASING",
    val averageScore: Int = 82,
    val popularity: Int = 10000,
    val startYear: Int = 0,
    val totalChapters: Int? = null,
    val genres: List<String> = emptyList(),
    val description: String = "",
    val coverUrl: String = "",
    val bannerUrl: String = "",
    val siteUrl: String = "",
    val isAdult: Boolean = false,
    val sourceId: String = "ANILIST",
    val sourceName: String = "AniList",
    val mangadexId: String? = null,
    val suwayomiMangaId: Int? = null,
    val suwayomiLang: String = "ar",
    val author: String = "",
    val artist: String = "",
    val isNovelAdaptation: Boolean = false,
    val relationBadge: String = "",
    val idMal: Int? = null
) {
    val displayTitle: String
        get() = titleEn.ifBlank { titleRomaji.ifBlank { "عمل بدون عنوان" } }

    val scoreOutOfTen: String
        get() = if (averageScore > 0) String.format(java.util.Locale.US, "%.1f", averageScore / 10f) else "8.2"

    val originLabel: String
        get() = when (countryOfOrigin.uppercase()) {
            "KR" -> "مانهوا كورية"
            "CN" -> "مانها صينية"
            else -> "مانجا يابانية"
        }

    val statusLabel: String
        get() = when (status.uppercase()) {
            "FINISHED", "COMPLETED" -> "مكتملة"
            "NOT_YET_RELEASED" -> "قادمة"
            else -> "مستمرة"
        }
}

@Immutable
data class ChapterItem(
    val id: String,
    val mangaId: Int,
    val number: String,
    val title: String,
    val language: String = "en",
    val source: String = "mangadex",
    val sourceName: String = "MangaDex",
    val suwayomiMangaId: Int? = null,
    val suwayomiChapterIndex: Int? = null,
    val suwayomiChapterId: Int? = null,
    val externalUrl: String = "",
    val isRead: Boolean = false,
    val uploadedAt: String = ""
) {
    val numberValue: Float
        get() = Regex("\\d+(\\.\\d+)?").find(number)?.value?.toFloatOrNull() ?: 0f
}

@Immutable
data class MangaComment(
    val id: String,
    val mangaId: String,
    val author: String,
    val username: String = "",
    val body: String,
    val createdAt: String,
    val isOwner: Boolean = false,
    val isOnline: Boolean = false
)

@Immutable
data class CommunityPost(
    val id: String,
    val authorName: String,
    val authorHandle: String,
    val authorBadge: String = "قارئ",
    val category: PostCategory = PostCategory.DISCUSSION,
    val mangaTag: String = "",
    val mangaId: Int? = null,
    val content: String,
    val likes: Int = 0,
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false,
    val hasSpoiler: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val timeLabel: String = "الآن",
    val replies: List<PostReply> = emptyList()
)

@Immutable
data class PostReply(
    val id: String,
    val authorName: String,
    val content: String,
    val timeLabel: String = "الآن"
)

@Immutable
data class CommunityClub(
    val id: String,
    val name: String,
    val description: String,
    val memberCount: Int,
    val accentHex: String,
    val tag: String,
    val isJoined: Boolean = false
)

@Immutable
data class ReaderRankItem(
    val rank: Int,
    val name: String,
    val handle: String,
    val chaptersRead: Int,
    val streakDays: Int,
    val badge: String,
    val isCurrentUser: Boolean = false
)

@Immutable
data class AppNotification(
    val id: String,
    val kind: NotificationKind,
    val title: String,
    val message: String,
    val timeLabel: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val targetMangaId: Int? = null,
    val targetTab: AppTab? = null
)

@Immutable
data class MangaSource(
    val id: String,
    val name: String,
    val lang: String,
    val isNsfw: Boolean = false,
    val isBuiltIn: Boolean = false,
    val isDisabled: Boolean = false,
    val iconUrl: String = "",
    val badge: String = ""
)

@Immutable
data class OnlineUser(
    val username: String,
    val displayName: String,
    val token: String = "",
    val isLoggedIn: Boolean = false,
    val photoUrl: String = ""
)

@Immutable
data class WorkerHealth(
    val checked: Boolean = false,
    val ok: Boolean = false,
    val hasD1: Boolean = false,
    val authEnabled: Boolean = false,
    val message: String = "لم يتم الفحص بعد"
)

@Immutable
data class UserSettings(
    val accentHex: String = "#8B5CF6",
    val comic2DEnabled: Boolean = true,
    val showCardBorders: Boolean = true,
    val speedlinesEnabled: Boolean = true,
    val readerMode: ReaderMode = ReaderMode.WEBTOON,
    val readerWidth: ReaderWidth = ReaderWidth.FULL,
    val dataSaver: Boolean = false,
    val autoNextChapter: Boolean = true,
    val keepScreenOn: Boolean = true,
    val defaultBrightness: Float = 1f,
    val warmEyeCareDefault: Boolean = false,
    val adultEnabled: Boolean = false,
    val notifyChapters: Boolean = true,
    val notifyAnnouncements: Boolean = true,
    val notifyCommunity: Boolean = true,
    val notifyStreak: Boolean = true,
    val dailyChapterGoal: Int = 5,
    val preferredChapterLang: String = "ar",
    val disabledSourceIds: Set<String> = emptySet(),
    val localDisplayName: String = "قارئ THLIF",
    val localHandle: String = "reader_thlif",
    val localBio: String = "عاشق المانجا والمانهوا",
    val avatarUri: String = "",
    val bannerUri: String = "",
    val frameId: String = "anim_sakura",
    val frameColorHex: String = "#8B5CF6",
    val profileTitle: String = "قارئ THLIF",
    val onboardingDone: Boolean = false
)

@Immutable
data class ReadingStats(
    val totalChaptersRead: Int = 0,
    val chaptersReadToday: Int = 0,
    val streakDays: Int = 1,
    val totalMinutesEstimated: Int = 0,
    val lastReadDateKey: String = ""
)
