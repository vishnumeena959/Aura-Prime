package com.example.data.model

enum class AppBrand(val displayName: String, val tagline: String) {
    AURA_PRIME("AURA PRIME", "Your face. Decoded. Upgraded."),
    APEX("APEX", "Sharp frame. Zero fluff."),
    ASCEND("ASCEND", "Daily upgrades. Real results."),
    CHISEL("CHISEL", "Angles. Symmetry. Discipline."),
    AURUM("AURUM", "Crafted presence. Unlocked.");

    companion object {
        fun fromName(name: String): AppBrand = entries.firstOrNull { it.displayName == name } ?: AURA_PRIME
    }
}

enum class GeminiModelOption(
    val modelId: String,
    val label: String,
    val note: String,
) {
    FLASH_25("gemini-2.5-flash", "Gemini 2.5 Flash", "Default · Fast vision & Hinglish JSON"),
    PRO_25("gemini-2.5-pro", "Gemini 2.5 Pro", "Deep analysis · Best detail, thoda slow"),
    FLASH_LITE_25("gemini-2.5-flash-lite", "Gemini 2.5 Flash-Lite", "Ultra fast · Lowest quota cost"),
    FLASH_20("gemini-2.0-flash", "Gemini 2.0 Flash", "Stable · Classic vision speed");

    companion object {
        fun findById(id: String): GeminiModelOption? = entries.firstOrNull { it.modelId == id }
    }
}

enum class AiModule(
    val key: String,
    val title: String,
    val suggestions: List<String>,
) {
    DEBLOAT(
        "debloat", "Debloat Scanner",
        listOf("Subah bloated face 10 min me kaise down karun?", "Dahi/milk skip karna zaroori hai?", "Electrolyte ghar pe kaise banaun?")
    ),
    SKIN(
        "skin", "Skin Analyzer",
        listOf("Ye remedy mere skin pe suit karega?", "Aur sasta option do under ₹250", "Ye step skip kar sakta hoon?")
    ),
    LIPS(
        "lips", "Lips",
        listOf("Chukandar stain kitni der tikega?", "Lips dark hone ka main reason?", "Budget balm batao under ₹150")
    ),
    EYES(
        "eyes", "Eyes",
        listOf("Dark circles genetic hain ya sleep se?", "Tea bag green use karun ya black?", "Hooded eyes kaise sharp dikhaun?")
    ),
    BROWS(
        "brows", "Eyebrows",
        listOf("Castor oil kitne din lagau?", "Mera arch height sahi hai?", "Over-pluck fix kaise karun?")
    ),
    TIER(
        "tier", "Condition Scores",
        listOf("Which changeable step should I start first?", "Budget alternative under ₹250?", "When should I see a dentist or dermatologist?")
    ),
    GYM(
        "gym", "Gym & Fitness",
        listOf("Equipment nahi hai, home variant do", "Shoulder pain hai, alternative exercise?", "₹100/din me protein kaise poora karun?")
    ),
    HARDMAXX(
        "hardmaxx", "Hardmaxxing Lab",
        listOf("Ghar pe kaunsa safe tool use karun?", "Zyada dard ho raha hai, kya karun?", "Mewing karte waqt saans kaise lun?")
    ),
    HACKS(
        "hacks", "Looksmaxxing Hacks",
        listOf("Ye mere face shape pe kaam karega?", "Iske aur quick versions do", "Date se 5 min pehle kya karun?")
    ),
    TEETH(
        "teeth", "Teeth Whitening",
        listOf("Sensitivity hai, enamel safe hai kya?", "Chai ki stain kaise hataun?", "Budget whitening paste konsa loon?")
    ),
    HAIRSTYLE(
        "hairstyle", "Hairstyle Engine",
        listOf("Barber ko exact kya bolu Hinglish me?", "Mera forehead bada hai, kya best rahega?", "Aur easy 2-min style do")
    ),
    BEARD(
        "beard", "Haircut + Beard",
        listOf("Beard patchy hai, rakhu ya clean shave?", "Neckline exact kahan cut karun?", "Stubble kitne mm rakhu?")
    ),
    FASHION(
        "fashion", "Fashionmaxxing",
        listOf("₹1500 budget me kya kharidu?", "Ye colour mere undertone pe chalega?", "College outfit combo bana do")
    ),
    AUDIT(
        "audit", "Look Audit",
        listOf("Sabse pehle kaunsa killer fix karun?", "Ye fix 1 hafte me possible hai?", "Mere glasses frame change karun?")
    ),
    INSTANT(
        "instant", "Instant Fixes",
        listOf("Mere paas ice nahi hai, alternative?", "Photo khinchne se 60s pehle kya karun?", "College jaane se pehle fast reset?")
    ),
    TRACKER(
        "tracker", "Brow & Beard Shape",
        listOf("Trimmer kaunsa mm guard use karun?", "Eyebrow tail kitna lamba rakhna hai?", "Ghar pe blade se line kaise seedhi karun?")
    ),
    TASKS(
        "tasks", "Daily Tasks",
        listOf("Ye task skip kar sakta hoon?", "Iska easy 2-min version do", "Aaj mood nahi hai, minimum essentials batao")
    ),
    TAN(
        "tan", "Tan Studio",
        listOf("Self-tanner streaks kaise avoid karun?", "Gradual lotion kitne din me build hota hai?", "Patchy fake tan safely kaise remove karun?")
    ),
}

