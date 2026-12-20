package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.InkSecondary
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

enum class BottomTab(
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    HOME("主页", Icons.Rounded.Home, "nav_tab_home"),
    MOZUI("磨嘴", Icons.Rounded.GraphicEq, "nav_tab_mozui"),
    MINE("我的", Icons.Rounded.Person, "nav_tab_mine")
}

/**
 * Material Design 3 Expressive floating bottom dock with 3 destinations (`主页`, `磨嘴`, `我的`).
 * Supports instant tap as well as long-press + horizontal slide scrubbing of the pill slider to switch tabs.
 */
@Composable
fun FloatingExpressiveDock(
    selectedTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: Backdrop = emptyBackdrop(),
    accentColor: Color = ActionBlue
) {
    val tabs = BottomTab.entries
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val viewConfig = LocalViewConfiguration.current

    var isScrubbing by remember { mutableStateOf(false) }
    var hoveredIndex by remember(selectedTab) { mutableStateOf(selectedTab.ordinal) }
    val thumbProgress = remember { Animatable(selectedTab.ordinal.toFloat()) }

    LaunchedEffect(selectedTab, isScrubbing) {
        if (!isScrubbing) {
            thumbProgress.animateTo(
                targetValue = selectedTab.ordinal.toFloat(),
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val pillScale by animateFloatAsState(
        targetValue = if (isScrubbing) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "dock_pill_scale"
    )
    val dockScale by animateFloatAsState(
        targetValue = if (isScrubbing) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium),
        label = "dock_container_scale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = CardWhite,
            shadowElevation = 14.dp,
            modifier = Modifier
                .widthIn(max = 368.dp)
                .fillMaxWidth()
                .height(66.dp)
                .scale(dockScale)
                .solidLiquidBackdrop(
                    backdrop = backdrop,
                    shape = RoundedCornerShape(50),
                    surfaceColor = CardWhite,
                    shadowElevation = 12.dp,
                    stretchAmountDp = 2.5f
                )
                .testTag("expressive_floating_dock")
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
            ) {
                val totalWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                val slotWidthDp = maxWidth / tabs.size
                val slotWidthPx = totalWidthPx / tabs.size
                val longPressTimeoutMs = viewConfig.longPressTimeoutMillis.coerceAtMost(320L)
                val touchSlop = viewConfig.touchSlop

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(tabs.size, selectedTab) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val downTime = System.currentTimeMillis()
                                val downX = down.position.x
                                var dragging = false
                                var lastZone = ((downX / slotWidthPx).toInt()).coerceIn(0, tabs.lastIndex)

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                    if (change == null || !change.pressed) {
                                        if (dragging) {
                                            val finalIdx = hoveredIndex.coerceIn(0, tabs.lastIndex)
                                            isScrubbing = false
                                            onSelectTab(tabs[finalIdx])
                                        } else {
                                            val tapIdx = ((change?.position?.x ?: downX) / slotWidthPx)
                                                .toInt()
                                                .coerceIn(0, tabs.lastIndex)
                                            onSelectTab(tabs[tapIdx])
                                        }
                                        break
                                    }

                                    val elapsed = System.currentTimeMillis() - downTime
                                    val dx = abs(change.position.x - downX)

                                    if (!dragging && (elapsed >= longPressTimeoutMs || dx > touchSlop * 1.4f)) {
                                        dragging = true
                                        isScrubbing = true
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }

                                    if (dragging) {
                                        change.consume()
                                        val continuous = ((change.position.x - slotWidthPx * 0.5f) / slotWidthPx)
                                            .coerceIn(0f, (tabs.size - 1).toFloat())
                                        val targetIdx = continuous.roundToInt().coerceIn(0, tabs.lastIndex)
                                        if (targetIdx != lastZone) {
                                            lastZone = targetIdx
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        hoveredIndex = targetIdx
                                        scope.launch { thumbProgress.snapTo(continuous) }
                                    }
                                }
                            }
                        }
                ) {
                    // Sliding pill indicator
                    val activeAccent by animateColorAsState(
                        targetValue = accentColor,
                        label = "dock_accent"
                    )
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset((thumbProgress.value * slotWidthPx).roundToInt(), 0)
                            }
                            .width(slotWidthDp)
                            .fillMaxHeight()
                            .scale(pillScale)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            val isActive = if (isScrubbing) hoveredIndex == index else selectedTab == tab
                            val tint by animateColorAsState(
                                targetValue = if (isActive) activeAccent else InkSecondary,
                                label = "dock_tab_tint_${tab.name}"
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .semantics {
                                        contentDescription = tab.label
                                    }
                                    .testTag(tab.testTag)
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(21.dp)
                                )
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontSize = 13.sp,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                    color = tint,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
