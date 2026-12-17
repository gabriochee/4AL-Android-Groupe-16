package com.esgi.a4alandroidgroupe16.data.local

import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import android.app.Application
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CardMediaStorageTest {
    private val application: Application = ApplicationProvider.getApplicationContext()
    private val storage = CardMediaStorage(application)

    @Test
    fun deleteIfAppOwnedRemovesFileFromCardMediaDirectory() {
        val directory = File(application.filesDir, "card-media").apply { mkdirs() }
        val file = File(directory, "test-${System.nanoTime()}.jpg").apply { writeText("image") }

        assertTrue(storage.deleteIfAppOwned(Uri.fromFile(file).toString()))
        assertFalse(file.exists())
    }

    @Test
    fun deleteIfAppOwnedLeavesFilesOutsideItsDirectoryUntouched() {
        val file = File(application.cacheDir, "not-card-media-${System.nanoTime()}.jpg")
            .apply { writeText("keep") }

        try {
            assertFalse(storage.deleteIfAppOwned(Uri.fromFile(file).toString()))
            assertTrue(file.exists())
        } finally {
            file.delete()
        }
    }
}
