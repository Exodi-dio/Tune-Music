package me.misa198.airmedy.local

import android.Manifest
import org.junit.Assert.assertEquals
import org.junit.Test

class LocalAudioAccessTest {
    @Test
    fun `Android 12 requests read external storage`() {
        assertEquals(Manifest.permission.READ_EXTERNAL_STORAGE, localAudioPermissionForSdk(31))
        assertEquals(Manifest.permission.READ_EXTERNAL_STORAGE, localAudioPermissionForSdk(32))
    }

    @Test
    fun `Android 13 and later request audio-only access`() {
        assertEquals(Manifest.permission.READ_MEDIA_AUDIO, localAudioPermissionForSdk(33))
        assertEquals(Manifest.permission.READ_MEDIA_AUDIO, localAudioPermissionForSdk(37))
    }
}
