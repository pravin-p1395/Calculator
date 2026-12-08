package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.math.UnitConverters
import com.example.domain.model.ToolId
import com.example.ui.components.performIfEnabled
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MainCalculatorScreen
import com.example.ui.screens.MoreToolsScreen
import com.example.ui.screens.NoteCalculatorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashOverlay
import com.example.ui.screens.tools.AgeCalculatorScreen
import com.example.ui.screens.tools.AreaCalculatorScreen
import com.example.ui.screens.tools.BmiCalculatorScreen
import com.example.ui.screens.tools.CurrencyConverterScreen
import com.example.ui.screens.tools.DateCalculatorScreen
import com.example.ui.screens.tools.DiscountCalculatorScreen
import com.example.ui.screens.tools.EmiCalculatorScreen
import com.example.ui.screens.tools.GenericUnitConverterScreen
import com.example.ui.screens.tools.GstCalculatorScreen
import com.example.ui.screens.tools.LoanCalculatorScreen
import com.example.ui.screens.tools.NumberSystemConverterScreen
import com.example.ui.screens.tools.PercentageCalculatorScreen
import com.example.ui.screens.tools.ProfitLossCalculatorScreen
import com.example.ui.screens.tools.SipCalculatorScreen
import com.example.ui.screens.tools.TemperatureConverterScreen
import com.example.ui.screens.tools.TimeCalculatorScreen
import com.example.ui.theme.ZyndxCalculatorTheme
import com.example.ui.viewmodel.AppViewModel

object AppRoutes {
    const val HOME = "tab/home"
    const val HISTORY = "tab/history"
    const val MORE = "tab/more"
    const val ABOUT = "tab/about"
    const val SETTINGS = "screen/settings"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(AppRoutes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    BottomTab(AppRoutes.HISTORY, "History", Icons.Rounded.History, Icons.Outlined.History),
    BottomTab(AppRoutes.MORE, "More", Icons.Rounded.Apps, Icons.Outlined.Apps),
    BottomTab(AppRoutes.ABOUT, "About", Icons.Rounded.Info, Icons.Outlined.Info)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AppViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            var showSplash by rememberSaveable { mutableStateOf(true) }

            ZyndxCalculatorTheme(themeMode = settings.themeMode) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ZyndxNavRoot(viewModel = viewModel)

                    AnimatedVisibility(
                        visible = showSplash,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        SplashOverlay(onFinished = { showSplash = false })
                    }
                }
            }
        }
    }
}

