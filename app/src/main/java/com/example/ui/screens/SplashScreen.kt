package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.InkPrimary

/**
 * Placeholder Gemini-inspired splash screen with a diagonal glass-wipe exit transition
 * that sweeps the overlay away like clearing misted glass to reveal the home screen.
 */
@Composable
fun SplashScreen(
    isWipingOut: Boolean = false,
    onWipeFinished: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val reveal = remember { Animatable(0f) }
    val wipeProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        reveal.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(isWipingOut) {
        if (isWipingOut) {
            wipeProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 660,
                    easing = CubicBezierEasing(0.32f, 0.0f, 0.22f, 1.0f)
                )
            )
            onWipeFinished()
        }
    }

    val scale = 0.90f + 0.10f * reveal.value
    val alpha = reveal.value
    val wipe = wipeProgress.value

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
            }
            .drawWithContent {
                drawContent()
                if (wipe > 0f) {
                    val w = size.width
                    val h = size.height
                    // Unit normal pointing top-left -> bottom-right (~22 deg diagonal glass wipe)
                    val nx = 0.927f
                    val ny = 0.375f
                    val maxProj = w * nx + h * ny
                    val feather = (w * 0.16f).coerceAtLeast(64f)
                    val edgeProj = -feather + (maxProj + feather * 2.15f) * wipe

                    val eraseStart = Offset((edgeProj - feather) * nx, (edgeProj - feather) * ny)
                    val eraseEnd = Offset(edgeProj * nx, edgeProj * ny)

                    // Erase cleared area behind the cloth/squeegee edge
                    drawRect(
                        brush = Brush.linearGradient(
                            0f to Color.Black,
                            1f to Color.Transparent,
                            start = eraseStart,
                            end = eraseEnd
                        ),
                        blendMode = BlendMode.DstOut
                    )

                    // Specular glass-wipe highlight streak along the moving boundary
                    val sheenHalf = (feather * 0.42f).coerceAtLeast(24f)
                    val sheenCenter = edgeProj - feather * 0.22f
                    val sheenStrength = ((1f - wipe) * 1.6f).coerceIn(0f, 0.72f)
                    if (sheenStrength > 0.01f) {
                        drawRect(
                            brush = Brush.linearGradient(
                                0.0f to Color.Transparent,
                                0.45f to Color.White.copy(alpha = sheenStrength),
                                0.65f to Color(0xFFEAF0FF).copy(alpha = sheenStrength * 0.65f),
                                1.0f to Color.Transparent,
                                start = Offset((sheenCenter - sheenHalf) * nx, (sheenCenter - sheenHalf) * ny),
                                end = Offset((sheenCenter + sheenHalf) * nx, (sheenCenter + sheenHalf) * ny)
                            )
                        )
                    }
                }
            }
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.background
                    ),
                    radius = 980f
                )
            )
            .testTag("splash_screen")
    ) {
        val primaryColor = MaterialTheme.colorScheme.primary
        val secondaryColor = MaterialTheme.colorScheme.secondary
        val tertiaryColor = MaterialTheme.colorScheme.tertiary
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(scale)
                .alpha(alpha)
        ) {
            Surface(
                shape = RoundedCornerShape(38.dp),
                color = CardWhite,
                shadowElevation = 14.dp,
                modifier = Modifier.size(112.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(54.dp)) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension / 2f
                        val inner = r * 0.24f
                        val starPath = Path().apply {
                            moveTo(cx, cy - r)
                            quadraticTo(cx + inner * 0.45f, cy - inner * 0.45f, cx + r, cy)
                            quadraticTo(cx + inner * 0.45f, cy + inner * 0.45f, cx, cy + r)
                            quadraticTo(cx - inner * 0.45f, cy + inner * 0.45f, cx - r, cy)
                            quadraticTo(cx - inner * 0.45f, cy - inner * 0.45f, cx, cy - r)
                            close()
                        }
                        drawPath(
                            path = starPath,
                            brush = Brush.linearGradient(
                                colors = listOf(primaryColor, tertiaryColor, secondaryColor),
                                start = Offset(0f, 0f),
                                end = Offset(size.width, size.height)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "百练",
                fontFamily = EditorialSerifFamily,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
                letterSpacing = 2.sp
            )
        }
    }
}