enum class MainTab(val route: String, val label: String) {
    HOME("home", "Home"),
    FACE("face", "Face"),
    GROOM("groom", "Groom"),
    BODY("body", "Body"),
    PROGRESS("progress", "Progress"),
}

enum class FaceSubTab(val label: String) {
    DEBLOAT("Debloat"),
    SKIN("Skin"),
    FEATURES("Lips/Eyes/Brows"),
    TIER("Scores"),
    TEETH("Teeth"),
}

enum class GroomSubTab(val label: String) {
    HAIRSTYLE("Hairstyle"),
    BEARD("Cut + Beard"),
    TRACKER("Shape Map"),
    FASHION("Fashion"),
    TAN("Tan Studio"),
    AUDIT("Look Audit"),
}

enum class BodySubTab(val label: String) {
    GYM("Gym"),
    HARDMAXX("Hardmaxx"),
    INSTANT("Instant 2m"),
    HACKS("Hacks"),
}

enum class AppLanguage(val code: String, val label: String, val aiDirective: String) {
    ENGLISH("en", "English", "Respond strictly in clear, practical, direct English."),
    HINDI("hi", "हिंदी (Hindi)", "Respond strictly in natural, direct Hindi written in Devanagari script."),
    HINGLISH("hinglish", "Hinglish", "Respond strictly in casual, direct Hinglish (Hindi written in Latin script).");

    companion object {
        fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: HINGLISH
    }
}

enum class ExerciseTier(val label: String, val meaning: String) {
    S("S", "Best overall stimulus-to-fatigue, joint-friendly & easy to progressively overload."),
    A("A", "Excellent staple — high ROI with good control and setup flexibility."),
    B("B", "Solid option — useful for variety, volume, or limited equipment."),
    C("C", "Situational — fine occasionally, but less efficient or harder to load safely."),
    F("F", "Skip for most people — poor risk-to-reward, awkward leverage, or better alternatives exist."),
}

data class TieredExercise(
    val id: String,
    val name: String,
    val muscle: String, // Chest, Back, Shoulders, Arms, Legs, Core, Neck/Traps
    val tier: ExerciseTier,
    val equipment: String,
    val sets: String,
    val reps: String,
    val restSec: Int,
    val whyTier: String,
    val formCue: String,
    val safetyNote: String,
    val overloadTip: String,
)

