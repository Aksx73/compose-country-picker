# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.1.0] - 2026-12-20

### Added
- `:countrypicker-core` module with 240+ ITU-T countries, `CountryCodeOption`, `PhoneValidationRule`, `ParsedPhone`, filtering, preferred countries, search helpers, `detectDeviceCountry`, E.164 parsing/formatting, per-country validation, flag emoji conversion, and `localizedName`.
- `:countrypicker-compose` module with Material 3 1.5.0 Expressive `CountryCodePickerBottomSheet`, `CountryPickerColors`, `CountryPickerDefaults`, segmented list item layouts, inline vector icons (zero `R.*` or icon library dependencies), customizable slots, and Compose test tags.
- `:sample` demo app showcasing device country detection, Expressive M3 theming (Dynamic/Light/Dark), live E.164 validation, default picker, and custom `itemContent` styling.
- Robolectric-backed unit and Compose UI test suites, Spotless/ktlint, Detekt, Android Lint, Binary Compatibility Validator checks, GitHub Actions CI/release workflows, Dependabot, and contributor templates.
