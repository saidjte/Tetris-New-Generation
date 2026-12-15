# Tetris New Generation | تيتريس الجيل الجديد

<div dir="rtl">

لعبة ألغاز أصلية للقطع المتساقطة لهواتف **Android**، مبنية بالكامل بلغة **Kotlin** و**Jetpack Compose**، وتعمل **دون إنترنت 100%** بعد التثبيت.

مشروع مشجّعين غير رسمي مستوحى من أسلوب اللعب الكلاسيكي — غير مرتبط بشركة The Tetris Company ولا معتمد منها. الشيفرة مكتوبة خصيصًا لهذا المشروع، والأصول الصوتية والبصرية في v1.4.0 (صوت المعلّق، حزمة T99، الموسيقى، الرسومات، الخطوط) مقدّمة من مالك المشروع لأغراض ترفيهية شخصية غير تجارية (انظر `docs/ASSET_CREDITS.md`).

[![Android CI](https://github.com/saidjte/Tetris-New-Generation/actions/workflows/android.yml/badge.svg)](https://github.com/saidjte/Tetris-New-Generation/actions/workflows/android.yml)

</div>

---

**Tetris New Generation** is an original falling-blocks puzzle game for **Android**, built entirely with **Kotlin** and **Jetpack Compose**, and works **100% offline** after installation. An unofficial fan-made project — not affiliated with or endorsed by The Tetris Company. The code is written for this project; the v1.4.0 audio/visual assets (announcer voice, T99 pack, music, sprites, fonts) were provided by the project owner for personal, non-commercial entertainment (see `docs/ASSET_CREDITS.md`).

## ⬇️ Download / التحميل

Grab the latest installable APK from **[GitHub Releases](../../releases)**:

1. Open the [Releases page](../../releases) and download the APK from the **latest release** (currently v1.10.0).
2. On your Android phone, open the file and allow *Install unknown apps* for your browser/file manager if asked.
3. Install and play — no account, no internet, no ads.

> **Stable signature / توقيع ثابت:** since v1.6.1 every release is signed with the same permanent TNG key (SHA-256 fingerprint `d335a7ab…02f0c6`, see [docs/SIGNING.md](docs/SIGNING.md)) — future updates install directly over the installed version. One-time note: versions before v1.6.1 were signed with lost ephemeral keys, so moving to v1.6.1+ requires **one last uninstall**.
>
> **توقيع ثابت:** من إصدار v1.6.1 فصاعداً كل إصدار موقّع بنفس المفتاح الدائم، فتُثبَّت التحديثات القادمة فوق بعضها مباشرة. ملاحظة لمرة واحدة: الإصدارات الأقدم موقّعة بمفاتيح مؤقتة ضائعة، فالانتقال إلى v1.6.1 يتطلب **إزالة تثبيت واحدة أخيرة**.

You can also build it yourself (see below) or download the APK artifact from any successful CI run.

<div dir="rtl">

أو حمّل الملف من صفحة الإصدارات أعلاه، ثبّته، والعب فورًا دون إنترنت ودون تسجيل.

</div>

## ✨ Features / الميزات

- **11 real game modes** — every mode is a genuine engine configuration, not a decorative button:
  - **Classic / الكلاسيكي** — pure traditional experience.
  - **Marathon / الماراثون** — endless with rising difficulty.
  - **Quick Play / اللعب السريع** — short 2-minute rounds.
  - **Challenges / التحديات** — 8 goal-based challenges with one-time rewards.
  - **Time Attack / سباق الوقت** — 1, 3 or 5 minute score sprints.
  - **Survival / البقاء** — gravity ramps up every 20 seconds.
  - **Speed Mode / السرعة القصوى** — start at level 8 / 12 / 18.
  - **Puzzle Mode / الألغاز** — 12 handcrafted stages with fixed piece sets and move limits (each verified to have an unobstructed solving corridor).
  - **Zen / الاسترخاء** — calm gravity, no pressure.
  - **Adventure / المغامرة** — 15 sequential stages with goals, rewards and unlock progression (incl. garbage-clear, timed score storm, survival ramp and combo castle).
  - **Practice / الممارسة** — relaxed speed for training.
- **Guideline-style engine** in pure Kotlin: SRS rotation with wall kicks, 7-bag randomizer, hold, ghost piece, 5-piece preview, lock delay with reset cap, T-spin detection with **full vs mini distinction**, back-to-back, combos, perfect clears, guideline speed curve and scoring.
- **Animated color-coded event banners** for Tetris / T-Spin / Mini T-Spin / Back-to-Back / Perfect Clear / Combo / Level-up (AR/EN) — spring pop-in, gentle pulse, per-event colors and durations, haptic confirmation.
- **Juicy presentation FX (v1.3.0)** — cleared rows burn away with white-hot beams, floating "+points" popups, screen shake scaled to the moment (hard drop / T-spin / Tetris / perfect clear), shockwave rings, a combo-heat glow on the board frame, breathing ghost piece, and a 3·2·1·GO! countdown with sound before every fresh round.
- **Real announcer + real audio (v1.4.0)** — a live commentator (275 real voice clips from the owner-provided pack) reacts to everything: clears 1–3, Tetris, T-spins, perfect clears, back-to-back, combos, level-ups, danger & relief, score/lines milestones (10K→1M / 25→200 lines), "finish line in sight", time warnings, pause/resume, idle nudges, records, wins and game-over — with random variants so lines never repeat verbatim, plus a settings toggle & volume. Music is now the provided real tracks (menu theme + in-game Type A, switching to the intense Type B at level 8), and a fifth SFX pack **T99 Sounds** (22 real arcade recordings) with a distinct sound per clear tier and T-spin tier. 13 interface click-sounds (toggles, tabs, dialogs, game launch) complete the coat of paint.
- **T99 visual skin + game typography (v1.4.0)** — purchasable "T99 Look" block pack renders real sprites with per-piece colors, plus the real board frame and Hold/Next panel frames from the provided asset pack; new Orbitron (digits/score) + Changa (headings) + Cairo (body) font set gives the whole UI a game-grade look; new launcher icon.
- **Visual splendor (v1.5.0)** — image backdrops (the owner-provided pictures, theme-tinted) with a slow parallax starfield behind the game and home screens; the T99 skin now turns with **28 real rotation frames** (each verified cell-by-cell against the engine's SRS shapes); hard drops leave a fading column trail and every landing kicks up a dust puff; the board edge and last free row **pulse red in sync with the audio danger alarm**; the board frame is theme-tinted for all 13 themes with a glowing Hold/Next treatment; and a new **effects-intensity setting** (Low/Medium/High) scales particles, shake and glow for weak or strong devices alike.
- **الغلاف الصوتي الكامل (v1.6.0)** — تركيز صوتي حقيقي (مكالمة توقف اللعبة تلقائياً)، سلّم نغمة الكومبو مع شارة متزامنة بصرياً، موسيقى الخطر الديناميكية، خفوت الموسيقى تحت المعلق، صمت كامل في الخلفية، وصفّا «أعلى سلسلة/تتريس» في ملخص الجولة.
- **Full audio shell (v1.6.0)** — real audio focus (a call pauses the round automatically), a combo pitch ramp with a visually synced HUD chip, dynamic danger music, music ducking under the announcer, complete background silence, and best-combo/Tetrises rows in the round summary.
- **أصوات T99 هي الأساس (v1.7.0)** — الأصوات لم تعد سلعة في المتجر: تسجيلات T99 الحقيقية (22 مقطع أركيد) هي هوية اللعبة الصوتية الوحيدة والأساسية لكل اللاعبين مجاناً من أول تشغيل، مع سلسلة احتياط مُختبَرة تُغطي كل الأحداث داخل الحزمة نفسها، وحُذفت الحزم الاصطناعية الأربع من الحزمة (APK أخف).
- **موسيقى اللعب الجديدة (v1.8.0)** — إعادة بناء كاملة لمقطوعتَي الجولة: ترتيب أصلي حديث للحن Korobeiniki (الملكية العامة) بأسلوب T99 الطاقي — نسخة أساسية 149 BPM (بناء ← لحن ×2 ← نصف إيقاع ← جولة عبور) ونسخة خطر أسرع 162 BPM، بصيغة OGG لالتفاف حلقي بلا فجوة، وAPK أخف بـ ~6MB.
- **Rebuilt gameplay music (v1.8.0)** — the in-round themes are now original, modern chiptune-EDM arrangements of the public-domain Korobeiniki melody in an energetic Tetris-99-like style: a 149 BPM main theme (build-up → theme ×2 → half-time bridge → turnaround run) and a faster 162 BPM danger variant, rendered as OGG for gap-free MediaPlayer loops — and a ~6MB lighter APK.
- **واجهة زجاجية مصنّرة (v1.9.0)** — تكامل مكتبة [Haze](https://github.com/chrisbanes/haze): شرائح HUD وأزرار التحكم وصناديق Hold/Next على شاشة اللعب، وكل بطاقة وشارة في القوائم والمتجر، أصبحت زجاجاً مصنّراً يموّه خلفية الثيم خلفه؛ وشاشا الإيقاف وملخص الجولة تُظهران الجولة المتجمدة مموّهة خلف لوح زجاجي. على أندرويد 12+ ضباب حقيقي وعلى الأقدم طبقة احتياطية بنفس ألوان الثيم.
- **Haze glassmorphism UI (v1.9.0)** — the [Haze](https://github.com/chrisbanes/haze) library turns the HUD chips, control pad and Hold/Next boxes on the play screen, plus every card, coin badge and back pill across all menus, into frosted glass that blurs the theme backdrop behind it; the pause and round-summary sheets blur the whole frozen round. Real blur on Android 12+, graceful theme-tinted scrim on older devices.
- **واجهة بإحساس المحركات (v1.10.0)** — بتقنيات تصميم الألعاب الحديثة على أساس رياضيات محرك KorGE (`korlibs-math` 6): تجميد لحظة الصدمة (hit-stop) على التتريس وT-سبين واللوح المثالي مع بقاء التحكم حياً، نبضة تكبير للوح على كل إسقاط صلب وتتريس بمنحنى ارتداد korlibs، وضوء هبوط يضيء خلايا القطعة المثبتة للتو.
- **Engine-grade game feel (v1.10.0)** — modern game-design techniques driven by the KorGE engine's easing foundation (`korlibs-math` 6): a brief **hit-stop** freezes the falling clock on Tetris/T-spin/perfect-clear moments while steering stays live, a **zoom punch** (korlibs `EASE_OUT_BACK` recoil) weights every hard drop and Tetris+, and a **lock flash** lights the cells that just landed on a korlibs `EASE_OUT` decay.
- **Local store** — 13 visual themes (Neon Cyber, Galaxy, Aurora, Minimal, Retro Arcade, Crystal, Lava, Ocean, Monochrome, Golden, Nature, Pixel Art + default), 6 block packs and 5 effect packs (each with a distinct particle look: sparks, burst, trail, shatter, confetti). Sounds are **not** sold — since v1.7.0 the T99 recordings are the free base sound for everyone. Bought with locally earned coins; atomic purchase logic can never double-charge. Catalog lives in `assets/store.json` (prices editable without code changes).
- **Progression** — XP/levels, coins, 16 permanent achievements, 3 rotating daily tasks, per-mode best scores, lifetime statistics and a post-round summary with rewards.
- **Audio** — the T99 sound pack (22 real arcade recordings — the base and only SFX identity since v1.7.0, with a tested fallback chain covering every event inside the pack), the 275-clip announcer, 13 UI click-sounds and the music tracks (menu theme + the v1.8.0 original in-style Korobeiniki arrangements for normal and danger rounds; zen keeps its calm loop). Separate volume controls for SFX, announcer and music, auto-pause on background. All files are bundled locally — nothing is streamed or downloaded.
- **Bilingual UI** — full Arabic + English with automatic **RTL/LTR** switching, per-app language setting.
- **Comfort options** — dark themes, reduced-motion mode, haptics toggle, per-channel volumes, **effects-intensity levels**, optional image backdrops, **optional full-screen touch gestures** (tap = rotate, swipe = move, slow drag down = soft drop, fast flick down = hard drop, swipe up = hold — every action haptic-confirmed) alongside the always-available button pad.
- **First-run help + result sharing** — a bilingual "How to play" screen (shown once, always in the menu) and one-tap sharing of round results.
- **Offline-first by design** — the manifest requests **no INTERNET permission at all**; nothing can or does go online.

## 🧱 Tech stack / التقنيات

| Layer | Choice |
|---|---|
| Language | Kotlin 2.0.21 |
| UI | Jetpack Compose (BOM 2025.06.01) + Material 3 + Haze 1.6.2 glassmorphism + korlibs-math 6 (KorGE easing), Canvas-based playfield |
| Architecture | Single-activity, MVVM (`ViewModel` + `StateFlow`), manual DI container |
| Async | Kotlin Coroutines |
| Persistence | Room 2.6.1 (scores, stats, achievements, purchases, progress) + DataStore 1.1.1 (settings, wallet, session) |
| Audio | SoundPool (SFX + UI clicks) + MediaPlayer (music loops + announcer voices) |
| Build | Gradle 8.9 + Kotlin DSL, AGP 8.7.3 (compileSdk 35), version catalog |
| CI | GitHub Actions (tests + debug APK always, release APK + GitHub Release on `v*` tags) |

Package layout (feature packages as planned):

```
com.tetrisnewgeneration.game
├── engine/        # pure-Kotlin game engine (board, pieces, SRS, scoring, save)
├── modes/         # ModeConfig catalog, puzzles, challenges, adventure stages
├── ui/            # Compose screens, components, view models, navigation
├── audio/         # SfxEngine (SoundPool), MusicEngine (MediaPlayer)
├── themes/        # 12 themes + block/effect pack definitions
├── store/         # StoreItem model + catalog (loaded from assets/store.json)
├── data/          # Room database, DataStore settings, repositories
└── progression/   # achievements + daily task definitions
```

## 🔨 Build requirements / متطلبات البناء

- JDK 17 (Temurin recommended)
- Android SDK: platform **34**, build-tools **34.0.0**
- Android Studio Koala (or newer) *or* plain Gradle 8.9

### Open in Android Studio / الفتح في Android Studio

1. `File → Open` and select the project root.
2. Let Gradle sync (wrapper is included).
3. Run the `app` configuration on a device/emulator (API 24+).

### Command line / سطر الأوامر

```bash
# unit tests
./gradlew :app:testDebugUnitTest

# debug APK  → app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleDebug

# release APK → app/build/outputs/apk/release/app-release.apk
# (signed with the debug key unless TNG_KEYSTORE* env vars are provided)
./gradlew :app:assembleRelease
```

Release signing: define `TNG_KEYSTORE`, `TNG_KEYSTORE_PASSWORD`, `TNG_KEY_ALIAS`, `TNG_KEY_PASSWORD` to sign with your own keystore. Without them the release APK falls back to the debug key so it stays installable — clearly documented, no pretending.

## 🤖 CI/CD (GitHub Actions)

`.github/workflows/android.yml` on every push/PR:

1. Sets up JDK 17 + Android SDK.
2. Runs all unit tests.
3. Builds the debug APK and uploads it as a workflow artifact.
4. On a `v*` tag: builds the release APK **signed with the stable release keystore restored from Actions secrets** (a fingerprint gate fails the release if the signature is not the permanent TNG key — see [docs/SIGNING.md](docs/SIGNING.md)), and **publishes a GitHub Release with the APK attached**.

To publish a new version — **version-bump policy (mandatory)**: every fix or upgrade MUST change the version number.

1. Bump `versionCode` (+1, always) and `versionName` in `app/build.gradle.kts`.
2. Add an entry to [CHANGELOG.md](CHANGELOG.md).
3. `git tag vX.Y.Z && git push origin vX.Y.Z` → CI runs tests, builds, and publishes the release with the APK.

A tag that does not match `versionName` fails the build (CI guard). Docs-only changes do not create a release.

## 📚 Project documentation / وثائق المشروع

| Doc / الوثيقة | Purpose / الغرض |
|---|---|
| [CHANGELOG.md](CHANGELOG.md) | Version history + mandatory version-bump policy / سجل التغييرات وسياسة الإصدار الإلزامية |
| [docs/PLAN.md](docs/PLAN.md) | Detailed completion plan with honesty charter & audit baseline / خطة الإتمام وميثاق الأمانة |
| [docs/AUDIT.md](docs/AUDIT.md) | Evidence-frozen audit log incl. clean-env re-verification & APK inspection / سجل التدقيق بالأدلة |
| [docs/FINAL_REPORT.md](docs/FINAL_REPORT.md) | Final report: 12 acceptance criteria × evidence + install guide / التقرير النهائي ومصفوفة القبول |
| [docs/QA_CHECKLIST.md](docs/QA_CHECKLIST.md) | 10-item on-device QA checklist / قائمة ضبط الجودة على جهازك |
| [docs/SIGNING.md](docs/SIGNING.md) | Stable release signing: permanent keystore, secrets, fingerprint gate / سياسة التوقيع الثابت ومخزن المفاتيح الدائم |

## 🧪 Tests / الاختبارات

136 JVM unit tests cover: piece shapes & rotations (SRS + O-piece stability + wall kicks), collision & bounds, line clearing, scoring values (level multiplier, back-to-back, combos, perfect clear), **mini vs full T-spin classification and scoring**, gravity curve, hold semantics, hard/soft drop scoring, ghost piece, top-out/game-over, time-limit win, goal completion, puzzle configs, pause/resume, save/restore round-trip (serialization), store purchases (single debit, duplicate rejection, insufficient funds, free grants), XP progression, **catalog structural validation** (puzzles/adventure), v1.3.0 presentation curves, voice/SFX logic and **v1.5.0 visual effects** (effects-intensity parsing/clamps, drop-trail curve, dust budget bounds, danger intensity/pulse, audio-visual danger sync, rotation-frame naming safety, 13-theme backdrop coverage, **v1.6.0 audio policies** (combo pitch ramp, music routing, ducking, focus decisions)).

```bash
./gradlew :app:testDebugUnitTest     # reports in app/build/reports/tests/
```

## 📱 Verified environment / البيئة المُختبرة

- Compiled and unit-tested on JDK 17, AGP 8.5.2, Gradle 8.9.
- APK targets Android 8.0+ (minSdk 24, targetSdk 34); installable and playable fully offline (airplane-mode safe — the app has no network permission to begin with).
- Portrait-first design; the playfield scales across screen sizes. Orientation is locked to portrait in v1 (see limitations).

## ⚠️ Known limitations / قيود معروفة

- Screenshots will be added to this README as they become available.
- Portrait orientation only in v1 (responsive within portrait sizes).
- T-spins are classified as full or mini by the front-corner rule; the rare "TST kick upgrade" (mini promoted to full by the 5th kick index) is not implemented (documented limitation).
- Adventure/Puzzle stages ship with the 15 + 12 built-in levels listed above.
- Sounds are the T99 recordings only (v1.7.0); the four legacy synthesized packs were removed from the build, and the store no longer sells sound content.
- Release APKs are signed with the permanent TNG release key (see docs/SIGNING.md); a CI fingerprint gate fails any differently-signed release.

## 📄 Licenses / التراخيص

- **Code**: MIT — see [LICENSE](LICENSE).
- **Audio & icons**: generated by this project's scripts (`scripts/gen_audio.py`, `scripts/gen_icons.py`, `scripts/gen_music_v18.py`) — original content, CC0-style dedication within this repo. The in-game music (v1.8.0) is an original arrangement of the public-domain folk melody Korobeiniki.
- **Trademark notice**: "Tetris" is a registered trademark of The Tetris Company, LLC. This unofficial project uses the name descriptively at its owner's request, implements only uncopyrightable game mechanics, and ships no assets from any official Tetris product. Verify trademark requirements before any public/commercial distribution.

<div dir="rtl">

**تنبيه**: كلمة "Tetris" علامة تجارية مسجلة لشركة The Tetris Company. هذا المشروع غير رسمي ولا يتضمن أي أصول من منتجات Tetris الرسمية؛ تحقق من متطلبات العلامة التجارية قبل أي نشر عام أو تجاري.

</div>
