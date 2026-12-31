package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.model.MangaItem
import com.example.data.model.OnlineUser
import com.example.data.remote.onGoogleSignInClicked
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.FramedAvatar
import com.example.ui.components.OnlineImage
import com.example.ui.components.ThlifLogoMark
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.AccentSky
import com.example.ui.theme.BgCard
import com.example.ui.theme.BgDeep
import com.example.ui.theme.BgElevated
import com.example.ui.theme.InkBlack
import com.example.ui.theme.StatusError
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private data class IntroSlide(
    val badge: String,
    val jpWatermark: String,
    val title: String,
    val subtitle: String,
    val accent: Color
)

private val INTRO_SLIDES = listOf(
    IntroSlide(
        badge = "عالم المانجا والمانهوا",
        jpWatermark = "マンガ",
        title = "افتح بوابة المانجا\nبإحساس سينمائي فاخر",
        subtitle = "مغامرة قراءة مصممة لعشاق المانجا والمانهوا — لوحات حادة، ألوان عميقة، وتجربة سلسة من أول ثانية.",
        accent = AccentPurple
    ),
    IntroSlide(
        badge = "مصادر موحّدة • فصول كاملة",
        jpWatermark = "全話",
        title = "جميع الفصول بين يديك\nبلا نقص أو تكرار",
        subtitle = "تحميل ذكي لكل الفصول العربية والإنجليزية من AniList و MangaDex و Suwayomi مع حفظ تلقائي لآخر صفحة وصلت إليها.",
        accent = AccentSky
    ),
    IntroSlide(
        badge = "استوديو الهوية • إطارات 2K",
        jpWatermark = "物語",
        title = "ابدأ القراءة فوراً\nوتميّز بإطاراتك الخاصة",
        subtitle = "القراءة والتصفح مفتوحان فوراً. سجّل بحساب غوغل متى أردت لتخصيص البنر والصورة والاسم والإطارات المتحركة ومزامنة مكتبتك.",
        accent = AccentAmber
    )
)

