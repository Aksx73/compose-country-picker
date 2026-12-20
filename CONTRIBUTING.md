# Contributing to ComposeCountryCodePicker

Thank you for contributing! Please follow the guidelines below so pull requests pass CI smoothly.

## Development Environment

- **JDK:** 25 (daemon toolchain) producing **JVM 17** bytecode for library consumers
- **Android SDK:** Compile SDK 37, Min SDK 24
- **Code Style:** Spotless + ktlint + Detekt

## Local Verification Commands

Run these commands before opening a pull request:

```bash
# Auto-format Kotlin and Gradle files
./gradlew spotlessApply

# Verify formatting & static analysis
./gradlew spotlessCheck detekt

# Check Android Lint
./gradlew :countrypicker-core:lintDebug :countrypicker-compose:lintDebug

# Run unit & Robolectric Compose UI tests
./gradlew :countrypicker-core:testDebugUnitTest :countrypicker-compose:testDebugUnitTest

# Verify public binary compatibility
./gradlew apiCheck

# Build sample app (debug + R8 release)
./gradlew :sample:assembleDebug :sample:assembleRelease
```

## Updating Public APIs

Both `:countrypicker-core` and `:countrypicker-compose` enforce `explicitApi()` and Binary
Compatibility Validator checks against `api/*.api`.

If your PR intentionally changes public APIs:

1. Run `./gradlew apiDump`.
2. Review the diff in `countrypicker-core/api/countrypicker-core.api` and/or
   `countrypicker-compose/api/countrypicker-compose.api`.
3. Explain the compatibility impact in your PR description.

## Pull Request Acceptance Gates

Every PR targeting `main` must pass:

1. `quality-and-tests`: `spotlessCheck`, `detekt`, `apiCheck`, `lintDebug`, and unit/Compose tests
2. `sample-build`: `:sample:assembleDebug` and `:sample:assembleRelease`

## Maintainer Notes: GitHub Branch Protection Rules

Configure the following rules on `main` under **Settings -> Branches -> Add branch protection rule**:

- Require a pull request before merging
- Dismiss stale pull request approvals when new commits are pushed
- Require status checks to pass before merging:
  - `quality-and-tests`
  - `sample-build`
- Require branches to be up to date before merging
