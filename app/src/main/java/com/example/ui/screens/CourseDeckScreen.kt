package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.CourseOverview
import com.example.data.UnitItem
import com.example.ui.components.HyperOsAmbientBackground
import com.example.ui.components.SolidLiquidPillButton
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.parseAccentColor
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun CourseDeckScreen(
    courses: List<CourseOverview>,
    allUnits: List<UnitItem>,
    selectedCourseId: String?,
    savedCount: Int,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onCollectionSelected: (String) -> Unit,
    onOpenCourseSheet: () -> Unit,
    onOpenSavedScreen: () -> Unit,
    onOpenSettingsSheet: () -> Unit,
    onEnterCollection: (CourseOverview) -> Unit,
    modifier: Modifier = Modifier
) {
    val unitsByCourse = remember(allUnits) {
        allUnits.groupBy { it.courseId }
            .mapValues { (_, list) -> list.sortedBy { it.orderIndex } }
    }
    val initialIndex = remember(courses, selectedCourseId) {
        courses.indexOfFirst { it.entity.id == selectedCourseId }.takeIf { it >= 0 } ?: 0
    }
    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { courses.size.coerceAtLeast(1) }
    )

    LaunchedEffect(selectedCourseId, courses.size) {
        val target = courses.indexOfFirst { it.entity.id == selectedCourseId }
        if (target >= 0 && target != pagerState.currentPage && !pagerState.isScrollInProgress) {
            pagerState.scrollToPage(target)
        }
    }

    LaunchedEffect(pagerState, courses) {
        if (courses.isEmpty()) return@LaunchedEffect
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                courses.getOrNull(page)?.let { onCollectionSelected(it.entity.id) }
            }
    }

    val safeCurrentIdx = if (courses.isEmpty()) 0 else pagerState.currentPage.coerceIn(0, courses.lastIndex)
    val activeCourse = courses.getOrNull(safeCurrentIdx)
    val activeUnits = activeCourse?.let { unitsByCourse[it.entity.id].orEmpty() }.orEmpty()
    val rawActiveAccent = remember(activeCourse?.entity?.id, activeUnits.firstOrNull()?.accentHex) {
        if (activeCourse != null) collectionAccent(activeCourse, activeUnits) else ActionBlue
    }
    val animatedActiveAccent by animateColorAsState(
        targetValue = rawActiveAccent,
        animationSpec = tween(durationMillis = 480),
        label = "active_collection_accent"
    )

    val layerBackdrop = rememberLayerBackdrop()

    Box(modifier = modifier.fillMaxSize()) {
        // Muted hyperos-bg ambient mesh background captured by layerBackdrop for Kyant0 liquid glass buttons
        HyperOsAmbientBackground(
            accentColor = rawActiveAccent,
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(layerBackdrop)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with opaque solid Kyant0 liquid-glass spring motion buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingCircleButton(
                    onClick = onOpenCourseSheet,
                    contentDescription = stringResource(R.string.cd_course_library),
                    testTag = "course_library_button",
                    backdrop = layerBackdrop
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.LibraryBooks,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                SolidLiquidPillButton(
                    onClick = onOpenCourseSheet,
                    backdrop = layerBackdrop,
                    surfaceColor = CardWhite,
                    horizontalPadding = 16.dp,
                    testTag = "course_switcher_pill"
                ) {
                    Text(
                        text = "百练",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${courses.size} 套",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Box {
                    FloatingCircleButton(
                        onClick = onOpenSavedScreen,
                        contentDescription = stringResource(R.string.cd_saved_notes),
                        testTag = "saved_notes_button",
                        backdrop = layerBackdrop
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bookmarks,
                            contentDescription = null,
                            tint = InkPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    if (savedCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp, end = 8.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(animatedActiveAccent)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                FloatingCircleButton(
                    onClick = onOpenSettingsSheet,
                    contentDescription = "设置",
                    testTag = "settings_button",
                    backdrop = layerBackdrop
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.55f))

            if (courses.isEmpty() || activeCourse == null) {
                EmptyDeckPlaceholder(
                    onOpenSettings = onOpenSettingsSheet,
                    modifier = Modifier.padding(horizontal = 28.dp)
                )
            } else {
                // Dominant center collection card with soft blur on flanking cards
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 44.dp),
                    pageSpacing = (-8).dp,
                    beyondViewportPageCount = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .height(388.dp)
                        .testTag("collection_card_pager")
                ) { page ->
                    val course = courses[page]
                    val courseUnits = unitsByCourse[course.entity.id].orEmpty()
                    val accent = remember(course.entity.id, courseUnits.firstOrNull()?.accentHex) {
                        collectionAccent(course, courseUnits)
                    }
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                    val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1.5f)
                    val clampedOffset = absOffset.coerceIn(0f, 1f)
                    val rotation = (-pageOffset * 6.5f).coerceIn(-11f, 11f)
                    val scale = lerp(1.0f, 0.74f, clampedOffset)
                    val verticalDrop = lerp(0f, 34f, clampedOffset)
                    val contentAlpha = lerp(1f, 0.42f, clampedOffset)
                    val blurRadiusDp = lerp(0f, 6.5f, clampedOffset)
                    val isCenterPage = page == pagerState.currentPage

                    val pagerScope = rememberCoroutineScope()
                    with(sharedTransitionScope) {
                        CollectionDeckCard(
                            course = course,
                            units = courseUnits,
                            accent = accent,
                            contentAlpha = contentAlpha,
                            isCenter = isCenterPage,
                            onSideCardClick = if (!isCenterPage) {
                                { pagerScope.launch { pagerState.animateScrollToPage(page) } }
                            } else {
                                null
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(if (absOffset < 0.5f) 3f else 1f)
                                .graphicsLayer {
                                    rotationZ = rotation
                                    scaleX = scale
                                    scaleY = scale
                                    translationY = verticalDrop * density
                                    transformOrigin = TransformOrigin(0.5f, 0.65f)
                                }
                                .then(
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadiusDp > 0.25f) {
                                        Modifier.blur(blurRadiusDp.dp)
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(vertical = 8.dp)
                                .let { base ->
                                    if (isCenterPage) {
                                        base.sharedBounds(
                                            sharedContentState = rememberSharedContentState(
                                                key = "collection_card_${course.entity.id}"
                                            ),
                                            animatedVisibilityScope = animatedVisibilityScope,
                                            resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds
                                        )
                                    } else {
                                        base
                                    }
                                }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                AnimatedContent(
                    targetState = activeCourse,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "collection_title_transition"
                ) { item ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        Text(
                            text = item.entity.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.entity.subtitle.ifBlank {
                                "共 ${item.totalUnits} 个单元，已完成 ${item.completedUnits} 个"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Primary capsule CTA with smooth color transition matching active collection card
                Surface(
                    onClick = { onEnterCollection(activeCourse) },
                    shape = RoundedCornerShape(50),
                    color = animatedActiveAccent,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .height(56.dp)
                        .testTag("enter_collection_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 40.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "进入单元集",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "进入单元集",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                val dotScrollState = rememberScrollState()
                val pagerScope = rememberCoroutineScope()
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .horizontalScroll(dotScrollState)
                        .padding(horizontal = 20.dp)
                ) {
                    courses.forEachIndexed { index, item ->
                        val isCurrent = index == pagerState.currentPage
                        val itemAccent = collectionAccent(item, unitsByCourse[item.entity.id].orEmpty())
                        val dotColor = if (isCurrent) itemAccent else InkTertiary.copy(alpha = 0.30f)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    pagerScope.launch { pagerState.animateScrollToPage(index) }
                                }
                                .padding(vertical = 8.dp, horizontal = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(7.dp)
                                    .width(if (isCurrent) 24.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.95f))
        }
    }
}

private fun collectionAccent(course: CourseOverview, units: List<UnitItem>): Color {
    return when {
        course.entity.id == "pep-primary-english" -> Color(0xFF0E7A6D)
        course.entity.id == "renai-junior-english" -> Color(0xFF2B5EA7)
        course.entity.id == "word-sentence-builder" -> Color(0xFFB35C3E)
        course.entity.language.equals("RU", ignoreCase = true) -> Color(0xFF6B4FA0)
        course.entity.language.equals("HK", ignoreCase = true) -> Color(0xFFB5722A)
        units.isNotEmpty() -> parseAccentColor(units.first().accentHex)
        else -> ActionBlue
    }
}

@Composable
private fun CollectionDeckCard(
    course: CourseOverview,
    units: List<UnitItem>,
    accent: Color,
    contentAlpha: Float,
    isCenter: Boolean,
    onSideCardClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val totalUnits = course.totalUnits
    val completedUnits = course.completedUnits
    val progress = if (totalUnits > 0) completedUnits.toFloat() / totalUnits.toFloat() else 0f
    val totalQuizzes = remember(units) { units.sumOf { it.quizzes.size } }
    val previewSentence = units.firstOrNull { it.sentences.isNotEmpty() }?.sentences?.firstOrNull()?.en.orEmpty()
    val langCode = course.entity.language.ifBlank { "EN" }.uppercase()
    val langLabel = when (langCode) {
        "EN" -> "英语"
        "RU" -> "俄语"
        "HK" -> "粤语"
        "JA", "JP" -> "日语"
        "KO", "KR" -> "韩语"
        "FR" -> "法语"
        "DE" -> "德语"
        "ES" -> "西语"
        else -> langCode
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = CardWhite,
        modifier = modifier
            .shadow(
                elevation = if (isCenter) 22.dp else 8.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = Color(0x280F172A),
                spotColor = Color(0x2E0F172A)
            )
            .clip(RoundedCornerShape(28.dp))
            .then(if (onSideCardClick != null) Modifier.clickable(onClick = onSideCardClick) else Modifier)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle top accent wash for visual identity
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(accent.copy(alpha = 0.16f), Color.Transparent)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 22.dp)
                    .alpha(contentAlpha),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top language folder badge + unit count pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(accent.copy(alpha = 0.16f))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = langLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    if (completedUnits >= totalUnits && totalUnits > 0) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "已全部完成",
                            tint = SuccessGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = accent.copy(alpha = 0.7f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Dominant middle collection title & sample line
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = course.entity.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontSize = 25.sp,
                        lineHeight = 33.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (previewSentence.isNotBlank()) {
                        Text(
                            text = "“$previewSentence”",
                            fontFamily = EditorialSerifFamily,
                            fontSize = 16.sp,
                            lineHeight = 23.sp,
                            color = InkSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Bottom progress & stats strip
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$totalUnits 单元  $totalQuizzes 题",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "$completedUnits/$totalUnits",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (progress >= 1f) SuccessGreen else accent,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (progress >= 1f) SuccessGreen else accent,
                        trackColor = HairlineDivider,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyDeckPlaceholder(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = CardWhite,
        shadowElevation = 8.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(ActionBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.BookmarkBorder,
                    contentDescription = null,
                    tint = ActionBlue,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = "还没有单元集",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "前往设置中导入本地 JSON / ZIP 课程或选择下载在线课程。",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                onClick = onOpenSettings,
                shape = RoundedCornerShape(50),
                color = ActionBlue,
                modifier = Modifier.testTag("empty_settings_button")
            ) {
                Text(
                    text = "打开设置",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }
        }
    }
}