@Composable
fun IntroOnboardingScreen(
    liveManga: List<MangaItem> = emptyList(),
    onFinishGuest: () -> Unit,
    onGoogleSuccess: (OnlineUser) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { INTRO_SLIDES.size })
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val currentSlide = INTRO_SLIDES[pagerState.currentPage]
    val isLastPage = pagerState.currentPage == INTRO_SLIDES.lastIndex

    // Shared ambient motion for manga speedlines, floating panels, and sparks
    val infinite = rememberInfiniteTransition(label = "intro_fx")
    val slowSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(42000, easing = LinearEasing)),
        label = "spin"
    )
    val floatWave by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float"
    )
    val sparkPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "sparks"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .testTag("intro_onboarding_screen")
    ) {
        // 1) Dynamic Ambient Manga Atmosphere (Speedlines + Radial Glow + Sparks)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w * 0.5f, h * 0.34f)

            // Deep ambient radial halo matching current slide accent
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        currentSlide.accent.copy(alpha = 0.28f),
                        currentSlide.accent.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = w * 0.92f
                ),
                radius = w * 0.92f,
                center = center
            )

            // Rotating whisper-subtle manga speedlines burst
            rotate(degrees = slowSpin * 0.25f, pivot = center) {
                val rayCount = 36
                for (i in 0 until rayCount) {
                    val angleRad = Math.toRadians((i * 360.0 / rayCount))
                    val startR = w * (if (i % 3 == 0) 0.24f else 0.34f)
                    val endR = w * 1.15f
                    val p1 = Offset(
                        center.x + (cos(angleRad) * startR).toFloat(),
                        center.y + (sin(angleRad) * startR).toFloat()
                    )
                    val p2 = Offset(
                        center.x + (cos(angleRad) * endR).toFloat(),
                        center.y + (sin(angleRad) * endR).toFloat()
                    )
                    drawLine(
                        color = (if (i % 4 == 0) currentSlide.accent else Color.White)
                            .copy(alpha = if (i % 3 == 0) 0.065f else 0.03f),
                        start = p1,
                        end = p2,
                        strokeWidth = if (i % 3 == 0) 2.2f else 1.1f
                    )
                }
            }

            // Drifting ambient manga sparks / glowing petals
            val sparkCount = 16
            for (i in 0 until sparkCount) {
                val seed = (i * 137.5f) % 1f
                val progress = (sparkPhase + i * 0.0625f) % 1f
                val x = ((seed + sin((progress * 6.28f) + i) * 0.06f).coerceIn(0f, 1f)) * w
                val y = (1f - progress) * h
                val radius = (1.6f + (i % 3) * 1.1f).dp.toPx()
                val alpha = (sin(progress * Math.PI).toFloat() * 0.55f).coerceIn(0f, 0.55f)
                drawCircle(
                    color = if (i % 2 == 0) AccentAmber.copy(alpha = alpha) else currentSlide.accent.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(x, y)
                )
            }

            // Bottom subtle halftone texture
            val step = 26.dp.toPx()
            val dotColor = Color.White.copy(alpha = 0.025f)
            var gy = h * 0.65f
            while (gy < h) {
                var gx = 12f
                while (gx < w) {
                    drawCircle(dotColor, 1.dp.toPx(), Offset(gx, gy))
                    gx += step
                }
                gy += step
            }
        }

        // 2) Giant subtle Japanese manga watermark behind the hero showcase
        AnimatedContent(
            targetState = currentSlide.jpWatermark,
            transitionSpec = { fadeIn(tween(420)) togetherWith fadeOut(tween(240)) },
            label = "jp_watermark",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 66.dp)
        ) { jp ->
            Text(
                text = jp,
                fontSize = 112.sp,
                fontWeight = FontWeight.Black,
                color = currentSlide.accent.copy(alpha = 0.08f),
                letterSpacing = 8.sp,
                maxLines = 1
            )
        }

        // 3) Top Brand Bar + Skip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ThlifLogoMark(dotColor = AccentAmber)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "THLIF",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    ),
                    color = Color.White
                )
            }
            if (!isLastPage) {
                TextButton(
                    onClick = onFinishGuest,
                    modifier = Modifier.testTag("intro_skip_btn")
                ) {
                    Text(
                        text = "تخطي",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // 4) Main Pager Showcase
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 64.dp, bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (page) {
                        0 -> MangaPanelsHeroVisual(floatWave = floatWave, liveManga = liveManga)
                        1 -> ChapterCascadeHeroVisual(floatWave = floatWave, liveManga = liveManga)
                        else -> ProfileAuraHeroVisual(floatWave = floatWave, liveManga = liveManga)
                    }
                }
            }

            // Editorial Copy Block
            AnimatedContent(
                targetState = currentSlide,
                transitionSpec = {
                    (fadeIn(tween(280)) + slideInVertically { it / 5 }) togetherWith fadeOut(tween(180))
                },
                label = "intro_copy",
                modifier = Modifier.padding(horizontal = 24.dp)
            ) { slide ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ComicBadge(
                        text = slide.badge,
                        backgroundColor = slide.accent.copy(alpha = 0.16f),
                        contentColor = slide.accent,
                        borderColor = slide.accent.copy(alpha = 0.45f)
                    )
                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 25.sp,
                            lineHeight = 35.sp
                        ),
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = slide.subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = 22.sp
                        ),
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Glowing Page Indicator Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(INTRO_SLIDES.size) { index ->
                    val selected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (selected) 30.dp else 8.dp,
                        animationSpec = tween(260),
                        label = "dot_w"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .then(
                                if (selected) Modifier.shadow(
                                    elevation = 8.dp,
                                    shape = CircleShape,
                                    ambientColor = currentSlide.accent,
                                    spotColor = currentSlide.accent
                                ) else Modifier
                            )
                            .clip(CircleShape)
                            .background(
                                if (selected) currentSlide.accent else Color.White.copy(alpha = 0.25f)
                            )
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(index) }
                            }
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            // Bottom Actions (with subtle luxury glow!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isLastPage) {
                    ComicButton(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        },
                        backgroundColor = currentSlide.accent,
                        contentColor = if (currentSlide.accent == AccentAmber || currentSlide.accent == AccentSky) InkBlack else Color.White,
                        cornerRadius = 16.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("intro_next_btn")
                    ) {
                        Text(
                            text = "التالي",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else {
                    // Primary action: enter the app IMMEDIATELY without forced login!
                    ComicButton(
                        onClick = onFinishGuest,
                        backgroundColor = AccentAmber,
                        contentColor = InkBlack,
                        cornerRadius = 16.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("intro_guest_btn")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "ابدأ القراءة الآن",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }

                    // Optional Google account sign-in
                    GoogleSignInPillButton(
                        isLoading = isSigningIn,
                        label = "تسجيل الدخول بحساب غوغل",
                        onClick = {
                            authError = null
                            isSigningIn = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = { user ->
                                    isSigningIn = false
                                    onGoogleSuccess(user)
                                },
                                onAuthError = { msg ->
                                    isSigningIn = false
                                    authError = msg
                                },
                                onAuthCancelled = {
                                    isSigningIn = false
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("intro_google_signin_btn")
                    )

                    if (!authError.isNullOrBlank()) {
                        Text(
                            text = authError.orEmpty(),
                            color = StatusError,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MangaPanelsHeroVisual(floatWave: Float, liveManga: List<MangaItem>) {
    val centerManga = liveManga.getOrNull(0)
    val leftManga = liveManga.getOrNull(1)
    val rightManga = liveManga.getOrNull(2)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(294.dp),
        contentAlignment = Alignment.Center
    ) {
        // Left tilted live manga cover panel (#2)
        Box(
            modifier = Modifier
                .offset(x = (-88).dp, y = (16 + floatWave * 5).dp)
                .rotate(-8f)
                .size(width = 132.dp, height = 194.dp)
                .shadow(18.dp, RoundedCornerShape(18.dp), ambientColor = AccentPurple, spotColor = AccentPurple)
                .clip(RoundedCornerShape(18.dp))
                .border(1.3.dp, AccentPurple.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
        ) {
            if (!leftManga?.coverUrl.isNullOrBlank()) {
                OnlineImage(
                    url = leftManga!!.coverUrl,
                    contentDescription = leftManga.displayTitle,
                    modifier = Modifier.fillMaxSize().alpha(0.92f)
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.img_community_banner),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(0.86f)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, BgDeep.copy(alpha = 0.78f))))
            )
            ComicBadge(
                text = "#2",
                backgroundColor = Color(0xFFE2E8F0),
                contentColor = InkBlack,
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
            )
            if (leftManga != null) {
                Text(
                    text = leftManga.displayTitle,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                )
            }
        }

        // Right tilted live manga cover panel (#3)
        Box(
            modifier = Modifier
                .offset(x = 88.dp, y = (18 - floatWave * 5).dp)
                .rotate(8f)
                .size(width = 132.dp, height = 194.dp)
                .shadow(18.dp, RoundedCornerShape(18.dp), ambientColor = AccentAmber, spotColor = AccentAmber)
                .clip(RoundedCornerShape(18.dp))
                .border(1.3.dp, AccentAmber.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
        ) {
            if (!rightManga?.coverUrl.isNullOrBlank()) {
                OnlineImage(
                    url = rightManga!!.coverUrl,
                    contentDescription = rightManga.displayTitle,
                    modifier = Modifier.fillMaxSize().alpha(0.92f)
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.img_empty_library),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(0.88f)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, BgDeep.copy(alpha = 0.78f))))
            )
            ComicBadge(
                text = "#3",
                backgroundColor = Color(0xFFD97742),
                contentColor = Color.White,
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
            )
            if (rightManga != null) {
                Text(
                    text = rightManga.displayTitle,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                )
            }
        }

        // Center Hero Live Manga Panel (#1)
        Box(
            modifier = Modifier
                .offset(y = (-floatWave * 7).dp)
                .size(width = 178.dp, height = 256.dp)
                .shadow(28.dp, RoundedCornerShape(22.dp), ambientColor = AccentPurple, spotColor = AccentAmber)
                .clip(RoundedCornerShape(22.dp))
                .border(
                    width = 1.6.dp,
                    brush = Brush.linearGradient(listOf(AccentAmber, AccentPurple, Color.White.copy(alpha = 0.6f))),
                    shape = RoundedCornerShape(22.dp)
                )
        ) {
            if (!centerManga?.coverUrl.isNullOrBlank()) {
                OnlineImage(
                    url = centerManga!!.coverUrl,
                    contentDescription = centerManga.displayTitle,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.img_hero_manga_bg),
                    contentDescription = "غلاف مانجا متصدر",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.52f to BgDeep.copy(alpha = 0.18f),
                            1f to BgDeep.copy(alpha = 0.92f)
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                ComicBadge(text = "#1", backgroundColor = AccentAmber, contentColor = InkBlack)
                if (centerManga != null) {
                    ComicBadge(
                        text = "★ ${centerManga.scoreOutOfTen}",
                        backgroundColor = BgDeep.copy(alpha = 0.8f),
                        contentColor = AccentAmber,
                        borderColor = AccentAmber.copy(alpha = 0.5f)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = centerManga?.originLabel ?: "الأكثر رواجاً الآن",
                    color = AccentAmber,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = centerManga?.displayTitle ?: "THLIF MANGA",
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ChapterCascadeHeroVisual(floatWave: Float, liveManga: List<MangaItem>) {
    val showcase = remember(liveManga) {
        if (liveManga.size >= 3) {
            listOf(
                Triple(liveManga[0], "عربي + EN • تحميل فوري", AccentAmber),
                Triple(liveManga[1], "فصول متسلسلة بلا نقص", AccentPurple),
                Triple(liveManga[2], "متابعة من آخر صفحة", AccentSky)
            )
        } else emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showcase.isNotEmpty()) {
            showcase.forEachIndexed { idx, (manga, sub, accent) ->
                val shiftX = ((idx - 1) * 12).dp
                val shiftY = (if (idx % 2 == 0) floatWave * 4 else -floatWave * 4).dp
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.94f)
                        .offset(x = shiftX, y = shiftY)
                        .shadow(16.dp, RoundedCornerShape(18.dp), ambientColor = accent.copy(alpha = 0.4f), spotColor = accent.copy(alpha = 0.4f))
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(BgElevated, BgCard)))
                        .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(18.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OnlineImage(
                        url = manga.coverUrl,
                        contentDescription = manga.displayTitle,
                        modifier = Modifier
                            .size(width = 48.dp, height = 66.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(0.8.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = manga.displayTitle,
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = sub,
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1
                        )
                    }
                    ComicBadge(
                        text = if (manga.totalChapters != null) "${manga.totalChapters} فصل" else "متاح",
                        backgroundColor = accent,
                        contentColor = if (accent == AccentAmber || accent == AccentSky) InkBlack else Color.White
                    )
                }
            }
        } else {
            val fallbackRows = listOf(
                Triple("MangaDex + AniList", "تحميل متوازٍ وسريع جداً", AccentAmber),
                Triple("Suwayomi Live", "ربط مباشر للمصادر العربية والأجنبية", AccentPurple),
                Triple("حفظ تلقائي", "استكمال القراءة من نفس الصفحة", AccentSky)
            )
            fallbackRows.forEachIndexed { idx, (title, sub, accent) ->
                val shiftX = ((idx - 1) * 12).dp
                val shiftY = (if (idx % 2 == 0) floatWave * 4 else -floatWave * 4).dp
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .offset(x = shiftX, y = shiftY)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(BgElevated, BgCard)))
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (idx == 0) Icons.Rounded.Bolt else Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = TextPrimary, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(sub, color = TextSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileAuraHeroVisual(floatWave: Float, liveManga: List<MangaItem>) {
    val bannerUrl = liveManga.firstOrNull { it.bannerUrl.isNotBlank() }?.bannerUrl
    val avatarUrl = liveManga.getOrNull(1)?.coverUrl.orEmpty()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .offset(y = (floatWave * 5).dp)
            .shadow(24.dp, RoundedCornerShape(26.dp), ambientColor = AccentPurple, spotColor = AccentAmber)
            .clip(RoundedCornerShape(26.dp))
            .background(BgCard)
            .border(
                width = 1.1.dp,
                brush = Brush.linearGradient(listOf(AccentAmber.copy(alpha = 0.7f), AccentPurple.copy(alpha = 0.6f))),
                shape = RoundedCornerShape(26.dp)
            )
    ) {
        if (!bannerUrl.isNullOrBlank()) {
            OnlineImage(
                url = bannerUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            )
        } else {
            Image(
                painter = painterResource(R.drawable.img_community_banner),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, BgCard.copy(alpha = 0.98f)))
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            FramedAvatar(
                avatarUri = avatarUrl,
                frameId = "anim_sakura",
                frameColorHex = "#F5C451",
                avatarSize = 86.dp,
                animate = true
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "إطارات سلسة وبنرات خاصة",
                color = TextPrimary,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ComicBadge(
                    text = "24 متحرك",
                    backgroundColor = AccentPurple.copy(alpha = 0.22f),
                    contentColor = Color.White,
                    borderColor = AccentPurple.copy(alpha = 0.5f)
                )
                ComicBadge(
                    text = "24 ملوّن",
                    backgroundColor = AccentSky.copy(alpha = 0.20f),
                    contentColor = AccentSky,
                    borderColor = AccentSky.copy(alpha = 0.45f)
                )
                ComicBadge(
                    text = "54 كلاسيكي",
                    backgroundColor = AccentAmber.copy(alpha = 0.20f),
                    contentColor = AccentAmber,
                    borderColor = AccentAmber.copy(alpha = 0.45f)
                )
            }
        }
    }
}

/**
 * Reusable crisp luxury Google Sign-In button with authentic multi-color "G" mark and soft glow.
 */
@Composable
fun GoogleSignInPillButton(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "المتابعة بحسابك في غوغل"
) {
    Box(
        modifier = modifier
            .drawBehind {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.55f),
                        radius = size.width * 0.6f
                    ),
                    topLeft = Offset(-6.dp.toPx(), -3.dp.toPx()),
                    size = Size(size.width + 12.dp.toPx(), size.height + 6.dp.toPx()),
                    cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
                )
            }
            .height(52.dp)
            .shadow(10.dp, RoundedCornerShape(16.dp), ambientColor = Color.White.copy(alpha = 0.22f), spotColor = Color.White.copy(alpha = 0.22f))
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.96f))
            .border(1.dp, Color.White, RoundedCornerShape(16.dp))
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = AccentPurple,
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.4.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                GoogleGMark(modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text(
                    text = label,
                    color = Color(0xFF111827),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun GoogleGMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.2f
        val inset = stroke / 2f
        val rectSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -140f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = rectSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = topLeft,
            size = rectSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = rectSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -40f,
            sweepAngle = 85f,
            useCenter = false,
            topLeft = topLeft,
            size = rectSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.5f),
            end = Offset(size.width * 0.94f, size.height * 0.5f),
            strokeWidth = stroke * 0.95f,
            cap = StrokeCap.Butt
        )
    }
}
