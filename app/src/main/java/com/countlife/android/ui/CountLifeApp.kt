package com.countlife.android.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.countlife.android.core.SettingsRepository
import com.countlife.android.ui.screens.CalculatorScreen
import com.countlife.android.ui.screens.ConverterScreen
import com.countlife.android.ui.screens.DateCalendarScreen
import com.countlife.android.ui.screens.FinancialScreen
import com.countlife.android.ui.screens.DailyUtilitiesScreen
import com.countlife.android.ui.screens.HistoryScreen
import com.countlife.android.ui.screens.HomeScreen
import com.countlife.android.ui.screens.LibraryScreen
import com.countlife.android.ui.screens.SettingsScreen
import com.countlife.android.ui.screens.TimeClockScreen

private enum class Destination(val label: String) {
    Home("Home"),
    Library("Library"),
    Settings("Settings")
}

private enum class LibraryFeature {
    NONE, CALCULATOR, CONVERTER, DATE, TIME, FINANCE, DAILY, HISTORY
}

@Composable
fun CountLifeApp(settings: SettingsRepository) {
    var selected by remember { mutableStateOf(Destination.Home) }
    var activeFeature by remember { mutableStateOf(LibraryFeature.NONE) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { item ->
                    NavigationBarItem(
                        selected = selected == item,
                        onClick = {
                            selected = item
                            activeFeature = LibraryFeature.NONE
                        },
                        icon = {
                            Icon(
                                imageVector = when (item) {
                                    Destination.Home -> Icons.Default.Home
                                    Destination.Library -> Icons.Default.Apps
                                    Destination.Settings -> Icons.Default.Settings
                                },
                                contentDescription = item.label
                            )
                        },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (selected) {
                Destination.Home -> HomeScreen(
                    onOpenLibrary = { selected = Destination.Library },
                    onCalculator = {
                        selected = Destination.Library
                        activeFeature = LibraryFeature.CALCULATOR
                    },
                    onConverter = {
                        selected = Destination.Library
                        activeFeature = LibraryFeature.CONVERTER
                    },
                    onDate = {
                        selected = Destination.Library
                        activeFeature = LibraryFeature.DATE
                    },
                    onTime = {
                        selected = Destination.Library
                        activeFeature = LibraryFeature.TIME
                    },
                    onFinance = {
                        selected = Destination.Library
                        activeFeature = LibraryFeature.FINANCE
                    },
                    onDaily = {
                        selected = Destination.Library
                        activeFeature = LibraryFeature.DAILY
                    },
                    onHistory = {
                        selected = Destination.Library
                        activeFeature = LibraryFeature.HISTORY
                    }
                )
                Destination.Library -> when (activeFeature) {
                    LibraryFeature.NONE -> LibraryScreen(
                        onCalculator = { activeFeature = LibraryFeature.CALCULATOR },
                        onConverter = { activeFeature = LibraryFeature.CONVERTER },
                        onDate = { activeFeature = LibraryFeature.DATE },
                        onTime = { activeFeature = LibraryFeature.TIME },
                        onFinance = { activeFeature = LibraryFeature.FINANCE },
                        onDaily = { activeFeature = LibraryFeature.DAILY },
                        onHistory = { activeFeature = LibraryFeature.HISTORY }
                    )
                    LibraryFeature.CALCULATOR -> CalculatorScreen()
                    LibraryFeature.CONVERTER -> ConverterScreen(settings)
                    LibraryFeature.DATE -> DateCalendarScreen(firstDaySunday = settings.value.firstDayOfWeek == "sunday")
                    LibraryFeature.TIME -> TimeClockScreen(default24Hour = settings.value.timeFormat == "24")
                    LibraryFeature.FINANCE -> FinancialScreen()
                    LibraryFeature.DAILY -> DailyUtilitiesScreen()
                    LibraryFeature.HISTORY -> HistoryScreen(onOpenTool = { tool ->
                        activeFeature = when (tool) {
                            "Calculator" -> LibraryFeature.CALCULATOR
                            "Unit Converter" -> LibraryFeature.CONVERTER
                            "Date & Calendar" -> LibraryFeature.DATE
                            "Time & Clock" -> LibraryFeature.TIME
                            "Financial" -> LibraryFeature.FINANCE
                            else -> LibraryFeature.DAILY
                        }
                    })
                }
                Destination.Settings -> SettingsScreen(settings)
            }
        }
    }
}
