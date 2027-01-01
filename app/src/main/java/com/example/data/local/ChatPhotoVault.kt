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
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Dedicated encrypted photo vault for Gemini chat attachments.
 * Files are compressed in memory, encrypted with [ChatCrypto] (AES-256-GCM),
 * and stored as `.enc` files inside `filesDir/chat_vault`.
 * Decrypted bytes are only ever held in memory for preview and Gemini upload.
 */
class ChatPhotoVault(private val context: Context) {

    private val chatVaultDir: File
        get() = File(context.filesDir, "chat_vault").apply { if (!exists()) mkdirs() }

    fun createCameraOutputFile(): File {
        val dir = File(context.cacheDir, "chat_camera").apply { if (!exists()) mkdirs() }
        return File(dir, "chat_cap_${System.currentTimeMillis()}.jpg")
    }

    suspend fun saveEncryptedFromUri(
        uri: Uri,
        maxDimension: Int = 1024,
        quality: Int = 80,
    ): Pair<String, Long> = withContext(Dispatchers.IO) {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("Photo could not be opened. Please pick it again.")
        val originalBytes = input.use { it.readBytes() }
        val tempFile = File.createTempFile("chat_exif_", ".jpg", context.cacheDir)
        try {
            tempFile.writeBytes(originalBytes)
            val orientation = runCatching {
                ExifInterface(tempFile.absolutePath).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

            val decoded = decodeSampledBitmap(originalBytes, maxDimension)
                ?: throw IllegalStateException("Unable to decode image. Please select a clear JPG or PNG photo.")
            val rotated = applyExifRotation(decoded, orientation)
            val scaled = scaleToMaxDimension(rotated, maxDimension)

            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            val jpegBytes = baos.toByteArray()

            if (scaled !== decoded) scaled.recycle()
            if (rotated !== decoded && rotated !== scaled) rotated.recycle()
            decoded.recycle()

            val encryptedBytes = ChatCrypto.encryptBytes(jpegBytes)
            val outFile = File(chatVaultDir, "cp_${UUID.randomUUID()}.enc")
            outFile.writeBytes(encryptedBytes)
            outFile.absolutePath to outFile.length()
        } finally {
            tempFile.delete()
        }
    }

    suspend fun readDecryptedBytes(encryptedPath: String): ByteArray? = withContext(Dispatchers.IO) {
        val file = File(encryptedPath)
        if (!file.exists()) return@withContext null
        runCatching {
            val blob = file.readBytes()
            ChatCrypto.decryptBytes(blob)
        }.getOrNull()
    }

    suspend fun readDecryptedBase64(encryptedPath: String, maxDimension: Int = 768, quality: Int = 76): String? =
        withContext(Dispatchers.IO) {
            val plain = readDecryptedBytes(encryptedPath) ?: return@withContext null
            val decoded = decodeSampledBitmap(plain, maxDimension) ?: return@withContext null
            val scaled = scaleToMaxDimension(decoded, maxDimension)
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            if (scaled !== decoded) scaled.recycle()
            decoded.recycle()
            Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        }

    fun deleteEncryptedFile(path: String) {
        runCatching {
            val f = File(path)
            if (f.exists()) f.delete()
        }
    }

    fun clearAllChatVaultFiles() {
        runCatching {
            chatVaultDir.listFiles()?.forEach { it.delete() }
            File(context.cacheDir, "chat_camera").listFiles()?.forEach { it.delete() }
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
