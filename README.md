# CountLife Android

An all-in-one Android calculator and everyday utility app built with Kotlin and Jetpack Compose.

## Current milestone: v0.9.0

- Calculator: arithmetic, percentage, roots, powers and exact fraction arithmetic
- Unit converter: 9 categories, decimal/binary storage units, swap, comparison and precision control
- Date & Calendar: monthly calendar, date range, weekday count, date arithmetic, age, countdown and day finder
- Time & Clock: analog/digital clock, world clock, time-zone conversion, time difference, stopwatch and countdown
- Financial: currency converter with online exchange rates and offline cache, discount calculator, salary estimator and split bill
- Daily Utilities: fuel cost calculator and electricity cost estimator with editable tariff
- Calculation history: recent calculations are stored locally, with a bounded history of up to 300 entries
- Saved results: keep important calculations separately from ordinary history
- Favorites: mark frequently used tools and open them from the Favorites tab
- Personalization: persistent Light/Dark/System theme, Android Dynamic Color, five accent colors, decimal precision (2/4/6/8/12), US/EU number formatting, 12/24-hour clock default, and configurable calendar week start
- Settings are stored locally with SharedPreferences and survive app restarts
- Result actions: copy and share saved calculation results

## Local data and privacy

Calculation history, saved flags and favorites are stored on-device using Android SharedPreferences. No account or server is required for these features. Clearing history removes unsaved entries while saved results remain available. History is limited to the latest 300 records.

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
- SharedPreferences + JSON for local calculation history and favorites

## Build

```bash
gradle :app:assembleDebug
```

GitHub Actions builds an optimized APK for device testing. The current workflow signs with the debug key; configure a private release signing key before publishing to Google Play.

## Roadmap

- v0.9: personalization controls implemented; full app localization, automated test coverage and broader device validation remain in progress
- v1.0: stable release


## Personalization notes (v0.9.0)

- Theme, Dynamic Color, accent color, precision, number style, time format, first weekday and language choice are persisted locally.
- The selected precision and number style are applied to Unit Converter output.
- The selected 12/24-hour preference initializes the Time & Clock screen; its in-screen switch can still override the preference for that session.
- The first-weekday preference changes the calendar grid layout.
- Language selection is currently stored as a preference only. Full translation of every screen has not been implemented yet.
- Decimal precision choices are 2, 4, 6, 8 and 12 digits. A custom arbitrary precision input is not included in this milestone.
