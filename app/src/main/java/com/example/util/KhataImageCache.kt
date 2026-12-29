package com.example.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.util.Base64
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * In-memory LRU cache and background IO decoder/downsampler for Khata photos
 * (both local files and Base64 strings). Prevents any bitmap decoding or disk I/O
 * on the main UI thread during scrolling or recomposition.
 */
object KhataImageCache {
    const val THUMBNAIL_MAX_PX = 400
    const val FULL_IMAGE_MAX_PX = 1400

    private val maxCacheBytes: Int = run {
        val heapBytes = Runtime.getRuntime().maxMemory()
        // 1/8th of available JVM heap, bounded safely between 8 MB and 32 MB
        (heapBytes / 8L).coerceIn(8L * 1024L * 1024L, 32L * 1024L * 1024L).toInt()
    }

    private val cache = object : LruCache<String, ImageBitmap>(maxCacheBytes) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            // RGB_565 uses 2 bytes/px; ARGB_8888 uses 4 bytes/px. Use actual config-safe estimate.
            return (value.width.toLong() * value.height.toLong() * 4L)
                .coerceAtMost(Int.MAX_VALUE.toLong())
                .toInt()
                .coerceAtLeast(1)
        }
    }

    fun cacheKey(syncId: String, maxSizePx: Int, updatedAt: Long): String =
        "${syncId}_${maxSizePx}_${updatedAt}"

    fun avatarCacheKey(deviceId: String, updatedAt: Long): String =
        "avatar_${deviceId}_${updatedAt}"

    fun get(key: String): ImageBitmap? = synchronized(cache) { cache.get(key) }

    fun put(key: String, bitmap: ImageBitmap) {
        synchronized(cache) { cache.put(key, bitmap) }
    }

    fun evictBySyncId(syncId: String) {
        val prefix = "${syncId}_"
        synchronized(cache) {
            val snapshotKeys = cache.snapshot().keys
            for (k in snapshotKeys) {
                if (k.startsWith(prefix)) {
                    cache.remove(k)
                }
            }
        }
    }

    fun evictAvatar(deviceId: String) {
        val prefix = "avatar_${deviceId}_"
        synchronized(cache) {
            val snapshotKeys = cache.snapshot().keys
            for (k in snapshotKeys) {
                if (k.startsWith(prefix)) {
                    cache.remove(k)
                }
            }
        }
    }

    fun clear() {
        synchronized(cache) { cache.evictAll() }
    }

    suspend fun loadFromFile(
        cacheKey: String,
        localPath: String,
        maxSizePx: Int,
        useRgb565: Boolean = maxSizePx <= THUMBNAIL_MAX_PX,
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        get(cacheKey)?.let { return@withContext it }
        if (localPath.isBlank()) return@withContext null

        val file = File(localPath)
        if (!file.exists() || !file.isFile || file.length() <= 0L) return@withContext null

        val decoded = decodeDownsampledFile(file, maxSizePx, useRgb565) ?: return@withContext null
        val imageBitmap = decoded.asImageBitmap()
        put(cacheKey, imageBitmap)
        imageBitmap
    }

    suspend fun loadFromBase64(
        cacheKey: String,
        base64: String,
        maxSizePx: Int = THUMBNAIL_MAX_PX,
        useRgb565: Boolean = true,
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        get(cacheKey)?.let { return@withContext it }
        if (base64.isBlank()) return@withContext null

        val decoded = try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            decodeDownsampledBytes(bytes, maxSizePx, useRgb565)
        } catch (_: Exception) {
            null
        } ?: return@withContext null

        val imageBitmap = decoded.asImageBitmap()
        put(cacheKey, imageBitmap)
        imageBitmap
    }

    suspend fun loadFromUrl(
        cacheKey: String,
        url: String,
        maxSizePx: Int = THUMBNAIL_MAX_PX,
        useRgb565: Boolean = maxSizePx <= THUMBNAIL_MAX_PX,
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        get(cacheKey)?.let { return@withContext it }
        if (url.isBlank()) return@withContext null

        val bytes = try {
            val connection = (java.net.URL(url).openConnection() as? java.net.HttpURLConnection)
                ?: return@withContext null
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.instanceFollowRedirects = true
            try {
                if (connection.responseCode !in 200..299) return@withContext null
                val maxBytes = 12 * 1024 * 1024
                val buffer = ByteArray(8192)
                val out = java.io.ByteArrayOutputStream()
                var total = 0
                connection.inputStream.use { input ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        total += read
                        if (total > maxBytes) return@withContext null
                        out.write(buffer, 0, read)
                    }
                }
                out.toByteArray()
            } finally {
                connection.disconnect()
            }
        } catch (_: Exception) {
            null
        } ?: return@withContext null

        val decoded = decodeDownsampledBytes(bytes, maxSizePx, useRgb565) ?: return@withContext null
        val imageBitmap = decoded.asImageBitmap()
        put(cacheKey, imageBitmap)
        imageBitmap
    }

    suspend fun fileExists(localPath: String): Boolean = withContext(Dispatchers.IO) {
        if (localPath.isBlank()) return@withContext false
        val f = File(localPath)
        f.exists() && f.isFile && f.length() > 0L
    }

    private fun decodeDownsampledFile(file: File, maxSizePx: Int, useRgb565: Boolean): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxSizePx)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = if (useRgb565) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
            }
            val raw = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return null
            val rotated = applyExifRotation(raw, file.absolutePath)
            scaleDownIfNeeded(rotated, maxSizePx)
        } catch (_: OutOfMemoryError) {
            System.gc()
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeDownsampledBytes(bytes: ByteArray, maxSizePx: Int, useRgb565: Boolean): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxSizePx)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = if (useRgb565) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
            }
            val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) ?: return null
            scaleDownIfNeeded(raw, maxSizePx)
        } catch (_: OutOfMemoryError) {
            System.gc()
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun calculateInSampleSize(rawWidth: Int, rawHeight: Int, maxDimPx: Int): Int {
        var inSampleSize = 1
        val largest = maxOf(rawWidth, rawHeight)
        while (largest / (inSampleSize * 2) >= maxDimPx) {
            inSampleSize *= 2
        }
        return inSampleSize
    }

    private fun applyExifRotation(bitmap: Bitmap, path: String): Bitmap {
        val rotation = try {
            val exif = ExifInterface(path)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } catch (_: Exception) {
            0f
        }
        if (rotation == 0f) return bitmap
        val matrix = Matrix().apply { postRotate(rotation) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            .also { if (it !== bitmap) bitmap.recycle() }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDimPx: Int): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height)
        if (largest <= maxDimPx) return bitmap
        val scale = maxDimPx.toFloat() / largest.toFloat()
        val targetW = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val targetH = (bitmap.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
            .also { if (it !== bitmap) bitmap.recycle() }
    }
}
