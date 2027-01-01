package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AppLanguage
import com.example.data.model.BodySubTab
import com.example.data.model.FaceSubTab
import com.example.data.model.GroomSubTab
import com.example.data.model.MainTab

data class AppStrings(
    val language: AppLanguage,
    val tabHome: String,
    val tabFace: String,
    val tabGroom: String,
    val tabBody: String,
    val tabProgress: String,
    val settingsTitle: String,
    val apiKeyBannerTitle: String,
    val apiKeyBannerSubtitle: String,
    val gymTitle: String,
    val gymSubtitle: String,
    val gymPlannerTitle: String,
    val gymAdultGateTitle: String,
    val gymAdultGateBody: String,
    val gymAdultGateConfirm: String,
    val gymMilestonesTitle: String,
    val gymTierListTitle: String,
    val gymTierDisclaimer: String,
    val gymMyPlanTitle: String,
    val gymAddToPlan: String,
    val gymAddedToPlan: String,
    val gymRestTimerTitle: String,
    val gymWeeklyReviewTitle: String,
    val gymSafetyNote: String,
    val gymProgressiveTip: String,
    val homeGreetingPrefix: String,
    val homeMissionSub: String,
    val homeTasksHeader: String,
    val homeInstantFix: String,
    val homeAskAi: String,
    val settingsLanguageTitle: String,
    val settingsRemindersTitle: String,
    val settingsUpdatesTitle: String,
    val settingsCheckUpdate: String,
    val settingsDownloading: String,
    val settingsInstallUpdate: String,
    val settingsDataBackupTitle: String,
    val settingsExportJson: String,
    val settingsResetApp: String,
    val tanTitle: String,
    val tanSubtitle: String,
    val tanEstimateNote: String,
    val tanSpfTitle: String,
    val tanSpfBody: String,
    val tanAddSpfTask: String,
    val tanBeforeAfterTitle: String,
    val tanTargetProgressTitle: String,
    val tanSafeProductsTitle: String,
    val tanNoUnsafeTitle: String,
) {
    fun tabLabel(tab: MainTab): String = when (tab) {
        MainTab.HOME -> tabHome
        MainTab.FACE -> tabFace
        MainTab.GROOM -> tabGroom
        MainTab.BODY -> tabBody
        MainTab.PROGRESS -> tabProgress
    }

    fun faceSubTab(tab: FaceSubTab): String = when (language) {
        AppLanguage.ENGLISH -> tab.label
        AppLanguage.HINDI -> when (tab) {
            FaceSubTab.DEBLOAT -> "डीब्लोट"
            FaceSubTab.SKIN -> "त्वचा"
            FaceSubTab.FEATURES -> "होंठ/आँख/भौंह"
            FaceSubTab.TIER -> "स्कोर"
            FaceSubTab.TEETH -> "दाँत"
        }
        AppLanguage.HINGLISH -> tab.label
    }

    fun groomSubTab(tab: GroomSubTab): String = when (language) {
        AppLanguage.ENGLISH -> tab.label
        AppLanguage.HINDI -> when (tab) {
            GroomSubTab.HAIRSTYLE -> "हेयरस्टाइल"
            GroomSubTab.BEARD -> "कट + दाढ़ी"
            GroomSubTab.TRACKER -> "शेप मैप"
            GroomSubTab.FASHION -> "फ़ैशन"
            GroomSubTab.TAN -> "टैन स्टूडियो"
            GroomSubTab.AUDIT -> "लुक ऑडिट"
        }
        AppLanguage.HINGLISH -> tab.label
    }

    fun bodySubTab(tab: BodySubTab): String = when (language) {
        AppLanguage.ENGLISH -> tab.label
        AppLanguage.HINDI -> when (tab) {
            BodySubTab.GYM -> "जिम"
            BodySubTab.HARDMAXX -> "हार्डमैक्स"
            BodySubTab.INSTANT -> "तुरंत 2 मि."
            BodySubTab.HACKS -> "हैक्स"
        }
        AppLanguage.HINGLISH -> tab.label
    }

    companion object {
        fun forLanguage(lang: AppLanguage): AppStrings = when (lang) {
            AppLanguage.ENGLISH -> AppStrings(
                language = lang,
                tabHome = "Home",
                tabFace = "Face",
                tabGroom = "Groom",
                tabBody = "Body",
                tabProgress = "Progress",
                settingsTitle = "Settings & AI Engine",
                apiKeyBannerTitle = "Add your Gemini API key",
                apiKeyBannerSubtitle = "Open Settings to unlock AI scans & Ask AI. Tasks, timers & vault work without a key.",
                gymTitle = "Gym & Fitness Coach",
                gymSubtitle = "Goal-based split · Tier list · Rest timer",
                gymPlannerTitle = "Custom Workout Split Planner",
                gymAdultGateTitle = "Adult & Photo Consent (18+)",
                gymAdultGateBody = "Optional body photos are sent directly to Gemini using your API key solely to suggest workout focus areas and a training split. We never rate, judge, or shame your body, never generate fake future photos, and never suggest steroids or extreme diets. Confirm you are 18+ and consent to send this photo.",
                gymAdultGateConfirm = "I am 18+ & Consent",
                gymMilestonesTitle = "Realistic Milestones (No Fake Future Photo)",
                gymTierListTitle = "Exercise Tier List (S / A / B / C / F)",
                gymTierDisclaimer = "General training guide only — individual biomechanics, mobility, and injury history always come first.",
                gymMyPlanTitle = "My Saved Plan",
                gymAddToPlan = "Add to Plan",
                gymAddedToPlan = "Added",
                gymRestTimerTitle = "Rest Timer",
                gymWeeklyReviewTitle = "Weekly Progress Review",
                gymSafetyNote = "Safety & Form Note",
                gymProgressiveTip = "Progressive Overload Tip",
                homeGreetingPrefix = "Hey",
                homeMissionSub = "Your daily routine is locked in.",
                homeTasksHeader = "Today's Tasks",
                homeInstantFix = "Instant 2-Min Fix",
                homeAskAi = "Ask AI",
                settingsLanguageTitle = "App & AI Language",
                settingsRemindersTitle = "Daily Reminder",
                settingsUpdatesTitle = "App Updates (GitHub Releases)",
                settingsCheckUpdate = "Check for update",
                settingsDownloading = "Downloading APK…",
                settingsInstallUpdate = "Install Update",
                settingsDataBackupTitle = "Data Backup & Privacy",
                settingsExportJson = "Export JSON",
                settingsResetApp = "Reset App",
                tanTitle = "Tan Studio",
                tanSubtitle = "Self-tanner · Gradual lotion · Bronzer only",
                tanEstimateNote = "Estimate only — phone lighting & camera white balance can shift undertone.",
                tanSpfTitle = "SPF 30+ Daily Reminder",
                tanSpfBody = "Self-tanners, gradual lotions, and bronzers give ZERO UV protection. Wear broad-spectrum SPF 30+ every morning and reapply outdoors every 2 hours.",
                tanAddSpfTask = "Add SPF 30+ to Today's Tasks",
                tanBeforeAfterTitle = "Before / After Tan Photos",
                tanTargetProgressTitle = "Target Shade & Progress",
                tanSafeProductsTitle = "Patch Test, Steps & Removal",
                tanNoUnsafeTitle = "Strict Safety Boundary",
            )

            AppLanguage.HINDI -> AppStrings(
                language = lang,
                tabHome = "होम",
                tabFace = "चेहरा",
                tabGroom = "ग्रूमिंग",
                tabBody = "बॉडी",
                tabProgress = "प्रगति",
                settingsTitle = "सेटिंग्स और AI इंजन",
                apiKeyBannerTitle = "अपनी Gemini API की जोड़ें",
                apiKeyBannerSubtitle = "AI स्कैन और Ask AI के लिए सेटिंग्स खोलें। टास्क, टाइमर और वॉल्ट बिना की के भी चलते हैं।",
                gymTitle = "जिम और फिटनेस कोच",
                gymSubtitle = "लक्ष्य अनुसार स्प्लिट · टियर लिस्ट · रेस्ट टाइमर",
                gymPlannerTitle = "कस्टम वर्कआउट स्प्लिट प्लानर",
                gymAdultGateTitle = "वयस्क और फोटो सहमति (18+)",
                gymAdultGateBody = "वैकल्पिक बॉडी फोटो केवल वर्कआउट फोकस एरिया और स्प्लिट सुझाने के लिए Gemini को भेजी जाएगी। हम शरीर को कभी रेट या शर्मिंदा नहीं करते, कोई नकली भविष्य फोटो नहीं बनाते, और स्टेरॉयड या खतरनाक डाइट की सलाह नहीं देते। कृपया पुष्टि करें कि आप 18+ हैं।",
                gymAdultGateConfirm = "मैं 18+ हूँ और सहमत हूँ",
                gymMilestonesTitle = "वास्तविक लक्ष्य (4 / 12 / 24 सप्ताह)",
                gymTierListTitle = "एक्सरसाइज़ टियर लिस्ट (S / A / B / C / F)",
                gymTierDisclaimer = "यह केवल एक सामान्य गाइड है — अपनी मोबिलिटी, आराम और चोट के इतिहास को हमेशा प्राथमिकता दें।",
                gymMyPlanTitle = "मेरा सेव्ड प्लान",
                gymAddToPlan = "प्लान में जोड़ें",
                gymAddedToPlan = "जुड़ गया",
                gymRestTimerTitle = "रेस्ट टाइमर",
                gymWeeklyReviewTitle = "साप्ताहिक प्रगति समीक्षा",
                gymSafetyNote = "फॉर्म और सुरक्षा नोट",
                gymProgressiveTip = "प्रोग्रेसिव ओवरलोड टिप",
                homeGreetingPrefix = "नमस्ते",
                homeMissionSub = "आज का रूटीन तैयार है।",
                homeTasksHeader = "आज के टास्क",
                homeInstantFix = "2-मिनट तुरंत फिक्स",
                homeAskAi = "AI से पूछें",
                settingsLanguageTitle = "ऐप और AI भाषा",
                settingsRemindersTitle = "दैनिक रिमाइंडर",
                settingsUpdatesTitle = "ऐप अपडेट (GitHub Releases)",
                settingsCheckUpdate = "अपडेट जाँचें",
                settingsDownloading = "APK डाउनलोड हो रहा है…",
                settingsInstallUpdate = "अपडेट इंस्टॉल करें",
                settingsDataBackupTitle = "डेटा बैकअप और प्राइवेसी",
                settingsExportJson = "JSON एक्सपोर्ट",
                settingsResetApp = "ऐप रीसेट करें",
                tanTitle = "टैन स्टूडियो",
                tanSubtitle = "सेल्फ-टैनर · ग्रैजुअल लोशन · ब्रॉन्ज़र केवल",
                tanEstimateNote = "केवल अनुमान — लाइटिंग और कैमरा व्हाइट बैलेंस से अंडरटोन अलग दिख सकता है।",
                tanSpfTitle = "SPF 30+ दैनिक रिमाइंडर",
                tanSpfBody = "सेल्फ-टैनर, ग्रैजुअल लोशन या ब्रॉन्ज़र UV सुरक्षा नहीं देते। रोज़ सुबह ब्रॉड-स्पेक्ट्रम SPF 30+ लगाएँ और बाहर हर 2 घंटे में दोबारा लगाएँ।",
                tanAddSpfTask = "आज के टास्क में SPF 30+ जोड़ें",
                tanBeforeAfterTitle = "पहले / बाद की टैन फोटो",
                tanTargetProgressTitle = "टारगेट शेड और प्रगति",
                tanSafeProductsTitle = "पैच टेस्ट, स्टेप्स और रिमूवल",
                tanNoUnsafeTitle = "सुरक्षा नियम",
            )

            AppLanguage.HINGLISH -> AppStrings(
                language = lang,
                tabHome = "Home",
                tabFace = "Face",
                tabGroom = "Groom",
                tabBody = "Body",
                tabProgress = "Progress",
                settingsTitle = "Settings & AI Engine",
                apiKeyBannerTitle = "API key add karo",
                apiKeyBannerSubtitle = "AI scans & Ask AI unlock karne ke liye Settings kholo. Tasks, timers & vault key ke bina bhi chalte hain.",
                gymTitle = "Gym & Fitness Coach",
                gymSubtitle = "Goal split · S-F Tier list · Rest timer",
                gymPlannerTitle = "Custom Workout Split Planner",
                gymAdultGateTitle = "Adult & Photo Consent (18+)",
                gymAdultGateBody = "Optional body photo sirf workout focus areas aur split suggest karne ke liye Gemini ko jayegi. Hum body ko kabhi rate ya shame nahi karte, fake future photo nahi banate, aur steroids ya extreme diets recommend nahi karte. Confirm karo ki aap 18+ ho.",
                gymAdultGateConfirm = "Haan, main 18+ hoon",
                gymMilestonesTitle = "Realistic Milestones (4 / 12 / 24 Weeks)",
                gymTierListTitle = "Exercise Tier List (S / A / B / C / F)",
                gymTierDisclaimer = "Ye general guide hai — har body ka leverage aur mobility alag hoti hai. Pain aaye to exercise swap karo.",
                gymMyPlanTitle = "Mera Saved Plan",
                gymAddToPlan = "Plan me Add",
                gymAddedToPlan = "Added",
                gymRestTimerTitle = "Rest Timer",
                gymWeeklyReviewTitle = "Weekly Progress Review",
                gymSafetyNote = "Form & Safety Note",
                gymProgressiveTip = "Progressive Overload Tip",
                homeGreetingPrefix = "Yo",
                homeMissionSub = "Aaj ka glow-up mission locked hai.",
                homeTasksHeader = "Aaj ke Tasks",
                homeInstantFix = "Instant 2-Min Fix",
                homeAskAi = "Ask AI",
                settingsLanguageTitle = "App & AI Language",
                settingsRemindersTitle = "Daily Reminder",
                settingsUpdatesTitle = "App Updates (GitHub Releases)",
                settingsCheckUpdate = "Check for update",
                settingsDownloading = "APK download ho raha hai…",
                settingsInstallUpdate = "Install Update",
                settingsDataBackupTitle = "Data Backup & Privacy",
                settingsExportJson = "Export JSON",
                settingsResetApp = "Reset App",
                tanTitle = "Tan Studio",
                tanSubtitle = "Self-tanner · Gradual lotion · Bronzer only",
                tanEstimateNote = "Sirf estimate hai — lighting aur camera white balance se undertone thoda shift ho sakta hai.",
                tanSpfTitle = "SPF 30+ Daily Reminder",
                tanSpfBody = "Fake tan (self-tanner, gradual lotion, bronzer) se ZERO UV protection milti hai. Roz subah broad-spectrum SPF 30+ lagao, bahar har 2h me reapply karo.",
                tanAddSpfTask = "SPF 30+ Task me Add karo",
                tanBeforeAfterTitle = "Before / After Tan Photos",
                tanTargetProgressTitle = "Target Shade & Progress",
                tanSafeProductsTitle = "Patch Test, Steps & Removal",
                tanNoUnsafeTitle = "Strict Safety Rule",
            )
        }
    }
}

val LocalAppStrings = staticCompositionLocalOf { AppStrings.forLanguage(AppLanguage.HINGLISH) }
