package com.example.data

import com.example.data.local.DailyTaskEntity
import com.example.data.model.ExerciseItem
import com.example.data.model.HackItem
import com.example.data.model.HardmaxxTech
import com.example.data.model.InstantFix
import com.example.data.model.OutfitFormula
import com.example.data.model.WorkoutDay

object SeedContent {

    val allGoals = listOf(
        "Debloat", "Skin", "Hair", "Beard", "Jawline", "Body", "Style", "Teeth", "Overall glow-up"
    )

    val instantFixes: List<InstantFix> = listOf(
        InstantFix("cold_dunk", "Cold Water Face Dunk", 30, "Ice bowl me chehra 30s dubao (3x 10s reps). Towel se pat dry karo, ragdo mat.", "Bloat down + instant pore tighten & glow", "water"),
        InstantFix("ice_roller", "Ice Cube / Roller Glide", 60, "Clean cloth me ice cube daalo. Jawline aur under-eye se ears ki taraf upar glide karo.", "Lymph drain + sharp cheek contour", "ac"),
        InstantFix("tongue_reset", "Tongue Posture Reset", 45, "Poori tongue palate (roof) pe chipkao, daant halke close, lips relaxed, naak se saans.", "Turant double chin kam, jawline tight", "face"),
        InstantFix("shoulder_open", "Shoulder Roll + Chest Open", 45, "10 backward shoulder rolls, phir scapula neeche-peeche lock. Chin 1cm parallel back.", "Tall frame + dominant posture instantly", "accessibility"),
        InstantFix("camera_setup", "Camera Angle + Light", 60, "Lens 10° eye level se upar rakho, 2x zoom ya door se lo, window front pe ho.", "Lens distortion zero, jaw wider dikhega", "camera"),
        InstantFix("teeth_scrape", "Brush + Tongue Scrape", 120, "2 min gentle brush + copper/steel tongue scraper 5 sweeps. Salt water rinse.", "Clean breath + bright smile boost", "clean"),
        InstantFix("hair_quick", "Hair Quick Set", 90, "Halka paani spray ya dry shampoo roots pe, fingers se upar volume do, blow-dry cool.", "Flat hair se instant lift & volume", "air"),
        InstantFix("cold_spoon", "Under-Eye Cold Spoon", 120, "2 steel spoon fridge me 2 min rakho. Back side under-eye pe 60s each press karo.", "Puffy eyes aur sleepy look turant gayab", "visibility"),
    )

