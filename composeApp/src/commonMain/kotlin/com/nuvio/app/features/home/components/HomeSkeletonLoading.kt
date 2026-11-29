package com.nuvio.app.features.home.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import com.nuvio.app.features.home.HomeHeroStyle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.landscapePosterHeightForWidth
import com.nuvio.app.core.ui.landscapePosterWidth
import com.nuvio.app.core.ui.rememberPosterCardStyleUiState
import com.nuvio.app.core.ui.rememberScreenActiveInfiniteFloat

/** Reference --placeholder grey the card keeps before artwork arrives. */
private val SkeletonPlaceholderBase = Color(0xFF1B1B1B)
private val SkeletonSheenSoft = Color(0xFF262626)
private val SkeletonSheenPeak = Color(0xFF2E2E2E)

@Composable
private fun rememberHomeSkeletonBrush(): Brush {
    val translateAnim by rememberScreenActiveInfiniteFloat(
        initialValue = 0f,
        targetValue = 2400f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
    )
    // Wide band with eased edges so the sheen glides instead of strobing.
    return Brush.linearGradient(
        colorStops = arrayOf(
            0.00f to SkeletonPlaceholderBase,
            0.32f to SkeletonPlaceholderBase,
            0.44f to SkeletonSheenSoft,
            0.50f to SkeletonSheenPeak,
            0.56f to SkeletonSheenSoft,
            0.68f to SkeletonPlaceholderBase,
            1.00f to SkeletonPlaceholderBase,
        ),
        start = Offset(translateAnim - 800f, 0f),
        end = Offset(translateAnim, 0f),
    )
}

@Composable
internal fun HomeSkeletonHero(
    modifier: Modifier = Modifier,
    viewportHeight: Dp? = null,
    mobileBelowSectionHeightHint: Dp? = null,
    heroStyle: HomeHeroStyle = HomeHeroStyle.FULL_BLEED,
) {
    val brush = rememberHomeSkeletonBrush()
    val isCardStyle = heroStyle == HomeHeroStyle.CARD

    Column(modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isCardStyle) {
                        Modifier.padding(
                            top = HERO_CARD_TOP_PADDING,
                            start = HERO_CARD_HORIZONTAL_PADDING,
                            end = HERO_CARD_HORIZONTAL_PADDING,
                        )
                    } else {
                        Modifier
                    },
                )
                .clip(
                    if (isCardStyle) {
                        RoundedCornerShape(HERO_CARD_CORNER_RADIUS)
                    } else {
                        RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    },
                ),
        ) {
            val layout = homeHeroLayout(
                maxWidthDp = maxWidth.value,
                viewportHeightDp = viewportHeight?.value,
                mobileBelowSectionHeightHintDp = mobileBelowSectionHeightHint?.value,
            )
            val containerWidth = maxWidth
            val heroHeight = if (isCardStyle) {
                cardHeroHeight(
                    maxWidth = maxWidth,
                    viewportHeight = viewportHeight,
                    isTablet = layout.isTablet,
                )
            } else {
                layout.heroHeight
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heroHeight)
                    .background(brush),
            ) {
                if (!isCardStyle) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.02f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.12f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.34f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                                    ),
                                ),
                            ),
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(layout.bottomFadeHeight)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.background.copy(alpha = 0f),
                                        MaterialTheme.colorScheme.background,
                                    ),
                                ),
                            ),
                    )
                }

                // Card style: the whole card IS the placeholder (reference background:
                // var(--placeholder)); inset shimmer blocks would read as a nested card.
                if (!isCardStyle) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (isCardStyle) 16.dp else layout.contentHorizontalPadding,
                            vertical = if (isCardStyle) 16.dp else layout.contentVerticalPadding,
                        ),
                    horizontalAlignment = if (layout.isTablet) Alignment.Start else Alignment.CenterHorizontally,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(layout.contentWidthFraction)
                            .widthIn(max = layout.contentMaxWidth),
                        horizontalAlignment = if (layout.isTablet) Alignment.Start else Alignment.CenterHorizontally,
                    ) {
                        val logoScale = if (isCardStyle) 0.9f else 1f
                        val logoWidth = containerWidth
                            .times(layout.contentWidthFraction * layout.logoWidthFraction * logoScale)
                            .coerceAtMost(layout.contentMaxWidth * layout.logoWidthFraction * logoScale)

                        SkeletonBlock(
                            brush = brush,
                            width = logoWidth,
                            height = logoWidth / 2.6f,
                            cornerRadius = 12.dp,
                        )
                        Spacer(modifier = Modifier.height(if (isCardStyle) 8.dp else 12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(if (isCardStyle) 6.dp else 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SkeletonBlock(brush = brush, width = 52.dp, height = 14.dp, cornerRadius = 999.dp)
                            SkeletonDot(brush = brush)
                            SkeletonBlock(brush = brush, width = 72.dp, height = 14.dp, cornerRadius = 999.dp)
                            SkeletonDot(brush = brush)
                            SkeletonBlock(brush = brush, width = 40.dp, height = 14.dp, cornerRadius = 999.dp)
                        }
                        if (isCardStyle) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(brush),
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(brush),
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(12.dp))
                            SkeletonBlock(
                                brush = brush,
                                width = logoWidth * 1.45f,
                                height = 12.dp,
                                cornerRadius = 999.dp,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SkeletonBlock(
                                brush = brush,
                                width = logoWidth * 1.1f,
                                height = 12.dp,
                                cornerRadius = 999.dp,
                            )
                        }
                    }
                    if (!isCardStyle) {
                        Spacer(modifier = Modifier.height(if (layout.isTablet) 16.dp else 18.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SkeletonBlock(brush = brush, width = 32.dp, height = 8.dp, cornerRadius = 999.dp)
                            SkeletonBlock(brush = brush, width = 8.dp, height = 8.dp, cornerRadius = 999.dp)
                            SkeletonBlock(brush = brush, width = 8.dp, height = 8.dp, cornerRadius = 999.dp)
                            SkeletonBlock(brush = brush, width = 8.dp, height = 8.dp, cornerRadius = 999.dp)
                        }
                    }
                }
                }
            }
        }
    }
}

@Composable
fun HomeSkeletonRow(
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 0.dp,
) {
    val brush = rememberHomeSkeletonBrush()
    val posterCardStyle = rememberPosterCardStyleUiState()
    val skeletonWidth = if (posterCardStyle.catalogLandscapeModeEnabled) {
        landscapePosterWidth(posterCardStyle.widthDp)
    } else {
        posterCardStyle.widthDp.dp
    }
    val skeletonHeight = if (posterCardStyle.catalogLandscapeModeEnabled) {
        landscapePosterHeightForWidth(skeletonWidth)
    } else {
        posterCardStyle.heightDp.dp
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .width(140.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(brush),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            repeat(4) {
                Box(
                    modifier = Modifier
                        .width(skeletonWidth)
                        .height(skeletonHeight)
                        .clip(RoundedCornerShape(posterCardStyle.cornerRadiusDp.dp))
                        .background(brush),
                )
            }
        }
    }
}

@Composable
private fun SkeletonBlock(
    brush: Brush,
    width: Dp,
    height: Dp,
    cornerRadius: Dp,
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(brush),
    )
}

@Composable
private fun SkeletonDot(brush: Brush) {
    Box(
        modifier = Modifier
            .size(4.dp)
            .clip(CircleShape)
            .background(brush),
    )
}
