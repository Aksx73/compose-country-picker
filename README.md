# Compose Country Code Picker

[![Maven Central](https://img.shields.io/maven-central/v/io.github.aksx73/countrypicker-compose.svg)](https://central.sonatype.com/artifact/io.github.aksx73/countrypicker-compose)
[![PR CI](https://github.com/Aksx73/compose-country-picker/actions/workflows/pr-ci.yml/badge.svg)](https://github.com/Aksx73/compose-country-picker/actions/workflows/pr-ci.yml)
[![API](https://img.shields.io/badge/API-24%2B-brightgreen.svg)](https://android-arsenal.com/api?level=24)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

A lightweight, modular, open-source Android & Jetpack Compose **Material 3 Expressive** country code picker library with **240+ countries**, **E.164 phone parsing**, **per-country validation**, and **zero bundled XML (`R.*`) or icon library dependencies**.

## Features

- **Clean two-module split**
  - `countrypicker-core`: Pure country dataset, filtering, search, `detectDeviceCountry`, E.164 parsing, formatting, validation rules, flag emoji helper, and `Locale`-based localized names — **zero Compose UI or Material 3 dependency**.
  - `countrypicker-compose`: Material 3 (`1.5.0+`) Expressive `CountryCodePickerBottomSheet` built with native `SegmentedListItem` groups, pill-shaped search bar, tonal surfaces, inline vector icons, and full slot customization.
- **Zero resource overhead**: No bundled XML string tables, no RecyclerView/View artifacts, and no `material-icons-core` dependency.
- **Explicit public API & Binary Compatibility**: Both library modules enforce Kotlin `explicitApi()` and Binary Compatibility Validator (`apiCheck`).
- **Fast JVM CI verification**: Robolectric-backed unit tests and Compose UI tests run without an emulator.

## Installation

Add the dependency you need to your module's `build.gradle.kts` (replace `0.1.0` with the latest released version):

### Version Catalog (`gradle/libs.versions.toml`)

```toml
[versions]
countryPicker = "0.1.0"

[libraries]
countrypicker-core = { group = "io.github.aksx73", name = "countrypicker-core", version.ref = "countryPicker" }
countrypicker-compose = { group = "io.github.aksx73", name = "countrypicker-compose", version.ref = "countryPicker" }
```

### Gradle (`build.gradle.kts`)

```kotlin
// UI + core (automatically exposes countrypicker-core via `api(...)`)
dependencies {
    implementation(libs.countrypicker.compose)
}

// Or core utilities only (no Compose UI / Material 3 dependency)
dependencies {
    implementation(libs.countrypicker.core)
}
```

> **Requirements:** `minSdk = 24`, `compileSdk = 37.1`, Material 3 `1.5.0+` (for `countrypicker-compose`).

## Quick Start

### 1. Country Code Picker Bottom Sheet

```kotlin
var showPicker by rememberSaveable { mutableStateOf(false) }
var selectedCountry by remember {
    mutableStateOf(CountryCodeUtil.detectDeviceCountry(context))
}

if (showPicker) {
    CountryCodePickerBottomSheet(
        selectedCountryCode = selectedCountry.nameCode,
        onSelect = { country ->
            selectedCountry = country
            showPicker = false
        },
        onDismiss = { showPicker = false },
    )
}
```

### 2. Parsing, Formatting & Validation (`countrypicker-core`)

```kotlin
// Parse an E.164 number into ISO country code, dial code, and national digits
val parsed = CountryCodeUtil.parsePhoneComponents("+14165550199", primaryCountryOverrides = mapOf("1" to "CA"))
// ParsedPhone(nameCode="CA", phoneCode="1", nationalNumber="4165550199")

// Validate using per-country rules (or pass a PhoneValidationRule override)
val isValid = CountryCodeUtil.isValidPhoneNumber(
    phoneCode = "91",
    nationalNumber = "09876543210",
    countryIso = "IN",
    stripLeadingZero = true,
) // true

// Format back to E.164
val e164 = CountryCodeUtil.formatFullPhoneWithPlus("44", "07911 123456", stripLeadingZero = true)
// "+447911123456"

// Get localized display name via java.util.Locale
val localized = CountryCodeUtil.findCountryByIso("DE")?.localizedName(Locale.GERMAN)
// "Deutschland (DE)"
```

## Customization Parameters

| Parameter | Default | Description |
|---|---|---|
| `selectedCountryCode` | `null` | ISO alpha-2 code to highlight and mark `SemanticsProperties.Selected = true`. |
| `countries` | `CountryCodeUtil.allCountries` | Custom master list of countries. |
| `allowedCountryCodes` | `null` | Optional ISO alpha-2 allow-list. |
| `excludedCountryCodes` | `emptySet()` | Optional ISO alpha-2 block-list. |
| `preferredCountryCodes` | `IN, US, GB, AE, AU, CA, SG` | Popular countries shown at the top before searching (`emptyList()` hides the section). |
| `title` / `searchHint` / `emptyStateText` | Defaults in `CountryPickerDefaults` | Customizable labels (pass blank `title` to hide header). |
| `preferredSectionTitle` / `allCountriesSectionTitle` | `"Popular"` / `"All countries"` | Section headings for the grouped country lists. |
| `showSectionTitles` / `showCloseButton` | `true` | Toggle section headers and the expressive close button at the start of the title row. |
| `closeButtonContentDescription` | `"Close"` | Accessibility description for the sheet close button. |
| `showFlag` / `showDialCode` / `showIsoCode` | `true` | Toggle row content visibility. |
| `showSearchBar` / `showDragHandle` / `showPreferredDivider` | `true` | Toggle sheet chrome and dividers. |
| `topFadeEdgeHeight` | `32.dp` | Height of the top-only vertical scroll fading edge (`0.dp` disables the fade). |
| `skipPartiallyExpanded` | `true` | Opens directly to expanded height when `true`. |
| `matchByName` / `matchByIsoCode` / `matchByDialCode` | `true` | Control which fields the search bar matches. |
| `colors` | `CountryPickerDefaults.colors()` | Material 3 Expressive tonal color tokens. |
| `searchLeadingIcon` / `searchTrailingClearIcon` | `null` | Override inline vector search icons. |
| `rowTrailingContent` | `null` | Optional trailing slot rendered alongside the dial code. |
| `itemContent` | `null` | Full row override slot (`option, isSelected, onClick`). |

## Screenshots

| Light Mode | Dark Mode |
| :---: | :---: |
| <img src="docs/screenshots/picker-light.jpg" width="280" alt="Country Code Picker Light Mode" /> | <img src="docs/screenshots/picker-dark.jpg" width="280" alt="Country Code Picker Dark Mode" /> |

## Local Verification

```bash
./gradlew spotlessCheck detekt apiCheck :countrypicker-core:lintDebug :countrypicker-compose:lintDebug :countrypicker-core:testDebugUnitTest :countrypicker-compose:testDebugUnitTest :sample:assembleDebug :sample:assembleRelease
```

## Contributing & Security

- See [CONTRIBUTING.md](CONTRIBUTING.md) for formatting, API dump, and PR checklist instructions.
- See [SECURITY.md](SECURITY.md) for reporting vulnerabilities.

## License

Licensed under the [Apache License, Version 2.0](LICENSE).
