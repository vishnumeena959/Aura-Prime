package com.example

import com.example.data.SeedContent
import com.example.data.model.AiModule
import com.example.data.model.AppBrand
import com.example.data.model.GeminiModelOption
import com.example.data.model.UserSettings
import com.example.data.network.AiPrompts
import com.example.ui.theme.AccentOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuraCoreUnitTest {

    @Test
    fun userSettings_modelResolutionAndOverrides() {
        val defaults = UserSettings()
        assertFalse(defaults.hasApiKey)
        assertEquals(GeminiModelOption.FLASH_25.modelId, defaults.activeGlobalModel)
        assertEquals(GeminiModelOption.FLASH_25.modelId, defaults.effectiveModelFor("skin"))

        val withCustomAndOverride = defaults.copy(
            apiKey = "test-placeholder",
            useCustomModel = true,
            customModelId = "gemini-custom-test",
            moduleModelOverrides = mapOf("tier" to GeminiModelOption.PRO_25.modelId),
        )
        assertTrue(withCustomAndOverride.hasApiKey)
        assertEquals("gemini-custom-test", withCustomAndOverride.activeGlobalModel)
        assertEquals("gemini-custom-test", withCustomAndOverride.effectiveModelFor("skin"))
        assertEquals(GeminiModelOption.PRO_25.modelId, withCustomAndOverride.effectiveModelFor("tier"))
    }

    @Test
    fun seedContent_hasAllRequiredModuleData() {
        assertTrue("Expected 50+ hacks", SeedContent.seededHacks.size >= 50)
        assertEquals(10, SeedContent.hardmaxxProtocols.size)
        assertEquals(8, SeedContent.instantFixes.size)
        assertEquals(15, SeedContent.budgetIndianProtein.size)
        assertEquals(15, SeedContent.outfitFormulas.size)
        assertEquals(4, SeedContent.workout4DaySplit.size)
        assertEquals(5, SeedContent.workout5DaySplit.size)
        assertEquals(6, SeedContent.faceShapeMatrix.size)
        assertEquals(4, SeedContent.postureDrills.size)

        val tasks = SeedContent.generateDefaultTasks(setOf("Debloat", "Body", "Style"), "2026-12-31")
        assertTrue("Expected 6-9 daily tasks", tasks.size in 6..9)
        assertTrue(tasks.all { it.title.isNotBlank() && it.detail.isNotBlank() })
    }

    @Test
    fun aiPrompts_coverEveryModuleWithNonEmptyInstructions() {
        val settings = UserSettings(userName = "Test", userAge = 23, userGender = "Male", userWeightKg = 72f)
        assertTrue(AiPrompts.baseSystemInstruction(settings).contains("Hinglish", ignoreCase = true))

        val enSettings = settings.copy(appLanguage = com.example.data.model.AppLanguage.ENGLISH.code)
        assertTrue(AiPrompts.baseSystemInstruction(enSettings).contains("English", ignoreCase = true))

        val hiSettings = settings.copy(appLanguage = com.example.data.model.AppLanguage.HINDI.code)
        assertTrue(AiPrompts.baseSystemInstruction(hiSettings).contains("Hindi", ignoreCase = true))

        val gymPrompt = AiPrompts.modulePrompt(AiModule.GYM)
        assertTrue(gymPrompt.contains("milestone_4w"))
        assertTrue(gymPrompt.contains("milestone_12w"))
        assertTrue(gymPrompt.contains("milestone_24w"))

        AiModule.entries.forEach { module ->
            assertTrue("Missing suggestions for ${module.key}", module.suggestions.isNotEmpty())
            assertTrue("Empty prompt for ${module.key}", AiPrompts.modulePrompt(module).isNotBlank())
            assertTrue("Empty Ask AI instruction for ${module.key}", AiPrompts.askAiSystemInstruction(module, settings).isNotBlank())
        }
    }

    @Test
    fun exerciseTierData_coversAllTiersAndMuscles() {
        val exercises = com.example.data.ExerciseTierData.allExercises
        assertTrue("Expected 40+ tiered exercises", exercises.size >= 40)
        val presentTiers = exercises.map { it.tier }.toSet()
        assertEquals(com.example.data.model.ExerciseTier.entries.toSet(), presentTiers)
        val requiredMuscles = com.example.data.ExerciseTierData.muscleGroups.filter { it != "All" }.toSet()
        assertTrue(requiredMuscles.all { m -> exercises.any { it.muscle == m } })
        assertTrue(exercises.all { it.name.isNotBlank() && it.formCue.isNotBlank() && it.safetyNote.isNotBlank() && it.overloadTip.isNotBlank() })
    }

    @Test
    fun appStrings_resolvesAllSupportedLanguages() {
        com.example.data.model.AppLanguage.entries.forEach { lang ->
            val s = com.example.ui.i18n.AppStrings.forLanguage(lang)
            assertEquals(lang, s.language)
            assertTrue(s.tabHome.isNotBlank() && s.gymTitle.isNotBlank() && s.settingsUpdatesTitle.isNotBlank())
            assertTrue(s.tanTitle.isNotBlank() && s.groomSubTab(com.example.data.model.GroomSubTab.TAN).isNotBlank())
        }
        assertEquals("होम", com.example.ui.i18n.AppStrings.forLanguage(com.example.data.model.AppLanguage.HINDI).tabHome)
        assertEquals("टैन स्टूडियो", com.example.ui.i18n.AppStrings.forLanguage(com.example.data.model.AppLanguage.HINDI).groomSubTab(com.example.data.model.GroomSubTab.TAN))
    }

    @Test
    fun tanStudio_coversSafeProductsShadesAndPrompts() {
        assertEquals(3, com.example.data.model.TanShade.entries.size)
        assertEquals(com.example.data.model.TanShade.GOLDEN, com.example.data.model.TanShade.fromName("unknown"))
        assertEquals(com.example.data.model.TanShade.BRONZE, com.example.data.model.TanShade.fromName("bronze"))
        assertEquals(com.example.data.model.TanShade.WARM, com.example.data.model.TanShade.fromName("Warm"))

        assertEquals(3, com.example.data.model.TanProductType.entries.size)
        com.example.data.model.TanProductType.entries.forEach { type ->
            val guide = com.example.data.TanStudioData.guideFor(type)
            assertTrue(guide.patchTest.isNotEmpty())
            assertTrue(guide.applicationSteps.isNotEmpty())
            assertTrue(guide.removalSteps.isNotEmpty())
            assertTrue(guide.cautionNote.contains("SPF 30+"))
        }

        val tanPrompt = AiPrompts.modulePrompt(AiModule.TAN)
        assertTrue(tanPrompt.contains("Golden") && tanPrompt.contains("Bronze") && tanPrompt.contains("Warm"))
        assertTrue(tanPrompt.contains("estimate", ignoreCase = true))
        assertTrue(tanPrompt.contains("SPF 30+"))
        assertTrue(tanPrompt.contains("NEVER recommend sunbathing schedules", ignoreCase = true))
        assertTrue(tanPrompt.contains("tanning beds", ignoreCase = true))
        assertTrue(tanPrompt.contains("injections", ignoreCase = true))
        assertTrue(tanPrompt.contains("sprays", ignoreCase = true))
        assertTrue(tanPrompt.contains("pills", ignoreCase = true))
    }

    @Test
    fun featureConditionData_coversAllSevenFeaturesAndSafety() {
        val expectedKeys = listOf("eyes", "eyebrows", "teeth", "lips", "skin", "hair", "beard")
        assertEquals(expectedKeys, com.example.data.ConditionFeature.entries.map { it.key })

        com.example.data.ConditionFeature.entries.forEach { feature ->
            assertTrue("Missing criteria for ${feature.key}", feature.visibleCriteria.isNotBlank())
            assertTrue("Invalid default range for ${feature.key}", feature.defaultCurrent in 1f..10f && feature.defaultPotential in feature.defaultCurrent..10f)
            assertTrue("Missing time range for ${feature.key}", feature.realisticTimeRange.isNotBlank())
            assertTrue("Missing home care for ${feature.key}", feature.homeCareSteps.isNotEmpty())
            assertTrue("Missing budget product types for ${feature.key}", feature.budgetProductTypes.isNotEmpty())
            assertTrue("Missing specialist warning for ${feature.key}", feature.specialistWarning.isNotBlank())
        }

        val prompt = AiPrompts.modulePrompt(AiModule.TIER)
        expectedKeys.forEach { key ->
            assertTrue("Prompt missing feature key $key", prompt.contains(key))
        }
        assertTrue(prompt.contains("estimate", ignoreCase = true))
        assertTrue(prompt.contains("not a medical or dental diagnosis", ignoreCase = true))
        assertTrue(prompt.contains("NEVER rate attractiveness", ignoreCase = true))
        assertTrue(prompt.contains("dentist or dermatologist", ignoreCase = true))
        assertTrue(com.example.data.FeatureConditionData.ESTIMATE_DISCLAIMER.contains("not a medical or dental diagnosis", ignoreCase = true))
        assertTrue(com.example.data.FeatureConditionData.SPECIALIST_BANNER.contains("dentist or dermatologist", ignoreCase = true))
    }

    @Test
    fun chatCrypto_encryptDecryptAndLegacyFallback() {
        val keyGen = javax.crypto.KeyGenerator.getInstance("AES").apply { init(256) }
        val testKey = keyGen.generateKey()
        com.example.data.local.ChatCrypto.setTestKey(testKey)
        try {
            val plain = "Remember: sensitive skin, avoid fragrance."
            val encrypted = com.example.data.local.ChatCrypto.encryptString(plain)
            assertTrue(com.example.data.local.ChatCrypto.isEncryptedString(encrypted))
            assertFalse(encrypted.contains(plain))
            assertEquals(plain, com.example.data.local.ChatCrypto.decryptStringOrLegacy(encrypted))

            // Legacy pre-migration plaintext must remain readable
            val legacy = "Old unencrypted message"
            assertEquals(legacy, com.example.data.local.ChatCrypto.decryptStringOrLegacy(legacy))

            // Corrupted ciphertext must return null (never invent text)
            val corrupted = com.example.data.local.ChatCrypto.ENC_STRING_PREFIX + "AAAA"
            assertEquals(null, com.example.data.local.ChatCrypto.decryptStringOrLegacy(corrupted))

            // Binary photo roundtrip
            val fakeJpeg = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 1, 2, 3, 4, 0xFF.toByte(), 0xD9.toByte())
            val encBytes = com.example.data.local.ChatCrypto.encryptBytes(fakeJpeg)
            val decBytes = com.example.data.local.ChatCrypto.decryptBytes(encBytes)
            assertTrue(fakeJpeg.contentEquals(decBytes))
        } finally {
            com.example.data.local.ChatCrypto.setTestKey(null)
        }
    }

    @Test
    fun chatMemoryHelper_resendAndHonestyRules() {
        val p1 = com.example.data.local.DecryptedChatPhoto("p1", "skin", "/enc/1.enc", "Photo 1", "Mild redness on cheeks", 1000L, true)
        val p2 = com.example.data.local.DecryptedChatPhoto("p2", "skin", "/enc/2.enc", "Photo 2", "Calmer skin tone", 2000L, true)

        // General text turn should NOT resend old photos
        val none = com.example.data.local.ChatMemoryHelper.selectPhotosToResend("What moisturizer should I use?", listOf(p1, p2), false)
        assertTrue(none.photosToResend.isEmpty())
        assertEquals(null, none.availabilityNote)

        // Explicit compare with new photo should resend latest previous photo
        val cmpNew = com.example.data.local.ChatMemoryHelper.selectPhotosToResend("Compare with my previous photo", listOf(p1, p2), true)
        assertEquals(listOf("p2"), cmpNew.photosToResend.map { it.id })

        // Explicit missing photo index must NOT invent — must return availability note
        val missing = com.example.data.local.ChatMemoryHelper.selectPhotosToResend("Check photo 5", listOf(p1, p2), false)
        assertTrue(missing.photosToResend.isEmpty())
        assertTrue(missing.availabilityNote?.contains("Photo 5") == true && missing.availabilityNote?.contains("NOT available") == true)

        // Compare when zero photos exist must state clearly
        val emptyCompare = com.example.data.local.ChatMemoryHelper.selectPhotosToResend("Compare before and after", emptyList(), false)
        assertTrue(emptyCompare.photosToResend.isEmpty())
        assertTrue(emptyCompare.availabilityNote?.contains("NO earlier chat photos") == true)

        // Strip [[PHOTO_DESC: ...]] tag cleanly
        val parsed = com.example.data.local.ChatMemoryHelper.parsePhotoDescriptionTag(
            "Keep using gentle cleanser.\n[[PHOTO_DESC: Front-facing cheek photo in indoor lighting]]"
        )
        assertEquals("Keep using gentle cleanser.", parsed.visibleText)
        assertEquals("Front-facing cheek photo in indoor lighting", parsed.photoDescription)

        // Prompt must include strict anti-hallucination rule and separate chat history note
        val sys = AiPrompts.askAiSystemInstruction(AiModule.SKIN, UserSettings(), hasNewPhotoAttached = true)
        assertTrue(sys.contains("NEVER invent", ignoreCase = true))
        assertTrue(sys.contains("separate per chat", ignoreCase = true))
        assertTrue(sys.contains("[[PHOTO_DESC:"))
    }

    @Test
    fun themeAccentsAndBrands_resolveSafely() {
        assertEquals(AccentOption.GOLD, AccentOption.fromId("unknown"))
        assertEquals(AccentOption.EMERALD, AccentOption.fromId("emerald"))
        assertEquals(AppBrand.AURA_PRIME, AppBrand.fromName("UNKNOWN"))
        assertEquals(AppBrand.AURUM, AppBrand.fromName("AURUM"))
    }
}