    val hardmaxxProtocols: List<HardmaxxTech> = listOf(
        HardmaxxTech(
            id = "mewing",
            title = "Mewing (Tongue Posture)",
            area = "Palate, Jawline & Submental",
            duration = "Start 30 min → 8h+ daily",
            frequency = "Roz (habitual)",
            timeline = "3–6 mahine",
            risk = "Low (no teeth clench)",
            riskLevel = "LOW",
            rampWarning = null,
            steps = listOf(
                "Tip of tongue front upper teeth ke just peeche ridge pe rakho — teeth ko touch mat karo.",
                "Back third of tongue (NG sound bolte waqt jaisa) roof pe suction ke saath upar chipkao.",
                "Lips gently seal, naak se slow breathing, molars halka rest (no hard clench).",
            ),
            realisticTable = listOf("Week 1–2" to "Submental tight dikhna start (soft tissue lift)", "Month 2–3" to "Breathing habit fix + posture natural", "Month 6+" to "Better jaw definition with low BF%"),
            fallback = "Agar back tongue upar na rahe to 'SING' bolo aur G sound pe hold karke swallow karo.",
            hasDiagram = true,
        ),
        HardmaxxTech(
            id = "bone_smashing",
            title = "Bone Smashing (Micro-Tap)",
            area = "Zygomatic, Brow Ridge, Chin",
            duration = "60–90 sec per zone",
            frequency = "3–4x / week",
            timeline = "6–12 hafte",
            risk = "High (bruising/nerve risk — stop on pain)",
            riskLevel = "HIGH",
            rampWarning = "⚠️ Mandatory 7-din ramp-up: pehle 7 din sirf fingertips se light tap karo. Steel tool direct start mat karo.",
            steps = listOf(
                "Tool: smooth steel spoon back ya rounded wooden handle — zero sharp edges.",
                "Pressure: light rhythmic tapping (3/10 intensity), joint/teeth area avoid.",
                "Session ke turant baad 2 min wrapped ice lagao agar redness aaye.",
            ),
            realisticTable = listOf("Day 1–7" to "Ramp-up skin conditioning only", "Week 4–6" to "Minor tissue awareness", "Week 8–12" to "Subtle effect (genetically capped; pain ho to band)"),
            fallback = "Risk avoid karna hai to iski jagah hard chewing + low body fat (12-14%) pe focus karo — zyada safe aur real ROI.",
        ),
        HardmaxxTech(
            id = "thumb_pulling",
            title = "Thumb Pulling (Maxilla)",
            area = "Upper Palate / Maxilla",
            duration = "3 x 20 sec",
            frequency = "Roz",
            timeline = "4–8 hafte",
            timelineShort(),
            riskLevel = "MEDIUM",
            rampWarning = "Haath clean rakho, nails trimmed. Daanton pe pressure bilkul mat daalo.",
            steps = listOf(
                "Dono thumbs upper hard palate (molar ke beech) pe place karo.",
                "Halka outward + upward push do (20 sec hold), breathe via nose.",
                "30 sec rest karke 3 sets repeat karo.",
            ),
            realisticTable = listOf("Week 1–2" to "Palate awareness + nasal airflow feel", "Week 4–6" to "Easier mewing hold", "Week 8+" to "Marginal posture support only"),
            fallback = "Agar gum soreness aaye to frequency 3x/week pe drop karo.",
        ),
        HardmaxxTech(
            id = "chewing",
            title = "Chewing / Masseter",
            area = "Jawline Width (Masseters)",
            duration = "20 min / din",
            frequency = "4–5x / week",
            timeline = "8–12 hafte",
            risk = "Medium (TMJ click ho to stop)",
            riskLevel = "MEDIUM",
            rampWarning = "First week sirf 10 min karo taaki TMJ/jaw joint overload na ho.",
            steps = listOf(
                "Mastic gum ya hard carrots/peanuts use karo (regular sugar gum pointless).",
                "Dono sides barabar chew karo — asymmetry avoid karne ke liye timer se switch.",
                "Chew ke baad 30s slow jaw stretch + side massage.",
            ),
            realisticTable = listOf("Week 2–4" to "Jaw pump + stamina increase", "Week 6–8" to "Lower third thoda wider", "Week 12+" to "Clear masseter hypertrophy"),
            fallback = "TMJ pain/clicking aaye to immediately stop and switch to tongue posture only.",
        ),
        HardmaxxTech(
            id = "chin_tucks",
            title = "Chin Tucks + Neck Curls",
            area = "Neck Width & Cervical Posture",
            duration = "3 x 15 reps",
            frequency = "Roz (neck curls 3x/wk)",
            timeline = "4–8 hafte",
            risk = "Low",
            riskLevel = "LOW",
            rampWarning = null,
            steps = listOf(
                "Wall ke against back rakho, chin ko straight peeche (double chin pose) pull karo, 3s hold.",
                "Bed edge se head hang karke slow controlled 15 neck curls (no weight first 2 weeks).",
                "Har week +2 reps ya towel light resistance add karo.",
            ),
            realisticTable = listOf("Week 2" to "Forward head posture noticeably better", "Week 4–6" to "Jaw angle cleaner in side profile", "Week 8–12" to "Thicker masculine neck frame"),
            fallback = "Neck stiffness ho to isometric hand-vs-forehead press (3x15s) karo.",
        ),
        HardmaxxTech(
            id = "jaw_clench",
            title = "Jaw Clenching Protocol",
            area = "Lower Masseter Endurance",
            duration = "5 x 10 sec light hold",
            frequency = "3x / week",
            timeline = "6–10 hafte",
            risk = "Medium (enamel wear risk)",
            riskLevel = "MEDIUM",
            rampWarning = "Direct teeth grinding strictly mana hai — thin mouthguard ya rolled napkin use karo.",
            steps = listOf(
                "Molars ke beech thin silicone guard rakho.",
                "50% power se controlled 10s hold, phir 10s full relax.",
                "Max 5 reps, uske baad masseter fingertips se knead karo.",
            ),
            realisticTable = listOf("Week 3" to "Better resting muscle tone", "Week 6–10" to "Subtle outer jaw fullness"),
            fallback = "Tooth sensitivity ho to ye skip karke mastic gum chewing prefer karo.",
        ),
        HardmaxxTech(
            id = "cold_exposure",
            title = "Cold Exposure Protocol",
            area = "Face Puffiness & Skin Tightness",
            duration = "30–60 sec",
            frequency = "Roz subah",
            timeline = "Immediate – 14 din",
            risk = "Low",
            riskLevel = "LOW",
            rampWarning = null,
            steps = listOf(
                "Ice water bowl me 3x10s face dunk karo ya cold shower last 60s.",
                "Dry skin wale moisturizer turant baad apply karein.",
            ),
            realisticTable = listOf("Day 1" to "Immediate puffiness drop", "Day 14" to "Consistent morning glow + alertness"),
            fallback = "Bahut thand lage to sirf chilled steel spoon under-eyes + jawline pe 60s.",
        ),
        HardmaxxTech(
            id = "sodium_water",
            title = "Sodium / Water Manipulation",
            area = "Whole Face Debloat",
            duration = "All day protocol",
            frequency = "Roz (event se 3 din strict)",
            timeline = "3–7 din",
            risk = "Low (don't cut salt to 0)",
            riskLevel = "LOW",
            rampWarning = null,
            steps = listOf(
                "Water: 3–3.5L spread evenly across day (chug mat karo).",
                "Sodium: <2g/day — packaged chips, maggi, pickles, soy sauce band.",
                "Potassium up: coconut water, banana, spinach, potato.",
            ),
            realisticTable = listOf("Day 1–2" to "Under-eye aur cheek puffiness 35% kam", "Day 3–5" to "60–70% water bloat out", "Day 10–14" to "Hollow cheek look baseline"),
            fallback = "Heavy sweating workout ke baad 1 pinch electrolyte zaroor lo.",
        ),
        HardmaxxTech(
            id = "sleep_position",
            title = "Sleep Position (Back Only)",
            area = "Facial Symmetry & Wrinkles",
            duration = "7–8 hours",
            frequency = "Roz raat",
            timeline = "2–6 hafte",
            risk = "Low",
            riskLevel = "LOW",
            rampWarning = null,
            steps = listOf(
                "Face pillow me squish mat karo — peeth pe so, dono sides me ek-ek pillow barrier.",
                "Head 15° slightly elevated (extra thin pillow) taaki subah lymph jama na ho.",
                "Satin/silk pillowcase use karo — acne aur hair frizz dono kam.",
            ),
            realisticTable = listOf("Week 1" to "Subah half-side bloat gayab", "Week 4–6" to "Less nasolabial crease compression"),
            fallback = "Side sleep habit ho to knee ke beech pillow rakho aur alternately sides badlo.",
        ),
        HardmaxxTech(
            id = "sun_vitd",
            title = "Morning Sun + Vitamin D",
            area = "Skin Tone, Hormones & Bone Health",
            duration = "10–15 min",
            frequency = "Roz (7–9 AM)",
            timeline = "2–4 hafte",
            risk = "Low (harsh noon sun avoid)",
            riskLevel = "LOW",
            rampWarning = null,
            steps = listOf(
                "Subah 7–9 AM soft sunlight me arms/face 10–15 min bina glass ke.",
                "9 AM ke baad bahar jao to SPF 50 lagao — tanning/aging zero.",
            ),
            realisticTable = listOf("Week 2" to "Better circadian rhythm & sleep quality", "Week 4+" to "Healthier skin undertone & energy"),
            fallback = "Cloudy weather ya indoor job ho to doctor advice pe Vitamin D3 check karwao.",
        ),
    )

