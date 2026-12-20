# Open-Source Country Code Picker Library — AI Agent Implementation Plan & Tracker

> **Purpose:** This is a self-contained execution guide and live progress tracker for an AI coding agent building a standalone, open-source Android/Compose Country Code Picker library from the provided seed files.
> **Important:** This document intentionally contains **no references to the original private application repository**. All source inputs must be supplied in the seed directory (see Section 2) before starting.

---

## 1. Project Configuration (Fill Before Starting — Or Confirm Defaults)

Before beginning Phase 1, verify these configuration values (ask the user if any marked **[REQUIRED]** are unset):

| Setting | Value / Default | Notes |
|---|---|---|
| **GitHub Username / Org** | `Aksx73` **[REQUIRED]** | Used for `io.github.<user>` group ID & repo URLs |
| **Repository Name** | `compose-country-picker` (suggested) | Kebab-case GitHub repo name |
| **Base Package** | `io.github.aksx73.countrycodepicker` | Replaces original app package |
| **Maven Group ID** | `io.github.aksx73` (proposed lowercase to match base package & Maven convention) | Matches GitHub namespace for Maven Central |
| **Core Artifact ID** | `countrypicker-core` | Pure data, parsing, formatting, validation |
| **Compose Artifact ID** | `countrypicker-compose` | Material 3 Expressive bottom sheet & UI components |
| **Initial Version** | `0.1.0` | Semantic Versioning (`MAJOR.MINOR.PATCH`) |
| **License** | `Apache-2.0` | Standard Android OSS license |
| **Publishing Target** | `Maven Central` (configured via `com.vanniktech.maven.publish`) | GPG signing skipped locally when no key is set |
| **Target `minSdk` / `compileSdk`** | `minSdk = 24`, `compileSdk = 37.1` | Required by Compose BOM `2026.12.00` / Compose `1.13.1` |
| **Material 3 Target** | `1.5.0` (Expressive) | Uses `SegmentedListItem`, `MaterialExpressiveTheme`, `MotionScheme.expressive()` |

---

## 2. Expected Seed Files at Startup

The agent expects these files in the workspace (e.g., inside `seed/` or the project root before moving them into modules):

1. `CountryCodeUtil.kt` — Country dataset (`240+` countries), `CountryCodeOption`, `PhoneValidationRule`, `ParsedPhone`, search/filter helpers, `detectDeviceCountry(Context)`, E.164 `parsePhoneComponents`, `formatFullPhoneWithPlus`, `isValidPhoneNumber`, `getAllowedLengthRange`, and `isoToFlagEmoji`.
2. `CountryCodePickerBottomSheet.kt` — Material 3 `ModalBottomSheet` picker (`CountryCodePickerBottomSheet`), `CountryPickerColors`, `CountryPickerDefaults`, inline vector icons (`DefaultSearchIcon`, `DefaultCloseIcon`), slot parameters, test tags (`ccp_search_input`, `ccp_country_list`), and `@Preview` composables.
3. `CountryCodePickerUtilTest.kt` — Existing JUnit4 unit tests covering country list integrity, filtering, searching, E.164 parsing, formatting, validation rules, and flag emoji conversion.
4. `PLAN_AND_TRACKER.md` — This file.

> **Agent Rule:** Once the seed files are migrated into their final module packages, delete the temporary `seed/` folder so it is never committed to the published library.

---

## 3. Target Repository Architecture

```text
<repo-root>/
├── .github/
│   ├── workflows/
│   │   ├── pr-ci.yml                 # Runs on every PR & push to main
│   │   └── release.yml               # Runs on v*.*.* tags -> publish + GitHub Release
│   ├── ISSUE_TEMPLATE/
│   │   ├── bug_report.yml
│   │   └── feature_request.yml
│   ├── PULL_REQUEST_TEMPLATE.md
│   └── dependabot.yml
├── build-logic/ (or root conventions)
├── countrypicker-core/
│   ├── api/
│   │   └── countrypicker-core.api    # Binary Compatibility Validator dump
│   ├── consumer-rules.pro
│   └── src/
│       ├── main/kotlin/.../core/
│       └── test/kotlin/.../core/
├── countrypicker-compose/
│   ├── api/
│   │   └── countrypicker-compose.api # Binary Compatibility Validator dump
│   ├── consumer-rules.pro
│   └── src/
│       ├── main/kotlin/.../compose/
│       └── test/kotlin/.../compose/  # Robolectric Compose UI tests
├── sample/
│   └── src/main/...                  # Demo app showcasing all picker & validation modes
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── config/
│   └── detekt/detekt.yml             # Static analysis config
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── README.md
├── CHANGELOG.md
├── CONTRIBUTING.md
├── SECURITY.md
└── LICENSE
```

