package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.UiSansFamily

/**
 * Vertical bookmark tab docked to the top-right edge of each lesson card,
 * recreating the stacked "U / 4" and "U / 5" ribbon motif from the user's mockup.
 */
@Composable
fun BookmarkRibbon(
    topText: String,
    bottomText: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    width: Dp = 54.dp,
    height: Dp = 104.dp
) {
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(
                RoundedCornerShape(
                    topStart = 0.dp,
                    topEnd = 18.dp,
                    bottomEnd = 0.dp,
                    bottomStart = 20.dp
                )
            )
            .background(accentColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(top = 6.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy((-6).dp)
        ) {
            Text(
                text = topText.uppercase(),
                fontFamily = UiSansFamily,
                fontWeight = FontWeight.Light,
                fontSize = 30.sp,
                lineHeight = 32.sp,
                color = Color.White.copy(alpha = 0.96f),
                textAlign = TextAlign.Center
            )
            Text(
                text = bottomText,
                fontFamily = UiSansFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 30.sp,
                lineHeight = 32.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}
