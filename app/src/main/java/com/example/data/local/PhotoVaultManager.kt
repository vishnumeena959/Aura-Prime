package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

class PhotoVaultManager(private val context: Context) {

    private val vaultDir: File
        get() = File(context.filesDir, "vault").apply { if (!exists()) mkdirs() }

    fun createCameraOutputFile(): File {
        val dir = File(context.cacheDir, "camera").apply { if (!exists()) mkdirs() }
        return File(dir, "capture_${System.currentTimeMillis()}.jpg")
    }

    suspend fun saveCompressedFromUri(uri: Uri, tag: String, maxDimension: Int = 1024, quality: Int = 82): Pair<String, Long> =
        withContext(Dispatchers.IO) {
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Photo open nahi hui. Dobara select karo.")
            val originalBytes = input.use { it.readBytes() }
            val tempFile = File.createTempFile("exif_", ".jpg", context.cacheDir)
            try {
                tempFile.writeBytes(originalBytes)
                val orientation = runCatching {
                    ExifInterface(tempFile.absolutePath).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

                val decoded = decodeSampledBitmap(originalBytes, maxDimension)
                    ?: throw IllegalStateException("Image decode nahi hui. Clear JPG/PNG photo lo.")
                val rotated = applyExifRotation(decoded, orientation)
                val scaled = scaleToMaxDimension(rotated, maxDimension)

                val outFile = File(vaultDir, "${tag}_${System.currentTimeMillis()}.jpg")
                FileOutputStream(outFile).use { fos ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, quality, fos)
                }
                if (scaled !== decoded) scaled.recycle()
                if (rotated !== decoded && rotated !== scaled) rotated.recycle()
                decoded.recycle()
                outFile.absolutePath to outFile.length()
            } finally {
                tempFile.delete()
            }
        }

    suspend fun saveBitmapToVault(bitmap: Bitmap, tag: String, quality: Int = 88): Pair<String, Long> =
        withContext(Dispatchers.IO) {
            val scaled = scaleToMaxDimension(bitmap, 1024)
            val outFile = File(vaultDir, "${tag}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, fos)
            }
            outFile.absolutePath to outFile.length()
        }

    suspend fun saveBase64Image(base64Data: String, tag: String): Pair<String, Long> =
        withContext(Dispatchers.IO) {
            val bytes = Base64.decode(base64Data, Base64.DEFAULT)
            val outFile = File(vaultDir, "${tag}_${System.currentTimeMillis()}.jpg")
            outFile.writeBytes(bytes)
            outFile.absolutePath to outFile.length()
        }

    suspend fun fileToCompressedBase64(filePath: String, maxDimension: Int = 1024, quality: Int = 80): String =
        withContext(Dispatchers.IO) {
            val file = File(filePath)
            if (!file.exists()) throw IllegalStateException("Photo vault me file nahi mili.")
            val bytes = file.readBytes()
            val decoded = decodeSampledBitmap(bytes, maxDimension)
                ?: throw IllegalStateException("Photo compress karne me issue aaya.")
            val scaled = scaleToMaxDimension(decoded, maxDimension)
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            if (scaled !== decoded) scaled.recycle()
            decoded.recycle()
            Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        }

    suspend fun recompressExistingPhotos(maxDimension: Int = 768, quality: Int = 68): Pair<Int, Long> =
        withContext(Dispatchers.IO) {
            var count = 0
            var savedBytes = 0L
            vaultDir.listFiles()?.filter { it.isFile && it.extension.lowercase() in listOf("jpg", "jpeg", "png") }?.forEach { file ->
                val before = file.length()
                runCatching {
                    val bytes = file.readBytes()
                    val decoded = decodeSampledBitmap(bytes, maxDimension) ?: return@forEach
                    val scaled = scaleToMaxDimension(decoded, maxDimension)
                    val baos = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
                    val compressed = baos.toByteArray()
                    if (compressed.size < before) {
                        file.writeBytes(compressed)
                        savedBytes += (before - compressed.size)
                        count++
                    }
                    if (scaled !== decoded) scaled.recycle()
                    decoded.recycle()
                }
            }
            count to savedBytes
        }

    fun getTotalStorageBytes(): Long =
        vaultDir.listFiles()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L

    fun deleteFile(path: String) {
        runCatching { File(path).delete() }
    }

    fun clearAllVaultFiles() {
        runCatching {
            vaultDir.listFiles()?.forEach { it.delete() }
        }
    }

    private fun decodeSampledBitmap(bytes: ByteArray, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxDim * 2 || bounds.outHeight / sampleSize > maxDim * 2) {
            sampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    }

    private fun scaleToMaxDimension(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val w = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }

    private fun applyExifRotation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            else -> return bitmap
        }
        return runCatching {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }.getOrDefault(bitmap)
    }
}
