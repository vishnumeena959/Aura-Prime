package com.example.data.local

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Local AES-256-GCM encryption backed by Android Keystore for chat messages,
 * running summaries, "About me" memory, photo descriptions, and chat photo files.
 *
 * Pre-migration plaintext chat messages (without the [ENC_STRING_PREFIX]) remain
 * readable so existing saved chats are never lost on upgrade.
 */
object ChatCrypto {
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS = "aura_prime_chat_memory_key_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_LENGTH_BITS = 128
    private const val GCM_IV_LENGTH_BYTES = 12
    const val ENC_STRING_PREFIX = "enc:v1:"
    private val FILE_MAGIC = byteArrayOf('A'.code.toByte(), 'E'.code.toByte(), 'C'.code.toByte(), '1'.code.toByte())

    @Volatile
    private var overrideKeyForTests: SecretKey? = null

    fun setTestKey(key: SecretKey?) {
        overrideKeyForTests = key
    }

    private fun getOrCreateKey(): SecretKey {
        overrideKeyForTests?.let { return it }
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    fun isEncryptedString(value: String): Boolean = value.startsWith(ENC_STRING_PREFIX)

    fun encryptBytes(plain: ByteArray): ByteArray {
        val key = getOrCreateKey()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        if (overrideKeyForTests != null) {
            val iv = ByteArray(GCM_IV_LENGTH_BYTES)
            SecureRandom().nextBytes(iv)
            cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
            val encrypted = cipher.doFinal(plain)
            return FILE_MAGIC + byteArrayOf(iv.size.toByte()) + iv + encrypted
        }
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv
        val encrypted = cipher.doFinal(plain)
        return FILE_MAGIC + byteArrayOf(iv.size.toByte()) + iv + encrypted
    }

    fun decryptBytes(blob: ByteArray): ByteArray? {
        if (blob.size < FILE_MAGIC.size + 1 + GCM_IV_LENGTH_BYTES + 16) return null
        for (i in FILE_MAGIC.indices) {
            if (blob[i] != FILE_MAGIC[i]) return null
        }
        val ivLen = blob[FILE_MAGIC.size].toInt() and 0xFF
        val ivStart = FILE_MAGIC.size + 1
        val cipherStart = ivStart + ivLen
        if (ivLen <= 0 || blob.size <= cipherStart) return null
        return runCatching {
            val iv = blob.copyOfRange(ivStart, cipherStart)
            val cipherText = blob.copyOfRange(cipherStart, blob.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
            cipher.doFinal(cipherText)
        }.getOrNull()
    }

    fun encryptString(plain: String): String {
        val blob = encryptBytes(plain.toByteArray(StandardCharsets.UTF_8))
        val encoded = if (overrideKeyForTests != null) {
            java.util.Base64.getEncoder().encodeToString(blob)
        } else {
            Base64.encodeToString(blob, Base64.NO_WRAP)
        }
        return ENC_STRING_PREFIX + encoded
    }

    /**
     * Decrypts an encrypted string. If [stored] is legacy plaintext (pre-encryption upgrade),
     * returns it untouched. If [stored] is encrypted but cannot be decrypted, returns null
     * (never fabricates text).
     */
    fun decryptStringOrLegacy(stored: String): String? {
        if (stored.isEmpty()) return ""
        if (!isEncryptedString(stored)) return stored
        val b64 = stored.removePrefix(ENC_STRING_PREFIX)
        val blob = runCatching {
            if (overrideKeyForTests != null) {
                java.util.Base64.getDecoder().decode(b64)
            } else {
                Base64.decode(b64, Base64.NO_WRAP)
            }
        }.getOrNull() ?: return null
        val plain = decryptBytes(blob) ?: return null
        return String(plain, StandardCharsets.UTF_8)
    }
}
