# AURA PRIME

**"Your face. Decoded. Upgraded."**

A Hinglish AI looksmaxxing & grooming coach built natively with **Kotlin** and **Jetpack Compose**. Obsidian luxe dark-gold UI (`Sora` + `Inter` fonts), 100% local-first storage (no login, no backend), and bring-your-own-key **Gemini Vision** analysis.

---

## Features

- **5-Screen Onboarding**: Name/age/gender, multi-goal selection, baseline selfie, optional body photo, and 30-day starter roadmap.
- **Home Dashboard**: Hero status card (bloat/skin/tier), XP bar, streak counter with weekly freezes, daily personalized tasks with built-in countdown timers and long-press **Ask AI**, "Aaj ka Hack", re-scan reminders, and Weekly Review.
- **Face Tab**:
  - **Debloat Scanner** — puffiness gauge, heat-marker photo overlay, 3-phase protocol, 7–14 day preview mockup (Gemini image edit), 48h reminder.
  - **Skin Analyzer** — dual tabs: **Gharelu / Natural** kitchen remedies + **Budget Products (<₹500, India)**, AM/PM routine, avoid list, and non-negotiable SPF card.
  - **Lips, Eyes, Eyebrows** — natural colour/growth DIY recipes, eye-shape grooming, and brow oil/trimming guidance.
  - **Honest Tier Rating** — LTN → MTN → HTN → Chadlite → Chad, 12 animated sub-score bars, weakest-link callout, and day-wise next-tier plan.
  - **Teeth Whitening** — A1–B1 shade guide, natural + budget product tabs, diet avoid list, enamel-safe fallback.
- **Groom Tab**:
  - **Hairstyle Engine** — hairline map overlay, reference style thumbnails, Hinglish barber script, face-shape matrix, hair care basics.
  - **Haircut + Beard Guide** — face-shape pairing, mm guards, cheek/neckline guide, 12-week thin-beard plan.
  - **Brow + Beard Shape Map** — interactive zone overlay toggles + 7-day maintenance schedule.
  - **Fashionmaxxing** — best/avoid colour swatches, 15 outfit formulas (Casual, College, Office, Date, Function), accessories, glasses rules, ₹1500 capsule starter.
  - **Look Audit** — ranked look-killers with severity & fix timelines + "same photo, upgraded" target preview.
- **Body Tab**:
  - **Gym & Fitness** — body photo BF%/build estimate, 4-day & 5-day splits (Gym + Home variants), progressive overload weight/reps logger with PR badges, weekly weigh-in, 15 budget Indian protein sources, neck/traps card, and 4 daily posture drills.
  - **Hardmaxxing Lab** — 10 protocols (including Mewing with Canvas diagram, Bone Smashing with 7-day ramp-up warning, chewing, thumb pulling, chin tucks, sleep position, cold exposure, sodium/water, sun/Vit D) with realistic timeline tables.
  - **Instant Fixes (2-Min Wins)** — 8 quick pre-event resets with live countdown timers.
  - **Looksmaxxing Hacks** — 54+ seeded hacks across 5 categories, bookmarks, and AI-generated fresh hacks.
- **Progress & Photo Vault**: Local compressed photo vault (max 1024px), interactive **Before / After drag slider**, tag filters, metric line graphs (Bloat, Skin, Tier, Weight), hide/export/delete, and one-tap photo compression tool.
- **Global Ask AI**: Available across every module and task with auto-attached JSON context + photo, module-specific prompt chips, persistent per-module chat history, and **"Plan me add karo"** to convert any reply into a daily task.
- **Settings & AI Engine**:
  - Masked Gemini API key input (stored locally on device only, excluded from Android backups).
  - Real **Test Connection** button + **Clear Key**.
  - Model selector (`gemini-2.5-flash`, `gemini-2.5-pro`, `gemini-2.5-flash-lite`, `gemini-2.0-flash`), validated **Custom Model ID**, and per-module model override chips.
  - Advanced sliders (Temperature, Max Output Tokens, Structured JSON Mode).
  - Brand switcher (`AURA PRIME`, `APEX`, `ASCEND`, `CHISEL`, `AURUM`), theme accent switcher (`Gold`, `Platinum`, `Emerald`), JSON data export, and full app reset.

---

## Privacy & Security

- **No API keys are committed or bundled in the APK.** Every user enters their own Gemini API key directly inside the app under **Settings → AI Engine**.
- Get a key from [Google AI Studio](https://aistudio.google.com/apikey).
- All photos, scores, tasks, chats, and your API key stay local on your device (Room + DataStore Preferences, `android:allowBackup="false"`, and explicit backup exclusions).
- Non-AI features (tasks, timers, streaks, gym splits, hardmaxxing lab, 54 hacks, photo vault) work completely offline without an API key.

---

## Install APK (From GitHub Releases)

1. Open the repository's **Releases** tab on your Android phone.
2. Download the latest `AURA-PRIME-v1.0-b*.apk` file.
3. Tap the downloaded APK and allow **Install unknown apps** if prompted.
4. Future releases signed with the same upload key install **directly over** the existing app without losing your local data.

---

## Build & Publish Automatically via GitHub Actions

The single workflow at `.github/workflows/android-release.yml` runs on every push to `main`/`master` and on manual dispatch (`workflow_dispatch`). No GitHub Secrets are required. It:

1. Checks out the repository.
2. Sets up **JDK 17** and uses the **preinstalled Android SDK** on `ubuntu-latest`.
3. Runs the project's Gradle wrapper (`9.3.1`).
4. Runs `:app:assembleDebug` (generating an ephemeral `debug.keystore` on the runner only if absent — never committed).
5. Uploads `app/build/outputs/apk/debug/app-debug.apk` as a workflow artifact **and** publishes it to **GitHub Releases** under tag `v1.0.<run_number>`.

> **Note:** Because each CI run generates a fresh ephemeral debug keystore on the runner when none is committed, installing a newer debug APK over an older one on your phone may require uninstalling the old version first.

---

## Local Development Build

```bash
chmod +x ./gradlew
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

---

## Important Note About Repo History

If you previously committed `debug.keystore`, `debug.keystore.base64`, `.env`, or any `*.jks` file, `.gitignore` only stops *future* commits. Remove them from git tracking (and rotate any leaked keys):

```bash
git rm --cached debug.keystore debug.keystore.base64 .env 2>/dev/null || true
```
