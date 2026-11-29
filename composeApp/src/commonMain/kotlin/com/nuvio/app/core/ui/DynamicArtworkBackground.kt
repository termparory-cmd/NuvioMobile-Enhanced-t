package com.nuvio.app.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.nuvio.app.features.settings.ThemeSettingsRepository

val LocalDynamicArtworkBackgroundActive = staticCompositionLocalOf { false }

val LocalDynamicArtworkBackgroundColor = staticCompositionLocalOf<State<Color>?> { null }

/** The animated tint color that sits at the top of the gradient (also drives the top-bar scrim). */
val LocalDynamicArtworkTopColor = staticCompositionLocalOf<State<Color>?> { null }

private const val DOMINANT_BLEND_FRACTION = 0.42f

private const val COLOR_TRANSITION_MS = 600

// Gradient backdrop structure (reference logic: color-mix(in srgb, var(--tint) 85%,
// #0d0d0d) 0%, same 33%, #0d0d0d 110%) mapped onto the app's dynamic tint + base
// color variables. The muted 85/15 start keeps the top bar legible, the flat first
// third holds the tint steady, and the base color sits beyond the screen bottom
// (110%) so no flat band ever shows. Base color follows the active theme
// (#0D0D0D by default, pure black with AMOLED Black enabled).
private const val BACKDROP_TINT_MIX_FRACTION = 0.30f
private const val BACKDROP_FLAT_END_FRACTION = 0.33f
private const val BACKDROP_BASE_STOP = 1.10f

@Composable
fun rememberDynamicArtworkBackgroundEnabled(): Boolean {
    val enabled by ThemeSettingsRepository.dynamicArtworkBackgroundEnabled.collectAsState()
    return enabled
}

@Composable
fun DynamicArtworkBackground(
    artworkUrl: String?,
    modifier: Modifier = Modifier,
    // Card hero style only: darkens the plain (non-gradient) wash a touch so the
    // inset card stands out. Ignored when the gradient mode is on.
    washDarkenFraction: Float = 0f,
    content: @Composable () -> Unit,
) {
    val active = rememberDynamicArtworkBackgroundEnabled()
    if (!active) {
        CompositionLocalProvider(LocalDynamicArtworkBackgroundActive provides false) {
            content()
        }
        return
    }

    val colorScheme = MaterialTheme.colorScheme
    val baseColor = colorScheme.background
    val gradientEnabled by ThemeSettingsRepository.gradientBackgroundEnabled.collectAsState()
    val tint = rememberArtworkTint(artworkUrl)
    var lastTint by remember { mutableStateOf<Color?>(null) }
    val currentTint: Color? = when (tint) {
        ArtworkTint.Pending -> lastTint
        ArtworkTint.None -> null
        is ArtworkTint.Tinted -> tint.value
    }
    if (tint != ArtworkTint.Pending) lastTint = currentTint
    val targetColor = currentTint
        ?.let { baseColor.blendTowards(it, DOMINANT_BLEND_FRACTION) }
        ?: baseColor

    val washColor = animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = COLOR_TRANSITION_MS, easing = LinearOutSlowInEasing),
        label = "dynamic_artwork_wash_color",
    )
    val topColor = animateColorAsState(
        targetValue = (currentTint ?: baseColor).blendTowards(baseColor, BACKDROP_TINT_MIX_FRACTION),
        animationSpec = tween(durationMillis = COLOR_TRANSITION_MS, easing = LinearOutSlowInEasing),
        label = "dynamic_artwork_top_color",
    )

    Box(modifier = modifier.fillMaxSize().drawBehind {
        if (gradientEnabled) {
            // Muted tint held flat through the first third, then fading toward the
            // base color which it only reaches past the screen bottom (110%).
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to topColor.value,
                        BACKDROP_FLAT_END_FRACTION / BACKDROP_BASE_STOP to topColor.value,
                        1f to baseColor,
                    ),
                    startY = 0f,
                    endY = size.height * BACKDROP_BASE_STOP,
                ),
                size = Size(size.width, size.height * BACKDROP_BASE_STOP),
            )
        } else {
            drawRect(washColor.value.blendTowards(Color.Black, washDarkenFraction))
        }
    }) {
        CompositionLocalProvider(
            LocalDynamicArtworkBackgroundActive provides true,
            LocalDynamicArtworkBackgroundColor provides washColor,
            LocalDynamicArtworkTopColor provides topColor,
        ) {
            content()
        }
    }
}

internal fun Color.blendTowards(target: Color, fraction: Float): Color {
    val clamped = fraction.coerceIn(0f, 1f)
    return Color(
        red = red + (target.red - red) * clamped,
        green = green + (target.green - green) * clamped,
        blue = blue + (target.blue - blue) * clamped,
        alpha = alpha + (target.alpha - alpha) * clamped,
    )
}
