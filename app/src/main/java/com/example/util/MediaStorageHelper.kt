package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.UUID

data class ExportResult(
    val success: Boolean,
    val displayPath: String,
    val shareUri: Uri? = null,
    val mimeType: String = "application/pdf",
    val errorMessage: String? = null
)

object MediaStorageHelper {

    /**
     * Copies a user-picked photo URI (from zero-permission Android Photo Picker)
     * into app-private persistent storage so it stays accessible across restarts & PDF exports.
     */
    fun copyPickedPhotoToInternalStorage(context: Context, sourceUri: Uri, prefix: String): String? {
        return runCatching {
            val dir = File(context.filesDir, "photos").apply { mkdirs() }
            val destFile = File(dir, "${prefix}_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                val rawBytes = input.readBytes()
                val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
                if (decoded != null) {
                    val scaled = scaleBitmapDown(decoded, maxDimension = 1024)
                    FileOutputStream(destFile).use { out ->
                        scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
                    }
                    if (scaled !== decoded) scaled.recycle()
                    decoded.recycle()
                } else {
                    FileOutputStream(destFile).use { out -> out.write(rawBytes) }
                }
            } ?: return null
            destFile.absolutePath
        }.getOrNull()
    }

    /**
     * Persists a drawn digital signature bitmap as a crisp PNG in app-private storage.
     */
    fun saveSignatureBitmap(context: Context, bitmap: Bitmap): String? {
        return runCatching {
            val dir = File(context.filesDir, "signatures").apply { mkdirs() }
            val destFile = File(dir, "sig_${UUID.randomUUID()}.png")
            FileOutputStream(destFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            destFile.absolutePath
        }.getOrNull()
    }

    fun loadBitmapFromPath(path: String, maxDimension: Int = 800): Bitmap? {
        if (path.isBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, opts)
            var sampleSize = 1
            while (opts.outWidth / sampleSize > maxDimension || opts.outHeight / sampleSize > maxDimension) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeFile(path, decodeOpts)
        }.getOrNull()
    }

    /**
     * Saves bytes to the public Downloads folder via MediaStore (API 29+) or standard Downloads
     * directory (API 24-28), AND writes a FileProvider copy for instant Open/Share action.
     */
    fun saveToDownloads(
        context: Context,
        fileName: String,
        mimeType: String,
        writeBytes: (OutputStream) -> Unit
    ): ExportResult {
        return runCatching {
            // Also keep a FileProvider-accessible copy in cache for seamless View/Share
            val cacheFile = File(context.cacheDir, fileName)
            FileOutputStream(cacheFile).use { writeBytes(it) }
            val providerUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cacheFile
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/ByasakshetraSamaj")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                val uri = resolver.insert(collection, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { out ->
                        cacheFile.inputStream().use { it.copyTo(out) }
                    }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    ExportResult(
                        success = true,
                        displayPath = "Downloads/ByasakshetraSamaj/$fileName",
                        shareUri = uri,
                        mimeType = mimeType
                    )
                } else {
                    ExportResult(
                        success = true,
                        displayPath = "App Documents/$fileName",
                        shareUri = providerUri,
                        mimeType = mimeType
                    )
                }
            } else {
                val extDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                    ?: context.filesDir
                val targetDir = File(extDir, "ByasakshetraSamaj").apply { mkdirs() }
                val destFile = File(targetDir, fileName)
                cacheFile.copyTo(destFile, overwrite = true)
                ExportResult(
                    success = true,
                    displayPath = "Downloads/ByasakshetraSamaj/$fileName",
                    shareUri = providerUri,
                    mimeType = mimeType
                )
            }
        }.getOrElse { err ->
            ExportResult(
                success = false,
                displayPath = "",
                errorMessage = err.localizedMessage ?: "Export failed"
            )
        }
    }

    fun openExportedDocument(context: Context, uri: Uri, mimeType: String) {
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(Intent.createChooser(viewIntent, "Open / Share Document").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }.onFailure {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            runCatching {
                context.startActivity(Intent.createChooser(shareIntent, "Share Document").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            }
        }
    }

    private fun scaleBitmapDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDimension && h <= maxDimension) return bitmap
        val ratio = maxDimension.toFloat() / maxOf(w, h).toFloat()
        return Bitmap.createScaledBitmap(
            bitmap,
            (w * ratio).toInt().coerceAtLeast(1),
            (h * ratio).toInt().coerceAtLeast(1),
            true
        )
    }
}
