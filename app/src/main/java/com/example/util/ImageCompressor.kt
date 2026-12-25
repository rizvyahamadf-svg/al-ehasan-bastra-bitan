package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageCompressor {
    private const val MAX_WIDTH_PX = 900
    private const val JPEG_QUALITY = 60

    fun khataDir(context: Context): File {
        return File(context.filesDir, "khata_photos").apply { if (!exists()) mkdirs() }
    }

    fun createCameraOutputUri(context: Context): Pair<Uri, File> {
        val dir = File(context.cacheDir, "camera").apply { if (!exists()) mkdirs() }
        val file = File(dir, "khata_capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return uri to file
    }

    suspend fun compressAndSave(
        context: Context,
        sourceUri: Uri,
        syncId: String = UUID.randomUUID().toString(),
    ): File = withContext(Dispatchers.IO) {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(sourceUri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }

        val sampleSize = calculateInSampleSize(boundsOpts.outWidth, MAX_WIDTH_PX)
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val rawBitmap = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: error("Unable to decode selected image")

        val rotation = readExifRotation(context, sourceUri)
        val rotatedBitmap = if (rotation != 0f) {
            val matrix = Matrix().apply { postRotate(rotation) }
            Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true)
                .also { if (it !== rawBitmap) rawBitmap.recycle() }
        } else {
            rawBitmap
        }

        val finalBitmap = if (rotatedBitmap.width > MAX_WIDTH_PX) {
            val scale = MAX_WIDTH_PX.toFloat() / rotatedBitmap.width.toFloat()
            val targetH = (rotatedBitmap.height * scale).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(rotatedBitmap, MAX_WIDTH_PX, targetH, true)
                .also { if (it !== rotatedBitmap) rotatedBitmap.recycle() }
        } else {
            rotatedBitmap
        }

        val outFile = File(khataDir(context), "$syncId.jpg")
        FileOutputStream(outFile).use { fos ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)
        }
        finalBitmap.recycle()
        outFile
    }

    fun encodeFileToBase64(file: File): String? {
        return try {
            if (!file.exists()) return null
            val bytes = file.readBytes()
            // Guard Firestore 1MB doc limit safely
            if (bytes.size > 650_000) return null
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    fun decodeBase64ToFile(context: Context, syncId: String, base64: String): File? {
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            val file = File(khataDir(context), "$syncId.jpg")
            FileOutputStream(file).use { it.write(bytes) }
            file
        } catch (_: Exception) {
            null
        }
    }

    suspend fun uploadToCloudinary(
        httpClient: OkHttpClient,
        file: File,
        cloudName: String,
        uploadPreset: String,
    ): String? = withContext(Dispatchers.IO) {
        if (cloudName.isBlank() || uploadPreset.isBlank() || !file.exists()) return@withContext null
        try {
            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("upload_preset", uploadPreset)
                .addFormDataPart(
                    "file",
                    file.name,
                    file.asRequestBody("image/jpeg".toMediaType())
                )
                .build()
            val request = Request.Builder()
                .url("https://api.cloudinary.com/v1_1/$cloudName/image/upload")
                .post(body)
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val json = JSONObject(response.body?.string().orEmpty())
                json.optString("secure_url", "").takeIf { it.isNotBlank() }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun createShareUriForFile(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun compressBitmapToBase64(bitmap: Bitmap): String {
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, baos)
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    }

    private fun calculateInSampleSize(rawWidth: Int, reqWidth: Int): Int {
        var inSampleSize = 1
        while (rawWidth / (inSampleSize * 2) >= reqWidth) {
            inSampleSize *= 2
        }
        return inSampleSize
    }

    private fun readExifRotation(context: Context, uri: Uri): Float {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        } catch (_: Exception) {
            0f
        }
    }
}