### Architectural Principles
1. **Clean Separation (`core` vs `compose`)**:
   - `:countrypicker-core` must **not** depend on Jetpack Compose UI or Material 3. Consumers using XML Views, ViewModels, or Ktor/backend validation can depend solely on `countrypicker-core`.
   - If `:countrypicker-core` retains `@Immutable` for Compose stability, either use `compose-runtime-annotation` / Compose stability config, or keep `CountryCodeOption` & `PhoneValidationRule` immutable `data class`es without heavyweight Compose UI dependencies.
   - `:countrypicker-compose` depends on `api(project(":countrypicker-core"))` (so consumers automatically get `CountryCodeOption`, `CountryCodeUtil`, etc.) and Material 3.
2. **Zero Bundled XML / Icon Overhead**:
   - Preserve the zero-`R.*` and zero-`material-icons-core` design from the seed files.
3. **Explicit Public API Surface**:
   - Enable `kotlin { explicitApi() }` in both `:countrypicker-core` and `:countrypicker-compose`.
   - Keep internal helpers (`DefaultSearchIcon`, `DefaultCloseIcon`, `CountryCodePickerSheetContent`, `DefaultCountryPickerRow`, `resolveCountry`) `internal` or `private`.
4. **Consumer-Friendly Defaults**:
   - Audit hardcoded defaults in `CountryCodeUtil` (`DEFAULT_COUNTRY_CODE`, `DEFAULT_PHONE_CODE`, `DEFAULT_PREFERRED_COUNTRY_CODES`) and document them clearly—or make `preferredCountryCodes` default to `emptyList()` in the library UI while keeping `CountryCodeUtil.DEFAULT_PREFERRED_COUNTRY_CODES` available as an opt-in preset (or vice versa, documented prominently).
   - Ensure `CountryCodePickerBottomSheet` handles Material 3 bottom sheet state safely across target M3 versions (use stable `rememberModalBottomSheetState(skipPartiallyExpanded = skipPartiallyExpanded)` unless explicitly targeting M3 `1.5.0+`).

---

## 4. Detailed Step-by-Step Implementation Plan

### Phase 0 — Workspace & Seed Verification
- [ ] **0.1** Verify all seed files (`CountryCodeUtil.kt`, `CountryCodePickerBottomSheet.kt`, `CountryCodePickerUtilTest.kt`) exist in the workspace.
- [ ] **0.2** Confirm project configuration placeholders (`<GITHUB_USERNAME>`, `<BASE_PACKAGE>`, `<LICENSE>`, `<PUBLISH_TARGET>`, Material 3 target version).
- [ ] **0.3** Initialize Git repository (`main` default branch) and `.gitignore` (excluding `.gradle/`, `build/`, `local.properties`, `.idea/`, `*.keystore`, `*.jks`).

### Phase 1 — Gradle Build, Version Catalog & Quality Tooling Setup
- [ ] **1.1** Initialize Gradle Wrapper (JDK 17 or 21 compatible; Gradle 8.x/9.x) and `settings.gradle.kts` including `:countrypicker-core`, `:countrypicker-compose`, and `:sample`.
- [ ] **1.2** Create `gradle/libs.versions.toml` with stable, widely compatible versions:
  - Android Gradle Plugin (`android-library`, `android-application`)
  - Kotlin + Kotlin Compose Compiler plugin
  - Compose BOM + Material 3 + UI Tooling Preview + UI Test JUnit4/Manifest
  - JUnit 4, Robolectric, AndroidX Test Core/JUnit
  - Quality plugins: Spotless/ktlint, Detekt, Binary Compatibility Validator (`kotlinx-binary-compatibility-validator`), Dokka, and `com.vanniktech.maven.publish`.
