# CountLife Android

An all-in-one Android calculator and everyday utility app built with Kotlin and Jetpack Compose.

## Current milestone: v0.5.0

- Calculator: arithmetic, percentage, roots, powers and exact fraction arithmetic
- Unit converter: 9 categories, decimal/binary storage units, swap, comparison and precision control
- Date & Calendar: monthly calendar, date range, weekday count, date arithmetic, age, countdown and day finder
- Time & Clock: analog and digital clock, world clock, time-zone conversion and time difference
- Stopwatch: start, pause, lap and reset using Android monotonic elapsed time
- Countdown timer: start, pause and reset using Android monotonic elapsed time
- Time-zone calculations use java.time and IANA zone rules, including daylight-saving transitions

## Tech stack

- Kotlin, Jetpack Compose, Material 3, Navigation Compose, Java 17
- java.time (native support with minSdk 26)

## Build

```bash
gradle :app:assembleDebug
```

GitHub Actions builds an optimized, minified APK for device testing. The APK is signed with the debug key; configure a private release signing key before publishing to Google Play.

Timer limitation: the current countdown updates accurately while its screen is active. Background alarm/notification delivery and reboot recovery are not implemented yet.

## Roadmap

- v0.6: financial calculators
- v0.7: daily utilities
- v0.8: history, favorites and saved results
- v0.9: personalization and testing
- v1.0: stable release
