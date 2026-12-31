package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.OnlineUser
import com.example.data.model.ReaderMode
import com.example.data.model.ReaderWidth
import com.example.data.model.ReadingStats
import com.example.data.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val Context.thlifDataStore: DataStore<Preferences> by preferencesDataStore(name = "thlif_settings")

class ThlifPrefs(private val context: Context) {

    private object Keys {
        val ACCENT_HEX = stringPreferencesKey("accent_hex")
        val COMIC_2D = booleanPreferencesKey("comic_2d_enabled")
        val CARD_BORDERS = booleanPreferencesKey("card_borders")
        val SPEEDLINES = booleanPreferencesKey("speedlines_enabled")
        val READER_MODE = stringPreferencesKey("reader_mode")
        val READER_WIDTH = stringPreferencesKey("reader_width")
        val DATA_SAVER = booleanPreferencesKey("data_saver")
        val AUTO_NEXT = booleanPreferencesKey("auto_next")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val BRIGHTNESS = floatPreferencesKey("default_brightness")
        val WARM_MODE = booleanPreferencesKey("warm_eye_care")
        val ADULT_ENABLED = booleanPreferencesKey("adult_enabled")
        val NOTIFY_CHAPTERS = booleanPreferencesKey("notify_chapters")
        val NOTIFY_ANN = booleanPreferencesKey("notify_announcements")
        val NOTIFY_COMMUNITY = booleanPreferencesKey("notify_community")
        val NOTIFY_STREAK = booleanPreferencesKey("notify_streak")
        val DAILY_GOAL = intPreferencesKey("daily_chapter_goal")
        val PREF_LANG = stringPreferencesKey("preferred_ch_lang")
        val DISABLED_SOURCES = stringSetPreferencesKey("disabled_sources")
        val LOCAL_NAME = stringPreferencesKey("local_display_name")
        val LOCAL_HANDLE = stringPreferencesKey("local_handle")
        val LOCAL_BIO = stringPreferencesKey("local_bio")
        val SEARCH_HISTORY = stringPreferencesKey("search_history_joined")
        val JOINED_CLUBS = stringSetPreferencesKey("joined_clubs")
        val AUTH_TOKEN = stringPreferencesKey("online_auth_token")
        val AUTH_USERNAME = stringPreferencesKey("online_username")
        val AUTH_DISPLAY = stringPreferencesKey("online_display_name")
        val CHAPTERS_TODAY = intPreferencesKey("chapters_read_today")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_READ_DATE = stringPreferencesKey("last_read_date")
        val TOTAL_CH_READ = intPreferencesKey("total_ch_read_counter")
        val AVATAR_URI = stringPreferencesKey("profile_avatar_uri")
        val BANNER_URI = stringPreferencesKey("profile_banner_uri")
        val FRAME_ID = stringPreferencesKey("profile_frame_id")
        val FRAME_COLOR_HEX = stringPreferencesKey("profile_frame_color_hex")
        val PROFILE_TITLE = stringPreferencesKey("profile_title_badge")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done_v2")
        val AUTH_PHOTO = stringPreferencesKey("online_photo_url")
    }

    val settingsFlow: Flow<UserSettings> = context.thlifDataStore.data.map { p ->
        UserSettings(
            accentHex = p[Keys.ACCENT_HEX] ?: "#8B5CF6",
            comic2DEnabled = p[Keys.COMIC_2D] ?: true,
            showCardBorders = p[Keys.CARD_BORDERS] ?: true,
            speedlinesEnabled = p[Keys.SPEEDLINES] ?: true,
            readerMode = if (p[Keys.READER_MODE] == ReaderMode.PAGED.key) ReaderMode.PAGED else ReaderMode.WEBTOON,
            readerWidth = if (p[Keys.READER_WIDTH] == ReaderWidth.STANDARD.key) ReaderWidth.STANDARD else ReaderWidth.FULL,
            dataSaver = p[Keys.DATA_SAVER] ?: false,
            autoNextChapter = p[Keys.AUTO_NEXT] ?: true,
            keepScreenOn = p[Keys.KEEP_SCREEN_ON] ?: true,
            defaultBrightness = p[Keys.BRIGHTNESS] ?: 1f,
            warmEyeCareDefault = p[Keys.WARM_MODE] ?: false,
            adultEnabled = p[Keys.ADULT_ENABLED] ?: false,
            notifyChapters = p[Keys.NOTIFY_CHAPTERS] ?: true,
            notifyAnnouncements = p[Keys.NOTIFY_ANN] ?: true,
            notifyCommunity = p[Keys.NOTIFY_COMMUNITY] ?: true,
            notifyStreak = p[Keys.NOTIFY_STREAK] ?: true,
            dailyChapterGoal = p[Keys.DAILY_GOAL] ?: 5,
            preferredChapterLang = p[Keys.PREF_LANG] ?: "ar",
            disabledSourceIds = p[Keys.DISABLED_SOURCES] ?: emptySet(),
            localDisplayName = p[Keys.LOCAL_NAME] ?: "قارئ THLIF",
            localHandle = p[Keys.LOCAL_HANDLE] ?: "reader_thlif",
            localBio = p[Keys.LOCAL_BIO] ?: "عاشق المانجا والمانهوا",
            avatarUri = p[Keys.AVATAR_URI].orEmpty(),
            bannerUri = p[Keys.BANNER_URI].orEmpty(),
            frameId = p[Keys.FRAME_ID] ?: "anim_sakura",
            frameColorHex = p[Keys.FRAME_COLOR_HEX] ?: "#8B5CF6",
            profileTitle = p[Keys.PROFILE_TITLE] ?: "قارئ THLIF",
            onboardingDone = p[Keys.ONBOARDING_DONE] ?: false
        )
    }

