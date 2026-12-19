package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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

    val accent = remember(units.firstOrNull()?.accentHex) {
        parseAccentColor(units.firstOrNull()?.accentHex ?: "#0084FF")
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
                // Header bar
                Surface(
                    color = CardWhite,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("unit_list_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "返回单元集",
                                    tint = InkPrimary
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(accent.copy(alpha = 0.14f))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = course.entity.language.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Text(
                                        text = course.entity.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = InkPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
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
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(top = 6.dp, bottom = 4.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { progress },
                                color = if (progress >= 1f) SuccessGreen else accent,
                                trackColor = HairlineDivider,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Text(
                                text = "已完成 ${course.completedUnits}/${course.totalUnits} 单元",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Vertically scrolling flat-tiled unit cards
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .testTag("unit_list_lazy_column")
                ) {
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

@Composable
private fun FlatUnitCard(
    unit: UnitItem,
    unlocked: Boolean,
    isNextRecommended: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rawAccent = remember(unit.accentHex) { parseAccentColor(unit.accentHex) }
    val displayAccent = if (unlocked) rawAccent else Color(0xFF94A3B8)
    val previewSentence = unit.sentences.firstOrNull()?.en.orEmpty()

    val borderColor = when {
        isNextRecommended -> displayAccent
        unit.isCompleted -> SuccessGreen.copy(alpha = 0.4f)
        else -> HairlineDivider
    }
    val borderWidth = if (isNextRecommended) 2.dp else 1.dp

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = CardWhite,
        shadowElevation = if (isNextRecommended) 6.dp else 2.dp,
        border = BorderStroke(borderWidth, borderColor),
        modifier = modifier.fillMaxWidth()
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
                    .size(54.dp)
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${unit.sentences.size} 精讲 · ${unit.quizzes.size} 题",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkTertiary
                    )
                    if (unit.isCompleted && unit.bestQuizScore != null && unit.totalQuizCount > 0) {
                        Text(
                            text = "· 最佳 ${unit.bestQuizScore}/${unit.totalQuizCount}",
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