@Composable
fun ZyndxNavRoot(viewModel: AppViewModel) {
    val navController = rememberNavController()
    val haptics = LocalHapticFeedback.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isTopLevelTab = currentRoute in bottomTabs.map { it.route }

    fun navigateToTab(route: String) {
        haptics.performIfEnabled(settings.hapticsEnabled)
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (isTopLevelTab) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    windowInsets = WindowInsets(0, 0, 0, 0)
                ) {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("bottom_tab_${tab.label.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(AppRoutes.HOME) {
                HomeScreen(
                    hapticsEnabled = settings.hapticsEnabled,
                    onOpenTool = { tool -> navController.navigate(tool.route) },
                    onOpenSettings = { navController.navigate(AppRoutes.SETTINGS) },
                    onSeeAllTools = { navigateToTab(AppRoutes.MORE) }
                )
            }
            composable(AppRoutes.HISTORY) {
                HistoryScreen(
                    historyItems = history,
                    hapticsEnabled = settings.hapticsEnabled,
                    onDeleteItem = viewModel::deleteHistoryItem,
                    onClearAll = viewModel::clearAllHistory
                )
            }
            composable(AppRoutes.MORE) {
                MoreToolsScreen(
                    hapticsEnabled = settings.hapticsEnabled,
                    onOpenTool = { tool -> navController.navigate(tool.route) }
                )
            }
            composable(AppRoutes.ABOUT) {
                AboutScreen(
                    hapticsEnabled = settings.hapticsEnabled,
                    onOpenSettings = { navController.navigate(AppRoutes.SETTINGS) }
                )
            }
            composable(AppRoutes.SETTINGS) {
                SettingsScreen(
                    settings = settings,
                    historyCount = history.size,
                    onThemeChange = viewModel::setThemeMode,
                    onHapticsChange = viewModel::setHapticsEnabled,
                    onPrecisionChange = viewModel::setDecimalPrecision,
                    onClearHistory = viewModel::clearAllHistory,
                    onBack = { navController.popBackStack() }
                )
            }

            // All 22 Calculator & Converter Routes
            composable(ToolId.MAIN_CALCULATOR.route) {
                MainCalculatorScreen(
                    precision = settings.decimalPrecision,
                    hapticsEnabled = settings.hapticsEnabled,
                    recentHistory = history,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.NOTE_CALCULATOR.route) {
                NoteCalculatorScreen(
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.PERCENTAGE.route) {
                PercentageCalculatorScreen(
                    precision = settings.decimalPrecision,
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.DISCOUNT.route) {
                DiscountCalculatorScreen(
                    precision = settings.decimalPrecision,
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.GST.route) {
                GstCalculatorScreen(
                    precision = settings.decimalPrecision,
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.PROFIT_LOSS.route) {
                ProfitLossCalculatorScreen(
                    precision = settings.decimalPrecision,
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.CURRENCY.route) {
                CurrencyConverterScreen(
                    precision = settings.decimalPrecision,
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.EMI.route) {
                EmiCalculatorScreen(
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.LOAN.route) {
                LoanCalculatorScreen(
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.SIP.route) {
                SipCalculatorScreen(
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.AGE.route) {
                AgeCalculatorScreen(
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.DATE.route) {
                DateCalculatorScreen(
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.BMI.route) {
                BmiCalculatorScreen(
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.AREA.route) {
                AreaCalculatorScreen(
                    precision = settings.decimalPrecision,
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.LENGTH.route) {
                GenericUnitConverterScreen(
                    tool = ToolId.LENGTH,
                    units = UnitConverters.lengthUnits,
                    defaultFromIdx = 2, // Meter
                    defaultToIdx = 3,   // Kilometer
                    precision = settings.decimalPrecision,
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.MASS.route) {
                GenericUnitConverterScreen(
                    tool = ToolId.MASS,
                    units = UnitConverters.massUnits,
                    defaultFromIdx = 2, // kg
                    defaultToIdx = 6,   // lb
                    precision = settings.decimalPrecision,
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.TEMPERATURE.route) {
                TemperatureConverterScreen(
                    precision = settings.decimalPrecision,
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.SPEED.route) {
                GenericUnitConverterScreen(
                    tool = ToolId.SPEED,
                    units = UnitConverters.speedUnits,
                    defaultFromIdx = 1, // km/h
                    defaultToIdx = 2,   // mph
                    precision = settings.decimalPrecision,
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.TIME.route) {
                TimeCalculatorScreen(
                    precision = settings.decimalPrecision,
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.VOLUME.route) {
                GenericUnitConverterScreen(
                    tool = ToolId.VOLUME,
                    units = UnitConverters.volumeUnits,
                    defaultFromIdx = 1, // Liter
                    defaultToIdx = 0,   // Milliliter
                    precision = settings.decimalPrecision,
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.DATA_STORAGE.route) {
                GenericUnitConverterScreen(
                    tool = ToolId.DATA_STORAGE,
                    units = UnitConverters.dataStorageUnits,
                    defaultFromIdx = 4, // GB
                    defaultToIdx = 3,   // MB
                    precision = settings.decimalPrecision,
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ToolId.NUMBER_SYSTEM.route) {
                NumberSystemConverterScreen(
                    hapticsEnabled = settings.hapticsEnabled,
                    onSaveHistory = viewModel::saveCalculation,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
