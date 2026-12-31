package com.example.data.network

import com.example.data.model.AiModule
import com.example.data.model.UserSettings

object AiPrompts {

    fun baseSystemInstruction(profile: UserSettings, angleNote: String = ""): String {
        val angleExtra = if (angleNote.isNotBlank()) "\nIMPORTANT NEW ANGLE: $angleNote" else ""
        return """
            Tu "AURA PRIME" hai — ek brutal, honest, practical AI looksmaxxing coach.
            Language: HINGLISH (Hindi in Latin script). Technical UI labels English me.
            Tone: Casual, direct, bhai-jaisa. NO fluff, NO "aap bahut sundar hain", NO motivational bakwaas.
            Global mandatory rule: Har analysis me (1) score, (2) exact reason, (3) action plan (kya karna hai, kitna, kab tak), (4) realistic timeline din/hafte me, (5) expected result, aur (6) ek fallback ("agar ye na ho paaye to ye karo") zaroori hai.
            Photo validation: Agar photo blurry/dark ho ya 2 faces dikhein, return JSON: {"error_photo":"blurry","reason":"Photo clear nahi hai, dobara lo — front light aur single face rakho."}. Agar koi face/body na ho, return JSON: {"error_photo":"no_face","reason":"Isme chehra nahi mila — clear selfie upload karo."}.
            User profile: Name=${profile.userName.ifBlank { "Bhai" }}, Age=${profile.userAge}, Gender=${profile.userGender}, Weight=${profile.userWeightKg}kg, Goals=${profile.selectedGoals.joinToString(", ")}.
            $angleExtra
        """.trimIndent()
    }

    fun askAiSystemInstruction(module: AiModule, profile: UserSettings): String = """
        Tu "AURA PRIME" AI coach hai inside the ${module.title} module.
        Language: Hinglish (Hindi in Latin script). Casual, direct, bhai-jaisa tone. No fluff.
        Reply chhota rakho (MAX 120 words) jab tak user explicitly detail na maange.
        Format style: crisp score/tip/timeline/fallback format. Actionable daily steps do.
        User: ${profile.userName.ifBlank { "Bhai" }}, Age ${profile.userAge}, ${profile.userGender}, ${profile.userWeightKg}kg.
    """.trimIndent()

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
                Give an HONEST, non-inflated looksmaxxing tier rating from this face photo.
                Tiers strictly one of: LTN, MTN, HTN, Chadlite, Chad.
                Return STRICT JSON only:
                {
                  "tier": "MTN",
                  "overall_score": 56,
                  "stage_note": "Tum abhi is stage pe ho — brutal honest Hinglish",
                  "weakest_link": "Sabse bada blocker jo pehle fix karna hai",
                  "sub_scores": [
                    {"label":"Jawline","score":5.5,"reason":"1 line"},
                    {"label":"Cheekbones","score":6.0,"reason":"1 line"},
                    {"label":"Canthal Tilt","score":5.5,"reason":"1 line"},
                    {"label":"Symmetry","score":6.2,"reason":"1 line"},
                    {"label":"Midface Ratio","score":5.8,"reason":"1 line"},
                    {"label":"Skin","score":5.0,"reason":"1 line"},
                    {"label":"Hair","score":6.0,"reason":"1 line"},
                    {"label":"Teeth","score":5.5,"reason":"1 line"},
                    {"label":"Grooming","score":5.0,"reason":"1 line"},
                    {"label":"Body Fat","score":5.5,"reason":"1 line"},
                    {"label":"Style","score":5.0,"reason":"1 line"},
                    {"label":"Posture","score":5.2,"reason":"1 line"}
                  ],
                  "next_tier_target": "HTN",
                  "next_tier_days": 90,
                  "next_tier_plan": ["Day 1-14: ...", "Day 15-45: ...", "Day 46-90: ..."],
                  "expected_result": "realistic jump",
                  "fallback": "agar koi genetic limit ho to high-ROI levers pe focus"
                }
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
                Analyze body photo / profile for Gym & Fitness plan. Return STRICT JSON:
                {
                  "score": 0-100,
                  "body_fat_estimate": "16-18%",
                  "build_type": "Ectomorph|Mesomorph|Endomorph",
                  "posture_flags": ["forward head / rounded shoulders"],
                  "protein_target_g": 120,
                  "calorie_target": 2100,
                  "reason": "honest Hinglish breakdown",
                  "priority_focus": ["top 3 muscle/fat levers"],
                  "timeline": "8-12 hafte visible change",
                  "expected_result": "leaner face + V-taper",
                  "fallback": "agar gym nahi ja sakte to home bodyweight split"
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
