package me.misa198.airmedy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.blurEffect
import dev.chrisbanes.haze.hazeEffect
import me.misa198.airmedy.bitchord.components.optimizedHazeEffect
import me.misa198.airmedy.ui.theme.AirmedyColors
import dev.chrisbanes.haze.blur.HazeBlurStyle

/** Original Haze material. Kept non-composable for shared layout code and host tests. */
fun Modifier.liquidGlassBackground(
    hazeState: HazeState?,
    colors: AirmedyColors,
    hazeBlurRadius: Dp = 16.dp,
    glassTint: Color? = null,
    progressive: Boolean = false,
): Modifier = if (hazeState == null) {
    background(glassTint ?: colors.glassOpaque)
} else if (progressive) {
    optimizedHazeEffect(
        state = hazeState,
        style = HazeBlurStyle(
            backgroundColor = glassTint ?: colors.glass,
            colorEffects = listOf(HazeColorEffect.tint(glassTint ?: colors.glass)),
            blurRadius = hazeBlurRadius,
            noiseFactor = 0f,
        ),
    ) {
        inputScale = HazeInputScale.Fixed(0.33f)
        mask = Brush.verticalGradient(0f to Color.Black, 1f to Color.Transparent)
    }.background(glassTint ?: colors.glass)
} else {
    hazeEffect(hazeState) {
        inputScale = HazeInputScale.None
        blurEffect {
            blurRadius = hazeBlurRadius
            colorEffects = listOf(HazeColorEffect.tint(glassTint ?: colors.glass))
        }
    }.background(glassTint ?: colors.glass)
}

/** Shared Haze material for shaped chrome; shape is retained by the caller's clip. */
@Composable
fun Modifier.resolvedGlassBackground(
    hazeState: HazeState?,
    colors: AirmedyColors,
    shape: CornerBasedShape,
    hazeBlurRadius: Dp = 16.dp,
    glassTint: Color? = null,
    progressive: Boolean = false,
): Modifier = liquidGlassBackground(
    hazeState = hazeState,
    colors = colors,
    hazeBlurRadius = hazeBlurRadius,
    glassTint = glassTint,
    progressive = progressive,
)

internal val RectangularGlassShape = RoundedCornerShape(0.dp)