    val seededHacks: List<HackItem> = listOf(
        // Camera / Photo (11)
        HackItem("c1", "Camera", "Lens 10° Upar", "Phone eye level se halka upar rakho.", "Under-jaw shadow cut hoti hai aur face slimmer dikhta hai.", "Elbow lift karke 10° upar angle lock karo."),
        HackItem("c2", "Camera", "Chin Forward & Down", "Earlobes aage kheench ke halka neeche tilt.", "Jawline skin tight hoke razor edge ban jaati hai.", "Mirror ke saamne 1cm forward + 2° down."),
        HackItem("c3", "Camera", "2x Zoom Mirror Selfie", "1x wide lens avoid karo, door se 2x zoom.", "Wide lens naak badi aur jaw patli dikha deta hai.", "Camera 2x set karke 2 step peeche hato."),
        HackItem("c4", "Camera", "Window Front Lighting", "Hamesha light source ke saamne khade ho.", "Harsh overhead light dark circles 2x dikhaati hai.", "Window ki taraf face turn karo 45° angle."),
        HackItem("c5", "Camera", "Squinch Not Squint", "Lower eyelid halka tighten, upper relaxed.", "Sharp hunter-eye look bina fake angry expression ke.", "Halka smile rookh ke lower lid 1mm lift."),
        HackItem("c6", "Camera", "Tongue To Roof", "Click se 1 sec pehle palate pe tongue press.", "Instant submental lift — zero double chin.", "Swallow karke tongue hold karo."),
        HackItem("c7", "Camera", "Jawline 3/4 Turn", "Seedha front passport pose avoid karo.", "Cheekbone depth aur jaw angle highlight hota hai.", "Stronger side 30° turn karo."),
        HackItem("c8", "Camera", "Clean Camera Lens", "Har photo se pehle lens shirt se wipe karo.", "Oil smudge se skin dull aur greasy lagti hai.", "2 second microfibre/cotton wipe."),
        HackItem("c9", "Camera", "Warm Golden Hour", "4:30–6:00 PM sunlight best free filter hai.", "Skin texture smooth aur undertone golden dikhta hai.", "Side light pe khade hoke shot lo."),
        HackItem("c10", "Camera", "Relaxed Lip Part", "Lips tightly press mat karo, natural soft.", "Tight lips narrow lagte hain aur tension dikhata hai.", "Breathe out lightly just before shutter."),
        HackItem("c11", "Camera", "Avoid Overhead Mall Light", "Top LED se direct neeche mat khade ho.", "Acne pits aur under-eye hollow exaggerate hote hain.", "Light se 2 step aage ya angle side karo."),
        // Grooming Micro-Hacks (11)
        HackItem("g1", "Grooming", "Unibrow Zero", "Do brows ke beech zero stray hair.", "Face clean aur eyes alag-symmetric lagte hain.", "Mirror me 30 sec center tweeze/razor."),
        HackItem("g2", "Grooming", "Nose & Ear Hair Check", "Close convo me sabse bada silent killer.", "Subconscious unhygienic impression khatam.", "Weekly 30s trimmer sweep."),
        HackItem("g3", "Grooming", "Clear Lip Balm", "Dry flaky lips turant low-effort vibe dete hain.", "Hydrated lips subtle shine + colour boost.", "Vaseline/balm thin dab before stepping out."),
        HackItem("g4", "Grooming", "Neck Hair Clean", "Haircut purana ho phir bhi neckline sharp rakho.", "Fresh barber look 1 extra week extend hota hai.", "Mirror dekhke side/neck fuzz trim."),
        HackItem("g5", "Grooming", "Nails Short & Clean", "Gande ya bade nails instant minus aura.", "Hands close-up me sharp grooming dikhata hai.", "Clip straight + wash underside 30s."),
        HackItem("g6", "Grooming", "Matte Oil Blot", "T-zone shine = greasy camera look.", "Clean matte skin healthy glow dikhata hai.", "Tissue paper se press karo, rub mat karo."),
        HackItem("g7", "Grooming", "Brow Brush Up", "Brows ko clean spoolie/toothbrush se upar-out.", "Fuller structured frame in 10 seconds.", "Halka damp brush se upward flick."),
        HackItem("g8", "Grooming", "Cheekbone Beard Line", "High messy fuzz jaw slope blur karta hai.", "Sharp cheekline straight jaw illusions banata hai.", "Dry shave stray cheek hairs above line."),
        HackItem("g9", "Grooming", "Fragrance Pulse Points", "Wrists + behind ears (rub mat karo).", "Top notes break nahi hote, long projection.", "2 sprays neck sides, 1 shirt collar."),
        HackItem("g10", "Grooming", "Collar Crisp Check", "Folded/wavy T-shirt collar sloppy lagta hai.", "Straight collar frame broad aur neat banata hai.", "Hand iron ya quick pinch stretch."),
        HackItem("g11", "Grooming", "Hairline Fiber/Pencil Fill", "Tiny corner gaps subtle dust se even.", "Youthful dense frame without fake paint.", "Only corner gaps, halka matte blend."),
        // Body Language (10)
        HackItem("b1", "Body Language", "Triangle Eye Contact", "Left eye → right eye → lips soft scan.", "Confident calm energy bina creepiness ke.", "3 sec hold, soft blink break."),
        HackItem("b2", "Body Language", "Slow Blink", "Fast nervous blinking low confidence lagta hai.", "Composed presence high-status signal hai.", "Convo sunte waqt relaxed slow blink."),
        HackItem("b3", "Body Language", "Open Palms", "Hands pockets me lock mat rakho.", "Relaxed posture approachable trust build karta hai.", "Waist height pe natural gesture."),
        HackItem("b4", "Body Language", "2-Second Smile Delay", "Har baat pe instant grinning avoid karo.", "Genuine delayed smile zyada charismatic lagti hai.", "Eye contact hold → slow half smile."),
        HackItem("b5", "Body Language", "Shoulders Down Not Up", "Tensed shrugs neck chhota dikhate hain.", "Dropped shoulders collarbones aur neck highlight.", "Exhale karke shoulders neeche sink karo."),
        HackItem("b6", "Body Language", "Slow Head Turn", "Naam pukarne pe jhatke se mat mudo.", "Composed speed sharp frame dikhata hai.", "Eyes pehle, 0.3s baad head turn."),
        HackItem("b7", "Body Language", "Space Occupancy", "Sitting me knees slightly open, upright.", "Shrink hone se status drop hota hai.", "Back straight, feet flat grounded."),
        HackItem("b8", "Body Language", "Still Hands Listening", "Fidgeting pen/phone nervy feel deta hai.", "Stillness = rare calm aura.", "Phone face-down, hands resting."),
        HackItem("b9", "Body Language", "Chin Parallel Floor", "Neeche phone dekhke walk karna band.", "Confidence + instant double chin reduction.", "Horizon level pe gaze lock."),
        HackItem("b10", "Body Language", "Smile Symmetry Practice", "Mirror me weak side ko balance karo.", "Even smile photos me 2x photogenic.", "15 sec controlled mirror check."),
        // Sleep, Hydration, Salt, Sugar (11)
        HackItem("s1", "Sleep & Salt", "Zero Late-Night Salt", "9 PM ke baad chips/maggi/pickles band.", "Subah 50% kam puffiness guaranteed.", "Raat ko sirf plain water ya warm jeera."),
        HackItem("s2", "Sleep & Salt", "Morning 500ml Water", "Uthke chai se pehle 500ml plain water.", "Kidney flush start + brain alertness.", "Bedside bottle rakho raat se."),
        HackItem("s3", "Sleep & Salt", "Sugar Spike Cut", "Cold drink/mithai se acne & dullness spike.", "Glycation skin collagen tight rakhne nahi deta.", "Cold drink ki jagah nimbu paani zero sugar."),
        HackItem("s4", "Sleep & Salt", "Potassium Flush", "Sodium bloat ka natural antidote potassium.", "1 banana ya coconut water extra salt balance.", "Lunch me 1 banana ya boiled aloo."),
        HackItem("s5", "Sleep & Salt", "Extra Pillow Elevation", "Head 15° upar rakhke sone se fluid drain.", "Under-eye bags subah dramatically flat.", "Thin extra pillow slide under head."),
        HackItem("s6", "Sleep & Salt", "No Phone 30m Before Sleep", "Blue light deep sleep phase kaat deta hai.", "Deep sleep = skin repair + growth hormone.", "Night shift + phone arm's length door."),
        HackItem("s7", "Sleep & Salt", "Clean Pillowcase Weekly", "Oil + dust bacteria har raat cheeks pe.", "Half mystery breakouts 2 week me down.", "Towel bichhao agar spare cover na ho."),
        HackItem("s8", "Sleep & Salt", "Dairy Acne Test", "14 din doodh/paneer kam karke skin check.", "IGF-1 spike bahut logo me jawline acne deta hai.", "Replace chai milk with black coffee/green tea."),
        HackItem("s9", "Sleep & Salt", "Cool Room Sleep", "Thanda dark room quality sleep boost.", "Subah fresh alert eyes milte hain.", "Fan/AC + dark curtain."),
        HackItem("s10", "Sleep & Salt", "Alcohol / Vape Zero", "Dehydration + dull grey skin undertone.", "Cheek hollows aur wrinkles fast badhte hain.", "Sparkling water with lemon swap."),
        HackItem("s11", "Sleep & Salt", "Dinner 3h Before Bed", "Full stomach sleep se cortisol & face bloat.", "Light early dinner = sharper morning face.", "Last meal 8 PM max."),
        // Posture, Walk, Voice (11)
        HackItem("p1", "Posture & Voice", "Chest-Voice Hum", "Naak/throat ki jagah chest resonance se bolo.", "Deep warm tone turant older/sharper lagta hai.", "15s 'Mmmm' hum feeling vibration in chest."),
        HackItem("p2", "Posture & Voice", "Wall Angel Reset", "Desk posture 60s me unlock karo.", "Rounded shoulders upright V-frame dete hain.", "Back/head wall pe, 10 slow arms slide."),
        HackItem("p3", "Posture & Voice", "Slow Walk Cadence", "Jaldi-bhaagne wala walk nervous lagta hai.", "15% slower stride controlled presence banata hai.", "Heel-to-toe steady step pace."),
        HackItem("p4", "Posture & Voice", "Drop Pitch Endings", "Sentence end pe pitch up (question) mat karo.", "Flat downward finish authority dikhata hai.", "Last word crisp slow end karo."),
        HackItem("p5", "Posture & Voice", "Pause Before Reply", "0.8 sec pause before answering.", "Filler words ('umm/matlab') cut ho jaate hain.", "Breathe in once, then speak clear."),
        HackItem("p6", "Posture & Voice", "String Pull Visual", "Crown of head se dhaga upar kheench raha.", "+1 inch apparent height instantly.", "Ribcage light lift, neck long."),
        HackItem("p7", "Posture & Voice", "Nasal Walk Breathing", "Walk karte waqt mouth closed rakho.", "Better jawline posture & calm face muscles.", "4 steps inhale, 4 steps exhale via nose."),
        HackItem("p8", "Posture & Voice", "Stop Looking Down At Phone", "Phone eye-height tak uthao.", "Tech-neck crease aur double chin prevention.", "Elbow chest pe rest karke screen lift."),
        HackItem("p9", "Posture & Voice", "Desk 20-20-20 Reset", "Har 20 min me 20ft door 20 sec dekho.", "Eye strain redness aur squinting lines kam.", "Window ki taraf look out."),
        HackItem("p10", "Posture & Voice", "Speak 10% Louder & Slower", "Fast mumble confidence kill karta hai.", "Clear resonance instant charisma boost.", "First word sharp pronounce karo."),
        HackItem("p11", "Posture & Voice", "Glute Squeeze Stand", "Standing me halka core + glutes engage.", "Pelvic tilt fix se pet flat aur taller look.", "Line me wait karte waqt 15s engage."),
    )