data class UserSettings(
    val apiKey: String = "",
    val selectedModel: String = GeminiModelOption.FLASH_25.modelId,
    val useCustomModel: Boolean = false,
    val customModelId: String = "",
    val moduleModelOverrides: Map<String, String> = emptyMap(),
    val temperature: Float = 0.7f,
    val maxOutputTokens: Int = 2048,
    val structuredJsonMode: Boolean = true,
    val accentId: String = "gold",
    val brandName: String = AppBrand.AURA_PRIME.displayName,
    val notificationsEnabled: Boolean = false,
    val weightUnit: String = "kg",
    val userName: String = "",
    val userAge: Int = 22,
    val userGender: String = "Male",
    val userWeightKg: Float = 70f,
    val selectedGoals: Set<String> = emptySet(),
    val onboardingCompleted: Boolean = false,
    val xp: Int = 120,
    val streakDays: Int = 1,
    val streakFreezesLeft: Int = 2,
    val lastTaskCompletedDate: String = "",
    val lastBloatScanMs: Long = 0L,
    val lastSkinScanMs: Long = 0L,
    val lastTierScanMs: Long = 0L,
    val baselineSummaryJson: String = "",
    val baselineTier: String = "BASELINE",
    val baselineScore: Int = 58,
    val lastBloatScore: Int = 48,
    val lastSkinScore: Int = 62,
    val faceShape: String = "Oval",
    val appLanguage: String = AppLanguage.HINGLISH.code,
    val gymGoal: String = "Recomp",
    val gymDaysPerWeek: Int = 4,
    val gymEquipment: String = "Full Gym",
    val gymAdultConfirmed: Boolean = false,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val githubRepo: String = "",
    val tanTargetShade: String = TanShade.GOLDEN.name,
    val tanProductType: String = TanProductType.GRADUAL_LOTION.name,
    val tanProgressPercent: Int = 0,
    val tanEstimatedShade: String = "",
    val conditionAdultConfirmed: Boolean = false,
) {
    val activeGlobalModel: String
        get() = if (useCustomModel && customModelId.isNotBlank()) customModelId.trim() else selectedModel

    val language: AppLanguage
        get() = AppLanguage.fromCode(appLanguage)

    fun effectiveModelFor(moduleKey: String): String {
        val override = moduleModelOverrides[moduleKey]
        return if (!override.isNullOrBlank()) override else activeGlobalModel
    }

    val hasApiKey: Boolean get() = apiKey.isNotBlank()
}

data class HackItem(
    val id: String,
    val category: String,
    val title: String,
    val oneLiner: String,
    val whyItWorks: String,
    val apply30s: String,
    val isAiGenerated: Boolean = false,
)

data class HardmaxxTech(
    val id: String,
    val title: String,
    val area: String,
    val duration: String,
    val frequency: String,
    val timeline: String,
    val risk: String,
    val riskLevel: String,
    val rampWarning: String?,
    val steps: List<String>,
    val realisticTable: List<Pair<String, String>>,
    val fallback: String,
    val hasDiagram: Boolean = false,
)

data class InstantFix(
    val id: String,
    val title: String,
    val seconds: Int,
    val instruction: String,
    val effect: String,
    val iconName: String,
)

data class ExerciseItem(
    val name: String,
    val sets: String,
    val reps: String,
    val rest: String,
    val formCue: String,
    val homeVariant: String,
    val videoQuery: String,
)

data class WorkoutDay(
    val dayTitle: String,
    val focus: String,
    val exercises: List<ExerciseItem>,
)

data class OutfitFormula(
    val occasion: String,
    val title: String,
    val top: String,
    val bottom: String,
    val shoes: String,
    val layer: String,
)

enum class TanShade(
    val displayName: String,
    val swatchHex: Long,
    val highlightHex: Long,
    val bestFor: String,
    val finishNote: String,
) {
    GOLDEN(
        displayName = "Golden",
        swatchHex = 0xFFC59B57,
        highlightHex = 0xFFE8C984,
        bestFor = "Cool or Neutral undertones",
        finishNote = "Soft honey warmth that keeps redness low and avoids looking muddy.",
    ),
    BRONZE(
        displayName = "Bronze",
        swatchHex = 0xFF9A6638,
        highlightHex = 0xFFC88E56,
        bestFor = "Olive or deeper Neutral undertones",
        finishNote = "Rich toasted depth with balanced brown undertones — skip heavy orange bases.",
    ),
    WARM(
        displayName = "Warm",
        swatchHex = 0xFFB87943,
        highlightHex = 0xFFDFA36A,
        bestFor = "Warm or Golden-Neutral undertones",
        finishNote = "Sun-kissed amber finish that blends smoothly into warm skin tones.",
    );

    companion object {
        fun fromName(name: String): TanShade =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) || it.displayName.equals(name, ignoreCase = true) }
                ?: GOLDEN
    }
}

enum class TanProductType(val label: String, val shortNote: String) {
    SELF_TANNER("Self-Tanner", "Mousse / foam / drops · 4–7 day wear"),
    GRADUAL_LOTION("Gradual Lotion", "Buildable daily moisturizer · beginner friendly"),
    BRONZER("Wash-Off Bronzer", "Instant tint · washes off with soap & water"),
    ;

    companion object {
        fun fromName(name: String): TanProductType =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) || it.label.equals(name, ignoreCase = true) }
                ?: GRADUAL_LOTION
    }
}
