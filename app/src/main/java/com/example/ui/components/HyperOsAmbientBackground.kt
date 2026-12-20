package com.example.ui.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import kotlin.math.cos
import kotlin.math.sin

/**
 * Muted ambient mesh background inspired by `leset0ng/hyperos-bg` (OS3 4-point drifting smoothstep
 * field + Perlin noise modulation). Uses restrained, low-luminance retro tones derived from the
 * active collection card so the background shifts gracefully without overpowering foreground cards.
 */
@Composable
fun HyperOsAmbientBackground(
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    // Shift slowly and calmly when swiping between collection cards
    val animatedAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = tween(durationMillis = 720),
        label = "ambient_accent"
    )

    val themeSurface = androidx.compose.material3.MaterialTheme.colorScheme.background
    val themeContainer = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
    val basePaper = remember(themeSurface) { lerp(Color(0xFFDDE1E4), themeSurface, 0.55f) }
    val warmStone = remember(themeContainer) { lerp(Color(0xFFE6E3DC), themeContainer, 0.40f) }
    val coolSlate = Color(0xFFC8CFD6)
    val deepShadow = Color(0xFF9AA6B2)

    val color0 = remember(animatedAccent, warmStone) { lerp(warmStone, animatedAccent, 0.16f) }
    val color1 = remember(animatedAccent, basePaper) { lerp(basePaper, animatedAccent, 0.28f) }
    val color2 = remember(animatedAccent) { lerp(coolSlate, animatedAccent, 0.22f) }
    val color3 = remember(animatedAccent) { lerp(deepShadow, animatedAccent, 0.30f) }

    val infiniteTransition = rememberInfiniteTransition(label = "hyperos_ambient_time")
    val animTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.2831855f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase"
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val shader = remember { RuntimeShader(HYPER_OS_AMBIENT_AGSL) }
        val brush = remember(shader) { ShaderBrush(shader) }

        Box(modifier = modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (size.width <= 0f || size.height <= 0f) return@Canvas
                shader.setFloatUniform("uResolution", size.width, size.height)
                shader.setFloatUniform("uAnimTime", animTime)
                shader.setColorUniform("uColor0", color0.toArgb())
                shader.setColorUniform("uColor1", color1.toArgb())
                shader.setColorUniform("uColor2", color2.toArgb())
                shader.setColorUniform("uColor3", color3.toArgb())
                drawRect(brush = brush)
            }
        }
    } else {
        // Soft multi-point Canvas fallback for Android 12 and below
        Box(modifier = modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRect(color = color2)

                val p0 = Offset(
                    x = w * (0.20f + 0.08f * sin(animTime)),
                    y = h * (0.18f + 0.06f * cos(animTime))
                )
                val p1 = Offset(
                    x = w * (0.82f + 0.07f * cos(animTime * 0.8f)),
                    y = h * (0.28f + 0.08f * sin(animTime * 0.8f))
                )
                val p2 = Offset(
                    x = w * (0.26f + 0.09f * cos(animTime * 0.9f)),
                    y = h * (0.76f + 0.06f * sin(animTime * 0.9f))
                )
                val p3 = Offset(
                    x = w * (0.78f + 0.08f * sin(animTime * 0.7f)),
                    y = h * (0.82f + 0.07f * cos(animTime * 0.7f))
                )

                val maxDim = maxOf(w, h)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(color0.copy(alpha = 0.92f), Color.Transparent),
                        center = p0,
                        radius = maxDim * 0.82f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(color1.copy(alpha = 0.84f), Color.Transparent),
                        center = p1,
                        radius = maxDim * 0.76f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(color3.copy(alpha = 0.56f), Color.Transparent),
                        center = p2,
                        radius = maxDim * 0.78f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(color0.copy(alpha = 0.72f), Color.Transparent),
                        center = p3,
                        radius = maxDim * 0.72f
                    )
                )
            }
        }
    }
}

private const val HYPER_OS_AMBIENT_AGSL = """
uniform float2 uResolution;
uniform float uAnimTime;
layout(color) uniform half4 uColor0;
layout(color) uniform half4 uColor1;
layout(color) uniform half4 uColor2;
layout(color) uniform half4 uColor3;

float hash(float2 p) {
    float3 p3 = fract(float3(p.xyx) * 0.13);
    p3 += dot(p3, p3.yzx + 3.333);
    return fract((p3.x + p3.y) * p3.z);
}

float perlin(float2 x) {
    float2 i = floor(x);
    float2 f = fract(x);
    float a = hash(i);
    float b = hash(i + float2(1.0, 0.0));
    float c = hash(i + float2(0.0, 1.0));
    float d = hash(i + float2(1.0, 1.0));
    float2 u = f * f * (3.0 - 2.0 * f);
    return mix(a, b, u.x) + (c - a) * u.y * (1.0 - u.x) + (d - b) * u.x * u.y;
}

float gradientNoise(float2 uv) {
    return fract(52.9829189 * fract(dot(uv, float2(0.06711056, 0.00583715))));
}

half4 main(float2 fragCoord) {
    float2 uv = fragCoord / max(uResolution, float2(1.0, 1.0));
    float driftX = sin(uAnimTime) * 0.085;
    float driftY = cos(uAnimTime) * 0.075;

    float2 p0 = float2(0.18 + driftX, 0.16 + driftY * 0.8);
    float2 p1 = float2(0.84 - driftY * 0.9, 0.24 + driftX * 0.9);
    float2 p2 = float2(0.22 - driftY * 0.7, 0.78 - driftX * 0.8);
    float2 p3 = float2(0.80 + driftX * 0.7, 0.84 - driftY * 0.9);

    float4 col = float4(uColor2.rgb, 1.0);
    float d0 = distance(uv, p0);
    float d1 = distance(uv, p1);
    float d2 = distance(uv, p2);
    float d3 = distance(uv, p3);

    col.rgb = mix(col.rgb, uColor0.rgb, smoothstep(0.95, 0.0, d0));
    col.rgb = mix(col.rgb, uColor1.rgb, smoothstep(0.90, 0.0, d1));
    col.rgb = mix(col.rgb, uColor3.rgb, smoothstep(0.86, 0.0, d2) * 0.72);
    col.rgb = mix(col.rgb, uColor0.rgb, smoothstep(0.82, 0.0, d3) * 0.58);

    // Subtle organic grain & restrained retro tone attenuation
    float n = perlin(uv * 3.0 + float2(-uAnimTime * 0.25, -uAnimTime * 0.25));
    float subtleLight = smoothstep(0.0, 1.0, n) * 0.028;
    col.rgb += subtleLight;

    // Gentle vignette so center white card stands out cleanly without bright glare
    float vignette = smoothstep(0.32, 1.08, distance(uv, float2(0.5, 0.48)));
    col.rgb *= (1.0 - vignette * 0.085);

    // Anti-banding dither
    col.rgb += (1.0 / 255.0) * gradientNoise(fragCoord) - (0.5 / 255.0);
    return half4(clamp(col.rgb, 0.0, 1.0), 1.0);
}
"""
