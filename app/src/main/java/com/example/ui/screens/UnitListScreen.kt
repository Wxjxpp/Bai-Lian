package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CourseOverview
import com.example.data.UnitItem
import com.example.ui.isUnitUnlocked
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueSoft
import com.example.ui.theme.BookmarkGold
import com.example.ui.theme.CardSubtleSurface
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.PaperBackground
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import com.example.ui.theme.parseAccentColor

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun UnitListScreen(
    course: CourseOverview,
    units: List<UnitItem>,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onBack: () -> Unit,
    onOpenUnit: (UnitItem) -> Unit,
    onLockedUnitClick: (UnitItem, UnitItem?) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val listState = rememberLazyListState()
    val nextRecommendedIdx = remember(units) {
        units.indexOfFirst { !it.isCompleted }.takeIf { it >= 0 } ?: 0
    }
    LaunchedEffect(course.entity.id, units.size) {
        if (nextRecommendedIdx > 1) {
            listState.scrollToItem((nextRecommendedIdx - 1).coerceAtLeast(0))
        }
    }

    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 36
        }
    }
    val pinnedTitleAlpha by animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "glasmio_pinned_title_alpha"
    )
    val dividerAlpha by animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "glasmio_header_divider"
    )

    val accent = remember(course.entity.id, units.firstOrNull()?.accentHex) {
        when (course.entity.id) {
            "pep-primary-english" -> Color(0xFF0E7A6D)
            "renai-junior-english" -> Color(0xFF2B5EA7)
            "word-sentence-builder" -> Color(0xFFB35C3E)
            else -> parseAccentColor(units.firstOrNull()?.accentHex ?: "#0084FF")
        }
    }
    val progress = if (course.totalUnits > 0) {
        course.completedUnits.toFloat() / course.totalUnits.toFloat()
    } else {
        0f
    }

    with(sharedTransitionScope) {
        Surface(
            color = PaperBackground,
            shape = RoundedCornerShape(0.dp),
            modifier = modifier
                .fillMaxSize()
                .sharedBounds(
                    sharedContentState = rememberSharedContentState(key = "collection_card_${course.entity.id}"),
                    animatedVisibilityScope = animatedVisibilityScope,
                    resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Glasmio-inspired restrained compact top bar: fixed solid back circle + compact pinned title
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PaperBackground)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        FloatingCircleButton(
                            onClick = onBack,
                            contentDescription = "返回单元集",
                            testTag = "unit_list_back_button",
                            surfaceColor = CardWhite
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = InkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Compact centered title fades in cleanly only when scrolled (Glasmio pattern)
                        Text(
                            text = course.entity.title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 14.dp)
                                .alpha(pinnedTitleAlpha)
                        )

                        // Minimal completion counter on trailing edge
                        Text(
                            text = "${course.completedUnits}/${course.totalUnits}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (progress >= 1f) SuccessGreen else InkSecondary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }

                    // Hairline progress indicator anchored right under the top bar
                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (progress >= 1f) SuccessGreen else accent,
                        trackColor = HairlineDivider.copy(alpha = 0.7f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                    )
                    HorizontalDivider(
                        color = HairlineDivider.copy(alpha = dividerAlpha),
                        thickness = 0.5.dp
                    )
                }

                // Scrollable list starting with a restrained, modest Glasmio-style title block
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .testTag("unit_list_lazy_column")
                ) {
                    item(key = "course_header_title") {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = course.entity.title,
                                fontSize = 22.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (course.entity.subtitle.isNotBlank()) {
                                Text(
                                    text = course.entity.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                    }

                    itemsIndexed(
                        items = units,
                        key = { _, item -> "${item.courseId}::${item.id}" }
                    ) { index, unit ->
                        val unlocked = isUnitUnlocked(units, index)
                        val prevUnit = units.getOrNull(index - 1)
                        val isNextRecommended = unlocked && !unit.isCompleted && index == nextRecommendedIdx
                        FlatUnitCard(
                            unit = unit,
                            unlocked = unlocked,
                            isNextRecommended = isNextRecommended,
                            displayAccentOverride = accent,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            onClick = {
                                if (unlocked) {
                                    onOpenUnit(unit)
                                } else {
                                    onLockedUnitClick(unit, prevUnit)
                                }
                            },
                            modifier = Modifier.testTag("unit_list_item_$index")
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun FlatUnitCard(
    unit: UnitItem,
    unlocked: Boolean,
    isNextRecommended: Boolean,
    displayAccentOverride: Color,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rawAccent = remember(unit.accentHex, displayAccentOverride) {
        if (unit.accentHex.isNotBlank()) parseAccentColor(unit.accentHex) else displayAccentOverride
    }
    val displayAccent = if (unlocked) rawAccent else Color(0xFF94A3B8)
    val previewSentence = unit.sentences.firstOrNull()?.en.orEmpty()

    val borderColor = when {
        isNextRecommended -> displayAccent
        unit.isCompleted -> SuccessGreen.copy(alpha = 0.4f)
        else -> HairlineDivider
    }
    val borderWidth = if (isNextRecommended) 1.6.dp else 1.dp

    val statsLabel = buildString {
        if (unit.words.isNotEmpty()) append("${unit.words.size} 词  ")
        if (unit.sentences.isNotEmpty()) append("${unit.sentences.size} 精讲  ")
        append("${unit.quizzes.size} 题")
    }

    with(sharedTransitionScope) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(20.dp),
            color = CardWhite,
            shadowElevation = if (isNextRecommended) 5.dp else 2.dp,
            border = BorderStroke(borderWidth, borderColor),
            modifier = modifier
                .fillMaxWidth()
                .sharedBounds(
                    sharedContentState = rememberSharedContentState(
                        key = "unit_card_${unit.courseId}::${unit.id}"
                    ),
                    animatedVisibilityScope = animatedVisibilityScope,
                    resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
                    .alpha(if (unlocked) 1f else 0.62f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Unit badge tile
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            when {
                                unit.isCompleted -> SuccessGreenSoft
                                unlocked -> displayAccent.copy(alpha = 0.14f)
                                else -> Color(0xFFF1F5F9)
                            }
                        )
                ) {
                    when {
                        unit.isCompleted -> Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "已完成",
                            tint = SuccessGreen,
                            modifier = Modifier.size(26.dp)
                        )
                        !unlocked -> Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "未解锁",
                            tint = InkSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = unit.badgeTop,
                                style = MaterialTheme.typography.labelSmall,
                                color = displayAccent,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 12.sp
                            )
                            Text(
                                text = unit.badgeBottom,
                                style = MaterialTheme.typography.titleMedium,
                                color = displayAccent,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                // Middle content
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = unit.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (unit.isBookmarked) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = "已收藏",
                                tint = BookmarkGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (previewSentence.isNotBlank()) {
                        Text(
                            text = previewSentence,
                            fontFamily = EditorialSerifFamily,
                            fontSize = 14.sp,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else if (unit.summary.isNotBlank()) {
                        Text(
                            text = unit.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = statsLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkTertiary
                        )
                        if (unit.isCompleted && unit.bestQuizScore != null && unit.totalQuizCount > 0) {
                            Text(
                                text = "最佳 ${unit.bestQuizScore}/${unit.totalQuizCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Right compact action indicator
                when {
                    !unlocked -> Unit
                    unit.isCompleted -> Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(CardSubtleSurface)
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Replay,
                                contentDescription = "复习",
                                tint = displayAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "复习",
                                style = MaterialTheme.typography.labelMedium,
                                color = displayAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    isNextRecommended -> Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(displayAccent)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "开始学习",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    else -> Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(ActionBlueSoft)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "进入单元",
                            tint = ActionBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