    val searchHistoryFlow: Flow<List<String>> = context.thlifDataStore.data.map { p ->
        val raw = p[Keys.SEARCH_HISTORY].orEmpty()
        if (raw.isBlank()) emptyList() else raw.split("\u001F").filter { it.isNotBlank() }
    }

    val joinedClubsFlow: Flow<Set<String>> = context.thlifDataStore.data.map { p ->
        p[Keys.JOINED_CLUBS] ?: setOf("club_action", "club_manhwa")
    }

    val onlineUserFlow: Flow<OnlineUser?> = context.thlifDataStore.data.map { p ->
        val token = p[Keys.AUTH_TOKEN].orEmpty()
        val username = p[Keys.AUTH_USERNAME].orEmpty()
        if (token.isBlank() || username.isBlank()) null
        else OnlineUser(
            username = username,
            displayName = p[Keys.AUTH_DISPLAY].orEmpty().ifBlank { username },
            token = token,
            isLoggedIn = true,
            photoUrl = p[Keys.AUTH_PHOTO].orEmpty()
        )
    }

    val readingStatsFlow: Flow<ReadingStats> = context.thlifDataStore.data.map { p ->
        val today = todayKey()
        val last = p[Keys.LAST_READ_DATE].orEmpty()
        val todayCount = if (last == today) p[Keys.CHAPTERS_TODAY] ?: 0 else 0
        val total = p[Keys.TOTAL_CH_READ] ?: 0
        val streak = p[Keys.STREAK_DAYS] ?: if (todayCount > 0) 1 else 0
        ReadingStats(
            totalChaptersRead = total,
            chaptersReadToday = todayCount,
            streakDays = streak,
            totalMinutesEstimated = total * 6,
            lastReadDateKey = last
        )
    }

    suspend fun updateSettings(transform: (Preferences) -> Unit) {
        // Not used directly; use dedicated typed setters below.
    }

    suspend fun setAccentHex(hex: String) = context.thlifDataStore.edit { it[Keys.ACCENT_HEX] = hex }
    suspend fun setComic2D(enabled: Boolean) = context.thlifDataStore.edit { it[Keys.COMIC_2D] = enabled }
    suspend fun setCardBorders(enabled: Boolean) = context.thlifDataStore.edit { it[Keys.CARD_BORDERS] = enabled }
    suspend fun setSpeedlines(enabled: Boolean) = context.thlifDataStore.edit { it[Keys.SPEEDLINES] = enabled }
    suspend fun setReaderMode(mode: ReaderMode) = context.thlifDataStore.edit { it[Keys.READER_MODE] = mode.key }
    suspend fun setReaderWidth(width: ReaderWidth) = context.thlifDataStore.edit { it[Keys.READER_WIDTH] = width.key }
    suspend fun setDataSaver(enabled: Boolean) = context.thlifDataStore.edit { it[Keys.DATA_SAVER] = enabled }
    suspend fun setAutoNext(enabled: Boolean) = context.thlifDataStore.edit { it[Keys.AUTO_NEXT] = enabled }
    suspend fun setKeepScreenOn(enabled: Boolean) = context.thlifDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    suspend fun setDefaultBrightness(value: Float) = context.thlifDataStore.edit { it[Keys.BRIGHTNESS] = value }
    suspend fun setWarmMode(enabled: Boolean) = context.thlifDataStore.edit { it[Keys.WARM_MODE] = enabled }
    suspend fun setAdultEnabled(enabled: Boolean) = context.thlifDataStore.edit { it[Keys.ADULT_ENABLED] = enabled }
    suspend fun setNotifyChapters(enabled: Boolean) = context.thlifDataStore.edit { it[Keys.NOTIFY_CHAPTERS] = enabled }
    suspend fun setNotifyAnnouncements(enabled: Boolean) = context.thlifDataStore.edit { it[Keys.NOTIFY_ANN] = enabled }
    suspend fun setNotifyCommunity(enabled: Boolean) = context.thlifDataStore.edit { it[Keys.NOTIFY_COMMUNITY] = enabled }
    suspend fun setNotifyStreak(enabled: Boolean) = context.thlifDataStore.edit { it[Keys.NOTIFY_STREAK] = enabled }
    suspend fun setDailyGoal(goal: Int) = context.thlifDataStore.edit { it[Keys.DAILY_GOAL] = goal.coerceIn(1, 50) }
    suspend fun setPreferredLang(lang: String) = context.thlifDataStore.edit { it[Keys.PREF_LANG] = lang }

