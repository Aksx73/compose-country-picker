# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.1.0] - 2026-12-20

Initial public release of **Compose Country Code Picker** (`io.github.aksx73`).

### Added
- **`:countrypicker-core` (zero Compose UI / Material 3 dependency):**
  - 240+ ITU-T countries dataset (`CountryCodeUtil.allCountries`) with unique ISO alpha-2 codes, calling codes, and national subscriber length bounds.
  - Models: `CountryCodeOption` (with `flagEmoji`, `displayBadge`, `formattedName`, and `Locale`-based `localizedName`), `PhoneValidationRule`, and `ParsedPhone`.
  - Filtering & search: `filterCountries` (allow/exclude lists), `preferredCountries`, `findCountryByIso`, `findCountryByPhoneCode` (with primary country overrides), and `searchCountries` (name, ISO, dial code field toggles).
  - Device detection: `detectDeviceCountry(context)` using `TelephonyManager` network ISO → SIM ISO → `Locale.getDefault()` → fallback ISO.
  - Parsing, formatting & validation: `parsePhoneComponents`, `normalizePhoneDigits` (optional leading-zero stripping), `formatFullPhoneWithPlus`, `isValidPhoneNumber` (per-country rules, first-digit range, custom regex overrides), `getAllowedLengthRange`, and `isoToFlagEmoji`.
- **`:countrypicker-compose` (Material 3 `1.5.0` Expressive):**
  - `CountryCodePickerBottomSheet`, `CountryPickerColors`, and `CountryPickerDefaults` with zero `R.*` XML or `material-icons-core` dependencies (inline vector search/close icons).
  - Expressive `SegmentedListItem` grouped list with rounded corners on the very top and bottom items of each group only, clean flag display (no circular background), and selection highlight without a tick mark icon.
  - Expressive `FilledTonalIconButton` close button at the start of the title row (`showCloseButton`, `closeButtonContentDescription`).
  - Optional `"Popular"` and `"All countries"` section headers (`showSectionTitles`, `preferredSectionTitle`, `allCountriesSectionTitle`).
  - Pill-shaped search bar (`DEFAULT_SEARCH_HINT = "Search by name or code"`) with animated clear button, list content scrolling underneath the search bar, and customizable top-only vertical scroll fading edge (`topFadeEdgeHeight`, default `32.dp`).
  - Customization flags and slots: `showFlag`, `showDialCode`, `showIsoCode`, `showSearchBar`, `showDragHandle`, `showPreferredDivider`, `searchLeadingIcon`, `searchTrailingClearIcon`, `rowTrailingContent`, and `itemContent`.
- **`:sample` demo app:**
  - Showcases `MaterialExpressiveTheme` + `MotionScheme.expressive()`, connected `ToggleButton` groups, dynamic/light/dark theming, device country detection, E.164 sample chips, live phone validation, default Expressive sheet, and custom `itemContent` slot styling with R8 minification enabled.
- **Quality, testing & CI/CD:**
  - `explicitApi()` and Binary Compatibility Validator (`apiBuild`, `apiDump`, `apiCheck`) across both library modules.
  - Unit & Robolectric tests (`:countrypicker-core` device detection + parsing/validation; `:countrypicker-compose` 14 Compose UI tests).
  - Spotless/ktlint, Detekt 2, Android Lint, Dokka Javadocs, Maven Central publishing (`com.vanniktech.maven.publish`), GitHub Actions (`pr-ci.yml`, `release.yml`), Dependabot, and Issue/PR templates.

### Installation
```kotlin
dependencies {
    implementation("io.github.aksx73:countrypicker-compose:0.1.0")
    // or core utilities only:
    // implementation("io.github.aksx73:countrypicker-core:0.1.0")
}
```
