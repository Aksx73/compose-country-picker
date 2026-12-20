# Repository Guidelines

## Project Overview

Multi-module Android & Jetpack Compose **Material 3 Expressive** country code picker library published to Maven Central under `io.github.aksx73`:

- `:countrypicker-core` — Pure country dataset (240+ countries), filtering, search, `detectDeviceCountry`, E.164 parsing/formatting, per-country validation, flag emoji helpers, and `Locale`-based localized names.
- `:countrypicker-compose` — Material 3 `1.5.0+` Expressive `CountryCodePickerBottomSheet`, `CountryPickerColors`, and `CountryPickerDefaults`. Depends on `api(project(":countrypicker-core"))`.
- `:sample` — Demo app showcasing device detection, Expressive M3 theming (Dynamic/Light/Dark), live validation, default sheet, custom `itemContent` slot, and R8-minified release builds.

Base package: `io.github.aksx73.countrycodepicker`

## Build & Toolchain Rules

- **AGP 9.5.3 / Gradle 9.6.0:** AGP 9 has **built-in Kotlin**. Do **not** apply `org.jetbrains.kotlin.android`.
- **SDK & JVM:** `compileSdk = 37.1` (required by Compose BOM `2026.12.00` / Compose `1.13.1`), `minSdk = 24`, library bytecode target **JVM 17** (built with JDK 25 daemon toolchain).
- **Dependencies:** Define all versions and libraries in `gradle/libs.versions.toml` and avoid adding unnecessary transitive dependencies to library modules.
- **No third-party BCV bridge plugin:** Binary Compatibility Validator (`0.18.2`) tasks (`apiBuild`, `apiDump`, `apiCheck`) are wired manually in `:countrypicker-core/build.gradle.kts` and `:countrypicker-compose/build.gradle.kts` using `kotlin-metadata-jvm` and `bundleLibCompileToJarRelease`.

## Architecture & Code Rules

1. **Strict module separation:**
   - `:countrypicker-core` must **never** depend on Jetpack Compose UI or Material 3. It uses only `androidx.compose.runtime:runtime-annotation` for `@Immutable`.
2. **Zero resource & icon overhead:**
   - Library modules must **not** add Android XML `R.*` string/drawable resources or `material-icons-core` / `material-icons-extended`. Use inline `ImageVector` definitions for built-in icons.
3. **Material 3 Expressive (`1.5.0+`):**
   - Prefer current stable M3 Expressive APIs (`SegmentedListItem`, `FilledTonalIconButton(shapes = IconButtonDefaults.shapes())`, `rememberBottomSheetState`, `MaterialExpressiveTheme`, `MotionScheme.expressive()`).
   - Avoid deprecated APIs (e.g., use `rememberBottomSheetState` instead of `rememberModalBottomSheetState`, and `androidx.compose.ui.test.junit4.v2.createAndroidComposeRule` in Compose tests).
4. **Explicit public API & KDoc:**
   - Both library modules enable `kotlin { explicitApi() }`. Every public symbol must declare explicit visibility (`public`) and clear KDoc. Keep internal helpers `internal` or `private`.
5. **Stable UI contracts:**
   - Preserve public test tags (`ccp_search_input`, `ccp_country_list`, `ccp_close_button`) and `SemanticsProperties.Selected` behavior.
6. **Dataset integrity:**
   - All entries in `CountryCodeUtil.allCountries` must have unique 2-letter uppercase ISO alpha-2 codes, digits-only calling codes, non-blank names, `minLength in 4..maxLength <= 15`, and deterministic alphabetical ordering by name.

## Formatting, Static Analysis & ABI Compatibility

- **Spotless + ktlint:** Max line length `120`, no wildcard imports, trim trailing whitespace, end files with a newline. Auto-format with `./gradlew spotlessApply`.
- **Detekt 2 (`2.0.0-alpha.8`):** Configured in `config/detekt/detekt.yml` (uses Detekt 2 schema: `allowedComplexity: 20`, `UnusedPrivateFunction`, no `build:` block). Extract helper composables when a function approaches the complexity limit.
- **Binary Compatibility Validator:**
  - If you intentionally change a public API in `:countrypicker-core` or `:countrypicker-compose`, run `./gradlew apiDump` and review/commit the updated `api/*.api` file.
  - **Do not** run `apiDump` and `apiCheck` in the same Gradle invocation (Gradle 9 flags an implicit dependency error); run them as two separate commands.

## Verification Commands

Run the relevant checks before finishing changes or creating a commit (use `--no-configuration-cache` if needed):

```bash
# Auto-format Kotlin and Gradle files
./gradlew spotlessApply

# Update API dumps (only when public APIs intentionally change)
./gradlew apiDump

# Full PR verification gate
./gradlew spotlessCheck detekt apiCheck \
  :countrypicker-core:lintDebug :countrypicker-compose:lintDebug \
  :countrypicker-core:testDebugUnitTest :countrypicker-compose:testDebugUnitTest \
  :sample:assembleDebug :sample:assembleRelease
```

- All unit tests, `detectDeviceCountry` tests (`ShadowTelephonyManager`), and Compose UI tests run on the JVM via **Robolectric** — no emulator is required.

## Commit Message Convention

Whenever creating a git commit or suggesting a commit message in this repository, **always** start the message with one of the following prefixes matching the primary change:

| Prefix | When to Use | Example |
| --- | --- | --- |
| `feat:` | New feature or user-visible capability | `feat: add topFadeEdgeHeight parameter` |
| `fix:` | Bug fix | `fix: prevent crash when country list is empty` |
| `docs:` | Documentation, README, CHANGELOG, or screenshots | `docs: add sample screenshots to README` |
| `chore:` | Maintenance, releases, version bumps, dependencies, or config | `chore: release 0.2.0` |
| `test:` | Adding or updating tests | `test: add Robolectric tests for close button` |
| `refactor:` | Code cleanup or restructuring with no behavior change | `refactor: extract SheetHeader composable` |
| `ci:` | GitHub Actions workflows or CI/CD configuration | `ci: extract release notes from CHANGELOG` |

Guidelines:
- Format as `<prefix>: <short imperative summary>` (lowercase summary, no trailing period).
- Choose the single prefix that best represents the main intent of the commit.

## Releases & Git Safety

- **Never** commit, push, create/push tags, or publish remotely unless explicitly instructed by the user.
- **Never** commit secrets, GPG keys, keystores, `.idea/`, or local-only files (e.g., `RELEASE_GUIDE.md`).
- **Release alignment:** `VERSION_NAME` in `gradle.properties`, the Git tag (`v*.*.*` without the leading `v`), and the `## [x.y.z]` heading in `CHANGELOG.md` must match exactly.
- Pushing a `v*.*.*` tag triggers `.github/workflows/release.yml` (publishes to Maven Central and extracts release notes from `CHANGELOG.md`). Normal commits/PRs to `main` only trigger `.github/workflows/pr-ci.yml`.
- **Keep `publishToMavenLocal` working without GPG:** Retain the `hasSigningKey` guard around `signAllPublications()` so local dry-runs work without signing credentials while CI signs all Maven Central releases.