    val workout4DaySplit: List<WorkoutDay> = listOf(
        WorkoutDay("Day 1 — Upper A (Width Focus)", "Chest, Shoulders, Back Width", listOf(
            ExerciseItem("Incline DB Press", "3", "8–10", "90s", "Elbows 45° tuck, upper chest stretch.", "Decline Push-ups (feet on chair)", "incline dumbbell press form"),
            ExerciseItem("Lat Pulldown / Pull-up", "4", "8–12", "90s", "Chest upar, elbows neeche drive karo.", "Towel Doorway Rows / Pull-ups", "lat pulldown form"),
            ExerciseItem("Lateral Raises", "4", "12–15", "60s", "Pinky neutral, swing zero — side delts wide.", "Water Bottle / Bag Lateral Raises", "lateral raise form"),
            ExerciseItem("Barbell / DB Rows", "3", "8–10", "90s", "Back flat, 1s squeeze top pe.", "Heavy Backpack Bent Rows", "bent over row form"),
            ExerciseItem("Overhead Tricep Ext", "3", "12–15", "60s", "Elbows lock steady, full stretch.", "Diamond Push-ups", "overhead tricep extension"),
        )),
        WorkoutDay("Day 2 — Lower A + Neck", "Quads, Glutes, Core, Neck", listOf(
            ExerciseItem("Squat / Goblet Squat", "4", "8–10", "120s", "Chest proud, knees toes direction me.", "Bulgarian Split Squats (chair)", "goblet squat form"),
            ExerciseItem("Romanian Deadlift", "3", "10–12", "90s", "Hips peeche hinge, hamstrings tight.", "Single-leg Hip Hinge", "rdl form"),
            ExerciseItem("Calf Raises", "4", "15–20", "45s", "Bottom me 1s pause, full top squeeze.", "Step Edge Single-leg Calf Raise", "calf raise form"),
            ExerciseItem("Hanging Knee Raise", "3", "12–15", "60s", "Pelvis curl up, swing mat karo.", "Lying Reverse Crunches", "hanging knee raise"),
            ExerciseItem("Neck Curls (light)", "3", "15", "60s", "Slow control, zero jerky swing.", "Towel Resistance Neck Press", "neck curl form"),
        )),
        WorkoutDay("Day 3 — Upper B (V-Taper)", "Shoulders, Arms, Upper Back", listOf(
            ExerciseItem("OHP / Shoulder Press", "3", "8–10", "90s", "Core tight, ribs flare mat hone do.", "Pike Push-ups", "dumbbell shoulder press"),
            ExerciseItem("Chest-Supported Row", "4", "10–12", "90s", "Shoulder blades fully pinch.", "Inverted Table Row", "chest supported row"),
            ExerciseItem("Cable / DB Fly", "3", "12–15", "60s", "Deep stretch, slow squeeze.", "Wide Slow Push-ups", "chest fly form"),
            ExerciseItem("Face Pulls", "4", "15", "60s", "Posture fix! Thumbs peeche pull.", "Wall Slides / Band Pull-apart", "face pull form"),
            ExerciseItem("Hammer Curls", "3", "10–12", "60s", "Forearms + bicep peak thickness.", "Backpack Hammer Curls", "hammer curl form"),
        )),
        WorkoutDay("Day 4 — Lower B + Traps", "Post Chain, Traps, Abs", listOf(
            ExerciseItem("Leg Press / Lunges", "3", "10–12", "90s", "Smooth tempo, knee wobble zero.", "Walking Lunges", "walking lunges form"),
            ExerciseItem("Leg Curl", "3", "12–15", "60s", "Hips pressed down, full squeeze.", "Sliding Towel Hamstring Curl", "leg curl form"),
            ExerciseItem("Heavy DB Shrugs", "4", "12–15", "60s", "Straight up ears ki taraf, 2s hold.", "Heavy Bags Shrugs (2s hold)", "dumbbell shrugs form"),
            ExerciseItem("Plank + Vacuum", "3", "45s", "45s", "Stomach andar draw karo, waist tight.", "Plank + Stomach Vacuum", "stomach vacuum form"),
        )),
    )