- [ ] **1.3** Configure root `build.gradle.kts` and `gradle.properties` (non-transitive R classes, AndroidX, build cache, publishing POM properties).
- [ ] **1.4** Configure library `build.gradle.kts` for `:countrypicker-core` and `:countrypicker-compose`:
  - Set `namespace`, `compileSdk`, `minSdk` (21 or 24), `JavaVersion` / `jvmTarget = 17` (prefer JVM 17 bytecode for maximum downstream library compatibility, even if built with JDK 21).
  - Enable `kotlin { explicitApi() }`.
  - Add `consumerProguardFiles("consumer-rules.pro")`.
  - Enable Robolectric unit tests (`testOptions.unitTests.isIncludeAndroidResources = true`) in `:countrypicker-compose` so Compose UI tests run fast on JVM in CI without an emulator!

### Phase 2 — Migrate & Harden `:countrypicker-core`
- [ ] **2.1** Move `CountryCodeUtil.kt` into `countrypicker-core/src/main/kotlin/<pkg>/core/` and update package declarations.
- [ ] **2.2** Decouple `:countrypicker-core` from Compose UI dependencies; check `@Immutable` handling (keep lightweight runtime annotation or document stability).
- [ ] **2.3** Apply `explicitApi()` modifiers (`public` / `internal`) and review all public signatures:
  - `CountryCodeOption`, `PhoneValidationRule`, `ParsedPhone`
  - `allCountries`, `filterCountries`, `preferredCountries`, `findCountryByIso`, `findCountryByPhoneCode`, `searchCountries`, `detectDeviceCountry`, `parsePhoneComponents`, `normalizePhoneDigits`, `formatFullPhoneWithPlus`, `isValidPhoneNumber`, `getAllowedLengthRange`, `isoToFlagEmoji`
- [ ] **2.4** Audit dataset & edge cases:
  - Verify all ISO alpha-2 codes are unique, uppercase, 2 ASCII letters, valid numeric `phoneCode`, and `minLength in 4..maxLength <= 15`.
  - Add optional helper for localized country names via `Locale` (e.g., `CountryCodeOption.localizedName(locale: Locale = Locale.getDefault(), showIsoCode: Boolean = true)`).
  - Add complete KDoc comments on every public symbol.
- [ ] **2.5** Migrate `CountryCodePickerUtilTest.kt` into `countrypicker-core/src/test/...` and verify `./gradlew :countrypicker-core:testDebugUnitTest` passes.

### Phase 3 — Migrate & Harden `:countrypicker-compose`
- [ ] **3.1** Move `CountryCodePickerBottomSheet.kt` into `countrypicker-compose/src/main/kotlin/<pkg>/compose/` and update imports to reference `:countrypicker-core`.
- [ ] **3.2** Apply `explicitApi()` modifiers across `CountryPickerColors`, `CountryPickerDefaults`, and `CountryCodePickerBottomSheet`.
- [ ] **3.3** Check Material 3 compatibility:
  - Replace or verify `rememberBottomSheetState` (`enabledValues`) vs standard `rememberModalBottomSheetState(skipPartiallyExpanded = skipPartiallyExpanded)` and `surfaceContainerHighest` so consumers on standard stable Material 3 versions compile cleanly.
- [ ] **3.4** Verify accessibility & semantics:
  - Preserve `semantics { selected = isSelected }` on rows.
  - Ensure `clearSearchContentDescription`, `searchLeadingIcon` content description/semantics, and minimum touch target sizes (`>= 48.dp`) are compliant.
  - Preserve `testTag`s (`ccp_search_input`, `ccp_country_list`) and optionally expose tag constants in `CountryPickerDefaults` (e.g., `SEARCH_INPUT_TEST_TAG`, `COUNTRY_LIST_TEST_TAG`) for downstream UI testing.
- [ ] **3.5** Add optional convenience components (if in scope for v1.0):
  - `CountryCodePickerChip` / trigger button displaying flag + dial code + dropdown chevron.
  - `CountryPhoneTextField` (optional wrapper combining trigger + national number `OutlinedTextField` + validation state).
- [ ] **3.6** Add complete KDoc and `@Preview` functions (light & dark theme).

