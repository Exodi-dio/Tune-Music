package me.misa198.airmedy.local

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

internal fun localAudioPermissionForSdk(sdkInt: Int): String = if (sdkInt >= Build.VERSION_CODES.TIRAMISU) {
    Manifest.permission.READ_MEDIA_AUDIO
} else {
    Manifest.permission.READ_EXTERNAL_STORAGE
}

internal fun hasLocalAudioAccess(context: Context): Boolean = ContextCompat.checkSelfPermission(
    context,
    localAudioPermissionForSdk(Build.VERSION.SDK_INT),
) == PackageManager.PERMISSION_GRANTED
