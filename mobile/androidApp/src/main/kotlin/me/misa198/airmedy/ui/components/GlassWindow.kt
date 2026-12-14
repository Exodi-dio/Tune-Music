package me.misa198.airmedy.ui.components

import android.os.Build
import android.view.WindowManager
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import dev.chrisbanes.haze.HazeState
import me.misa198.airmedy.ui.theme.AirmedyColors

val GlassWindowCorner = 28.dp
val GlassWindowBorderWidth = 0.5.dp

/** Shared material for floating menus and window surfaces, not persistent page chrome. */
@Composable
fun Modifier.glassWindowBackground(
    hazeState: HazeState?,
    colors: AirmedyColors,
    shape: CornerBasedShape,
    allowRefraction: Boolean = true,
): Modifier {
    return clip(shape)
        .liquidGlassBackground(
            hazeState = hazeState,
            colors = colors,
            hazeBlurRadius = 24.dp,
        )
        .border(GlassWindowBorderWidth, colors.borderGlass, shape)
}

@Composable
fun GlassDialogWindowEffect(dimAmount: Float = 0.18f, enabled: Boolean = true) {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window ?: return
    DisposableEffect(window, enabled) {
        window.setDimAmount(dimAmount)
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            window.attributes = window.attributes.apply { blurBehindRadius = 48 }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            window.attributes = window.attributes.apply { blurBehindRadius = 0 }
        }
        onDispose {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                window.attributes = window.attributes.apply { blurBehindRadius = 0 }
            }
        }
    }
}
