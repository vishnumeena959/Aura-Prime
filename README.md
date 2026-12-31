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

## Build & Sign Automatically via GitHub Actions

The workflow at `.github/workflows/android-release.yml` runs on every push to `main`/`master` and on manual dispatch (`workflow_dispatch`). It:

1. Runs on `ubuntu-latest` with **JDK 17** and the **preinstalled Android SDK**.
2. Validates and decodes your persistent signing keystore from GitHub Secrets.
3. Runs unit & Robolectric tests (`:app:testDebugUnitTest`).
4. Builds and verifies the signed release APK (`:app:assembleRelease`).
5. Uploads the APK as an Actions artifact **and** publishes it to **GitHub Releases**.

### Required GitHub Repository Secrets

Go to **Settings → Secrets and variables → Actions → New repository secret** and add:

| Secret Name | Value |
| :--- | :--- |
| `KEYSTORE_BASE64` | Base64-encoded contents of your `my-upload-key.jks` (single line, no spaces) |
| `STORE_PASSWORD` | The keystore password you chose |
| `KEY_PASSWORD` | The key password you chose (same as store password if using PKCS12) |

> **Important:** The alias in `app/build.gradle.kts` is `upload`. Keep the keystore file and passwords backed up safely — losing them prevents future updates from installing over older APKs.

### Phone-Only Steps to Create the Signing Key (Termux)

1. Install **Termux** from F-Droid or GitHub Releases (Play Store version is outdated).
2. Run:
   ```bash
   pkg update && pkg upgrade -y
   pkg install openjdk-17 coreutils -y
   ```
3. Generate your persistent keystore (remember the password you pick!):
   ```bash
   keytool -genkeypair -v \
     -keystore ~/my-upload-key.jks \
     -storetype PKCS12 \
     -alias upload \
     -keyalg RSA \
     -keysize 2048 \
     -validity 10000
   ```
4. Convert the keystore to single-line Base64 and copy it (or save to a text file you delete right after):
   ```bash
   base64 -w 0 ~/my-upload-key.jks > ~/keystore.b64
   cat ~/keystore.b64
   ```
5. In your phone browser, open your GitHub repo → **Settings → Secrets and variables → Actions** and add:
   - `KEYSTORE_BASE64` = full output of `keystore.b64`
   - `STORE_PASSWORD` = password from Step 3
   - `KEY_PASSWORD` = same password from Step 3
6. Save a private offline backup of `~/my-upload-key.jks` (e.g., encrypted cloud note/drive, **never** inside GitHub), then delete the temporary base64 file:
   ```bash
   rm -f ~/keystore.b64
   ```
7. Trigger a build from **Actions → Android CI & Signed Release → Run workflow** (or push to `main`).

---

## Local Development Build

```bash
chmod +x ./gradlew
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

For a local signed release build:

```bash
KEYSTORE_PATH=/path/to/my-upload-key.jks \
STORE_PASSWORD=your_store_password \
KEY_PASSWORD=your_key_password \
./gradlew :app:assembleRelease
```

---

## Important Note About Repo History

If you previously committed `debug.keystore`, `debug.keystore.base64`, `.env`, or any `*.jks` file, `.gitignore` only stops *future* commits. Remove them from git tracking (and rotate any leaked keys):

```bash
git rm --cached debug.keystore debug.keystore.base64 .env 2>/dev/null || true
```
