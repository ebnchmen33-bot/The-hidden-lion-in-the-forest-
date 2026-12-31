package com.example.data.remote

import com.example.data.model.AppNotification
import com.example.data.model.ChapterItem
import com.example.data.model.MangaComment
import com.example.data.model.MangaItem
import com.example.data.model.MangaSource
import com.example.data.model.NotificationKind
import com.example.data.model.OnlineUser
import com.example.data.model.WorkerHealth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Live network client talking directly to the exact same backends used by the THLIF website:
 * - AniList GraphQL (catalog, search, details, relations, recommendations, upcoming 2027-2030)
 * - MangaDex API (real Arabic & English chapters + page URLs)
 * - Suwayomi Server (user's live sources & manga chapters)
 * - Cloudflare Worker + D1 (health, announcements, comments, reports, online login/sync)
 */
class ThlifApiClient {

    companion object {
        const val ANILIST_ENDPOINT = "https://graphql.anilist.co"
        const val MANGADEX_ENDPOINT = "https://api.mangadex.org"
        const val SUWAYOMI_BASE = "https://suwayomi-server-production-e6165782.up.railway.app"
        const val CF_WORKER_BASE = "https://twilight-truth-ca4bthlif-suwayomi-cache.ebnchmen33.workers.dev"

        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

        private val ARABIC_SEARCH_MAP = mapOf(
            "ون بيس" to "One Piece",
            "ناروتو" to "Naruto",
            "بليتش" to "Bleach",
            "بيرسيرك" to "Berserk",
            "سولو ليفلينج" to "Solo Leveling",
            "سولو" to "Solo Leveling",
            "هجوم العمالقة" to "Attack on Titan",
            "جوجوتسو" to "Jujutsu Kaisen",
            "رجل المنشار" to "Chainsaw Man",
            "ديث نوت" to "Death Note",
            "هنتر" to "Hunter x Hunter",
            "القناص" to "Hunter x Hunter",
            "فينلاند" to "Vinland Saga",
            "فاجابوند" to "Vagabond",
            "بلو لوك" to "Blue Lock",
            "توكيو غول" to "Tokyo Ghoul",
            "قاتل الشياطين" to "Demon Slayer",
            "كيميتسو" to "Demon Slayer",
            "كينغدوم" to "Kingdom",
            "مونستر" to "Monster",
            "برج الاله" to "Tower of God",
            "جيجوتسو" to "Jujutsu Kaisen",
            "القارئ العليم" to "Omniscient Reader"
        )

        val ARABIC_BIOS = mapOf(
            30013 to "تتبع القصة مغامرات مونكي دي لوفي وطاقمه للبحث عن الكنز الأسطوري \"ون بيس\" ليصبح ملك القراصنة في عالم مليء بالجزر والأسرار.",
            30002 to "ملحمة فانتازيا مظلمة تروي صراع المحارب الأسود غاتس للنجاة والانتقام في عالم تحكمه اللعنات والشياطين.",
            105398 to "سونغ جين وو، أضعف صياد في العالم، يحصل على نظام غامض يمنحه قدرة التطور والارتقاء بلا حدود ليواجه أخطر الوحوش.",
            53390 to "البشرية محاصرة داخل أسوار عملاقة لحماية نفسها من العمالقة آكلي البشر، حتى يظهر إيرين ييغر ليقلب الموازين.",
            101517 to "يبتلع يوجي إيتادوري إصبعاً ملعوناً لحماية أصدقائه ويدخل عالم سحرة الجوجوتسو لمحاربة الأرواح الملعونة.",
            105778 to "شاب فقير يُدعى دينجي يندمج مع شيطان المنشار ليصبح صياد شياطين في عالم وحشي ومليء بالمفاجآت.",
            30656 to "رحلة السياف الأسطوري مياموتو موساشي في اليابان الإقطاعية للبحث عن معنى القوة الحقيقية وطريق السيف.",
            30642 to "يسعى الشاب ثورفين للانتقام من قاتل والده وسط حروب الفايكنج الملحمية، قبل أن يكتشف معنى السلام الحقيقي.",
            30001 to "طبيب جراح عبقري ينقذ حياة طفل بدلاً من سياسي نافذ، ليكتشف بعد سنوات أن هذا الطفل أصبح أخطر قاتل.",
            30021 to "طالب عبقري يعثر على مذكرة غامضة تقتل كل من يُكتب اسمه فيها، فتبدأ مطاردة ذهنية شرسة مع المحقق إل.",
            30011 to "ناروتو أوزوماكي فتى نينجا منبوذ يحلم بأن يصبح الهوكاجي زعيم قريته رغم وجود وحش التسعة ذيول داخله.",
            30026 to "غون فريكس يغادر جزيرته ليصبح صياداً محترفاً ويبحث عن والده المفقود في عالم مليء بالمخاطر.",
            30012 to "إيتشيغو كوروساكي يكتسب قوى الشينيغامي لحماية عائلته وعالم الأحياء من الأرواح الشريرة.",
            87216 to "كانيكي كين يتحول إلى نصف غول بعد حادثة غامضة ويحاول التعايش بين عالمي البشر والغول.",
            46765 to "صراع ملحمي في الصين القديمة لتوحيد الممالك السبع المتحاربة بقيادة الشاب شين والملك إي سي.",
            85143 to "بام يدخل برجاً غامضاً يحقق كل أمنية لمن يصل إلى قمته، بحثاً عن صديقته راشيل وسط اختبارات قاتلة.",
            105779 to "كيم دوكجا قارئ وحيد لرواية نهاية العالم، يجد نفسه فجأة داخل أحداث الرواية الحقيقية وعليه النجاة بمعرفته.",
            107423 to "آرثر ليوين، ملك في حياته السابقة، يُولد من جديد في عالم سحري ليصحح أخطاء ماضيه ويحمي أحباءه.",
            106130 to "يوإيتشي إيساغي ينضم لمشروع \"بلو لوك\" الصارم لصناعة أعظم مهاجم كرة قدم أناني في تاريخ اليابان.",
            108556 to "جاسوس محترف يكوّن عائلة مزيفة لتنفيذ مهمة سرية، دون أن يعلم أن زوجته قاتلة مأجورة وابنته تقرأ الأفكار."
        )

        fun normalizeSearch(raw: String): String {
            val clean = raw.trim()
            if (clean.isBlank()) return ""
            return ARABIC_SEARCH_MAP[clean] ?: clean
        }

        private val ANILIST_FIELDS = """
            id idMal siteUrl isAdult title { romaji english } countryOfOrigin format status
            averageScore popularity chapters startDate { year } genres
            description(asHtml: false) coverImage { extraLarge large } bannerImage
            staff(sort: RELEVANCE, perPage: 3) { edges { role node { name { full } } } }
        """.trimIndent()
    }

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private data class CachedChapters(val items: List<ChapterItem>, val savedAtMs: Long)
    private data class CachedMdId(val id: String, val savedAtMs: Long)

    private val chapterCache = ConcurrentHashMap<String, CachedChapters>()
    private val mdIdCache = ConcurrentHashMap<String, CachedMdId>()
    private val chapterCacheTtlMs = 10 * 60 * 1000L // 10 minutes
    private val mdIdCacheTtlMs = 60 * 60 * 1000L    // 1 hour

    private fun enc(s: String): String = URLEncoder.encode(s, "UTF-8")

    suspend fun fetchAnimeBanners(): List<com.example.data.model.BannerPreset> {
        val q = """
            query {
              Page(page: 1, perPage: 20) {
                media(type: ANIME, isAdult: false, sort: POPULARITY_DESC) {
                  id
                  title { english romaji }
                  bannerImage
                }
              }
            }
        """.trimIndent()
        val json = anilistQuery(q) ?: return emptyList()
        val arr = json.optJSONObject("data")?.optJSONObject("Page")?.optJSONArray("media") ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val url = o.optString("bannerImage").takeUnless { it.isNullOrBlank() || it == "null" } ?: continue
                val t = o.optJSONObject("title")
                val name = t?.optString("english").takeUnless { it.isNullOrBlank() || it == "null" }
                    ?: t?.optString("romaji").orEmpty()
                add(com.example.data.model.BannerPreset("al_${o.optInt("id")}", name.ifBlank { "بنر أنمي" }, url = url))
            }
        }
    }

    private suspend fun anilistQuery(query: String, variables: JSONObject? = null): JSONObject? =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().put("query", query)
                if (variables != null) payload.put("variables", variables)
                val req = Request.Builder()
                    .url(ANILIST_ENDPOINT)
                    .post(payload.toString().toRequestBody(JSON_MEDIA))
                    .header("Accept", "application/json")
                    .build()
                client.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) return@use null
                    val body = res.body?.string().orEmpty()
                    if (body.isBlank()) null else JSONObject(body)
                }
            }.getOrNull()
        }

    private fun parseAniListMedia(obj: JSONObject, relationBadge: String = "", isNovel: Boolean = false): MangaItem {
        val titleObj = obj.optJSONObject("title")
        val en = titleObj?.optString("english").takeUnless { it.isNullOrBlank() || it == "null" }.orEmpty()
        val rom = titleObj?.optString("romaji").takeUnless { it.isNullOrBlank() || it == "null" }.orEmpty()
        val coverObj = obj.optJSONObject("coverImage")
        val cover = coverObj?.optString("extraLarge").takeUnless { it.isNullOrBlank() || it == "null" }
            ?: coverObj?.optString("large").takeUnless { it.isNullOrBlank() || it == "null" }.orEmpty()
        val banner = obj.optString("bannerImage").takeUnless { it.isNullOrBlank() || it == "null" } ?: cover
        val genresArr = obj.optJSONArray("genres") ?: JSONArray()
        val genres = buildList {
            for (i in 0 until genresArr.length()) {
                val g = genresArr.optString(i)
                if (g.isNotBlank()) add(g)
            }
        }
        val id = obj.optInt("id")
        val rawDesc = obj.optString("description").takeUnless { it == "null" }.orEmpty()
            .replace(Regex("<[^>]+>"), "")
            .trim()
        val desc = ARABIC_BIOS[id] ?: rawDesc
        val startDate = obj.optJSONObject("startDate")
        val chapters = if (obj.isNull("chapters")) null else obj.optInt("chapters").takeIf { it > 0 }
        val staffEdges = obj.optJSONObject("staff")?.optJSONArray("edges") ?: JSONArray()
        var author = ""
        var artist = ""
        for (i in 0 until staffEdges.length()) {
            val e = staffEdges.optJSONObject(i) ?: continue
            val role = e.optString("role").lowercase()
            val name = e.optJSONObject("node")?.optJSONObject("name")?.optString("full").orEmpty()
            if (author.isBlank() && (role.contains("story") || role.contains("original") || role.contains("author"))) author = name
            else if (artist.isBlank() && (role.contains("art") || role.contains("illust"))) artist = name
        }
        if (author.isBlank() && staffEdges.length() > 0) {
            author = staffEdges.optJSONObject(0)?.optJSONObject("node")?.optJSONObject("name")?.optString("full").orEmpty()
        }
        return MangaItem(
            id = id,
            titleEn = en.ifBlank { rom },
            titleRomaji = rom,
            countryOfOrigin = obj.optString("countryOfOrigin", "JP").takeUnless { it == "null" } ?: "JP",
            status = obj.optString("status", "RELEASING"),
            averageScore = obj.optInt("averageScore", 80),
            popularity = obj.optInt("popularity", 10000),
            startYear = startDate?.optInt("year", 0) ?: 0,
            totalChapters = chapters,
            genres = genres,
            description = desc,
            coverUrl = cover,
            bannerUrl = banner,
            siteUrl = obj.optString("siteUrl").takeUnless { it == "null" }.orEmpty(),
            isAdult = obj.optBoolean("isAdult", false),
            sourceId = "ANILIST",
            sourceName = "AniList",
            author = author,
            artist = artist,
            isNovelAdaptation = isNovel,
            relationBadge = relationBadge,
            idMal = if (obj.isNull("idMal")) null else obj.optInt("idMal").takeIf { it > 0 }
        )
    }

    private fun parseMediaList(json: JSONObject?, isNovel: Boolean = false): List<MangaItem> {
        val arr = json?.optJSONObject("data")?.optJSONObject("Page")?.optJSONArray("media") ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                add(parseAniListMedia(obj, isNovel = isNovel))
            }
        }
    }

    data class HomeCatalogBundle(
        val top10Global: List<MangaItem>,
        val trending: List<MangaItem>,
        val popularJp: List<MangaItem>,
        val popularKr: List<MangaItem>,
        val combined: List<MangaItem>
    )

    suspend fun fetchHomeCatalog(allowAdult: Boolean): Result<HomeCatalogBundle> = runCatching {
        val adultClause = if (allowAdult) "" else ", isAdult: false"
        val query = """
            query {
              top10: Page(page: 1, perPage: 10) {
                media(type: MANGA, isAdult: false, sort: [TRENDING_DESC, POPULARITY_DESC]) { $ANILIST_FIELDS }
              }
              trending: Page(page: 1, perPage: 16) {
                media(type: MANGA, isAdult: false, sort: TRENDING_DESC) { $ANILIST_FIELDS }
              }
              jp: Page(page: 1, perPage: 24) {
                media(type: MANGA, countryOfOrigin: JP$adultClause, sort: POPULARITY_DESC) { $ANILIST_FIELDS }
              }
              kr: Page(page: 1, perPage: 24) {
                media(type: MANGA, countryOfOrigin: KR$adultClause, sort: POPULARITY_DESC) { $ANILIST_FIELDS }
              }
            }
        """.trimIndent()
        val json = anilistQuery(query) ?: error("تعذر الاتصال بـ AniList")
        val data = json.optJSONObject("data") ?: error("بيانات غير صالحة")
        fun parsePage(key: String): List<MangaItem> {
            val arr = data.optJSONObject(key)?.optJSONArray("media") ?: return emptyList()
            return buildList {
                for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { add(parseAniListMedia(it)) }
            }
        }
        val top10 = parsePage("top10")
        val trending = parsePage("trending")
        val jp = parsePage("jp")
        val kr = parsePage("kr")
        val seen = LinkedHashMap<Int, MangaItem>()
        (top10 + trending + jp + kr).forEach { if (!seen.containsKey(it.id)) seen[it.id] = it }
        HomeCatalogBundle(
            top10Global = top10.ifEmpty { trending.take(10) },
            trending = trending,
            popularJp = jp,
            popularKr = kr,
            combined = seen.values.toList()
        )
    }

    suspend fun fetchCatalogPage(page: Int, allowAdult: Boolean, genre: String = "ALL", sort: String = "POPULARITY_DESC"): List<MangaItem> {
        val adultClause = if (allowAdult) "" else ", isAdult: false"
        val genreClause = if (genre != "ALL") ", genre: \"$genre\"" else ""
        val q = """
            query {
              Page(page: $page, perPage: 30) {
                media(type: MANGA$adultClause$genreClause, sort: $sort) { $ANILIST_FIELDS }
              }
            }
        """.trimIndent()
        return parseMediaList(anilistQuery(q))
    }

    suspend fun searchManga(rawQuery: String, allowAdult: Boolean): List<MangaItem> {
        val normalized = normalizeSearch(rawQuery)
        if (normalized.isBlank()) return emptyList()
        val adultClause = if (allowAdult) "" else ", isAdult: false"
        val q = """
            query (${'$'}search: String) {
              Page(page: 1, perPage: 30) {
                media(search: ${'$'}search, type: MANGA$adultClause, sort: POPULARITY_DESC) { $ANILIST_FIELDS }
              }
            }
        """.trimIndent()
        val vars = JSONObject().put("search", normalized)
        val aniResults = parseMediaList(anilistQuery(q, vars)).toMutableList()

        // Also enrich with MangaDex search results (unique by title)
        val existingTitles = aniResults.map { it.displayTitle.lowercase() }.toMutableSet()
        runCatching {
            val mdJson = getJson("$MANGADEX_ENDPOINT/manga?title=${enc(normalized)}&limit=8&includes[]=cover_art&order[relevance]=desc")
            val arr = mdJson?.optJSONArray("data") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val mdItem = parseMangaDexItem(obj) ?: continue
                if (existingTitles.add(mdItem.displayTitle.lowercase())) {
                    if (allowAdult || !mdItem.isAdult) aniResults.add(mdItem)
                }
            }
        }
        return aniResults
    }

    suspend fun fetchUpcomingAndNovels(): List<MangaItem> {
        val q = """
            query {
              upcoming: Page(page: 1, perPage: 25) {
                media(type: MANGA, status: NOT_YET_RELEASED, isAdult: false, sort: POPULARITY_DESC) { $ANILIST_FIELDS }
              }
              novels: Page(page: 1, perPage: 20) {
                media(type: MANGA, status: NOT_YET_RELEASED, source_in: [LIGHT_NOVEL, WEB_NOVEL, NOVEL], isAdult: false, sort: POPULARITY_DESC) { $ANILIST_FIELDS }
              }
            }
        """.trimIndent()
        val json = anilistQuery(q) ?: return emptyList()
        val data = json.optJSONObject("data") ?: return emptyList()
        val map = LinkedHashMap<Int, MangaItem>()
        val upArr = data.optJSONObject("upcoming")?.optJSONArray("media") ?: JSONArray()
        for (i in 0 until upArr.length()) upArr.optJSONObject(i)?.let {
            val item = parseAniListMedia(it, isNovel = false)
            map[item.id] = item
        }
        val novArr = data.optJSONObject("novels")?.optJSONArray("media") ?: JSONArray()
        for (i in 0 until novArr.length()) novArr.optJSONObject(i)?.let {
            val item = parseAniListMedia(it, isNovel = true)
            map[item.id] = item
        }
        return map.values.toList()
    }

    suspend fun fetchRelationsAndRecs(manga: MangaItem): Pair<List<MangaItem>, List<MangaItem>> {
        if (manga.id <= 0 || manga.suwayomiMangaId != null) return emptyList<MangaItem>() to emptyList()
        val q = """
            query(${'$'}id: Int) {
              Media(id: ${'$'}id, type: MANGA) {
                relations {
                  edges {
                    relationType
                    node { $ANILIST_FIELDS type }
                  }
                }
                recommendations(sort: RATING_DESC, perPage: 12) {
                  nodes {
                    mediaRecommendation { $ANILIST_FIELDS type }
                  }
                }
              }
            }
        """.trimIndent()
        val json = anilistQuery(q, JSONObject().put("id", manga.id)) ?: return emptyList<MangaItem>() to emptyList()
        val media = json.optJSONObject("data")?.optJSONObject("Media") ?: return emptyList<MangaItem>() to emptyList()

        val relLabels = mapOf(
            "SEQUEL" to "تتمة",
            "PREQUEL" to "سابق",
            "SIDE_STORY" to "جانبية",
            "SPIN_OFF" to "فرعي",
            "ALTERNATIVE" to "بديل",
            "PARENT" to "الأصل",
            "OTHER" to "مرتبط"
        )
        val related = mutableListOf<MangaItem>()
        val edges = media.optJSONObject("relations")?.optJSONArray("edges") ?: JSONArray()
        for (i in 0 until edges.length()) {
            val edge = edges.optJSONObject(i) ?: continue
            val node = edge.optJSONObject("node") ?: continue
            if (node.optString("type") != "MANGA") continue
            val relType = edge.optString("relationType")
            related.add(parseAniListMedia(node, relationBadge = relLabels[relType] ?: "مرتبط"))
        }

        val recs = mutableListOf<MangaItem>()
        val nodes = media.optJSONObject("recommendations")?.optJSONArray("nodes") ?: JSONArray()
        for (i in 0 until nodes.length()) {
            val rec = nodes.optJSONObject(i)?.optJSONObject("mediaRecommendation") ?: continue
            if (rec.optString("type") != "MANGA") continue
            if (rec.optBoolean("isAdult", false)) continue
            recs.add(parseAniListMedia(rec))
        }
        return related to recs
    }

    private fun parseMangaDexItem(obj: JSONObject): MangaItem? {
        val mdId = obj.optString("id").takeIf { it.isNotBlank() } ?: return null
        val attr = obj.optJSONObject("attributes") ?: return null
        val titleObj = attr.optJSONObject("title")
        val en = titleObj?.optString("en").takeUnless { it.isNullOrBlank() }
            ?: titleObj?.optString("ja-ro").takeUnless { it.isNullOrBlank() }
            ?: titleObj?.keys()?.asSequence()?.firstOrNull()?.let { titleObj.optString(it) }
            ?: "Manga"
        val rels = obj.optJSONArray("relationships") ?: JSONArray()
        var coverFile = ""
        for (i in 0 until rels.length()) {
            val r = rels.optJSONObject(i) ?: continue
            if (r.optString("type") == "cover_art") {
                coverFile = r.optJSONObject("attributes")?.optString("fileName").orEmpty()
                break
            }
        }
        val coverUrl = if (coverFile.isNotBlank()) "https://uploads.mangadex.org/covers/$mdId/$coverFile.512.jpg" else ""
        val tagsArr = attr.optJSONArray("tags") ?: JSONArray()
        val genres = buildList {
            for (i in 0 until minOf(tagsArr.length(), 5)) {
                val n = tagsArr.optJSONObject(i)?.optJSONObject("attributes")?.optJSONObject("name")?.optString("en")
                if (!n.isNullOrBlank()) add(n)
            }
        }
        val descObj = attr.optJSONObject("description")
        val desc = descObj?.optString("ar").takeUnless { it.isNullOrBlank() }
            ?: descObj?.optString("en").orEmpty()
        val rating = attr.optString("contentRating")
        return MangaItem(
            id = -kotlin.math.abs(mdId.hashCode().coerceAtLeast(1000)),
            titleEn = en,
            titleRomaji = titleObj?.optString("ja-ro").orEmpty(),
            status = if (attr.optString("status") == "completed") "FINISHED" else "RELEASING",
            averageScore = 84,
            genres = genres,
            description = desc,
            coverUrl = coverUrl,
            bannerUrl = coverUrl,
            siteUrl = "https://mangadex.org/title/$mdId",
            isAdult = rating == "erotica" || rating == "pornographic",
            sourceId = "MANGADEX",
            sourceName = "MangaDex",
            mangadexId = mdId
        )
    }

    suspend fun fetchMangaDexCatalog(query: String = "", allowAdult: Boolean = false): List<MangaItem> {
        val ratings = if (allowAdult) {
            "&contentRating[]=safe&contentRating[]=suggestive&contentRating[]=erotica"
        } else {
            "&contentRating[]=safe&contentRating[]=suggestive"
        }
        val qParam = if (query.isNotBlank()) "&title=${enc(normalizeSearch(query))}&order[relevance]=desc" else "&order[followedCount]=desc"
        val url = "$MANGADEX_ENDPOINT/manga?limit=24&includes[]=cover_art$ratings$qParam&hasAvailableChapters=true"
        val json = getJson(url) ?: return emptyList()
        val arr = json.optJSONArray("data") ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { parseMangaDexItem(it)?.let(::add) }
        }
    }

    suspend fun fetchChaptersForManga(manga: MangaItem): List<ChapterItem> {
        val cacheKey = "${manga.sourceId}_${manga.id}_${manga.mangadexId.orEmpty()}_${manga.suwayomiMangaId ?: 0}"
        val now = System.currentTimeMillis()
        chapterCache[cacheKey]?.takeIf { now - it.savedAtMs < chapterCacheTtlMs }?.let {
            return it.items
        }

        val shouldCheckMd = manga.mangadexId != null ||
            manga.sourceId == "ANILIST" ||
            manga.sourceId == "MANGADEX" ||
            manga.suwayomiMangaId != null

        // Run Suwayomi and MangaDex fetches in parallel for minimum latency
        val (suwChapters, mdChapters) = coroutineScope {
            val suwDeferred = async {
                if (manga.suwayomiMangaId != null) {
                    fetchSuwayomiChapters(manga.id, manga.suwayomiMangaId, manga.sourceName, manga.suwayomiLang)
                } else emptyList()
            }
            val mdDeferred = async {
                if (shouldCheckMd) {
                    val mdId = manga.mangadexId ?: findMangaDexId(manga)
                    if (!mdId.isNullOrBlank()) fetchMangaDexChapters(manga.id, mdId) else emptyList()
                } else emptyList()
            }
            suwDeferred.await() to mdDeferred.await()
        }

        // Deduplicate smartly per (source, language, normalized chapter number), keeping entries with longer titles/valid IDs
        val bestByKey = LinkedHashMap<String, ChapterItem>()
        (suwChapters + mdChapters).forEach { ch ->
            val normNum = ch.number.trim().removeSuffix(".0")
            val key = "${ch.source}_${ch.language.lowercase()}_${normNum}"
            val existing = bestByKey[key]
            if (existing == null || (existing.title.startsWith("الفصل ") && !ch.title.startsWith("الفصل "))) {
                bestByKey[key] = ch
            }
        }
        val sorted = bestByKey.values.sortedByDescending { it.numberValue }
        if (sorted.isNotEmpty()) {
            chapterCache[cacheKey] = CachedChapters(sorted, now)
        }
        return sorted
    }

    private fun normalizeTitleForMatch(raw: String): String =
        raw.lowercase().replace(Regex("[^a-z0-9\\u0600-\\u06ff]+"), "")

    private suspend fun findMangaDexId(manga: MangaItem): String? {
        val cacheKey = "${manga.id}_${manga.displayTitle.lowercase()}"
        val now = System.currentTimeMillis()
        mdIdCache[cacheKey]?.takeIf { now - it.savedAtMs < mdIdCacheTtlMs }?.let {
            return it.id
        }

        val queries = listOf(manga.titleEn, manga.titleRomaji)
            .map { normalizeSearch(it) }
            .filter { it.isNotBlank() }
            .distinct()
        val targetEn = normalizeTitleForMatch(manga.titleEn)
        val targetRom = normalizeTitleForMatch(manga.titleRomaji)
        val targetAl = manga.id.takeIf { it > 0 }?.toString()
        val targetMal = manga.idMal?.takeIf { it > 0 }?.toString()

        var bestId: String? = null
        var bestScore = -1

        for (q in queries) {
            val url = "$MANGADEX_ENDPOINT/manga?title=${enc(q)}&limit=10" +
                "&contentRating[]=safe&contentRating[]=suggestive&contentRating[]=erotica" +
                "&order[relevance]=desc"
            val json = getJson(url) ?: continue
            val arr = json.optJSONArray("data") ?: continue
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val mdId = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                val attr = obj.optJSONObject("attributes") ?: continue

                var score = (10 - i) * 5
                val links = attr.optJSONObject("links")
                if (links != null) {
                    val al = links.optString("al")
                    val mal = links.optString("mal")
                    if (targetAl != null && al == targetAl) score += 2000
                    if (targetMal != null && mal == targetMal) score += 1600
                }

                // Prefer matching country / original language
                val origLang = attr.optString("originalLanguage").lowercase()
                if (manga.countryOfOrigin.equals("JP", true) && origLang == "ja") score += 40
                if (manga.countryOfOrigin.equals("KR", true) && origLang == "ko") score += 40
                if (manga.countryOfOrigin.equals("CN", true) && (origLang == "zh" || origLang == "zh-hk")) score += 40

                val titles = mutableListOf<String>()
                attr.optJSONObject("title")?.let { t ->
                    t.keys().forEach { k -> t.optString(k).takeIf { it.isNotBlank() }?.let(titles::add) }
                }
                attr.optJSONArray("altTitles")?.let { alts ->
                    for (j in 0 until alts.length()) {
                        val altObj = alts.optJSONObject(j) ?: continue
                        altObj.keys().forEach { k -> altObj.optString(k).takeIf { it.isNotBlank() }?.let(titles::add) }
                    }
                }
                for (t in titles) {
                    val norm = normalizeTitleForMatch(t)
                    if (norm.isBlank()) continue
                    if (norm == targetEn || norm == targetRom) {
                        score += 600
                        break
                    } else if ((targetEn.length >= 4 && norm.contains(targetEn)) || (targetRom.length >= 4 && norm.contains(targetRom))) {
                        score += 180
                    }
                }

                // Penalize obvious spin-offs / fan-colored duplicates unless user searched them
                val primaryTitle = attr.optJSONObject("title")?.optString("en").orEmpty().lowercase()
                if (!targetEn.contains("colored") && primaryTitle.contains("digital colored")) score -= 80
                if (!targetEn.contains("anthology") && primaryTitle.contains("anthology")) score -= 120

                if (score > bestScore) {
                    bestScore = score
                    bestId = mdId
                }
            }
            if (bestScore >= 1600) break // Exact AniList / MAL ID match found!
        }
        if (!bestId.isNullOrBlank()) {
            mdIdCache[cacheKey] = CachedMdId(bestId, now)
        }
        return bestId
    }

    private fun parseChapterFeedArray(
        arr: JSONArray,
        mangaId: Int,
        lang: String,
        offsetBase: Int
    ): List<ChapterItem> = buildList {
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
            val attr = obj.optJSONObject("attributes") ?: continue
            val pages = attr.optInt("pages", 0)
            val external = attr.optString("externalUrl").takeUnless { it == "null" }.orEmpty()
            if (external.isNotBlank() && pages <= 0) continue

            val num = attr.optString("chapter").takeUnless { it.isNullOrBlank() || it == "null" } ?: "${offsetBase + i + 1}"
            val title = attr.optString("title").takeUnless { it.isNullOrBlank() || it == "null" } ?: "الفصل $num"
            val date = attr.optString("publishAt").take(10)
            add(
                ChapterItem(
                    id = id,
                    mangaId = mangaId,
                    number = num,
                    title = title,
                    language = lang,
                    source = "mangadex",
                    sourceName = "MangaDex",
                    externalUrl = "https://mangadex.org/chapter/$id",
                    uploadedAt = date
                )
            )
        }
    }

    private suspend fun fetchMangaDexChaptersByLang(
        mangaId: Int,
        mdId: String,
        lang: String,
        maxOffset: Int = 2000
    ): List<ChapterItem> = coroutineScope {
        val limit = 500
        val baseUrl = "$MANGADEX_ENDPOINT/manga/${enc(mdId)}/feed" +
            "?limit=$limit&order[chapter]=desc" +
            "&translatedLanguage[]=$lang" +
            "&contentRating[]=safe&contentRating[]=suggestive&contentRating[]=erotica" +
            "&includeEmptyPages=0&includeFuturePublishAt=0"

        val firstJson = getJson("$baseUrl&offset=0") ?: return@coroutineScope emptyList()
        val firstArr = firstJson.optJSONArray("data") ?: return@coroutineScope emptyList()
        if (firstArr.length() == 0) return@coroutineScope emptyList()

        val firstItems = parseChapterFeedArray(firstArr, mangaId, lang, 0)
        val total = firstJson.optInt("total", firstArr.length())
        if (firstArr.length() >= total || firstArr.length() < limit) {
            return@coroutineScope firstItems
        }

        // Fetch all remaining pages in parallel instead of sequentially!
        val remainingOffsets = mutableListOf<Int>()
        var nextOffset = firstArr.length()
        while (nextOffset < total && nextOffset <= maxOffset) {
            remainingOffsets.add(nextOffset)
            nextOffset += limit
        }

        val restItems = remainingOffsets.map { off ->
            async {
                val json = getJson("$baseUrl&offset=$off") ?: return@async emptyList()
                val arr = json.optJSONArray("data") ?: return@async emptyList()
                parseChapterFeedArray(arr, mangaId, lang, off)
            }
        }.awaitAll().flatten()

        firstItems + restItems
    }

    private suspend fun fetchMangaDexChapters(mangaId: Int, mdId: String): List<ChapterItem> = coroutineScope {
        // Fetch Arabic and English IN PARALLEL so chapters appear twice as fast
        val arDeferred = async { fetchMangaDexChaptersByLang(mangaId, mdId, "ar", maxOffset = 1500) }
        val enDeferred = async { fetchMangaDexChaptersByLang(mangaId, mdId, "en", maxOffset = 2000) }
        arDeferred.await() + enDeferred.await()
    }

    private suspend fun suwayomiGraphQL(query: String, variables: JSONObject? = null): JSONObject? =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().put("query", query)
                if (variables != null) payload.put("variables", variables)
                val req = Request.Builder()
                    .url("$SUWAYOMI_BASE/api/graphql")
                    .post(payload.toString().toRequestBody(JSON_MEDIA))
                    .header("Accept", "application/json")
                    .build()
                client.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) return@use null
                    val body = res.body?.string().orEmpty()
                    if (body.isBlank()) null else JSONObject(body)
                }
            }.getOrNull()
        }

    suspend fun fetchSuwayomiSourceManga(
        source: MangaSource,
        page: Int = 1,
        query: String = ""
    ): List<MangaItem> {
        val cleanQuery = normalizeSearch(query)
        val isSearch = cleanQuery.isNotBlank()
        val gql = if (isSearch) {
            """
            mutation(${'$'}source: LongString!, ${'$'}page: Int!, ${'$'}query: String) {
              fetchSourceManga(input: { source: ${'$'}source, type: SEARCH, page: ${'$'}page, query: ${'$'}query }) {
                hasNextPage
                mangas { id title thumbnailUrl url author genre status description }
              }
            }
            """.trimIndent()
        } else {
            """
            mutation(${'$'}source: LongString!, ${'$'}page: Int!) {
              fetchSourceManga(input: { source: ${'$'}source, type: POPULAR, page: ${'$'}page }) {
                hasNextPage
                mangas { id title thumbnailUrl url author genre status description }
              }
            }
            """.trimIndent()
        }
        val vars = JSONObject()
            .put("source", source.id)
            .put("page", page.coerceAtLeast(1))
        if (isSearch) vars.put("query", cleanQuery)

        val json = suwayomiGraphQL(gql, vars) ?: return emptyList()
        val arr = json.optJSONObject("data")
            ?.optJSONObject("fetchSourceManga")
            ?.optJSONArray("mangas") ?: return emptyList()

        val country = when {
            source.name.contains("manhwa", ignoreCase = true) -> "KR"
            source.name.contains("manhua", ignoreCase = true) -> "CN"
            else -> "JP"
        }
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val suwId = o.optInt("id", 0)
                if (suwId <= 0) continue
                val rawThumb = o.optString("thumbnailUrl").takeUnless { it == "null" }.orEmpty()
                val cover = when {
                    rawThumb.startsWith("http") -> rawThumb
                    rawThumb.isNotBlank() -> "$SUWAYOMI_BASE$rawThumb"
                    else -> ""
                }
                val genresArr = o.optJSONArray("genre") ?: JSONArray()
                val genres = buildList {
                    for (j in 0 until genresArr.length()) {
                        val g = genresArr.optString(j)
                        if (g.isNotBlank()) add(g)
                    }
                }
                val rawStatus = o.optString("status", "UNKNOWN").uppercase()
                val mappedStatus = when {
                    rawStatus.contains("COMPLET") -> "FINISHED"
                    else -> "RELEASING"
                }
                add(
                    MangaItem(
                        id = -(1_000_000 + suwId),
                        titleEn = o.optString("title", "Manga #$suwId"),
                        countryOfOrigin = country,
                        status = mappedStatus,
                        averageScore = 84,
                        genres = genres,
                        description = o.optString("description").takeUnless { it == "null" }.orEmpty(),
                        coverUrl = cover,
                        bannerUrl = cover,
                        siteUrl = "$SUWAYOMI_BASE/manga/$suwId",
                        isAdult = source.isNsfw,
                        sourceId = source.id,
                        sourceName = source.name,
                        suwayomiMangaId = suwId,
                        suwayomiLang = source.lang.lowercase(),
                        author = o.optString("author").takeUnless { it == "null" }.orEmpty()
                    )
                )
            }
        }
    }

    private suspend fun fetchSuwayomiChapters(
        mangaId: Int,
        suwMangaId: Int,
        sourceName: String,
        lang: String
    ): List<ChapterItem> {
        // Primary: live Suwayomi GraphQL mutation (works on current Railway server)
        val gql = """
            mutation(${'$'}mangaId: Int!) {
              fetchChapters(input: { mangaId: ${'$'}mangaId }) {
                chapters { id name chapterNumber sourceOrder uploadDate url }
              }
            }
        """.trimIndent()
        val gqlJson = suwayomiGraphQL(gql, JSONObject().put("mangaId", suwMangaId))
        val gqlArr = gqlJson?.optJSONObject("data")
            ?.optJSONObject("fetchChapters")
            ?.optJSONArray("chapters")

        val arr = gqlArr?.takeIf { it.length() > 0 }
            ?: getJsonArray("$CF_WORKER_BASE/api/chapters?mangaId=$suwMangaId")
            ?: getJsonArray("$SUWAYOMI_BASE/api/v1/manga/$suwMangaId/chapters?onlineFetch=true")
            ?: return emptyList()

        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val chId = if (obj.has("id")) obj.optInt("id") else null
                val index = when {
                    obj.has("sourceOrder") -> obj.optInt("sourceOrder", i)
                    obj.has("index") -> obj.optInt("index", i)
                    else -> i
                }
                val chNum = if (obj.has("chapterNumber") && obj.optDouble("chapterNumber", -1.0) >= 0) {
                    val d = obj.optDouble("chapterNumber")
                    if (d % 1.0 == 0.0) d.toInt().toString() else d.toString()
                } else index.toString()
                add(
                    ChapterItem(
                        id = "suw_${suwMangaId}_${chId ?: index}",
                        mangaId = mangaId,
                        number = chNum,
                        title = obj.optString("name", "الفصل $chNum"),
                        language = if (lang.startsWith("ar", ignoreCase = true)) "ar" else "en",
                        source = "suwayomi",
                        sourceName = sourceName.ifBlank { "Suwayomi" },
                        suwayomiMangaId = suwMangaId,
                        suwayomiChapterIndex = index,
                        suwayomiChapterId = chId,
                        externalUrl = "$SUWAYOMI_BASE/manga/$suwMangaId"
                    )
                )
            }
        }
    }

    suspend fun fetchChapterPages(chapter: ChapterItem, dataSaver: Boolean): List<String> {
        if (chapter.source == "suwayomi" && chapter.suwayomiMangaId != null) {
            // 1) Primary: Suwayomi GraphQL fetchChapterPages by chapterId
            if (chapter.suwayomiChapterId != null) {
                val gql = """
                    mutation(${'$'}chapterId: Int!) {
                      fetchChapterPages(input: { chapterId: ${'$'}chapterId }) { pages }
                    }
                """.trimIndent()
                val res = suwayomiGraphQL(gql, JSONObject().put("chapterId", chapter.suwayomiChapterId))
                val arr = res?.optJSONObject("data")
                    ?.optJSONObject("fetchChapterPages")
                    ?.optJSONArray("pages")
                if (arr != null && arr.length() > 0) {
                    return buildList {
                        for (i in 0 until arr.length()) {
                            val raw = arr.optString(i)
                            if (raw.isNotBlank()) {
                                add(if (raw.startsWith("http")) raw else "$SUWAYOMI_BASE$raw")
                            }
                        }
                    }
                }
            }
            // 2) Fallback: Cloudflare Worker cache
            if (chapter.suwayomiChapterIndex != null) {
                val workerJson = getJson("$CF_WORKER_BASE/api/pages?mangaId=${chapter.suwayomiMangaId}&index=${chapter.suwayomiChapterIndex}&chapterId=${chapter.suwayomiChapterId ?: ""}")
                val pagesArr = workerJson?.optJSONArray("pages")
                if (pagesArr != null && pagesArr.length() > 0) {
                    return buildList {
                        for (i in 0 until pagesArr.length()) {
                            val p = pagesArr.optString(i)
                            if (p.isNotBlank()) add(if (p.startsWith("http")) p else "$SUWAYOMI_BASE$p")
                        }
                    }
                }
                // 3) Legacy REST fallback
                val meta = getJson("$SUWAYOMI_BASE/api/v1/manga/${chapter.suwayomiMangaId}/chapter/${chapter.suwayomiChapterIndex}?onlineFetch=true")
                val count = meta?.optInt("pageCount", 0) ?: 0
                return (0 until count).map { i ->
                    "$SUWAYOMI_BASE/api/v1/manga/${chapter.suwayomiMangaId}/chapter/${chapter.suwayomiChapterIndex}/page/$i"
                }
            }
            return emptyList()
        }

        // MangaDex at-home server
        val srv = getJson("$MANGADEX_ENDPOINT/at-home/server/${enc(chapter.id)}") ?: return emptyList()
        val baseUrl = srv.optString("baseUrl").takeIf { it.isNotBlank() } ?: return emptyList()
        val chObj = srv.optJSONObject("chapter") ?: return emptyList()
        val hash = chObj.optString("hash").takeIf { it.isNotBlank() } ?: return emptyList()
        val dataArr = chObj.optJSONArray("data")
        val saverArr = chObj.optJSONArray("dataSaver")
        val useSaver = (dataSaver && saverArr != null && saverArr.length() > 0) || dataArr == null || dataArr.length() == 0
        val files = if (useSaver) saverArr else dataArr
        val folder = if (useSaver) "data-saver" else "data"
        if (files == null) return emptyList()
        return buildList {
            for (i in 0 until files.length()) {
                val f = files.optString(i)
                if (f.isNotBlank()) add("$baseUrl/$folder/$hash/$f")
            }
        }
    }

    suspend fun fetchSuwayomiSources(): List<MangaSource> {
        val builtins = listOf(
            MangaSource("ANILIST", "AniList", "ALL", isBuiltIn = true, badge = "رئيسي"),
            MangaSource("MANGADEX", "MangaDex", "MULTI", isBuiltIn = true, badge = "عربي + EN")
        )
        // Primary: GraphQL endpoint (REST /api/v1/source/list returns 404 on newer Suwayomi builds)
        val gqlJson = suwayomiGraphQL("query { sources { nodes { id name displayName lang isNsfw iconUrl } } }")
        val gqlNodes = gqlJson?.optJSONObject("data")?.optJSONObject("sources")?.optJSONArray("nodes")
        val arr = gqlNodes?.takeIf { it.length() > 0 }
            ?: getJsonArray("$SUWAYOMI_BASE/api/v1/source/list")
            ?: return builtins

        val seenIds = mutableSetOf("ANILIST", "MANGADEX")
        val seenNameLang = mutableSetOf("anilist_all", "mangadex_multi", "mangadex_en", "mangadex_ar", "mangadex_all")

        val remote = buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("id").trim()
                val lang = o.optString("lang", "en").trim()
                if (id.isBlank() || id == "0" || lang == "localsourcelang") continue
                if (!seenIds.add(id)) continue

                val rawName = o.optString("displayName").ifBlank { o.optString("name", "Source") }.trim()
                // Strip noisy trailing language markers like "(AR)" or "(EN)" so names stay clean
                val cleanName = rawName.replace(Regex("\\s*\\([A-Za-z-]{2,6}\\)\\s*$"), "").trim().ifBlank { rawName }
                val normalizedName = cleanName.lowercase().replace(Regex("[^a-z0-9\\u0600-\\u06ff]+"), "")

                // Skip duplicate MangaDex / AniList wrappers already provided natively
                if (normalizedName == "mangadex" || normalizedName == "anilist") continue

                val dedupKey = "${normalizedName}_${lang.uppercase()}"
                if (!seenNameLang.add(dedupKey)) continue

                val rawIcon = o.optString("iconUrl").takeUnless { it == "null" }.orEmpty()
                val iconUrl = when {
                    rawIcon.startsWith("http") -> rawIcon
                    rawIcon.isNotBlank() -> "$SUWAYOMI_BASE$rawIcon"
                    else -> "$SUWAYOMI_BASE/api/v1/source/${enc(id)}/icon"
                }
                add(
                    MangaSource(
                        id = id,
                        name = cleanName,
                        lang = lang.uppercase(),
                        isNsfw = o.optBoolean("isNsfw", false) ||
                            Regex("(nsfw|18\\+|hentai|adult|nhentai|hitomi|toonily|pornhwa)", RegexOption.IGNORE_CASE).containsMatchIn(cleanName),
                        iconUrl = iconUrl,
                        badge = if (lang.startsWith("ar", ignoreCase = true)) "عربي" else lang.uppercase()
                    )
                )
            }
        }.sortedWith(
            compareBy<MangaSource>(
                { if (it.lang.startsWith("AR")) 0 else if (it.lang == "ALL" || it.lang == "MULTI") 1 else 2 },
                { it.name.lowercase() }
            )
        )
        return builtins + remote
    }

    suspend fun checkWorkerHealth(): WorkerHealth = withContext(Dispatchers.IO) {
        val json = getJson("$CF_WORKER_BASE/health")
            ?: return@withContext WorkerHealth(
                checked = true,
                ok = false,
                message = "تعذر الاتصال بـ Worker حالياً — تحقق من الإنترنت"
            )
        val ok = json.optBoolean("ok", false)
        val hasD1 = json.optBoolean("hasD1", false)
        val auth = json.optBoolean("auth", false)
        WorkerHealth(
            checked = true,
            ok = ok,
            hasD1 = hasD1,
            authEnabled = auth,
            message = if (ok && hasD1) "متصل بنجاح • D1 نشط ${if (auth) "• تسجيل الدخول مفعّل" else ""}" else "متصل جزئياً"
        )
    }

    suspend fun fetchAnnouncements(): List<AppNotification> {
        val json = getJson("$CF_WORKER_BASE/api/announcements") ?: return emptyList()
        val arr = json.optJSONArray("announcements") ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    AppNotification(
                        id = "ann_${o.optString("id", "$i")}",
                        kind = NotificationKind.ANNOUNCEMENT,
                        title = o.optString("title", "إعلان من إدارة THLIF"),
                        message = o.optString("message", ""),
                        timeLabel = "إعلان رسمي",
                        createdAtMillis = System.currentTimeMillis() - (i * 60_000L)
                    )
                )
            }
        }
    }

    suspend fun fetchOnlineComments(mangaId: String): List<MangaComment> {
        val json = getJson("$CF_WORKER_BASE/api/comments?mangaId=${enc(mangaId)}") ?: return emptyList()
        val arr = json.optJSONArray("comments") ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val username = o.optString("username")
                add(
                    MangaComment(
                        id = o.optString("id", "$i"),
                        mangaId = mangaId,
                        author = o.optString("display_name").ifBlank { username.ifBlank { "قارئ THLIF" } },
                        username = username,
                        body = o.optString("body"),
                        createdAt = o.optString("created_at").take(16).replace("T", " "),
                        isOwner = username == "izhpn",
                        isOnline = true
                    )
                )
            }
        }
    }

    suspend fun postOnlineComment(
        mangaId: String,
        body: String,
        displayName: String,
        username: String,
        token: String?
    ): Boolean = withContext(Dispatchers.IO) {
        val payload = JSONObject()
            .put("manga_id", mangaId)
            .put("body", body)
            .put("display_name", displayName)
            .put("username", username)
        postJson("$CF_WORKER_BASE/api/comments", payload, token) != null
    }

    suspend fun submitReport(
        mangaId: String,
        chapter: String,
        reason: String,
        details: String,
        reporter: String,
        token: String?
    ): Boolean = withContext(Dispatchers.IO) {
        val payload = JSONObject()
            .put("manga_id", mangaId)
            .put("chapter", chapter)
            .put("reason", reason)
            .put("details", details)
            .put("reporter", reporter)
        postJson("$CF_WORKER_BASE/api/reports", payload, token) != null
    }

    suspend fun login(username: String, password: String): Result<OnlineUser> = runCatching {
        val res = postJson(
            "$CF_WORKER_BASE/api/auth/login",
            JSONObject().put("username", username.trim()).put("password", password),
            null
        ) ?: error("تعذر تسجيل الدخول — تحقق من البيانات أو الاتصال")
        if (res.has("ok") && !res.optBoolean("ok", true)) error(res.optString("error", "خطأ بالدخول"))
        val u = res.optJSONObject("user") ?: error("بيانات المستخدم غير مكتملة")
        val token = res.optString("token")
        if (token.isBlank()) error("لم يتم استلام رمز الجلسة")
        OnlineUser(
            username = u.optString("username", username),
            displayName = u.optString("displayName").ifBlank { u.optString("username", username) },
            token = token,
            isLoggedIn = true
        )
    }

    suspend fun register(username: String, password: String, displayName: String): Result<OnlineUser> = runCatching {
        val res = postJson(
            "$CF_WORKER_BASE/api/auth/register",
            JSONObject()
                .put("username", username.trim())
                .put("password", password)
                .put("displayName", displayName.trim()),
            null
        ) ?: error("تعذر إنشاء الحساب — تحقق من الاتصال")
        if (res.has("ok") && !res.optBoolean("ok", true)) error(res.optString("error", "خطأ بإنشاء الحساب"))
        val u = res.optJSONObject("user") ?: error("بيانات المستخدم غير مكتملة")
        val token = res.optString("token")
        if (token.isBlank()) error("لم يتم استلام رمز الجلسة")
        OnlineUser(
            username = u.optString("username", username),
            displayName = u.optString("displayName").ifBlank { displayName.ifBlank { username } },
            token = token,
            isLoggedIn = true
        )
    }

    suspend fun pushCloudSync(token: String, libraryIds: List<Int>, titles: Map<Int, String>): Boolean {
        val favArr = JSONArray()
        libraryIds.forEach { id ->
            favArr.put(JSONObject().put("id", id).put("title", titles[id].orEmpty()))
        }
        val payload = JSONObject().put("favorites", favArr).put("progress", JSONObject())
        return postJson("$CF_WORKER_BASE/api/sync", payload, token) != null
    }

    private suspend fun getJson(url: String): JSONObject? = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder().url(url).header("Accept", "application/json").build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@use null
                val s = res.body?.string().orEmpty()
                if (s.isBlank()) null else JSONObject(s)
            }
        }.getOrNull()
    }

    private suspend fun getJsonArray(url: String): JSONArray? = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder().url(url).header("Accept", "application/json").build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@use null
                val s = res.body?.string().orEmpty()
                if (s.isBlank()) null else JSONArray(s)
            }
        }.getOrNull()
    }

    private suspend fun postJson(url: String, body: JSONObject, bearerToken: String?): JSONObject? =
        withContext(Dispatchers.IO) {
            runCatching {
                val rb = Request.Builder()
                    .url(url)
                    .post(body.toString().toRequestBody(JSON_MEDIA))
                    .header("Accept", "application/json")
                if (!bearerToken.isNullOrBlank()) rb.header("Authorization", "Bearer $bearerToken")
                client.newCall(rb.build()).execute().use { res ->
                    val s = res.body?.string().orEmpty()
                    if (!res.isSuccessful && s.isBlank()) return@use null
                    if (s.isBlank()) JSONObject().put("ok", res.isSuccessful) else JSONObject(s)
                }
            }.getOrNull()
        }
}