    val workout5DaySplit: List<WorkoutDay> = workout4DaySplit + listOf(
        WorkoutDay("Day 5 — Aesthetic Arms & Posture", "Delts, Arms, Neck, Posture", listOf(
            ExerciseItem("Rear Delt Fly", "4", "15", "45s", "Round shoulders fix karne ka best move.", "Prone Y-T-W Raises", "rear delt fly form"),
            ExerciseItem("Incline DB Curl", "3", "10–12", "60s", "Elbows peeche locked, pure bicep stretch.", "Towel Isometric Curl", "incline curl form"),
            ExerciseItem("Lateral Raise Drop-set", "3", "15+10", "45s", "Burn feel tak controlled reps.", "Bottle Side Raises", "lateral raise drop set"),
            ExerciseItem("Chin Tucks + Neck Side", "3", "15", "45s", "Side jawline framing muscle.", "Manual Hand Resistance Neck", "chin tuck exercise"),
        ))
    )

    val budgetIndianProtein: List<Pair<String, String>> = listOf(
        "Soya Chunks (50g)" to "26g protein · ~₹12",
        "Whole Eggs (4)" to "24g protein · ~₹28",
        "Egg Whites (6)" to "21g protein · ~₹35",
        "Paneer Low-fat (100g)" to "18g protein · ~₹42",
        "Chicken Breast (150g)" to "46g protein · ~₹65",
        "Roasted Chana (50g)" to "10g protein · ~₹12",
        "Sprouted Moong (100g)" to "8g protein · ~₹15",
        "Curd / Dahi (200g)" to "8g protein · ~₹18",
        "Greek/Hung Curd (150g)" to "14g protein · ~₹35",
        "Rajma / Chole (1 bowl)" to "9g protein · ~₹18",
        "Moong Dal (1 thick bowl)" to "10g protein · ~₹15",
        "Peanuts (30g)" to "8g protein · ~₹8",
        "Sattu (50g shake)" to "12g protein · ~₹12",
        "Toned Milk (500ml)" to "15g protein · ~₹28",
        "Tofu (100g)" to "14g protein · ~₹35",
    )

