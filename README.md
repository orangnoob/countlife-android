# CountLife Android

An all-in-one Android calculator and everyday utility app built with Kotlin and Jetpack Compose.

## Current milestone: v0.7.0

- Calculator: arithmetic, percentage, roots, powers and exact fraction arithmetic
- Unit converter: 9 categories, decimal/binary storage units, swap, comparison and precision control
- Date & Calendar: monthly calendar, date range, weekday count, date arithmetic, age, countdown and day finder
- Time & Clock: analog/digital clock, world clock, time-zone conversion, time difference, stopwatch and countdown
- Financial: currency converter with online exchange rates and offline cache, discount calculator, salary estimator and split bill
- Daily Utilities: fuel cost calculator and electricity cost estimator with editable tariff

## Daily utilities formulas

- Fuel required (liters) = travel distance (km) ÷ vehicle efficiency (km/liter)
- Fuel cost = fuel required × price per liter
- Electricity use (kWh) = device power (watts) ÷ 1,000 × hours per day × number of days
- Electricity cost = electricity use × user-entered tariff per kWh

These are estimates. Actual fuel use depends on driving conditions; electricity bills may include taxes, minimum charges, subsidies, and other components not modeled here.

## Financial calculation notes

- Discount supports item price, discount percentage and quantity.
- Salary converts daily, weekly, monthly and yearly amounts to an estimated monthly gross and net amount.
- Daily salary assumes 26 paid days per month; weekly salary uses 52 weeks per year.
- Salary deductions are a user-entered estimate, not a statutory Indonesian payroll or tax calculation.
- Split bill supports an optional percentage tip.
- Currency rates are indicative, not guaranteed bank rates. The app caches the latest successful rates for offline use.

## Tech stack

- Kotlin, Jetpack Compose, Material 3, Navigation Compose, Java 17
- java.time (native support with minSdk 26)

## Build

```bash
gradle :app:assembleDebug
```

GitHub Actions builds an optimized, minified APK for device testing. The APK is signed with the debug key; configure a private release signing key before publishing to Google Play.

## Roadmap

- v0.8: history, favorites and saved results
- v0.9: personalization and testing
- v1.0: stable release
