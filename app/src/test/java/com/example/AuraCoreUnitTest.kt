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
        assertTrue(AiPrompts.baseSystemInstruction(settings).contains("HINGLISH"))

        AiModule.entries.forEach { module ->
            assertTrue("Missing suggestions for ${module.key}", module.suggestions.isNotEmpty())
            assertTrue("Empty prompt for ${module.key}", AiPrompts.modulePrompt(module).isNotBlank())
            assertTrue("Empty Ask AI instruction for ${module.key}", AiPrompts.askAiSystemInstruction(module, settings).isNotBlank())
        }
    }

    @Test
    fun themeAccentsAndBrands_resolveSafely() {
        assertEquals(AccentOption.GOLD, AccentOption.fromId("unknown"))
        assertEquals(AccentOption.EMERALD, AccentOption.fromId("emerald"))
        assertEquals(AppBrand.AURA_PRIME, AppBrand.fromName("UNKNOWN"))
        assertEquals(AppBrand.AURUM, AppBrand.fromName("AURUM"))
    }
}
