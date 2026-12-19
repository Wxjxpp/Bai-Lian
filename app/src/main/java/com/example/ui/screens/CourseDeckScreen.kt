package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.example.ui.components.AnnotatedSentenceText
import com.example.ui.components.BookmarkRibbon
import com.example.ui.isUnitUnlocked
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueSoft
import com.example.ui.theme.BookmarkGold
import com.example.ui.theme.CardWhite
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.PaperBackground
import com.example.ui.theme.PaperBackgroundTint
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.parseAccentColor
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.absoluteValue

@Composable
fun CourseDeckScreen(
    activeCourse: CourseOverview?,
    units: List<UnitItem>,
    selectedUnitIndex: Int,
    savedCount: Int,
    onUnitIndexChanged: (Int) -> Unit,
    onOpenCourseSheet: () -> Unit,
    onOpenSavedScreen: () -> Unit,
    onOpenSettingsSheet: () -> Unit,
    onOpenLessonDetail: (UnitItem) -> Unit,
    onLockedUnitClick: (UnitItem, UnitItem?) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PaperBackground, Color(0xFFF6F8FB), PaperBackgroundTint)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Honest, purposeful top bar: Library | Course Pill | Bookmarks | Settings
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
                    testTag = "course_library_button"
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.LibraryBooks,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                val activeUnit = units.getOrNull(selectedUnitIndex)
                Surface(
                    onClick = onOpenCourseSheet,
                    shape = RoundedCornerShape(28.dp),
                    color = CardWhite,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .testTag("course_switcher_pill")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = activeCourse?.entity?.title ?: "百练课程库",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val pageLabel = if (units.isNotEmpty()) {
                                "第 ${selectedUnitIndex + 1}/${units.size} 页"
                            } else {
                                "暂无单元"
                            }
                            Text(
                                text = activeUnit?.let { "$pageLabel · ${it.badgeTop}${it.badgeBottom}" }
                                    ?: pageLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = stringResource(R.string.cd_switch_course),
                                tint = InkSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Saved & Notes bookmark icon
                Box {
                    FloatingCircleButton(
                        onClick = onOpenSavedScreen,
                        contentDescription = stringResource(R.string.cd_saved_notes),
                        testTag = "saved_notes_button"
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
                                .background(ActionBlue)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Unified Settings button (houses local import, catalog sync, JSON template, TTS settings)
                FloatingCircleButton(
                    onClick = onOpenSettingsSheet,
                    contentDescription = "设置",
                    testTag = "settings_button"
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.6f))

            if (units.isEmpty()) {
                EmptyDeckPlaceholder(
                    onOpenSettings = onOpenSettingsSheet,
                    modifier = Modifier.padding(horizontal = 28.dp)
                )
            } else {
                val safeInitial = selectedUnitIndex.coerceIn(0, units.lastIndex)
                val pagerState = rememberPagerState(
                    initialPage = safeInitial,
                    pageCount = { units.size }
                )

                LaunchedEffect(units.firstOrNull()?.courseId, selectedUnitIndex) {
                    val target = selectedUnitIndex.coerceIn(0, (units.size - 1).coerceAtLeast(0))
                    if (pagerState.currentPage != target && !pagerState.isScrollInProgress) {
                        pagerState.scrollToPage(target)
                    }
                }

                LaunchedEffect(pagerState) {
                    snapshotFlow { pagerState.settledPage }
                        .distinctUntilChanged()
                        .collect { page ->
                            onUnitIndexChanged(page)
                        }
                }

                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 66.dp),
                    pageSpacing = (-12).dp,
                    beyondViewportPageCount = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp)
                        .height(352.dp)
                        .testTag("unit_card_pager")
                ) { page ->
                    val unit = units[page]
                    val unlocked = isUnitUnlocked(units, page)
                    val prevUnit = units.getOrNull(page - 1)
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                    val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1.5f)
                    val rotation = (-pageOffset * 8.5f).coerceIn(-13f, 13f)
                    val scale = lerp(1f, 0.88f, absOffset.coerceIn(0f, 1f))
                    val verticalDrop = lerp(0f, 26f, absOffset.coerceIn(0f, 1f))
                    val contentAlpha = lerp(1f, 0.35f, absOffset.coerceIn(0f, 1f))

                    val pagerScope = rememberCoroutineScope()
                    UnitDeckCard(
                        unit = unit,
                        unlocked = unlocked,
                        contentAlpha = contentAlpha,
                        onCardClick = if (pagerState.currentPage != page) {
                            { pagerScope.launch { pagerState.animateScrollToPage(page) } }
                        } else {
                            null // Action reserved exclusively for the bottom capsule button
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(if (absOffset < 0.5f) 2f else 1f)
                            .graphicsLayer {
                                rotationZ = rotation
                                scaleX = scale
                                scaleY = scale
                                translationY = verticalDrop * density
                                transformOrigin = TransformOrigin(0.5f, 0.82f)
                            }
                            .padding(vertical = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                val currentIdx = pagerState.currentPage.coerceIn(0, units.lastIndex)
                val activeUnit = units[currentIdx]
                val activeUnlocked = isUnitUnlocked(units, currentIdx)
                val prevUnit = units.getOrNull(currentIdx - 1)
                val activeAccent = remember(activeUnit.accentHex) { parseAccentColor(activeUnit.accentHex) }

                AnimatedContent(
                    targetState = Triple(activeUnit, activeUnlocked, prevUnit?.badgeBottom),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "unit_title_transition"
                ) { (unit, unlocked, prevBadge) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        Text(
                            text = unit.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (unlocked) InkPrimary else InkSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        when {
                            !unlocked -> StatusPill(
                                text = "完成 U${prevBadge ?: currentIdx} 后解锁",
                                color = InkSecondary,
                                icon = Icons.Default.Lock
                            )
                            unit.isCompleted -> StatusPill(
                                text = "已完成 · 点击可无注释复习",
                                color = SuccessGreen,
                                icon = Icons.Default.CheckCircle
                            )
                            else -> Text(
                                text = unit.summary.ifBlank { "点击下方按钮开始学习" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Sleek editorial capsule primary CTA replacing the oversized blue checkmark
                when {
                    !activeUnlocked -> {
                        Surface(
                            onClick = { onLockedUnitClick(activeUnit, prevUnit) },
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFE5EAF0),
                            border = BorderStroke(1.dp, HairlineDivider),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("confirm_expand_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 28.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "未解锁",
                                    tint = InkSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "完成 ${prevUnit?.let { "${it.badgeTop}${it.badgeBottom}" } ?: "上一单元"} 解锁",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    activeUnit.isCompleted -> {
                        Surface(
                            onClick = { onOpenLessonDetail(activeUnit) },
                            shape = RoundedCornerShape(50),
                            color = CardWhite,
                            shadowElevation = 4.dp,
                            border = BorderStroke(1.5.dp, activeAccent),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("confirm_expand_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 32.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Replay,
                                    contentDescription = "复习本单元",
                                    tint = activeAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "复习本单元",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = activeAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    else -> {
                        Surface(
                            onClick = { onOpenLessonDetail(activeUnit) },
                            shape = RoundedCornerShape(50),
                            color = activeAccent,
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("confirm_expand_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 36.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "开始学习",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = stringResource(R.string.cd_open_lesson),
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Scrollable, clickable pagination dots reflecting locked / completed / current state
                val dotScrollState = rememberScrollState()
                val pagerScope = rememberCoroutineScope()
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .horizontalScroll(dotScrollState)
                        .padding(horizontal = 20.dp)
                ) {
                    units.forEachIndexed { index, unit ->
                        val isCurrent = index == pagerState.currentPage
                        val unlocked = isUnitUnlocked(units, index)
                        val dotColor = when {
                            isCurrent -> if (unlocked) parseAccentColor(unit.accentHex) else InkSecondary
                            unit.isCompleted -> SuccessGreen.copy(alpha = 0.75f)
                            unlocked -> ActionBlue.copy(alpha = 0.35f)
                            else -> InkTertiary.copy(alpha = 0.25f)
                        }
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
                                    .height(6.dp)
                                    .width(if (isCurrent) 22.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun UnitDeckCard(
    unit: UnitItem,
    unlocked: Boolean,
    contentAlpha: Float,
    onCardClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val rawAccent = remember(unit.accentHex) { parseAccentColor(unit.accentHex) }
    val displayAccent = if (unlocked) rawAccent else Color(0xFF94A3B8)
    val firstSentence = unit.sentences.firstOrNull()

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        modifier = modifier
            .shadow(
                elevation = if (unlocked) 16.dp else 8.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color(0x220F172A),
                spotColor = Color(0x260F172A)
            )
            .clip(RoundedCornerShape(24.dp))
            .then(if (onCardClick != null) Modifier.clickable(onClick = onCardClick) else Modifier)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            BookmarkRibbon(
                topText = unit.badgeTop,
                bottomText = unit.badgeBottom,
                accentColor = displayAccent,
                modifier = Modifier.align(Alignment.TopEnd)
            )

            // Main editorial sentence preview (slightly dimmed when locked, still previewable!)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 24.dp, end = 24.dp, top = 74.dp, bottom = 24.dp)
                    .alpha(if (unlocked) contentAlpha else contentAlpha * 0.52f),
                verticalArrangement = Arrangement.Center
            ) {
                if (firstSentence != null && firstSentence.segments.isNotEmpty()) {
                    AnnotatedSentenceText(
                        segments = firstSentence.segments,
                        accentColor = displayAccent,
                        fontSize = 24.sp,
                        lineHeight = 35.sp,
                        interactive = false
                    )
                } else {
                    Text(
                        text = unit.summary.ifBlank { unit.title },
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary
                    )
                }
            }

            // Bottom status strip inside card
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 20.dp, bottom = 16.dp)
                    .alpha(contentAlpha),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when {
                    !unlocked -> {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFF1F5F9))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "已锁定",
                                tint = InkSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "未解锁",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    else -> {
                        if (unit.isBookmarked) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = "已收藏",
                                tint = BookmarkGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (unit.isCompleted) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "已打卡",
                                tint = SuccessGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = "${unit.grammarPoints.size} 语法 · ${unit.quizzes.size} 题",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkTertiary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPill(
    text: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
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
                text = "还没有课程卡片",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "前往设置中导入本地 JSON 课程或同步在线课程库。",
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