    suspend fun toggleDisabledSource(sourceId: String) = context.thlifDataStore.edit {
        val current = it[Keys.DISABLED_SOURCES] ?: emptySet()
        it[Keys.DISABLED_SOURCES] = if (sourceId in current) current - sourceId else current + sourceId
    }

    suspend fun restoreAllSources() = context.thlifDataStore.edit {
        it[Keys.DISABLED_SOURCES] = emptySet()
    }

    suspend fun updateLocalProfile(name: String, handle: String, bio: String) = context.thlifDataStore.edit {
        it[Keys.LOCAL_NAME] = name.trim().ifBlank { "قارئ THLIF" }
        it[Keys.LOCAL_HANDLE] = handle.trim().ifBlank { "reader_thlif" }
        it[Keys.LOCAL_BIO] = bio.trim()
    }

    suspend fun saveProfileAppearance(
        avatarUri: String,
        bannerUri: String,
        frameId: String,
        frameColorHex: String,
        profileTitle: String
    ) = context.thlifDataStore.edit {
        it[Keys.AVATAR_URI] = avatarUri
        it[Keys.BANNER_URI] = bannerUri
        it[Keys.FRAME_ID] = frameId
        it[Keys.FRAME_COLOR_HEX] = frameColorHex
        it[Keys.PROFILE_TITLE] = profileTitle.ifBlank { "قارئ THLIF" }
    }

    suspend fun resetAppearanceDefaults() = context.thlifDataStore.edit {
        it[Keys.ACCENT_HEX] = "#9333EA"
        it[Keys.COMIC_2D] = true
        it[Keys.CARD_BORDERS] = true
        it[Keys.SPEEDLINES] = true
    }

    suspend fun addSearchQuery(query: String) {
        val clean = query.trim()
        if (clean.isBlank()) return
        context.thlifDataStore.edit { p ->
            val current = p[Keys.SEARCH_HISTORY].orEmpty()
                .split("\u001F")
                .filter { it.isNotBlank() && !it.equals(clean, ignoreCase = true) }
            p[Keys.SEARCH_HISTORY] = (listOf(clean) + current).take(10).joinToString("\u001F")
        }
    }

    suspend fun clearSearchHistory() = context.thlifDataStore.edit {
        it[Keys.SEARCH_HISTORY] = ""
    }

    suspend fun toggleClub(clubId: String) = context.thlifDataStore.edit { p ->
        val cur = p[Keys.JOINED_CLUBS] ?: setOf("club_action", "club_manhwa")
        p[Keys.JOINED_CLUBS] = if (clubId in cur) cur - clubId else cur + clubId
    }

    suspend fun setOnboardingDone(done: Boolean) = context.thlifDataStore.edit {
        it[Keys.ONBOARDING_DONE] = done
    }

    suspend fun saveOnlineUser(user: OnlineUser?) = context.thlifDataStore.edit { p ->
        if (user == null) {
            p.remove(Keys.AUTH_TOKEN)
            p.remove(Keys.AUTH_USERNAME)
            p.remove(Keys.AUTH_DISPLAY)
            p.remove(Keys.AUTH_PHOTO)
        } else {
            p[Keys.AUTH_TOKEN] = user.token
            p[Keys.AUTH_USERNAME] = user.username
            p[Keys.AUTH_DISPLAY] = user.displayName
            p[Keys.AUTH_PHOTO] = user.photoUrl
        }
    }

    suspend fun recordChapterReadForStats() = context.thlifDataStore.edit { p ->
        val today = todayKey()
        val yesterday = yesterdayKey()
        val last = p[Keys.LAST_READ_DATE].orEmpty()
        val prevToday = if (last == today) (p[Keys.CHAPTERS_TODAY] ?: 0) else 0
        val prevStreak = p[Keys.STREAK_DAYS] ?: 0

        val newStreak = when {
            last == today -> prevStreak.coerceAtLeast(1)
            last == yesterday -> prevStreak + 1
            else -> 1
        }
        p[Keys.LAST_READ_DATE] = today
        p[Keys.CHAPTERS_TODAY] = prevToday + 1
        p[Keys.STREAK_DAYS] = newStreak
        p[Keys.TOTAL_CH_READ] = (p[Keys.TOTAL_CH_READ] ?: 0) + 1
    }

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
    private fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }
}