### Phase 4 — Comprehensive Test Suite (PR Regression Gate)
Every test below must be implemented and automated so **any external GitHub PR** is verified automatically.

- [ ] **4.1 Core Unit Tests (`:countrypicker-core:testDebugUnitTest`)**:
  - **Dataset Integrity:** `>= 240` countries, unique 2-letter uppercase ISO codes, digits-only calling codes, `minLength in 4..maxLength <= 15`, no blank names, deterministic alphabetical sorting.
  - **Filtering & Preferred:** `allowedIsoCodes` (case-insensitive, whitespace-trimmed), `excludedIsoCodes`, combined allow+exclude, preserving order in `preferredCountries`, ignoring unknown ISOs.
  - **Search:** case-insensitive name match, ISO code match, dial code match with/without `+`, blank query returns full list, field toggles (`matchByName`, `matchByIsoCode`, `matchByDialCode`), no-match returns empty list.
  - **E.164 Parsing (`parsePhoneComponents`):** `+91`, `+1` default (`US`) vs `primaryCountryOverrides` (`CA`), `+44`, `+971`, longest prefix disambiguation (e.g., `+1` vs `+1242` Bahamas or `+7` vs `+77` Kazakhstan if applicable), blank input fallback, national number without `+`, national number prefixed with default phone code without `+`.
  - **Formatting & Normalization:** `normalizePhoneDigits` with/without `stripLeadingZero`, stripping spaces/dashes/parentheses, `formatFullPhoneWithPlus` blank handling and default phone code fallback.
  - **Validation (`isValidPhoneNumber` & `getAllowedLengthRange`):** valid/invalid lengths per country (IN, US, CA, AE, SG, etc.), `allowedFirstDigits` enforcement, `stripLeadingZero = true`, `PhoneValidationRule` override (length, first digit, `customRegex`), ambiguous shared calling codes resolved via `countryIso`, unknown phone code fallback bounds.
  - **Flag Emoji (`isoToFlagEmoji`):** lowercase/uppercase valid ISO, whitespace-trimmed ISO, invalid/empty/numeric inputs returning custom or default fallback emoji.
- [ ] **4.2 Android / Robolectric Core Tests (`:countrypicker-core:testDebugUnitTest`)**:
  - `detectDeviceCountry(context)` tests using Robolectric `ShadowTelephonyManager`:
    - Priority 1: `networkCountryIso`
    - Priority 2: `simCountryIso` when network ISO is empty/invalid
    - Priority 3: `Locale.getDefault()` when telephony ISOs are unavailable
    - Priority 4: `fallbackIsoCode` when device locale isn't in filtered `countries` list.
- [ ] **4.3 Compose UI Tests (`:countrypicker-compose:testDebugUnitTest` via Robolectric + `createComposeRule()`)**:
  - Renders title, search field (`ccp_search_input`), preferred section, divider, and full list (`ccp_country_list`).
  - Typing `"India"` or `"+971"` filters rows and hides preferred section & divider during active search.
  - Clicking clear search button restores preferred section and full list.
  - Typing a non-matching query renders `emptyStateText`.
  - Clicking a country row invokes `onSelect` with the expected `CountryCodeOption`.
  - `selectedCountryCode` highlights the selected row and sets `SemanticsProperties.Selected = true`.
  - `allowedCountryCodes` & `excludedCountryCodes` restrict displayed options.
  - Toggling `showSearchBar = false`, `showFlag = false`, `showDialCode = false`, `showIsoCode = false`, `showPreferredDivider = false` updates rendered output.
  - Custom `itemContent` slot and `rowTrailingContent` slot render as provided.
  - `dismissOnBackPress` / `onDismiss` callback behavior.
- [ ] **4.4 API & Static Checks**:
  - Run `./gradlew apiDump` to generate `.api` files for `:countrypicker-core` and `:countrypicker-compose`.
  - Verify `./gradlew apiCheck` passes.
  - Verify `./gradlew spotlessCheck` (or `ktlintCheck`), `./gradlew detekt`, and `./gradlew lint` pass with zero errors.

