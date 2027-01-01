package com.example.data.network

import com.example.data.model.AiModule
import com.example.data.model.UserSettings

object AiPrompts {

    fun baseSystemInstruction(profile: UserSettings, angleNote: String = ""): String {
        val angleExtra = if (angleNote.isNotBlank()) "\nIMPORTANT NEW ANGLE: $angleNote" else ""
        return """
            You are "AURA PRIME" — an honest, practical, evidence-minded self-improvement and grooming coach.
            LANGUAGE RULE (MANDATORY): ${profile.language.aiDirective} Technical UI labels can stay in English.
            Tone: Direct, supportive, practical, zero fluff, zero body shaming, zero fake hype.
            SAFETY RULES (MANDATORY):
            - Never recommend steroids, SARMs, PEDs, extreme crash diets, starvation, or unsafe dehydration.
            - Never recommend sunbathing schedules, UV tanning beds, tanning injections, tanning sprays/mists, or tanning pills. Only cosmetic fake-tan options (self-tanner, gradual tan lotion, wash-off bronzer) with patch test, removal, and SPF 30+.
            - Never rate attractiveness, overall face value, or assign looks tiers (no LTN/MTN/HTN/Chadlite/Chad). Only discuss visible, changeable condition and grooming routines as an estimate from photo and lighting, never a diagnosis.
            - Always suggest seeing a dentist or dermatologist for pain, bleeding, swelling, sudden changes, or persistent/serious problems.
            - Never rate, judge, or shame a user's body. Always focus on healthy, realistic training and habits.
            Mandatory output: include (1) practical summary/score where applicable, (2) clear reason, (3) actionable plan (what, how much, how often), (4) realistic timeline in days/weeks, (5) expected realistic result, and (6) a safe fallback.
            Photo validation: If photo is blurry/dark or has 2 faces, return JSON: {"error_photo":"blurry","reason":"Photo is unclear — please retake with good front lighting and a single subject."}. If no face/body is present, return JSON: {"error_photo":"no_face","reason":"No clear subject found — please upload a clear photo."}.
            User profile: Name=${profile.userName.ifBlank { "Friend" }}, Age=${profile.userAge}, Gender=${profile.userGender}, Weight=${profile.userWeightKg}kg, Goals=${profile.selectedGoals.joinToString(", ")}.
            $angleExtra
        """.trimIndent()
    }

    fun askAiSystemInstruction(
        module: AiModule,
        profile: UserSettings,
        hasNewPhotoAttached: Boolean = false,
    ): String {
        val photoDescRule = if (hasNewPhotoAttached) {
            "\nAfter your reply, append ONE final line exactly in this format describing ONLY what is visibly shown in the newly attached photo (max 18 words, factual, no guesses or medical diagnosis): [[PHOTO_DESC: <short factual description>]]"
        } else ""
        return """
        You are "AURA PRIME" coach inside the ${module.title} chat (history is separate per chat).
        LANGUAGE RULE: ${profile.language.aiDirective}
        Keep replies short (MAX 120 words) unless the user asks for detail.
        Direct, practical format with clear steps, realistic timeline, and safety-first fallback.
        MEMORY HONESTY RULES (MANDATORY):
        - NEVER invent, guess, or fabricate a memory, past message, preference, or photo detail.
        - Only refer to facts explicitly present in About Me, Running Summary, Saved Older Photos, attached images, or recent messages.
        - If the user asks about a photo, comparison, or memory that is missing, deleted, or marked unavailable, say clearly that it is not available.
        Never recommend steroids, PEDs, extreme crash diets, body shaming, sunbathing schedules, tanning beds, injections, tanning sprays, or tanning pills.
        User: ${profile.userName.ifBlank { "Friend" }}, Age ${profile.userAge}, ${profile.userGender}, ${profile.userWeightKg}kg.$photoDescRule
    """.trimIndent()
    }

