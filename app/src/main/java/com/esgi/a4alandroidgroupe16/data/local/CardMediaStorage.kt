package com.esgi.a4alandroidgroupe16.data.local

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.util.UUID

internal class CardMediaStorage(context: Context) {
    private val context = context.applicationContext
    private val directory = File(this.context.filesDir, DIRECTORY_NAME)

    fun copyIntoAppStorage(source: Uri): Uri {
        require(source.scheme == "content") { "Only content URIs can be imported" }
        if (!directory.exists() && !directory.mkdirs()) {
            throw IOException("Could not create card media directory")
        }

        val extension = context.contentResolver.getType(source)
            ?.let(MimeTypeMap.getSingleton()::getExtensionFromMimeType)
            ?.takeIf(String::isNotBlank)
            ?.let { ".$it" }
            .orEmpty()
        val destination = File(directory, "${UUID.randomUUID()}$extension")

        try {
            val input = context.contentResolver.openInputStream(source)
                ?: throw FileNotFoundException("Could not open selected media")
            input.use { sourceStream ->
                destination.outputStream().use(sourceStream::copyTo)
            }
        } catch (exception: Exception) {
            destination.delete()
            throw exception
        }

        return Uri.fromFile(destination)
    }

    @Throws(IOException::class)
    fun deleteIfAppOwned(uriString: String): Boolean {
        val uri = Uri.parse(uriString)
        if (uri.scheme != "file") return false

        val file = File(uri.path ?: return false).canonicalFile
        val ownedDirectory = directory.canonicalFile
        if (file.parentFile != ownedDirectory) return false
        if (!file.exists()) return true
        if (!file.delete()) throw IOException("Could not delete app-owned media file")
        return true
    }

    private companion object {
        const val DIRECTORY_NAME = "card-media"
    }
}
