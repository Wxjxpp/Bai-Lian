package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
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
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueSoft
import com.example.ui.theme.BookmarkGold
import com.example.ui.theme.CardWhite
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
    onOpenLessonDetail: (UnitItem) -> Unit,
    onOpenImportFile: () -> Unit,
    onOpenTemplate: () -> Unit,
    onOpenImportDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    var overflowExpanded by remember { mutableStateOf(false) }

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
            // Top floating circular chrome closely matching the user's screenshot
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
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Course switcher pill ("日常英语核心入门 / 单元4 ▾")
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

                // Saved & Notes bubble button
                Box {
                    FloatingCircleButton(
                        onClick = onOpenSavedScreen,
                        contentDescription = stringResource(R.string.cd_saved_notes),
                        testTag = "saved_notes_button"
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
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

                // Overflow menu button
                Box {
                    FloatingCircleButton(
                        onClick = { overflowExpanded = true },
                        contentDescription = stringResource(R.string.cd_more_menu),
                        testTag = "more_menu_button"
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = null,
                            tint = InkPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = overflowExpanded,
                        onDismissRequest = { overflowExpanded = false },
                        shape = RoundedCornerShape(16.dp),
                        containerColor = CardWhite
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.menu_import_file)) },
                            leadingIcon = {
                                Icon(Icons.Outlined.FileOpen, contentDescription = null)
                            },
                            onClick = {
                                overflowExpanded = false
                                onOpenImportFile()
                            }
                        )
                        // URL 拉取入口已隐藏（社区课程由仓库 courses/ 目录自动订阅）
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.menu_view_template)) },
                            leadingIcon = {
                                Icon(Icons.Default.Code, contentDescription = null)
                            },
                            onClick = {
                                overflowExpanded = false
                                onOpenTemplate()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.menu_manage_courses)) },
                            leadingIcon = {
                                Icon(Icons.Default.FolderOpen, contentDescription = null)
                            },
                            onClick = {
                                overflowExpanded = false
                                onOpenCourseSheet()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.5f))

            if (units.isEmpty()) {
                EmptyDeckPlaceholder(
                    onImportClick = onOpenImportDrawer,
                    modifier = Modifier.padding(horizontal = 28.dp)
                )
            } else {
                val safeInitial = selectedUnitIndex.coerceIn(0, units.lastIndex)
                val pagerState = rememberPagerState(
                    initialPage = safeInitial,
                    pageCount = { units.size }
                )

                // Sync external course/unit changes (e.g. switching course or importing new JSON)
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

                // Fanned tilted card carousel inspired directly by the user's mockup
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
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                    val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1.5f)
                    val rotation = (-pageOffset * 8.5f).coerceIn(-13f, 13f)
                    val scale = lerp(1f, 0.88f, absOffset.coerceIn(0f, 1f))
                    val verticalDrop = lerp(0f, 26f, absOffset.coerceIn(0f, 1f))
                    val contentAlpha = lerp(1f, 0.35f, absOffset.coerceIn(0f, 1f))

                    UnitDeckCard(
                        unit = unit,
                        contentAlpha = contentAlpha,
                        onCardClick = {
                            if (pagerState.currentPage == page) {
                                onOpenLessonDetail(unit)
                            }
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

                Spacer(modifier = Modifier.height(28.dp))

                // Active unit title & concise status below the card deck
                val activeUnit = units.getOrNull(pagerState.currentPage) ?: units.first()
                AnimatedContent(
                    targetState = activeUnit,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "unit_title_transition"
                ) { unit ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        Text(
                            text = unit.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (unit.isCompleted) {
                                StatusPill(
                                    text = "已打卡",
                                    color = SuccessGreen,
                                    icon = Icons.Default.CheckCircle
                                )
                            } else {
                                Text(
                                    text = unit.summary.ifBlank { "点击下方对钩展开学习" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Signature circular bright blue checkmark button
                Surface(
                    onClick = { onOpenLessonDetail(activeUnit) },
                    shape = CircleShape,
                    color = ActionBlue,
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .size(72.dp)
                        .testTag("confirm_expand_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(R.string.cd_open_lesson),
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Minimal pagination dots reflecting position inside the deck
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    units.forEachIndexed { index, unit ->
                        val isCurrent = index == pagerState.currentPage
                        val dotColor = when {
                            isCurrent -> ActionBlue
                            unit.isCompleted -> SuccessGreen.copy(alpha = 0.7f)
                            else -> InkTertiary.copy(alpha = 0.35f)
                        }
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (isCurrent) 20.dp else 6.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }

        // Bottom-right subtle floating circular utility button (mirrors screenshot)
        Surface(
            onClick = onOpenImportDrawer,
            shape = CircleShape,
            color = CardWhite,
            shadowElevation = 5.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 22.dp)
                .size(52.dp)
                .testTag("import_template_fab")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.FileOpen,
                    contentDescription = stringResource(R.string.cd_import_or_template),
                    tint = InkPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun UnitDeckCard(
    unit: UnitItem,
    contentAlpha: Float,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = remember(unit.accentHex) { parseAccentColor(unit.accentHex) }
    val firstSentence = unit.sentences.firstOrNull()

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        modifier = modifier
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color(0x220F172A),
                spotColor = Color(0x260F172A)
            )
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onCardClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Corner bookmark ribbon ("U / 4", "U / 5")
            BookmarkRibbon(
                topText = unit.badgeTop,
                bottomText = unit.badgeBottom,
                accentColor = accent,
                modifier = Modifier.align(Alignment.TopEnd)
            )

            // Main editorial sentence preview
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 24.dp, end = 24.dp, top = 74.dp, bottom = 24.dp)
                    .alpha(contentAlpha),
                verticalArrangement = Arrangement.Center
            ) {
                if (firstSentence != null && firstSentence.segments.isNotEmpty()) {
                    AnnotatedSentenceText(
                        segments = firstSentence.segments,
                        accentColor = accent,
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

            // Subtle bottom status chips inside card
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 20.dp, bottom = 16.dp)
                    .alpha(contentAlpha),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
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
    onImportClick: () -> Unit,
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
                text = stringResource(R.string.empty_courses),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                onClick = onImportClick,
                shape = RoundedCornerShape(50),
                color = ActionBlue,
                modifier = Modifier.testTag("empty_import_button")
            ) {
                Text(
                    text = "导入课程 / 查看模板",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }
        }
    }
}
