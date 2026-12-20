package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.SmartRecognitionConfig
import com.example.ui.components.HyperOsAmbientBackground
import com.example.ui.components.SolidLiquidSurface
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentTealSoft
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueSoft
import com.example.ui.theme.BookmarkGold
import com.example.ui.theme.BookmarkGoldSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GeminiIndigo
import com.example.ui.theme.GeminiVioletSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@Composable
fun MineScreen(
    courseCount: Int,
    completedUnitCount: Int,
    bookmarkedCount: Int,
    notedCount: Int,
    smartConfig: SmartRecognitionConfig,
    onOpenCourseLibrary: () -> Unit,
    onOpenSavedNotes: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layerBackdrop = rememberLayerBackdrop()
    val monetPrimary = MaterialTheme.colorScheme.primary
    val monetPrimarySoft = MaterialTheme.colorScheme.primaryContainer
    val monetTertiary = MaterialTheme.colorScheme.tertiary
    val monetTertiarySoft = MaterialTheme.colorScheme.tertiaryContainer

    Box(modifier = modifier.fillMaxSize()) {
        HyperOsAmbientBackground(
            accentColor = monetPrimary,
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(layerBackdrop)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = 96.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "我的",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                FloatingCircleButton(
                    onClick = onOpenSettings,
                    contentDescription = "设置",
                    testTag = "mine_settings_button",
                    backdrop = layerBackdrop
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Stats Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MineStatCard(
                        icon = Icons.Rounded.CheckCircle,
                        value = completedUnitCount.toString(),
                        label = "已完成",
                        tint = SuccessGreen,
                        tintBg = SuccessGreenSoft,
                        modifier = Modifier.weight(1f)
                    )
                    MineStatCard(
                        icon = Icons.AutoMirrored.Rounded.LibraryBooks,
                        value = courseCount.toString(),
                        label = "课程数",
                        tint = monetPrimary,
                        tintBg = monetPrimarySoft,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MineStatCard(
                        icon = Icons.Rounded.Bookmarks,
                        value = bookmarkedCount.toString(),
                        label = "收藏",
                        tint = BookmarkGold,
                        tintBg = BookmarkGoldSoft,
                        modifier = Modifier.weight(1f)
                    )
                    MineStatCard(
                        icon = Icons.Rounded.EditNote,
                        value = notedCount.toString(),
                        label = "笔记",
                        tint = AccentTeal,
                        tintBg = AccentTealSoft,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                MineActionRow(
                    icon = Icons.AutoMirrored.Rounded.LibraryBooks,
                    title = "课程库",
                    badge = "$courseCount 套",
                    tint = monetPrimary,
                    tintBg = monetPrimarySoft,
                    backdrop = layerBackdrop,
                    onClick = onOpenCourseLibrary,
                    testTag = "mine_course_library_row"
                )
                MineActionRow(
                    icon = Icons.Rounded.Bookmarks,
                    title = "收藏与笔记",
                    badge = "${bookmarkedCount + notedCount}",
                    tint = BookmarkGold,
                    tintBg = BookmarkGoldSoft,
                    backdrop = layerBackdrop,
                    onClick = onOpenSavedNotes,
                    testTag = "mine_saved_notes_row"
                )
                MineActionRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "智能识别",
                    badge = if (smartConfig.activeModuleCount > 0) "${smartConfig.activeModuleCount}/3" else "未配置",
                    tint = monetTertiary,
                    tintBg = monetTertiarySoft,
                    backdrop = layerBackdrop,
                    onClick = onOpenSettings,
                    testTag = "mine_smart_recognition_row"
                )
                MineActionRow(
                    icon = Icons.Rounded.Settings,
                    title = "设置",
                    badge = null,
                    tint = InkSecondary,
                    tintBg = Color(0xFFECEFF5),
                    backdrop = layerBackdrop,
                    onClick = onOpenSettings,
                    testTag = "mine_open_settings_row"
                )
            }
        }
    }
}

@Composable
private fun MineStatCard(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    tintBg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(30.dp),
        color = CardWhite,
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tintBg)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = value,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = InkPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = InkSecondary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun MineActionRow(
    icon: ImageVector,
    title: String,
    badge: String?,
    tint: Color,
    tintBg: Color,
    backdrop: com.kyant.backdrop.Backdrop,
    onClick: () -> Unit,
    testTag: String
) {
    SolidLiquidSurface(
        backdrop = backdrop,
        shape = RoundedCornerShape(28.dp),
        surfaceColor = CardWhite,
        shadowElevation = 4.dp,
        onClick = onClick,
        testTag = testTag,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(tintBg)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (badge != null) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = InkTertiary
            )
        }
    }
}
