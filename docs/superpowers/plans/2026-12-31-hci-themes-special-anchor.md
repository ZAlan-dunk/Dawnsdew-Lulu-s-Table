# 懒羊羊当大厨~ v0.6.9-Bata HCI 交互优化、6 套多布局皮肤与特典阅读锚点实施计划

> **For agentic workers:** Execute task-by-task with verification after each milestone. Every step preserves package identity, local data compatibility, and offline-first behavior.

**Goal:** Deliver the v0.6.9-Bata UI/HCI redesign, 6 selectable skins (2 minimalist baselines + 4 colorful multi-layout skins with subtle reduced-motion-safe effects), and persistent Yunfeng Special scroll/anchor restoration across both Android and iOS PWA.

**Architecture:** Extract pure Java domain helpers (`ThemeMode`, `SpecialReadingState`, `SpecialReadingRepository`, `RecipeStepTimers`, `ShoppingCategorizer`, `AmbientBackdropView`, `MotionSpec`) tested on JVM before integrating into `MainActivity.java`; mirror all pure rules in `docs/pwa/core.js` with Node tests before wiring `docs/pwa/styles.css` + `app.js` + `service-worker.js`.

**Tech Stack:** Native Android Java 17 (AGP 8.13.0, Gradle 8.14.3, AndroidX Core & RecyclerView only, JUnit 4) + Zero-dependency Vanilla HTML/CSS/JS PWA (Node `node:test`).

## Global Constraints

- Android package ID stays `com.dawns.tingstable`; app label stays `懒羊羊当大厨~`; `minSdk 26`, `targetSdk 36`.
- Android version upgrades to `versionCode 15`, `versionName '0.6.9-Bata'`; update `.github/workflows/android-verify.yml` assertions accordingly.
- PWA version upgrades to `v0.6.9-Bata` with `CACHE_NAME = "lazy-sheep-chef-lulu-v0.6.9-bata-1"`; never embed any GitHub token in `docs/pwa/`.
- Cloud sync boundary remains collections & custom recipes only; skins, reading progress, step checks, and shopping check states stay device-local.
- All animations must degrade cleanly when system animations are disabled (`MotionSpec.enabled()` / `prefers-reduced-motion`).

---

### Task 1: Android Pure Domain Models, Utilities & Unit Tests
- Update `ThemeMode.java` to support 6 skins (`light`, `night`, `plum`, `peach`, `sea`, `star`) with backward compatibility for `"dark"` and metadata (`displayName`, `subtitle`, `minimalist`, `dark`, `layoutStyle`).
- Add `SpecialReadingState.java` and `SpecialReadingRepository.java` for persistent per-special scroll position, pixel offset, last recipe ID/index/title, and list/grid mode.
- Add `RecipeStepTimers.java` (extracts minute durations from Chinese recipe step text) and `ShoppingCategorizer.java` (shared category grouping matching `PantryRepository`).
- Add `AmbientBackdropView.java` and extend `MotionSpec.java` with subtle reduced-motion-safe effects (`jellyTap`, `starSpark`, `anchorPulse`, `dishSwap`, `staggeredEnter`).
- Write/update JUnit 4 tests (`ThemeModeTest`, `SpecialReadingStateTest`, `RecipeStepTimersTest`, `ShoppingCategorizerTest`) and run `./gradlew.bat testDebugUnitTest`.

### Task 2: Android `MainActivity.java` UI, 6-Skin Engine & HCI Flows
- Upgrade `MainActivity.java` theme system to 6 full palettes + corner-radius tokens + `AmbientBackdropView` + floating frosted-feel bottom dock + interactive 6-skin chooser bottom sheet.
- Implement multi-layout Home (`HOME`): classic minimalist (`light`/`night`), pastel 3-tile watercolor (`plum`), asymmetric Bento (`peach`), horizontal inspiration rail (`sea`), and midnight amber spotlight (`star`), each with tonight shuffle + clickable stats + Yunfeng continue-reading card + unified collections/sync card.
- Upgrade `RECIPES` with Eastern micro-seals, dismissible active filter pills, pantry readiness hints, and star-spark favorite animation.
- Upgrade `DETAIL` with editorial header, keep-screen-on toggle (`FLAG_KEEP_SCREEN_ON`), pantry ingredient comparison + one-tap add all missing, and interactive tap-to-complete steps with auto-detected live countdown timers.
- Upgrade `PANTRY` with 1-tap cycling status pills (`充足 → 不多 → 用完`) + contextual Snackbar (`加入清单`).
- Upgrade `SPECIAL_DETAIL` (Yunfeng 150) with persistent scroll/offset restoration on resume/recreate/re-entry, anchor highlight pulse, resume banner, inline search by title/index, compact list / 2-column gallery toggle, and floating quick-anchor/top capsule.
- Upgrade `SHOPPING` with aisle grouping, zero-popup tap-to-check into "已买到" section, and sticky batch restock bar with undo.
- Upgrade `FORM` with quick dual-field ingredient adder helper while preserving full compatibility with existing custom recipes.

### Task 3: iOS PWA Full Visual & HCI Parity (`docs/pwa/`)
- Update `docs/pwa/core.js`: `v0.6.9-Bata`, 6 skins, 11-group Chinese ingredient synonyms + matcher, `extractStepMinutes`, `guessIngredientCategory`, `specialProgress` normalization and export/import preservation.
- Update `docs/pwa/styles.css` & `index.html`: 6 skins (2 minimalist + 4 colorful multi-layout with subtle ambient orbs/shimmer/steam/stars), floating frosted dock, editorial serif/sans hierarchy, 48px targets, safe areas, `prefers-reduced-motion` fallback.
- Update `docs/pwa/app.js`: 6-skin chooser modal, 5 home layout structures, tonight shuffle, Yunfeng scroll/anchor persistence across iOS standalone reload & external link round-trips (`visibilitychange`/`pagehide` + click-time persist), inline search & 1/2-col toggle, recipe active filter pills & readiness badges, detail Wake Lock & interactive step timers, pantry 8-shelf grouping & 1-tap status cycle with Snackbar, grouped zero-popup shopping with batch restock + undo.
- Update `docs/pwa/service-worker.js` cache name and expand `docs/pwa/tests/core.test.js` & `static.test.js`.

### Task 4: Versioning, CI Config, Docs & Full Verification
- Bump `app/build.gradle` to `versionCode 15`, `versionName '0.6.9-Bata'` and update `.github/workflows/android-verify.yml` accordingly.
- Update `README.md`, `CHANGELOG.md`, `docs/APP_DEVELOPMENT_MEMORY.md`, `docs/FEATURE_PARITY_MATRIX-v0.6.9-Bata.md`, `docs/RELEASE_NOTES-v0.6.9-Bata.md`, `docs/requirements-v0.6.9-Bata.md`.
- Run `node --test docs/pwa/tests/*.test.js` and `./gradlew.bat testDebugUnitTest lintDebug lintRelease assembleRelease` with `ANDROID_HOME=D:\WorkSoft\Android\Sdk`.
- Verify git diff cleanly, commit, push to `origin main`, and inspect GitHub Actions run status.
