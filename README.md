# CountLife Android

An all-in-one Android calculator and everyday utility app built with Kotlin and Jetpack Compose.

## Current milestone: v0.3.0

- Standard calculator: arithmetic, percentage, square root, cube root, powers and nth root
- Percentage calculator: percent of, increase and decrease
- Fraction calculator: exact fraction arithmetic with simplification and decimal result
- Unit converter with 9 categories: length, weight, area, volume, temperature, speed, time, data storage and data transfer
- Decimal and binary data-storage units (KB/MB/GB/TB and KiB/MiB/GiB/TiB)
- Automatic conversion, swap units, multi-unit comparison and adjustable decimal precision
- Copy conversion results, input validation and offline conversion

## Tech stack

- Kotlin, Jetpack Compose, Material 3, Navigation Compose, Java 17

## Build

```bash
gradle :app:assembleDebug
```

GitHub Actions builds an optimized, minified APK for device testing. The APK is signed with the debug key; configure a private release signing key before publishing to Google Play.

## Roadmap

- v0.4: date and calendar
- v0.5: time and clock
- v0.6: financial calculators
- v0.7: daily utilities
- v0.8: history, favorites and saved results
- v0.9: personalization and testing
- v1.0: stable release
