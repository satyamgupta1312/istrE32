package com.istre3.app.service

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages local photo storage. Photos are saved to app internal storage.
 * No S3 upload — photos stay on device.
 */
@Singleton
class PhotoManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val photosDir: File
        get() = File(context.filesDir, "photos").also { it.mkdirs() }

    /** Save bytes to local file, returns absolute path */
    fun save(orderId: String, type: String, bytes: ByteArray): String {
        val fileName = "${orderId}_${type}_${System.currentTimeMillis()}.jpg"
        val file = File(photosDir, fileName)
        file.writeBytes(bytes)
        return file.absolutePath
    }

    /** Get all photos for an order */
    fun getPhotos(orderId: String): List<File> =
        photosDir.listFiles()?.filter { it.name.startsWith(orderId) }?.toList() ?: emptyList()

    /** Delete photos for an order */
    fun deletePhotos(orderId: String) {
        getPhotos(orderId).forEach { it.delete() }
    }

    /** Clean up photos older than 30 days */
    fun cleanup() {
        val cutoff = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
        photosDir.listFiles()?.forEach { file ->
            if (file.lastModified() < cutoff) file.delete()
        }
    }
}