### Phase 5 — `:sample` App & Visual Verification
- [ ] **5.1** Build `:sample` Android app using `implementation(project(":countrypicker-compose"))`.
- [ ] **5.2** Demonstrate:
  - Trigger field showing detected device country (`detectDeviceCountry`).
  - Opening `CountryCodePickerBottomSheet` with search and preferred countries.
  - Live phone validation feedback (`isValidPhoneNumber`) and E.164 output (`formatFullPhoneWithPlus`).
  - Theme toggle (Material 3 Dynamic / Light / Dark) and custom `CountryPickerColors` / `itemContent` example.
- [ ] **5.3** Verify `:sample:assembleDebug` and `:sample:assembleRelease` (with R8 minification enabled to prove `consumer-rules.pro` causes no runtime issues).

### Phase 6 — CI/CD Pipeline & GitHub Repository Governance
Set up automated checks so external contributor PRs cannot break tests, formatting, binary compatibility, or builds.

- [ ] **6.1** Create `.github/workflows/pr-ci.yml`:
  - Triggers: `pull_request` (targeting `main`) and `push` (to `main`).
  - Concurrency group to cancel stale runs on force-push/updates.
  - Permissions: `contents: read`.
  - Jobs:
    1. **`quality-and-tests`** (ubuntu-latest, JDK 17/21 via `actions/setup-java` + `gradle/actions/setup-gradle`):
       - `./gradlew spotlessCheck` (or `ktlintCheck`)
       - `./gradlew detekt`
       - `./gradlew apiCheck`
       - `./gradlew :countrypicker-core:testDebugUnitTest :countrypicker-compose:testDebugUnitTest`
       - `./gradlew :countrypicker-core:lintDebug :countrypicker-compose:lintDebug`
       - Upload JUnit XML test reports & Lint HTML reports as artifacts on failure (`if: always()`).
    2. **`sample-build`** (depends on or runs in parallel):
       - `./gradlew :sample:assembleDebug`
       - `./gradlew :sample:assembleRelease` (or `lintRelease` / R8 check).
    3. *(Optional)* **`instrumented-tests`** (only on `main` or manual/labeled PRs if emulator matrix is desired, using `reactivecircus/android-emulator-runner`, since Robolectric Compose UI tests already run fast on every PR).
- [ ] **6.2** Create `.github/workflows/release.yml`:
  - Trigger: `push` tags matching `v*.*.*` (or `workflow_dispatch`).
  - Runs full verification (`apiCheck`, tests, lint) before publishing.
  - Publishes `:countrypicker-core` and `:countrypicker-compose` to Maven Central using `com.vanniktech.maven.publish` + GitHub Secrets (`ORG_GRADLE_PROJECT_mavenCentralUsername`, `ORG_GRADLE_PROJECT_mavenCentralPassword`, `ORG_GRADLE_PROJECT_signingInMemoryKey`, `ORG_GRADLE_PROJECT_signingInMemoryKeyPassword`).
  - Generates Dokka docs (optional GitHub Pages deploy) and creates a GitHub Release with auto-generated release notes.
- [ ] **6.3** Add `.github/dependabot.yml` (weekly updates for `gradle` and `github-actions`).
- [ ] **6.4** Add `.github/PULL_REQUEST_TEMPLATE.md`, `.github/ISSUE_TEMPLATE/bug_report.yml`, and `.github/ISSUE_TEMPLATE/feature_request.yml`.
- [ ] **6.5** Document **GitHub Branch Protection Rules** for `main` in `CONTRIBUTING.md` / README notes for the maintainer (require PR before merging, require `quality-and-tests` and `sample-build` status checks to pass, dismiss stale approvals).

### Phase 7 — Open-Source Documentation & Dry-Run Publish
- [ ] **7.1** Write `LICENSE` (`Apache-2.0` or `MIT`).
- [ ] **7.2** Write `README.md`:
  - Project badges (Maven Central, CI build status, API 21+/24+, License).
  - Feature highlights (lightweight, zero `R.*`/XML/icon dependencies, Material 3 customizable bottom sheet, E.164 parser & per-country validator).
  - Installation (`core` only vs `compose`, `libs.versions.toml` + `build.gradle.kts` snippets).
  - Quick-start code snippets (BottomSheet picker + phone parsing/validation).
  - Full customization parameters table & screenshots placeholder section.
