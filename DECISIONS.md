# Habla — Decision Log

Every assumption made where the brief (docs/PRODUCT_BRIEF.md) leaves a question
open is recorded here. Nothing is a silent assumption. Owner decisions are
marked DECIDED; engineering assumptions are marked ASSUMPTION and can be
changed by the owner at any time.

## Owner decisions (2026-12-31)

- DECIDED — App name: **Habla**. applicationId `com.deeper.habla`, launcher
  label "Habla". Repository: `Habla-Mobile`.
- DECIDED — Teaching accent: **Latin American Spanish** (es-419), one
  consistent accent across every recording and any TTS fallback.
- DECIDED — Single teaching voice: calm male voice, clear and unhurried
  (Achird, from the owner's TTS setup). Recorded as voice identity
  `achird-calm-male-pending` in the audio index.
- DECIDED — Arabic style: Egyptian colloquial for all explanations,
  instructions and feedback; simple MSA only for grammar terminology.
  Brief examples are the standard (اختار الإجابة الصح, not اختر الإجابة الصحيحة).

## Audio status (honest state)

- No lesson recording in this milestone is real, final, or reviewed.
  Every audio asset is a neutral placeholder tone, indexed with
  `reviewStatus = PLACEHOLDER_UNREVIEWED` and `source = PLACEHOLDER`,
  so the session loop and player work end to end.
- Real generation with the chosen voice plus human review of Spanish
  pronunciation (brief risk table) is a later milestone. The app UI says
  so plainly (الصوت الحقيقي لسه بيجهز، ده صوت مؤقت).
- No machine-made lesson recordings were synthesized in this milestone.

## Assumptions where the brief is open (brief 14.2)

1. Android compatibility — ASSUMPTION: minSdk 26, targetSdk/compileSdk 35
   (brief recommendation). Owner phone is a Samsung A35, well above 26.
2. Distribution route — ASSUMPTION: direct APK install for now; debug CI
   artifact only in this milestone. No Play, no release, no signing until
   the owner approves.
3. Signing-key ownership — OPEN: no release key exists yet. Owner must
   decide who retains it and its backup before any release.
4. Backup destination — ASSUMPTION: export/import (brief 10.6) is not in
   this milestone; when built, Storage Access Framework to Downloads.
5. Daily reminders — ASSUMPTION: omitted from the first version; the daily
   loop must work without notifications (brief 13). No notification
   permission requested.
6. Course continuation — ASSUMPTION: after lesson 30, complete A1 first;
   revisit when lessons 1-30 exist.

## Engineering decisions (brief 14.3 + standard)

- One app module with package boundaries from brief 11.1
  (app, core/{common,database,datastore,audio,content,designsystem},
  feature/{today,lesson,review,progress,settings,backup}); no multi-module
  split without a concrete benefit. Review/progress/settings/backup packages
  exist as boundaries; review runs inside the session loop this milestone,
  backup is a later milestone.
- Room (exportSchema, explicit migrations, no destructive fallback) +
  DataStore for preferences. Repositories are the boundary; typed AppError;
  CancellationException rethrown.
- Simplified SM-2 exactly as brief 2.7 (learning steps 10 min, 1, 3, 6, 12
  days; ease 2.5 clamp 1.3-3.0; established Hard x1.2, Good xease,
  Easy xeasex1.3; cap 180 days; lapse resets to learning + 10 min).
- Recognition/listening/review multiple-choice correct answers rate HARD,
  typed recall/production rate GOOD, wrong rates AGAIN; retry never
  reschedules and never marks mastery (brief 2.6, 2.7).
- No INTERNET permission, no accounts, backend, ads, analytics, paid APIs.
- Versions pinned exactly in gradle/libs.versions.toml: AGP 8.7.3,
  Kotlin 2.0.21, Compose BOM 2024.10.01, Room 2.6.1, DataStore 1.1.1.
  These are the versions verified in the owner's other projects on the
  available toolchain; upgrading is a separate, tested change.
- Content seeded into Room from authored definitions (lessons 1-2) with
  stable IDs; content version recorded; user progress separate from content.
- Session saves every answer incrementally; an unfinished session row stays
  distinguishable from a completed one (brief 4.8). Resume restarts the
  lesson session; exact mid-session position restore is a later refinement.

## Conflicts with standing rule sheets (sheets win, owner decision 2026-12-31)

- Digits: brief 6.7 asks Arabic-Indic digits in the Arabic shell; the
  arabic-ui-copy sheet mandates Latin digits only. Sheet wins: Latin digits.
- Spacing: brief 7.4 allows 20dp screen padding / 40dp token; the
  professional-ui-design sheet mandates the 8dp grid only. Sheet wins:
  16dp screen padding, spacing tokens 4/8/12/16/24/32/48.
- Fonts: brief 6.11/7.3 recommends bundled Noto Sans Arabic + Inter.
  Not bundled this milestone (licensing/size check pending); system fonts
  with the brief type scale. Recorded as an open item, not silently dropped.
- Brief palette/type scale adopted as semantic tokens (no hex in screens).

## Push/CI note (2026-12-31)
- The Muse GitHub App cannot push `.github/workflows/*` (403) or binary
  files through its UTF-8 snapshot. To keep the owner's manual step to
  exactly one file (`ci.yml`), CI installs Gradle 8.9 itself instead of
  using the wrapper jar, and the placeholder audio is a generated tone
  instead of a bundled mp3. Real Achird recordings will ship as files in
  the audio milestone; how binaries enter the repo is decided then.

## Brand and UI redesign (2027-01-01)

- DECIDED (owner) — Forest/cream/terracotta identity, tagline "Learn Spanish.
  Speak Confidently.", bottom navigation, per the owner's mockup.
- Logo system and illustrations are original vectors (docs/brand, res/drawable).
  Fonts: Noto Sans Arabic + Inter are now bundled (OFL, docs/licenses),
  superseding the "not bundled" note above.
- Navigation: Today, Vocabulary, Progress, Settings. No separate "Learn" tab:
  it would duplicate Today.
- ASSUMPTION — A review-only session (due words only) is available from Today;
  it does not complete a lesson.
- The home progress bar shows bundled lessons completed, never CEFR proficiency.
- Streaks are not shown. Backup/export is not implemented, so not listed.
- versionCode 2 / 0.2.0. No release, no signing key. CI debug APKs are signed
  with a throwaway key per runner, so one cannot update another in place.
