package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data class UpToDate(val currentVersion: String, val currentCode: Int) : UpdateCheckState
    data class UpdateAvailable(
        val latestVersionName: String,
        val latestVersionCode: Int,
        val assetName: String,
        val downloadUrl: String,
        val releaseNotes: String,
    ) : UpdateCheckState
    data class Downloading(val percent: Int, val assetName: String) : UpdateCheckState
    data class ReadyToInstall(val apkFile: File, val assetName: String) : UpdateCheckState
    data class Error(val message: String) : UpdateCheckState
}

class UpdateManager(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val apkAssetRegex = Regex("aura-prime-(\\d+)\\.apk", RegexOption.IGNORE_CASE)

    suspend fun checkLatestRelease(repoOwnerSlashName: String): UpdateCheckState = withContext(Dispatchers.IO) {
        val cleanRepo = repoOwnerSlashName.trim().removePrefix("https://github.com/").trim('/')
        if (cleanRepo.isBlank() || !cleanRepo.contains('/')) {
            return@withContext UpdateCheckState.Error(
                "Enter your GitHub repo as owner/repo (e.g. username/aura-prime) first."
            )
        }
        val url = "https://api.github.com/repos/$cleanRepo/releases/latest"
        val request = Request.Builder()
            .url(url)
            .addHeader("Accept", "application/vnd.github+json")
            .addHeader("User-Agent", "AURA-PRIME-Updater/${BuildConfig.VERSION_NAME}")
            .build()
        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext UpdateCheckState.Error(
                        if (response.code == 404) "No public release found for $cleanRepo (HTTP 404)."
                        else "GitHub check failed (HTTP ${response.code})."
                    )
                }
                val json = JSONObject(body)
                val tag = json.optString("tag_name").ifBlank { json.optString("name") }
                val notes = json.optString("body").take(260)
                val assets = json.optJSONArray("assets")

                var matchedUrl = ""
                var matchedName = ""
                var remoteCode = parseVersionCodeFromText(tag)

                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val a = assets.optJSONObject(i) ?: continue
                        val name = a.optString("name")
                        val dl = a.optString("browser_download_url")
                        val match = apkAssetRegex.find(name)
                        if (match != null && dl.isNotBlank()) {
                            matchedName = name
                            matchedUrl = dl
                            remoteCode = match.groupValues[1].toIntOrNull() ?: remoteCode
                            break
                        }
                    }
                    // Fallback to any .apk if repo used custom name
                    if (matchedUrl.isBlank()) {
                        for (i in 0 until assets.length()) {
                            val a = assets.optJSONObject(i) ?: continue
                            val name = a.optString("name")
                            val dl = a.optString("browser_download_url")
                            if (name.endsWith(".apk", ignoreCase = true) && dl.isNotBlank()) {
                                matchedName = name
                                matchedUrl = dl
                                break
                            }
                        }
                    }
                }

                val currentCode = BuildConfig.VERSION_CODE
                if (remoteCode > currentCode && matchedUrl.isNotBlank()) {
                    UpdateCheckState.UpdateAvailable(
                        latestVersionName = tag.ifBlank { "v$remoteCode" },
                        latestVersionCode = remoteCode,
                        assetName = matchedName,
                        downloadUrl = matchedUrl,
                        releaseNotes = notes,
                    )
                } else if (remoteCode > currentCode) {
                    UpdateCheckState.Error("New release $tag found, but no aura-prime-<versionCode>.apk asset attached.")
                } else {
                    UpdateCheckState.UpToDate(BuildConfig.VERSION_NAME, currentCode)
                }
            }
        } catch (e: Exception) {
            UpdateCheckState.Error("Update check failed: ${e.localizedMessage ?: "network error"}")
        }
    }

    suspend fun downloadApk(
        downloadUrl: String,
        assetName: String,
        onProgress: (Int) -> Unit,
    ): UpdateCheckState = withContext(Dispatchers.IO) {
        try {
            val updatesDir = File(context.cacheDir, "updates").apply {
                if (!exists()) mkdirs()
                listFiles()?.forEach { it.delete() }
            }
            val safeName = assetName.ifBlank { "aura-prime-update.apk" }.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val target = File(updatesDir, safeName)
            val request = Request.Builder()
                .url(downloadUrl)
                .addHeader("User-Agent", "AURA-PRIME-Updater/${BuildConfig.VERSION_NAME}")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext UpdateCheckState.Error("APK download failed (HTTP ${response.code}).")
                }
                val body = response.body ?: return@withContext UpdateCheckState.Error("Empty APK download response.")
                val total = body.contentLength()
                var downloaded = 0L
                val buffer = ByteArray(16 * 1024)
                body.byteStream().use { input ->
                    FileOutputStream(target).use { output ->
                        var read = input.read(buffer)
                        var lastPct = -1
                        while (read != -1) {
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (total > 0) {
                                val pct = ((downloaded * 100) / total).toInt().coerceIn(0, 100)
                                if (pct != lastPct) {
                                    lastPct = pct
                                    onProgress(pct)
                                }
                            }
                            read = input.read(buffer)
                        }
                    }
                }
            }
            UpdateCheckState.ReadyToInstall(target, safeName)
        } catch (e: Exception) {
            UpdateCheckState.Error("Download failed: ${e.localizedMessage ?: "network error"}")
        }
    }

    fun launchInstallIntent(apkFile: File): Result<Unit> = runCatching {
        if (!apkFile.exists()) throw IllegalStateException("Downloaded APK file missing.")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(permIntent)
            throw IllegalStateException("Enable 'Install unknown apps' permission, then tap Install again.")
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
    }

    private fun parseVersionCodeFromText(text: String): Int {
        // Matches e.g. v1.1-b2, v2, build-12 -> takes the trailing integer as versionCode fallback
        val match = Regex("(\\d+)\\s*$").find(text.trim())
        return match?.groupValues?.get(1)?.toIntOrNull() ?: 0
    }
}