    val postureDrills: List<Pair<String, String>> = listOf(
        "Chin Tucks (3x15)" to "Wall against back, double chin pull, 3s hold. Desk neck fix.",
        "Wall Angels (3x10)" to "Head, upper back, wrists wall pe chipka ke slow slide.",
        "Doorway Chest Stretch (2x30s)" to "Forearms frame pe, lean forward — tight pecs kholo.",
        "Glute Bridge (3x12)" to "Lower back press, hips squeeze — pelvic tilt fix.",
    )

    val outfitFormulas: List<OutfitFormula> = listOf(
        // Casual
        OutfitFormula("Casual", "Old Money Minimal", "Black ribbed polo (fitted)", "Off-white relaxed chino", "Clean white leather sneakers", "Silver chain 20 inch"),
        OutfitFormula("Casual", "Sharp Streetwear", "Charcoal heavyweight boxy tee", "Dark wash straight jeans", "White/black retro trainers", "Minimal analog watch"),
        OutfitFormula("Casual", "Monochrome Clean", "Olive overshirt open", "Black slim-taper trouser", "Black Chelsea / clean sneaker", "White crew neck inside"),
        // College
        OutfitFormula("College", "Effortless Daily", "Navy textured shirt (sleeves rolled)", "Khaki/beige chino", "White canvas/leather sneaker", "Black canvas tote/backpack"),
        OutfitFormula("College", "Athletic Neat", "Fitted grey quarter-zip / Henley", "Black jogger / relaxed denim", "Minimal monochrome runners", "Steel watch"),
        OutfitFormula("College", "Layering Win", "White basic crew tee", "Mid-blue straight denim", "Clean low-top sneakers", "Dark olive flannel open"),
        // Office
        OutfitFormula("Office", "Sharp Smart-Casual", "White crisp Oxford shirt", "Charcoal pleated trousers", "Dark brown loafers/derby", "Matching brown leather belt"),
        OutfitFormula("Office", "Modern Executive", "Ice-blue slim dress shirt", "Navy tailored trouser", "Black oxford / monk strap", "Steel chrono watch"),
        OutfitFormula("Office", "Clean Knitwear", "Black merino/cotton turtleneck", "Grey wool-blend trouser", "Black leather boots", "Structured dark blazer"),
        // Date
        OutfitFormula("Date", "Instant Contrast", "Black silk-feel fitted shirt (2 buttons open)", "Ecru / light beige trouser", "Black loafers", "Thin gold/silver chain + woody perfume"),
        OutfitFormula("Date", "Evening Luxe", "Deep burgundy / wine knit polo", "Black tailored pants", "Black minimal sneakers/boots", "Subtle ring + watch"),
        OutfitFormula("Date", "Relaxed Cafe Vibe", "Forest green linen shirt (rolled)", "Dark indigo denim", "Clean white sneakers", "Minimal sunglasses"),
        // Function
        OutfitFormula("Function", "Royal Classic", "Black mandarin-collar kurta", "Off-white churidar/aligarhi", "Black/tan mojari or loafers", "Nehru jacket subtle gold buttons"),
        OutfitFormula("Function", "Clean Indo-Western", "Ivory/cream silk kurta", "Tailored beige straight pant", "Tan leather loafers", "Pocket square or brooch"),
        OutfitFormula("Function", "Night Reception", "Midnight navy bandhgala", "Matching fitted trouser", "Black polished derby", "Classic dress watch"),
    )

