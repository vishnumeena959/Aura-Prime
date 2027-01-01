package com.example.data

import com.example.data.model.TanProductType
import com.example.data.model.TanShade

data class TanProductGuide(
    val type: TanProductType,
    val title: String,
    val bestFor: String,
    val wearTime: String,
    val patchTest: List<String>,
    val applicationSteps: List<String>,
    val removalSteps: List<String>,
    val cautionNote: String,
)

data class UndertoneEstimate(
    val undertone: String,
    val suggestedShade: TanShade,
    val explanation: String,
)

object TanStudioData {

    val undertoneOptions: List<UndertoneEstimate> = listOf(
        UndertoneEstimate(
            undertone = "Cool",
            suggestedShade = TanShade.GOLDEN,
            explanation = "Light golden/violet-balanced self-tanners help neutralize pinkness and look natural instead of orange.",
        ),
        UndertoneEstimate(
            undertone = "Neutral",
            suggestedShade = TanShade.GOLDEN,
            explanation = "Golden is the safest starting point; warm or subtle bronze works too if you prefer slightly deeper tone.",
        ),
        UndertoneEstimate(
            undertone = "Warm",
            suggestedShade = TanShade.WARM,
            explanation = "Warm amber-toned formulas mirror your natural undertone for an even, low-streak transition.",
        ),
        UndertoneEstimate(
            undertone = "Olive",
            suggestedShade = TanShade.BRONZE,
            explanation = "Bronze or olive-based shades blend cleanly with subtle greenish/neutral undertones without looking brassy.",
        ),
    )

    val productGuides: List<TanProductGuide> = listOf(
        TanProductGuide(
            type = TanProductType.GRADUAL_LOTION,
            title = "Gradual Tan Lotion",
            bestFor = "Beginners, subtle color build, lowest streak risk",
            wearTime = "Builds over 2–4 days · lasts 3–5 days",
            patchTest = listOf(
                "Apply a pea-sized amount behind your ear or inner forearm.",
                "Leave on for 24 hours without washing that spot.",
                "Check for redness, itching, swelling, or irritation before wider use.",
            ),
            applicationSteps = listOf(
                "Exfoliate gently 24 hours before; shave at least 12–24 hours earlier.",
                "Apply a thin, even layer over clean, dry skin — go lightly on elbows, knees, ankles, and wrists.",
                "Wash palms and between fingers thoroughly with soap immediately after applying.",
                "Wait 10–15 minutes before dressing so it does not transfer to fabric.",
                "Repeat every 1–2 days until you reach your target shade, then maintain 2x/week.",
            ),
            removalSteps = listOf(
                "Soak in a warm shower for 5–10 minutes to soften the outer skin layer.",
                "Massage gently with a damp washcloth or mild exfoliating scrub — do not scrub raw.",
                "Moisturize generously afterwards to keep skin fading evenly.",
            ),
            cautionNote = "Gradual lotion offers ZERO UV protection. Always layer broad-spectrum SPF 30+ every morning.",
        ),
        TanProductGuide(
            type = TanProductType.SELF_TANNER,
            title = "Self-Tanner (Mousse / Drops)",
            bestFor = "Even 4–7 day faux glow; face drops mix into moisturizer",
            wearTime = "Develops in 4–8 hours · lasts 4–7 days",
            patchTest = listOf(
                "Dab a small amount on the inner arm or behind the ear.",
                "Let it develop for 24 hours and check for any stinging, rash, or excess dryness.",
                "Avoid applying over broken, sunburned, or irritated skin.",
            ),
            applicationSteps = listOf(
                "Exfoliate gently 24 hours prior; keep skin completely free of oil, deodorant, and perfume.",
                "Lightly moisturize dry zones only (knuckles, wrists, elbows, ankles, knees, hairline).",
                "For body mousse, use a tanning mitt in long sweeping strokes; for face drops, mix 1–3 drops into moisturizer.",
                "Blend lightly over hairline, jawline, and down the neck so edges disappear smoothly.",
                "Wash hands immediately (even after using a mitt) and rinse guide color after the bottle's stated time.",
                "Pat dry gently and avoid heavy sweating for the first 8 hours.",
            ),
            removalSteps = listOf(
                "Soften skin with a light body oil or oil-based cleanser for 10–15 minutes before showering.",
                "Take a warm bath/shower and use an exfoliating mitt with gentle circular pressure.",
                "For stubborn spots around wrists or ankles, apply a gentle tan-remover foam or repeat oil + warm cloth the next day.",
                "Finish with a fragrance-free moisturizer.",
            ),
            cautionNote = "Keep foam/mousse away from eyes, lips, and nostrils. Self-tanners do NOT block UV rays — wear SPF 30+ daily.",
        ),
        TanProductGuide(
            type = TanProductType.BRONZER,
            title = "Wash-Off Bronzer",
            bestFor = "Instant 1-day warmth for photos/events, zero commitment",
            wearTime = "Instant finish · washes off the same night",
            patchTest = listOf(
                "Swipe a small test line along the jawline or inner forearm.",
                "Wait 15–30 minutes (or a few hours for sensitive skin) to confirm no redness or clogged-pore irritation.",
            ),
            applicationSteps = listOf(
                "Finish your skincare routine and apply broad-spectrum SPF 30+ first; let SPF set for 5–10 minutes.",
                "Use a tiny amount of cream, gel, or powder bronzer on natural shadow/high-point areas (temples, cheekbones, light neck sweep).",
                "Blend edges thoroughly with a damp sponge or fluffy brush under bright natural light.",
                "Avoid rubbing tight collars or white shirts against fresh liquid bronzer.",
            ),
            removalSteps = listOf(
                "Break down the pigment with a gentle cleansing balm, oil cleanser, or micellar water.",
                "Wash with your regular gentle cleanser and lukewarm water.",
                "Pat dry and apply a light moisturizer — do not sleep in wash-off bronzer.",
            ),
            cautionNote = "Bronzer is strictly cosmetic tint and does NOT protect from sunburn or UV damage. Apply SPF 30+ underneath.",
        ),
    )

    val safetyRules: List<String> = listOf(
        "Safe options only: self-tanner (mousse/drops), gradual tan lotion, and wash-off bronzer.",
        "Never use sunbathing schedules, UV tanning beds, tanning injections, tanning sprays/mists, or tanning pills.",
        "Always apply broad-spectrum SPF 30+ every morning (fake tan provides zero UV protection).",
        "Always patch test 24 hours before full use and stop immediately if irritation occurs.",
    )

    fun guideFor(type: TanProductType): TanProductGuide =
        productGuides.firstOrNull { it.type == type } ?: productGuides.first()

    fun progressStageLabel(percent: Int): String = when {
        percent <= 10 -> "Baseline (0–10%)"
        percent <= 39 -> "Subtle Warmth"
        percent <= 74 -> "Building Even Tone"
        percent < 95 -> "Nearly Target Shade"
        else -> "Target Shade Reached"
    }
}
