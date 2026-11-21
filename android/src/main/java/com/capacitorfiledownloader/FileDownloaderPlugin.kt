package com.capacitorfiledownloader

import android.content.ContentValues
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

@CapacitorPlugin(name = "CapacitorFileDownloader")
class FileDownloaderPlugin : Plugin() {
    @PluginMethod
    fun saveToDownloads(call: PluginCall) {
        val rawFilename = call.getString("filename")
        if (rawFilename.isNullOrBlank()) {
            call.reject("filename is required")
            return
        }
        val rawBase64 = call.getString("base64")
        if (rawBase64.isNullOrBlank()) {
            call.reject("base64 is required")
            return
        }

        val filename = sanitizeFilename(rawFilename)
        val mimeType = normalizeMimeType(call.getString("mimeType"))
        val subfolder = sanitizeSubfolder(call.getString("subfolder"))
        val normalizedBase64 = normalizeBase64(rawBase64)
        if (estimateDecodedBytes(normalizedBase64) > MAX_BYTES) {
            call.reject("File is too large to save (limit 100 MB)")
            return
        }

        val bytes = try {
            Base64.decode(normalizedBase64, Base64.DEFAULT)
        } catch (_: IllegalArgumentException) {
            call.reject("Invalid base64 payload")
            return
        }
        if (bytes.isEmpty()) {
            call.reject("Empty file payload")
            return
        }
        if (bytes.size > MAX_BYTES) {
            call.reject("File is too large to save (limit 100 MB)")
            return
        }

        try {
            val saved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveViaMediaStore(filename, mimeType, subfolder, bytes)
            } else {
                saveLegacy(filename, mimeType, subfolder, bytes)
            }
            call.resolve(saved)
        } catch (error: Exception) {
            call.reject("Could not save file to Downloads: ${error.message}")
        }
    }

    private fun saveViaMediaStore(
        filename: String,
        mimeType: String,
        subfolder: String?,
        bytes: ByteArray,
    ): JSObject {
        val relativeDir = if (subfolder == null) {
            Environment.DIRECTORY_DOWNLOADS
        } else {
            "${Environment.DIRECTORY_DOWNLOADS}/$subfolder"
        }
        val pending = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, filename)
            put(MediaStore.Downloads.MIME_TYPE, mimeType)
            put(MediaStore.Downloads.RELATIVE_PATH, relativeDir)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, pending)
            ?: throw IllegalStateException("MediaStore refused the insert")
        try {
            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                ?: throw IllegalStateException("Could not open the output stream")
        } catch (error: Exception) {
            context.contentResolver.delete(uri, null, null)
            throw error
        }
        val committed = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
        context.contentResolver.update(uri, committed, null, null)
        return result(uri.toString(), filename, "$relativeDir/$filename", mimeType, bytes.size)
    }

    @Suppress("DEPRECATION")
    private fun saveLegacy(
        filename: String,
        mimeType: String,
        subfolder: String?,
        bytes: ByteArray,
    ): JSObject {
        val root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val directory = if (subfolder == null) root else File(root, subfolder)
        if (!directory.exists() && !directory.mkdirs()) {
            throw IllegalStateException("Could not create the Downloads folder")
        }
        val file = File(directory, filename)
        FileOutputStream(file).use { it.write(bytes) }
        MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf(mimeType), null)
        val relativeDir = if (subfolder == null) {
            Environment.DIRECTORY_DOWNLOADS
        } else {
            "${Environment.DIRECTORY_DOWNLOADS}/$subfolder"
        }
        return result(Uri.fromFile(file).toString(), filename, "$relativeDir/$filename", mimeType, bytes.size)
    }

    private fun result(
        uri: String,
        filename: String,
        relativePath: String,
        mimeType: String,
        sizeBytes: Int,
    ): JSObject = JSObject()
        .put("uri", uri)
        .put("displayName", filename)
        .put("relativePath", relativePath)
        .put("mimeType", mimeType)
        .put("sizeBytes", sizeBytes)

    private fun sanitizeFilename(raw: String): String {
        val base = raw.trim()
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .replace(CONTROL_REGEX, "_")
            .trim()
            .trim('.', ' ')
        return (base.ifEmpty { "download" }).take(MAX_FILENAME_LENGTH)
    }

    private fun sanitizeSubfolder(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val cleaned = raw.trim().replace(SUBFOLDER_REGEX, "_").take(MAX_SUBFOLDER_LENGTH)
        return cleaned.ifEmpty { null }
    }

    private fun normalizeMimeType(raw: String?): String {
        val value = raw?.trim()?.lowercase(Locale.ROOT).orEmpty()
        return if (MIME_REGEX.matches(value)) value else DEFAULT_MIME
    }

    private fun normalizeBase64(raw: String): String {
        val marker = "base64,"
        val payload = raw.indexOf(marker).let { index ->
            if (index >= 0) raw.substring(index + marker.length) else raw
        }
        return payload.filter { !it.isWhitespace() }
    }

    private fun estimateDecodedBytes(value: String): Int {
        if (value.isEmpty()) return 0
        val padding = if (value.endsWith("==")) 2 else if (value.endsWith("=")) 1 else 0
        return (value.length * 3 / 4) - padding
    }

    private companion object {
        const val MAX_FILENAME_LENGTH = 180
        const val MAX_SUBFOLDER_LENGTH = 60
        const val MAX_BYTES = 100 * 1024 * 1024
        const val DEFAULT_MIME = "application/octet-stream"
        val CONTROL_REGEX = Regex("[\\u0000-\\u001f\\u007f]")
        val SUBFOLDER_REGEX = Regex("[^A-Za-z0-9_-]")
        val MIME_REGEX = Regex("^[a-z0-9!#&^_.+-]+/[a-z0-9!#&^_.+-]+$")
    }
}