    val faceShapeMatrix: List<Triple<String, String, String>> = listOf(
        Triple("Oval", "Textured Crop · Curtains · Quiff", "Heavy full-forehead straight bangs"),
        Triple("Round", "High Taper Quiff · Faux Hawk · Side Part", "Bowl cut · Flat center drop"),
        Triple("Square", "Classic Taper · Buzz/Crew · Short Crop", "Extra puffy wide sides"),
        Triple("Heart", "Medium Flow · Messy Fringe · Textured Sweep", "Skin high fade + tight flat top"),
        Triple("Diamond", "Textured Fringe · Side Swept Medium", "Zero-side slick back"),
        Triple("Oblong", "Low Taper Crop · Side Fringe · Waves", "Extra tall pompadour height"),
    )

    fun generateDefaultTasks(goals: Set<String>, dateKey: String): List<DailyTaskEntity> {
        val pool = mutableListOf(
            DailyTaskEntity(title = "Morning Cold Water + 500ml", detail = "Uthke 30s cold splash + 500ml paani + pinch potassium/lemon.", category = "debloat", xpReward = 20, durationSec = 90, dateKey = dateKey),
            DailyTaskEntity(title = "AM Skin: Cleanser + SPF 50", detail = "Gentle wash, light moisturizer, 2-finger SPF 50 (non-negotiable).", category = "skin", xpReward = 25, durationSec = 180, dateKey = dateKey),
            DailyTaskEntity(title = "Mewing Check-in + Chin Tucks", detail = "Tongue palate pe reset + wall ke saath 3x15 chin tucks.", category = "hardmaxxing", xpReward = 25, durationSec = 180, dateKey = dateKey),
            DailyTaskEntity(title = "Brush 2×2 + Tongue Scrape", detail = "Subah & raat gentle 2-min brush + steel scraper 5 sweeps.", category = "teeth", xpReward = 15, durationSec = 150, dateKey = dateKey),
            DailyTaskEntity(title = "Posture 4 Drills (10 min)", detail = "Chin tucks, wall angels, chest stretch, glute bridge.", category = "posture", xpReward = 25, durationSec = 600, dateKey = dateKey),
            DailyTaskEntity(title = "PM Lip Balm + Brow Oil", detail = "Lips pe rose/vaseline dab + brows pe castor-almond 1:1.", category = "grooming", xpReward = 15, durationSec = 90, dateKey = dateKey),
        )
        if ("Body" in goals || "Overall glow-up" in goals) {
            pool.add(DailyTaskEntity(title = "Workout + Protein Target Hit", detail = "Split day complete karo + bodyweight×1.6g protein log.", category = "gym", xpReward = 40, durationSec = 2700, dateKey = dateKey))
        }
        if ("Style" in goals) {
            pool.add(DailyTaskEntity(title = "Outfit Fit Check (Mirror)", detail = "Shoulder seam, colour contrast aur shoes shine 2 min check.", category = "style", xpReward = 15, durationSec = 120, dateKey = dateKey))
        }
        if ("Debloat" in goals) {
            pool.add(DailyTaskEntity(title = "Sodium <2g + 3L Water", detail = "No chips/maggi/pickles. 10 min walk after lunch.", category = "debloat", xpReward = 25, durationSec = 600, dateKey = dateKey))
        }
        return pool.take(8)
    }

    private fun timelineShort(): String = "Low–Med (gum pressure se bacho)"
}
