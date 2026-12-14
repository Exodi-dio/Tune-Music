package me.misa198.airmedy.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.misa198.airmedy.R
import me.misa198.airmedy.local.LocalImageCrop
import me.misa198.airmedy.ui.theme.LocalAirmedyColors

@Composable
internal fun LocalImageCropDialog(
    uri: Uri,
    aspectRatio: Float,
    title: String,
    onDismiss: () -> Unit,
    onConfirm: (LocalImageCrop) -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalAirmedyColors.current
    var bitmap by remember(uri) { mutableStateOf<ImageBitmap?>(null) }
    var zoom by remember(uri) { mutableFloatStateOf(1f) }
    var offsetX by remember(uri) { mutableFloatStateOf(0f) }
    var offsetY by remember(uri) { mutableFloatStateOf(0f) }

    LaunchedEffect(uri) {
        bitmap = withContext(Dispatchers.IO) { decodeImagePreview(context, uri) }
    }

    AirmedyDialog(
        title = title,
        description = stringResource(R.string.profile_crop_description),
        dismissLabel = stringResource(R.string.cancel),
        onDismiss = onDismiss,
        confirmLabel = stringResource(R.string.profile_crop_apply),
        onConfirm = { onConfirm(LocalImageCrop(zoom, offsetX, offsetY)) },
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio)
                .clip(RoundedCornerShape(if (aspectRatio == 1f) 28.dp else 20.dp))
                .background(colors.buttonSecondary),
        ) {
            val frameWidth = constraints.maxWidth.toFloat()
            val frameHeight = constraints.maxHeight.toFloat()
            val source = bitmap
            if (source != null && frameWidth > 0f && frameHeight > 0f) {
                val sourceAspect = source.width.toFloat() / source.height.toFloat()
                val displayedWidth = max(frameWidth, frameHeight * sourceAspect)
                val displayedHeight = max(frameHeight, frameWidth / sourceAspect)
                val maxX = (displayedWidth * zoom - frameWidth).coerceAtLeast(0f) / 2f
                val maxY = (displayedHeight * zoom - frameHeight).coerceAtLeast(0f) / 2f
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(zoom, maxX, maxY) {
                            detectTransformGestures { _, pan, gestureZoom, _ ->
                                zoom = (zoom * gestureZoom).coerceIn(1f, 4f)
                                if (maxX > 0f) offsetX = (offsetX + pan.x / maxX).coerceIn(-1f, 1f)
                                if (maxY > 0f) offsetY = (offsetY + pan.y / maxY).coerceIn(-1f, 1f)
                            }
                        },
                ) {
                    Image(
                        bitmap = source,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = zoom
                                scaleY = zoom
                                translationX = offsetX * maxX
                                translationY = offsetY * maxY
                            },
                    )
                }
            }
        }
        Text(
            text = stringResource(R.string.profile_crop_zoom),
            style = MaterialTheme.typography.labelLarge,
            color = colors.textMain,
        )
        Slider(
            value = zoom,
            onValueChange = { zoom = it },
            valueRange = 1f..4f,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private const val PreviewMaxWidth = 1200

private fun decodeImagePreview(context: Context, uri: Uri): ImageBitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sampleSize = 1
    while (bounds.outWidth / (sampleSize * 2) >= PreviewMaxWidth &&
        bounds.outHeight / (sampleSize * 2) >= PreviewMaxWidth
    ) {
        sampleSize *= 2
    }
    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        ?.asImageBitmap()
}.getOrNull()