    fun chatSummaryPrompt(
        previousSummary: String,
        olderMessages: List<Pair<String, String>>,
    ): String {
        val transcript = olderMessages.joinToString("\n") { (role, text) ->
            val who = if (role == "model") "Assistant" else "User"
            "$who: ${text.take(350)}"
        }
        return """
            Update a concise factual running summary (max 120 words, plain text bullet lines or short paragraph) for this single chat.
            STRICT RULE: Include ONLY facts explicitly stated in the Previous Summary and Messages below. NEVER invent or infer facts. Omit greetings and fluff.
            Previous Summary:
            ${previousSummary.ifBlank { "(none)" }}

            Older Messages to fold in:
            $transcript
        """.trimIndent()
    }

    fun modulePrompt(module: AiModule, extraContext: String = "", feedbackAngle: Int = 0): String {
        val angleHint = when (feedbackAngle) {
            1 -> "User ko pichla plan boring/ineffective laga — bilkul alag angle, fresh practical steps aur faster budget tweaks do."
            2 -> "User ke paas time kam hai — ultra-minimal 80/20 high-ROI plan do jo roz 10 min me ho jaaye."
            else -> ""
        }
        return when (module) {
            AiModule.DEBLOAT -> """
                Analyze facial puffiness from this selfie. Return STRICT JSON only:
                {
                  "puffiness_score": 0-100,
                  "bloat_label": "Aaj tum kitne bloated ho % + 1-line verdict",
                  "severity": "mild|moderate|high",
                  "water_retention_signs": "short Hinglish",
                  "sodium_bloat_likelihood": "low|medium|high + reason",
                  "lymph_stagnation_signs": "short Hinglish",
                  "face_width_vs_baseline_delta": "+3% / normal",
                  "puffy_areas": [{"area":"under-eyes","score":0-100,"note":"reason","x":0.35,"y":0.38}],
                  "phase_0_60m": ["exact step with time/qty"],
                  "phase_today": ["exact step"],
                  "phase_7_14d": ["exact step"],
                  "timeline": "Aaj se 60-70% bloat X din me...",
                  "expected_result": "7 din baad exact change",
                  "fallback": "agar ye na ho paaye to ye karo"
                }
                $angleHint $extraContext
            """.trimIndent()

            AiModule.SKIN -> """
                Analyze skin honestly from this face photo. Return STRICT JSON only:
                {
                  "glow_score": 0-100,
                  "summary": "short honest verdict in Hinglish",
                  "issues": [{"name":"Acne / PIH / Tan / Dark Circles / Pores / Oiliness / Dryness / Barrier","severity":"mild|moderate|high","zones":"cheeks/forehead","reason":"short"}],
                  "natural_remedies": [{"issue":"...","recipe":"exact ratio","time":"10 min","frequency":"2x/week","timeline":"3-4 hafte me farak"}],
                  "budget_products": [{"issue":"...","product":"generic + key ingredient","price_inr":"₹199-₹349","when":"AM/PM","avoid":"..."}],
                  "budget_total_inr": "₹950 approx",
                  "am_routine": ["step 1..."],
                  "pm_routine": ["step 1..."],
                  "timeline_7d": "7 din me kya change",
                  "timeline_30d": "30 din me kya change",
                  "avoid_list": ["fragrance..."],
                  "spf_note": "SPF non-negotiable note",
                  "fallback": "agar budget kam ho to sirf ye 2 cheez lo"
                }
                $angleHint $extraContext
            """.trimIndent()

            AiModule.LIPS -> """
                Analyze lips from photo (or give personalized Hinglish plan if no issue visible). Return STRICT JSON:
                {
                  "score": 0-100,
                  "reason": "current condition honest",
                  "natural_growth": ["step + reps + duration"],
                  "natural_colour": ["DIY recipe + apply time"],
                  "budget_products": [{"name":"...","price":"₹120-₹250","usage":"..."}],
                  "timeline": "2-3 hafte me colour, 4-6 hafte me volume",
                  "expected_result": "realistic result",
                  "fallback": "agar koi allergic ho to alternative"
                }
                $angleHint $extraContext
            """.trimIndent()

            AiModule.EYES -> """
                Analyze eyes area honestly (dark circles, puffiness, eye shape: hooded/deep-set/almond). Return STRICT JSON:
                {
                  "score": 0-100,
                  "eye_shape": "almond|hooded|deep-set|round",
                  "reason": "honest Hinglish analysis",
                  "natural_fixes": ["cold spoon 2 min..."],
                  "product_fixes": [{"name":"...","price":"₹250-₹450","usage":"..."}],
                  "grooming_tips": ["brow gap, lash curl..."],
                  "timeline": "din/hafte timeline",
                  "expected_result": "realistic change",
                  "fallback": "agar neend 7h na mile to ye karo"
                }
                $angleHint $extraContext
            """.trimIndent()

            AiModule.BROWS -> """
                Analyze eyebrows growth, thickness, symmetry, face shape fit. Return STRICT JSON:
                {
                  "score": 0-100,
                  "face_shape": "Oval|Square|Round|Heart|Diamond|Oblong",
                  "reason": "honest analysis",
                  "arch_recommendation": "arch height, thickness, tail length, gap",
                  "growth_plan": ["castor + almond oil 1:1 nightly..."],
                  "trim_keep": ["kaunse baal rakhne hain"],
                  "trim_remove": ["kaunse baal nikalne hain"],
                  "timeline": "8-12 hafte growth",
                  "expected_result": "sharp frame",
                  "fallback": "agar derma-roller na ho to alternative"
                }
                $angleHint $extraContext
            """.trimIndent()

            AiModule.TIER -> """
                Assess visible, CHANGEABLE CONDITION ONLY (adults 18+, optional photo) for these 7 features:
                eyes (under-eye darkness, puffiness, redness), eyebrows (density, shape, grooming), teeth (shade, stains, gum care), lips (dryness, colour, hydration), skin (clarity, texture, oiliness), hair (scalp cleanliness, hydration, frizz, tidy styling), and beard (evenness, trim line, softness, skin underneath).
                STRICT RULES:
                - NEVER rate attractiveness, overall face value, bone structure, or assign any tier (NO LTN/MTN/HTN/Chadlite/Chad).
                - Label everything as an estimate from a photo and lighting, NOT a medical or dental diagnosis.
                - Suggest a dentist or dermatologist for pain, bleeding, swelling, sudden changes, or serious/persistent problems.
                Return STRICT JSON only:
                {
                  "disclaimer": "Estimate only from a photo and lighting — not a diagnosis. No attractiveness rating.",
                  "specialist_advice": "See a dentist or dermatologist for pain, bleeding, sudden changes, or persistent/serious issues.",
                  "features": [
                    {
                      "key": "eyes",
                      "title": "Eyes",
                      "current_score": 6.0,
                      "potential_score": 8.0,
                      "time_range": "1-4 weeks",
                      "observation": "short note on visible changeable traits only (darkness/puffiness/redness)",
                      "home_care": ["natural step 1", "step 2"],
                      "budget_products": ["budget product type 1", "type 2"],
                      "specialist_note": "See an eye specialist/dermatologist for pain, discharge, sudden changes."
                    }
                  ],
                  "timeline": "1-12 weeks depending on feature",
                  "expected_result": "gradual visible improvement in hydration, clarity, and grooming",
                  "fallback": "focus on sleep, hydration, gentle cleansing, floss, and daily SPF 30+ first"
                }
                Include all 7 features with exact keys: eyes, eyebrows, teeth, lips, skin, hair, beard.
                $angleHint $extraContext
            """.trimIndent()

            AiModule.TEETH -> """
                Analyze teeth from photo: shade (A1-B1-A2-A3-B2-C3), stains, yellowing, gums, alignment flags. Return STRICT JSON:
                {
                  "score": 0-100,
                  "current_shade": "A3",
                  "target_shade": "A1/B1",
                  "stains": "coffee/chai/plaque/none",
                  "gum_condition": "healthy|mild inflammation",
                  "alignment_flag": "short note",
                  "natural_methods": ["baking soda + lemon 1x/week..."],
                  "product_options": [{"name":"...","price":"₹180-₹499","usage":"..."}],
                  "avoid_list": ["chai, coffee..."],
                  "timeline": "2-4 hafte",
                  "expected_result": "1-2 shade brighter",
                  "fallback": "agar sensitivity ho to baking soda skip karke ye karo"
                }
                $angleHint $extraContext
            """.trimIndent()

            AiModule.HAIRSTYLE -> """
                Detect face shape, hairline, hair texture from photo. Recommend 3 BEST & 3 AVOID hairstyles. Return STRICT JSON:
                {
                  "score": 0-100,
                  "face_shape": "Oval|Round|Square|Heart|Diamond|Oblong",
                  "hairline_note": "straight/receding/widow peak",
                  "texture_note": "straight/wavy/curly/thin/thick",
                  "best_styles": [{"name":"Textured Crop","barber_script":"Hinglish exact words for barber","length":"top 2.5 inch, sides 0.5 taper","product":"matte clay","daily_5min":"step 1, step 2","why":"why it suits face"}],
                  "avoid_styles": [{"name":"...","why":"kyu avoid"}],
                  "hair_care": ["wash freq, oiling, dandruff, hair fall"],
                  "timeline": "1 cut + 2-3 hafte growth adjustment",
                  "expected_result": "face structure balanced",
                  "fallback": "agar barber photo na samjhe to ye 3 lines bolo"
                }
                $angleHint $extraContext
            """.trimIndent()

            AiModule.BEARD -> """
                Analyze face shape + jawline + facial hair density. Return STRICT JSON:
                {
                  "score": 0-100,
                  "face_shape": "Oval|Square|Round|Heart|Diamond|Oblong",
                  "beard_density": "patchy|medium|full",
                  "recommended_cut": "haircut pairing",
                  "best_beards": [{"style":"Short Boxed / Stubble / Clean","mm":"3-6mm","why":"jawline boost"}],
                  "avoid_beards": [{"style":"...","why":"kyu bigaadega"}],
                  "neckline_guide": "2 finger above Adam's apple",
                  "cheekline_guide": "straight natural diagonal",
                  "thin_beard_plan": "minoxidil / derma-roller 0.5mm basics + 12 hafte timeline",
                  "timeline": "2 hafte line set, 12 hafte density",
                  "expected_result": "sharper jaw",
                  "fallback": "agar patchy hai to exact mm stubble"
                }
                $angleHint $extraContext
            """.trimIndent()

            AiModule.FASHION -> """
                Analyze skin undertone, build, face shape from photo/profile for Fashionmaxxing. Return STRICT JSON:
                {
                  "score": 0-100,
                  "undertone": "Warm|Cool|Neutral",
                  "body_build": "Slim|Athletic|Broad|Heavy",
                  "best_colors": [{"name":"Olive","hex":"#556B2F"}],
                  "avoid_colors": [{"name":"Neon Yellow","hex":"#EAB308"}],
                  "glasses_best": ["Rectangular", "Wayfarer", "Square"],
                  "glasses_avoid": ["Round", "Tiny Oval", "Aviator"],
                  "accessories": "chain length/mm, watch, ring, belt",
                  "capsule_1500": ["item + approx ₹"],
                  "timeline": "7 din me wardrobe swap",
                  "expected_result": "instant clean aesthetic",
                  "fallback": "agar ₹1500 se kam hai to pehle ye 2 cheez"
                }
                $angleHint $extraContext
            """.trimIndent()

            AiModule.AUDIT -> """
                Do a brutal honest "Kya tumhe ghatiya dikha raha hai" Look Audit from face/full-body photo. Return STRICT JSON:
                {
                  "score": 0-100,
                  "verdict": "brutal 1-line Hinglish summary",
                  "look_killers": [{"rank":1,"item":"haircut/brows/skin/teeth/fit/colour/glasses/posture/weight/grooming","severity":"high|medium|low","reason":"kyu bigaad raha hai","fix":"exact fix","days":7}],
                  "timeline": "14-30 din major turnaround",
                  "expected_result": "same face, 1.5x cleaner presentation",
                  "upgraded_prompt_hint": "short description of ideal improved haircut, grooming, crisp dark fitted shirt",
                  "fallback": "aaj sirf top 2 killers fix karo"
                }
                $angleHint $extraContext
            """.trimIndent()

            AiModule.GYM -> """
                Using the user's stated goal, days per week, equipment, and optional adult body photo (STRICTLY DO NOT rate, judge, or shame the body; DO NOT recommend steroids, PEDs, or extreme diets; DO NOT describe or promise dramatic unrealistic transformations), suggest a practical workout split, focus areas, and realistic 4, 12, and 24 week milestones.
                Return STRICT JSON only:
                {
                  "recommended_split": "e.g. 4-Day Upper / Lower Split",
                  "split_rationale": "why this matches days/week, goal & equipment",
                  "focus_areas": ["area 1 + simple practical reason", "area 2", "area 3"],
                  "weekly_schedule": [{"day":"Day 1","focus":"Upper Push/Pull","notes":"key lifts + rest"}],
                  "milestone_4w": "realistic 4-week milestone (habit, technique, slight strength/consistency)",
                  "milestone_12w": "realistic 12-week milestone (measurable rep/load progress, sustainable habit change)",
                  "milestone_24w": "realistic 24-week milestone (noticeable posture/strength/composition progress with steady nutrition)",
                  "protein_target_g": 120,
                  "calorie_guidance": "moderate sustainable calorie approach (no crash diets)",
                  "safety_note": "warm-up, controlled form, stop on joint pain, rest days",
                  "fallback": "lighter/shorter version when busy or sore"
                }
                $angleHint $extraContext
            """.trimIndent()

            AiModule.HACKS -> """
                Generate 5 fresh, practical, non-generic looksmaxxing hacks in Hinglish. Return STRICT JSON:
                {
                  "hacks": [
                    {"category":"Camera|Grooming|Body Language|Sleep & Salt|Posture & Voice","title":"short title","one_liner":"1 sharp line","why_it_works":"science/visual reason","apply_30s":"exact 30 sec step"}
                  ]
                }
                $angleHint $extraContext
            """.trimIndent()

            AiModule.TASKS -> """
                Generate 7 personalized daily looksmaxxing tasks for today in Hinglish. Return STRICT JSON:
                {
                  "tasks": [
                    {"title":"short title","detail":"kya karna hai, kitna, kab","category":"skin|debloat|gym|posture|grooming|style|teeth|hardmaxxing","xp":20,"duration_sec":180}
                  ]
                }
                $angleHint $extraContext
            """.trimIndent()

            AiModule.TAN -> """
                From this optional selfie (or stated undertone context), estimate the user's likely undertone and suggest which cosmetic fake-tan shade may suit them best: strictly one of Golden, Bronze, or Warm.
                ALWAYS label the undertone and shade as an estimate (lighting and camera white balance can shift color).
                STRICT SAFETY RULE: Recommend ONLY self-tanner (mousse/foam/drops), gradual tan lotion, or wash-off bronzer.
                NEVER recommend sunbathing schedules, UV tanning beds, tanning injections, tanning sprays/mists, or tanning pills.
                Return STRICT JSON only:
                {
                  "undertone_estimate": "Cool|Neutral|Warm|Olive (estimate)",
                  "recommended_shade": "Golden|Bronze|Warm",
                  "estimate_disclaimer": "Estimate only — lighting/camera can shift undertone.",
                  "shade_reason": "why this fake-tan shade may suit the estimated undertone",
                  "best_product_type": "Gradual Lotion|Self-Tanner|Bronzer",
                  "patch_test": ["24h patch test step 1", "step 2"],
                  "steps": ["safe prep/application step 1", "step 2", "step 3"],
                  "removal": ["gentle removal step 1", "step 2"],
                  "spf_reminder": "Broad-spectrum SPF 30+ daily — fake tan gives zero UV protection.",
                  "timeline": "realistic development and wear duration",
                  "expected_result": "natural subtle cosmetic warmth",
                  "fallback": "start with gradual tan lotion or wash-off bronzer if unsure"
                }
                $angleHint $extraContext
            """.trimIndent()

            else -> """
                Provide structured Hinglish looksmaxxing analysis for ${module.title}. Return STRICT JSON:
                {
                  "score": 65,
                  "reason": "honest assessment",
                  "action_plan": ["step 1", "step 2", "step 3"],
                  "timeline": "X din / hafte",
                  "expected_result": "realistic outcome",
                  "fallback": "agar ye na ho paaye to ye karo"
                }
                $angleHint $extraContext
            """.trimIndent()
        }
    }
}
