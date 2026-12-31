package com.techbyte.cashapp.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techbyte.cashapp.data.backup.BackupManager
import com.techbyte.cashapp.data.prefs.SettingsStore
import com.techbyte.cashapp.data.repo.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: FinanceRepository,
    private val settingsStore: SettingsStore
) : ViewModel() {
    val darkTheme: StateFlow<Boolean> = settingsStore.darkTheme.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        false
    )

    val message = MutableStateFlow<String?>(null)
    val pendingRestoreJson = MutableStateFlow<String?>(null)

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setDarkTheme(enabled) }
    }

    suspend fun buildBackupJson(): String {
        return BackupManager.toJson(repository.exportSnapshot())
    }

    fun stageRestore(raw: String) {
        BackupManager.parseAndValidate(raw)
            .onSuccess { pendingRestoreJson.value = raw }
            .onFailure { message.value = it.message }
    }

    fun confirmRestore() {
        val raw = pendingRestoreJson.value ?: return
        viewModelScope.launch {
            BackupManager.parseAndValidate(raw)
                .onSuccess { snapshot ->
                    repository.replaceAll(snapshot)
                    message.value = "Backup restored successfully."
                }
                .onFailure { message.value = it.message }
            pendingRestoreJson.value = null
        }
    }

    fun cancelRestore() {
        pendingRestoreJson.value = null
    }

    fun clearMessage() {
        message.value = null
    }

    fun showMessage(text: String) {
        message.value = text
    }
}
