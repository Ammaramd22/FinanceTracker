package com.techbyte.cashapp.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.techbyte.cashapp.CashApplication
import com.techbyte.cashapp.ui.dashboard.DashboardScreen
import com.techbyte.cashapp.ui.dashboard.DashboardViewModel
import com.techbyte.cashapp.ui.expense.ExpenseScreen
import com.techbyte.cashapp.ui.expense.ExpenseViewModel
import com.techbyte.cashapp.ui.income.IncomeScreen
import com.techbyte.cashapp.ui.income.IncomeViewModel
import com.techbyte.cashapp.ui.notes.NotesScreen
import com.techbyte.cashapp.ui.notes.NotesViewModel
import com.techbyte.cashapp.ui.settings.SettingsScreen
import com.techbyte.cashapp.ui.settings.SettingsViewModel
import com.techbyte.cashapp.ui.theme.CashAppTheme

private data class Tab(val route: String, val label: String, val icon: ImageVector?)

@Composable
fun CashAppRoot(app: CashApplication, darkTheme: Boolean) {
    val navController = rememberNavController()
    val factory = AppViewModelFactory(app)
    val tabs = listOf(
        Tab("dashboard", "Home", Icons.Filled.Home),
        Tab("income", "Income", null),
        Tab("expense", "Expense", null),
        Tab("notes", "Notes", null),
        Tab("settings", "Settings", Icons.Filled.Settings)
    )
    CashAppTheme(darkTheme = darkTheme) {
        Scaffold(
            bottomBar = {
                val current = navController.currentBackStackEntryAsState().value?.destination?.route
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = current == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                if (tab.icon != null) Icon(tab.icon, contentDescription = tab.label)
                                else Text(tab.label.take(1))
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = "dashboard",
                modifier = Modifier.padding(padding)
            ) {
                composable("dashboard") {
                    val vm: DashboardViewModel = viewModel(factory = factory)
                    DashboardScreen(vm)
                }
                composable("income") {
                    val vm: IncomeViewModel = viewModel(factory = factory)
                    IncomeScreen(vm)
                }
                composable("expense") {
                    val vm: ExpenseViewModel = viewModel(factory = factory)
                    ExpenseScreen(vm)
                }
                composable("notes") {
                    val vm: NotesViewModel = viewModel(factory = factory)
                    NotesScreen(vm)
                }
                composable("settings") {
                    val vm: SettingsViewModel = viewModel(factory = factory)
                    SettingsScreen(vm)
                }
            }
        }
    }
}
