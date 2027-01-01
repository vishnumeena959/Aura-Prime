package com.example.data.local

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DecryptedChatPhoto(
    val id: String,
    val moduleKey: String,
    val encryptedFilePath: String,
    val label: String,
    val description: String,
    val timestampMs: Long,
    val fileAvailable: Boolean,
)

data class SelectedResendPhotos(
    val photosToResend: List<DecryptedChatPhoto>,
    val availabilityNote: String?,
)

data class ParsedChatReply(
    val visibleText: String,
    val photoDescription: String?,
)

/**
 * Pure Kotlin helpers for chat memory selection, photo re-sending heuristics,
 * memory prompt assembly, and stripping internal metadata tags from replies.
 */
object ChatMemoryHelper {
    const val ABOUT_ME_KEY = "about_me"
    const val PHOTO_NOTICE_KEY = "meta_photo_notice_shown"
    const val RECENT_MESSAGE_LIMIT = 10
    const val SUMMARY_TRIGGER_COUNT = 6

    private val PHOTO_DESC_REGEX = Regex("""\[\[PHOTO_DESC:\s*(.*?)\s*]]""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val PHOTO_INDEX_REGEX = Regex("""(?:photo|pic|image|selfie|tasveer)\s*#?\s*(\d+)""", RegexOption.IGNORE_CASE)

    private val COMPARE_KEYWORDS = listOf(
        "compare", "comparison", "difference", "diff", "progress", "change", "changed",
        "vs", "versus", "better", "worse", "improved", "farak", "tulna", "pehle", "purani",
        "pichli", "earlier", "previous", "before", "after", "old photo", "last photo",
        "first photo", "that photo", "same photo", "refer", "remember that pic",
    )

    fun summaryKeyFor(moduleKey: String): String = "summary_$moduleKey"

    fun refersToOlderPhotoOrCompare(query: String): Boolean {
        val lower = query.lowercase(Locale.US)
        if (PHOTO_INDEX_REGEX.containsMatchIn(lower)) return true
        return COMPARE_KEYWORDS.any { lower.contains(it) }
    }

    fun extractRequestedPhotoIndex(query: String): Int? {
        val match = PHOTO_INDEX_REGEX.find(query) ?: return null
        return match.groupValues.getOrNull(1)?.toIntOrNull()?.takeIf { it >= 1 }
    }

    /**
     * Decides which saved older photos in the current chat should be re-sent to Gemini.
     * Never fabricates missing photos — reports unavailability explicitly via [SelectedResendPhotos.availabilityNote].
     */
    fun selectPhotosToResend(
        query: String,
        chatPhotosAscending: List<DecryptedChatPhoto>,
        hasNewPhotoAttached: Boolean,
        explicitPhotoId: String? = null,
        maxResend: Int = 2,
    ): SelectedResendPhotos {
        val available = chatPhotosAscending.filter { it.fileAvailable }
        val wantsCompareOrOlder = refersToOlderPhotoOrCompare(query)

        if (!explicitPhotoId.isNullOrBlank()) {
            val found = available.firstOrNull { it.id == explicitPhotoId }
            return if (found != null) {
                SelectedResendPhotos(listOf(found), null)
            } else {
                SelectedResendPhotos(
                    emptyList(),
                    "The referenced photo is not available in this chat (it may have been deleted or unreadable). Tell the user clearly.",
                )
            }
        }

        if (!wantsCompareOrOlder) {
            return SelectedResendPhotos(emptyList(), null)
        }

        val requestedNum = extractRequestedPhotoIndex(query)
        if (requestedNum != null) {
            val targetLabel = "Photo $requestedNum"
            val matchByLabel = chatPhotosAscending.firstOrNull { it.label.equals(targetLabel, ignoreCase = true) }
            if (matchByLabel == null) {
                val availList = if (chatPhotosAscending.isEmpty()) "none" else chatPhotosAscending.joinToString(", ") { it.label }
                return SelectedResendPhotos(
                    emptyList(),
                    "The user asked for $targetLabel, which is NOT available in this chat (existing photos: $availList). Say clearly that $targetLabel is not available.",
                )
            }
            if (!matchByLabel.fileAvailable) {
                return SelectedResendPhotos(
                    emptyList(),
                    "${matchByLabel.label}'s image file is unavailable or cannot be decrypted on this device. Say so clearly instead of guessing.",
                )
            }
            return SelectedResendPhotos(listOf(matchByLabel), null)
        }

        if (available.isEmpty()) {
            return SelectedResendPhotos(
                emptyList(),
                "The user asked to compare or refer to an earlier photo, but NO earlier chat photos are available in this chat. State clearly that no earlier photo is available to compare.",
            )
        }

        val lower = query.lowercase(Locale.US)
        val picks = when {
            lower.contains("first") || lower.contains("oldest") || lower.contains("pehle") || lower.contains("pehli") -> {
                if (hasNewPhotoAttached || available.size == 1) listOf(available.first())
                else listOf(available.first(), available.last())
            }
            hasNewPhotoAttached -> listOf(available.last())
            available.size >= 2 -> listOf(available.first(), available.last())
            else -> listOf(available.last())
        }.distinctBy { it.id }.take(maxResend)

        val note = if (!hasNewPhotoAttached && available.size == 1 && (lower.contains("compare") || lower.contains("tulna") || lower.contains("diff"))) {
            "Only one saved chat photo (${available.first().label}) exists in this chat — there is no second photo to compare it against yet. Mention that clearly."
        } else null

        return SelectedResendPhotos(picks, note)
    }

    fun buildMemoryContextBlock(
        moduleTitle: String,
        moduleContextJson: String,
        aboutMe: String,
        runningSummary: String,
        olderPhotos: List<DecryptedChatPhoto>,
        resentPhotoLabels: List<String>,
        availabilityNote: String?,
        newPhotoAttached: Boolean,
    ): String {
        val dateFmt = SimpleDateFormat("dd MMM yyyy", Locale.US)
        val sb = StringBuilder()
        sb.appendLine("CHAT MEMORY FOR '$moduleTitle' (separate from other chats):")

        if (aboutMe.isNotBlank()) {
            sb.appendLine("- About Me (user-edited shared memory): $aboutMe")
        } else {
            sb.appendLine("- About Me: (none saved)")
        }

        if (runningSummary.isNotBlank()) {
            sb.appendLine("- Running Summary of Older Messages: $runningSummary")
        } else {
            sb.appendLine("- Running Summary of Older Messages: (none yet)")
        }

        if (olderPhotos.isNotEmpty()) {
            sb.appendLine("- Saved Older Photos in this chat:")
            olderPhotos.takeLast(12).forEach { p ->
                val date = dateFmt.format(Date(p.timestampMs))
                val status = if (p.fileAvailable) "available" else "FILE UNAVAILABLE"
                val resentTag = if (resentPhotoLabels.contains(p.label)) " [IMAGE ATTACHED NOW]" else ""
                sb.appendLine("  * ${p.label} ($date, $status)$resentTag: ${p.description.ifBlank { "No description saved" }}")
            }
        } else {
            sb.appendLine("- Saved Older Photos in this chat: (none)")
        }

        if (newPhotoAttached) {
            sb.appendLine("- New photo: attached right now with the user's latest message.")
        }

        if (!availabilityNote.isNullOrBlank()) {
            sb.appendLine("- AVAILABILITY NOTE: $availabilityNote")
        }

        if (moduleContextJson.isNotBlank()) {
            sb.appendLine()
            sb.appendLine("Module Context (use automatically):")
            sb.appendLine(moduleContextJson.take(3000))
        }
        return sb.toString().trim()
    }

    fun parsePhotoDescriptionTag(rawReply: String): ParsedChatReply {
        val match = PHOTO_DESC_REGEX.find(rawReply)
        val desc = match?.groupValues?.getOrNull(1)?.trim()?.take(180)?.takeIf { it.isNotBlank() }
        val cleaned = rawReply.replace(PHOTO_DESC_REGEX, "").trim()
        return ParsedChatReply(
            visibleText = cleaned.ifBlank { rawReply.trim() },
            photoDescription = desc,
        )
    }

    fun nextPhotoLabel(existingPhotos: List<ChatPhotoEntity>): String {
        val maxNum = existingPhotos.mapNotNull { entity ->
            val m = Regex("""(\d+)""").find(entity.label)
            m?.groupValues?.getOrNull(1)?.toIntOrNull()
        }.maxOrNull() ?: existingPhotos.size
        return "Photo ${maxNum + 1}"
    }
}