- [ ] **7.3** Write `CONTRIBUTING.md` (how to run tests locally, `./gradlew spotlessApply`, `./gradlew apiDump`, PR checklist) and `CHANGELOG.md` (`[Unreleased]` / `[0.1.0]`).
- [ ] **7.4** Write `SECURITY.md` (vulnerability reporting instructions).
- [ ] **7.5** Run final local verification & publish dry-run:
  - `./gradlew spotlessCheck detekt apiCheck testDebugUnitTest lintDebug :sample:assembleDebug publishToMavenLocal`
  - Clean up `seed/` temporary directory if used.
  - Verify `git status` is clean of secrets/build artifacts.

---

## 5. Live Task Tracker (Update as Work Progresses)

Status Legend: `[ ]` Pending | `[/]` In Progress | `[x]` Done | `[!]` Blocked

| ID | Phase | Task | Verification / Output | Status |
|---|---|---|---|---|
| T-01 | Phase 0 | Verify seed files & confirm config placeholders | Config table filled with proposed defaults | [x] |
| T-02 | Phase 0 | Initialize repo structure & `.gitignore` | Clean git repo on `main` | [x] |
| T-03 | Phase 1 | Setup Gradle wrapper, `settings.gradle.kts`, `libs.versions.toml` | Gradle 9.6.0, AGP 9.5.3, M3 1.5.0 | [x] |
| T-04 | Phase 1 | Configure library modules, `explicitApi()`, Spotless/ktlint, Detekt 2, BCV, Dokka, Maven Publish | Verified via Gradle build & tasks | [x] |
| T-05 | Phase 2 | Migrate & harden `:countrypicker-core` (`CountryCodeUtil` + KDoc + `localizedName`) | Compiles with `explicitApi()` | [x] |
| T-06 | Phase 2 | Port `CountryCodePickerUtilTest` & add `detectDeviceCountry` Robolectric tests | `:countrypicker-core:testDebugUnitTest` passed | [x] |
| T-07 | Phase 3 | Migrate & harden `:countrypicker-compose` (Expressive M3 1.5.0 `SegmentedListItem` bottom sheet) | Compiles with `explicitApi()`, zero warnings | [x] |
| T-08 | Phase 4 | Implement Compose UI tests (`ccp_search_input`, `ccp_country_list`, slots, filters) | 11/11 `:countrypicker-compose:testDebugUnitTest` passed | [x] |
| T-09 | Phase 4 | Generate Binary Compatibility `.api` files & run `apiCheck` / `lint` / `detekt` / `spotlessCheck` | All static checks green | [x] |
| T-10 | Phase 5 | Build `:sample` app showcasing picker, validation, Expressive theming & R8 build | `:sample:assembleDebug` & release passed | [x] |
| T-11 | Phase 6 | Add `.github/workflows/pr-ci.yml`, `release.yml`, `dependabot.yml`, PR/Issue templates | Created & aligned with local Gradle tasks | [x] |
| T-12 | Phase 7 | Write `LICENSE`, `README.md`, `CONTRIBUTING.md`, `CHANGELOG.md`, `SECURITY.md` | Docs complete | [x] |
| T-13 | Phase 7 | Remove seed files & old `app/`, run full local verification + `publishToMavenLocal` | Full suite + Maven local passed (287 tasks) | [x] |

---

## 6. PR Acceptance Gate Summary (For External Contributors)

Every incoming Pull Request on GitHub must automatically pass the following checks in `pr-ci.yml` before merge:

1. **Formatting & Static Analysis:** `spotlessCheck` (or `ktlintCheck`) + `detekt`
2. **Android Lint:** `:countrypicker-core:lintDebug` + `:countrypicker-compose:lintDebug`
3. **Binary Compatibility:** `apiCheck` (fails if a PR unintentionally alters public API without updating `.api` files via `apiDump`)
4. **Core Unit & Device-Detection Tests:** `:countrypicker-core:testDebugUnitTest`
5. **Compose UI Tests (Robolectric):** `:countrypicker-compose:testDebugUnitTest`
6. **Sample App & Shrinking Build:** `:sample:assembleDebug` + `:sample:assembleRelease`
