package com.example.data

enum class ConditionFeature(
    val key: String,
    val title: String,
    val visibleCriteria: String,
    val defaultCurrent: Float,
    val defaultPotential: Float,
    val realisticTimeRange: String,
    val specialistType: String,
    val specialistWarning: String,
    val homeCareSteps: List<String>,
    val budgetProductTypes: List<String>,
) {
    EYES(
        key = "eyes",
        title = "Eyes",
        visibleCriteria = "Under-eye darkness, puffiness, redness",
        defaultCurrent = 6.0f,
        defaultPotential = 8.0f,
        realisticTimeRange = "1–4 weeks (puffiness faster, darkness slower)",
        specialistType = "Dermatologist or eye specialist",
        specialistWarning = "See an eye specialist/dermatologist for pain, discharge, sudden vision changes, or persistent redness/swelling.",
        homeCareSteps = listOf(
            "7.5–8 hours consistent sleep with head slightly elevated if morning puffiness happens.",
            "Chilled clean spoon or damp cool compress under eyes for 2 minutes in the morning.",
            "Gentle screen breaks (20-20-20 rule) and steady water intake.",
            "Avoid rubbing eyelids harshly when removing sunscreen or cleanser.",
        ),
        budgetProductTypes = listOf(
            "Fragrance-free hydrating eye gel (caffeine or glycerin)",
            "Preservative-free lubricating eye drops (if eyes look dry/red)",
            "Gentle mineral/broad-spectrum SPF 30+ worn around orbital bone",
        ),
    ),
    EYEBROWS(
        key = "eyebrows",
        title = "Eyebrows",
        visibleCriteria = "Density, shape, grooming",
        defaultCurrent = 6.5f,
        defaultPotential = 8.2f,
        realisticTimeRange = "2–12 weeks (grooming immediate, fullness takes longer)",
        specialistType = "Dermatologist",
        specialistWarning = "See a dermatologist for sudden patchy hair loss, flaking/itching rashes, bleeding, or swelling.",
        homeCareSteps = listOf(
            "Brush hairs upward and outward with a clean spoolie for 15 seconds daily.",
            "Avoid over-plucking; remove only obvious stray hairs outside your natural line.",
            "Optional thin swipe of plain castor oil or petroleum jelly at night (keep out of eyes).",
            "Rinse eyebrow skin gently during face wash to avoid buildup.",
        ),
        budgetProductTypes = listOf(
            "Spoolie brush + small blunt-tip grooming scissors",
            "Clear brow gel (fragrance-free, gentle hold)",
            "Simple petroleum jelly or lightweight conditioning oil",
        ),
    ),
    TEETH(
        key = "teeth",
        title = "Teeth",
        visibleCriteria = "Shade, stains, gum care",
        defaultCurrent = 6.0f,
        defaultPotential = 8.0f,
        realisticTimeRange = "2–6 weeks (surface stains lift gradually)",
        specialistType = "Dentist",
        specialistWarning = "See a dentist right away for tooth pain, gum bleeding, swelling, sensitivity, loose teeth, or sudden dark spots.",
        homeCareSteps = listOf(
            "Brush softly for 2 minutes twice daily along the gumline using a soft-bristle brush.",
            "Floss or use interdental cleaners gently once every night.",
            "Rinse mouth with plain water after chai, coffee, or acidic foods.",
            "Replace your toothbrush every 3 months (or sooner if bristles fray).",
        ),
        budgetProductTypes = listOf(
            "Soft-bristle toothbrush (manual or basic electric)",
            "Standard fluoride toothpaste (low-abrasion / sensitive whitening type)",
            "Waxed dental floss or interdental brushes + alcohol-free fluoride rinse",
        ),
    ),
    LIPS(
        key = "lips",
        title = "Lips",
        visibleCriteria = "Dryness, colour, hydration",
        defaultCurrent = 6.0f,
        defaultPotential = 8.2f,
        realisticTimeRange = "3 days – 3 weeks",
        specialistType = "Dermatologist or dentist",
        specialistWarning = "See a dermatologist/doctor for painful cracks, bleeding, blisters, persistent swelling, or sudden color changes.",
        homeCareSteps = listOf(
            "Stop licking or picking dry flakes — saliva dries lips faster.",
            "Apply a thin layer of plain moisture seal right after washing your face and before bed.",
            "Stay hydrated and rinse salty/spicy residue off lips after meals.",
            "Pat gently with a damp soft cloth once or twice a week instead of harsh scrubs.",
        ),
        budgetProductTypes = listOf(
            "Fragrance-free plain petroleum jelly or ceramide lip balm",
            "SPF 30+ lip balm for daytime outdoors",
        ),
    ),
    SKIN(
        key = "skin",
        title = "Skin",
        visibleCriteria = "Clarity, texture, oiliness",
        defaultCurrent = 6.0f,
        defaultPotential = 8.3f,
        realisticTimeRange = "4–12 weeks (barrier calm in 1–2w, texture/marks slower)",
        specialistType = "Dermatologist",
        specialistWarning = "See a dermatologist for painful cysts, bleeding/changing moles, sudden severe rashes, spreading redness, or scarring acne.",
        homeCareSteps = listOf(
            "Wash face gently twice daily with lukewarm water (never scrub hot or harsh).",
            "Change pillowcase every 3–4 days and keep phone screen clean.",
            "Avoid picking/squeezing blemishes; keep routine consistent before adding new items.",
            "Manage oil with blotting paper or plain water rinse mid-day rather than over-washing.",
        ),
        budgetProductTypes = listOf(
            "Gentle fragrance-free foaming or cream cleanser",
            "Lightweight non-comedogenic gel moisturizer (ceramides/niacinamide)",
            "Broad-spectrum SPF 30–50 sunscreen every morning",
        ),
    ),
    HAIR(
        key = "hair",
        title = "Hair",
        visibleCriteria = "Scalp cleanliness, hydration, frizz & breakage, tidy styling",
        defaultCurrent = 6.2f,
        defaultPotential = 8.0f,
        realisticTimeRange = "2–12 weeks (frizz/grooming fast, breakage recovery slower)",
        specialistType = "Dermatologist",
        specialistWarning = "See a dermatologist for scalp pain, bleeding/scabs, sudden patchy shedding, or persistent severe itching.",
        homeCareSteps = listOf(
            "Wash scalp gently with lukewarm water and rinse conditioner cleanly from lengths.",
            "Pat dry with a soft cotton T-shirt or microfiber towel — avoid rough rubbing.",
            "Keep heat styling low/occasional and avoid tight pulling styles.",
            "Schedule regular tiny trims to clear split/dry ends.",
        ),
        budgetProductTypes = listOf(
            "Gentle sulfate-balanced shampoo matched to oily vs dry scalp",
            "Basic hydrating conditioner (mid-lengths to ends only)",
            "Wide-tooth comb + matte water-based styling cream/clay if needed",
        ),
    ),
    BEARD(
        key = "beard",
        title = "Beard",
        visibleCriteria = "Evenness, clean trim line, softness, skin underneath",
        defaultCurrent = 6.2f,
        defaultPotential = 8.0f,
        realisticTimeRange = "1–6 weeks (clean trim instant, softness/skin calm in 2–4w)",
        specialistType = "Dermatologist",
        specialistWarning = "See a dermatologist for painful ingrown bumps, pus, bleeding irritation, or persistent scaly patches underneath.",
        homeCareSteps = listOf(
            "Cleanse beard and skin underneath daily with gentle face wash and lukewarm water.",
            "Comb hairs downward and keep a clean, natural neckline above the Adam's apple.",
            "Pat dry cleanly and moisturize skin beneath to prevent dryness/beardruff.",
            "Use a clean guard length matching your natural density instead of chasing uneven patches.",
        ),
        budgetProductTypes = listOf(
            "Basic trimmer with adjustable mm guards + small beard comb",
            "Lightweight fragrance-free beard oil or simple moisturizer",
            "Gentle non-irritating face wash (doubles as beard cleanser)",
        ),
    );

    companion object {
        fun fromKey(key: String): ConditionFeature =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: SKIN
    }
}

object FeatureConditionData {
    const val ESTIMATE_DISCLAIMER =
        "Estimate only from a photo and lighting — not a medical or dental diagnosis. Scores cover visible, changeable condition only, never attractiveness or overall face value."

    const val SPECIALIST_BANNER =
        "See a dentist or dermatologist for pain, bleeding, swelling, persistent irritation, sudden changes, or any serious problem."

    fun byKey(key: String): ConditionFeature = ConditionFeature.fromKey(key)
}
