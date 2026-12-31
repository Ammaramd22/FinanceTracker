package com.techbyte.cashapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.techbyte.cashapp.CashApplication
import com.techbyte.cashapp.ui.dashboard.DashboardViewModel
import com.techbyte.cashapp.ui.expense.ExpenseViewModel
import com.techbyte.cashapp.ui.income.IncomeViewModel
import com.techbyte.cashapp.ui.notes.NotesViewModel
import com.techbyte.cashapp.ui.settings.SettingsViewModel

class AppViewModelFactory(private val app: CashApplication) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                DashboardViewModel(app.repository) as T
            modelClass.isAssignableFrom(IncomeViewModel::class.java) ->
                IncomeViewModel(app.repository) as T
            modelClass.isAssignableFrom(ExpenseViewModel::class.java) ->
                ExpenseViewModel(app.repository) as T
            modelClass.isAssignableFrom(NotesViewModel::class.java) ->
                NotesViewModel(app.repository) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(app.repository, app.settingsStore) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
