# CountLife Android

An all-in-one Android calculator and everyday utility app built with Kotlin and Jetpack Compose.

## Current milestone: v0.4.0

- Calculator: standard arithmetic, percentage, roots, powers and exact fraction arithmetic
- Unit converter: 9 categories, decimal/binary storage units, swap, comparison and precision control
- Date & Calendar: monthly calendar with month navigation and selectable date range
- Date difference: calendar days or weekdays only
- Date calculator: add/subtract days, weeks, months and years
- Age calculator: years, months and days
- Countdown and day finder
- Date logic uses java.time for leap years and calendar-aware date arithmetic

## Tech stack

- Kotlin, Jetpack Compose, Material 3, Navigation Compose, Java 17
- java.time (native support with minSdk 26)

## Build

```bash
gradle :app:assembleDebug
```

GitHub Actions builds an optimized, minified APK for device testing. The APK is signed with the debug key; configure a private release signing key before publishing to Google Play.

## Roadmap

- v0.5: time and clock
- v0.6: financial calculators
- v0.7: daily utilities
- v0.8: history, favorites and saved results
- v0.9: personalization and testing
- v1.0: stable release
