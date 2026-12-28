package com.javiimiralles.openmoney.ui.screens.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.AppearanceMode
import com.javiimiralles.openmoney.data.repository.BackupRepository
import com.javiimiralles.openmoney.data.repository.DevSeedRepository
import com.javiimiralles.openmoney.data.repository.SettingsRepository
import com.javiimiralles.openmoney.data.repository.TransactionsRepository
import com.javiimiralles.openmoney.domain.BackupFormat
import com.javiimiralles.openmoney.domain.BackupValidationError
import com.javiimiralles.openmoney.domain.buildTransactionsCsv
import com.javiimiralles.openmoney.platform.FileShareHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

enum class BackupBusyAction {
    EXPORT_JSON,
    IMPORT_JSON,
    EXPORT_CSV,
}

enum class DevDataBusyAction {
    SEED,
    CLEAR,
}

data class SettingsUiState(
    val appearanceMode: AppearanceMode = AppearanceMode.SYSTEM,
    val balancesHidden: Boolean = false,
    val backupBusy: BackupBusyAction? = null,
    val backupMessage: String? = null,
    val backupError: String? = null,
    val devBusy: DevDataBusyAction? = null,
    val devMessage: String? = null,
    val devError: String? = null,
)

class SettingsViewModel(
    private val backupRepository: BackupRepository,
    private val transactionsRepository: TransactionsRepository,
    private val devSeedRepository: DevSeedRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.observeAppearanceMode().collect { mode ->
                _uiState.update { it.copy(appearanceMode = mode) }
            }
        }
        viewModelScope.launch {
            settingsRepository.observeBalancesHidden().collect { hidden ->
                _uiState.update { it.copy(balancesHidden = hidden) }
            }
        }
    }

    fun setAppearanceMode(mode: AppearanceMode) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { settingsRepository.setAppearanceMode(mode) }
        }
    }

    fun setBalancesHidden(hidden: Boolean) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { settingsRepository.setBalancesHidden(hidden) }
        }
    }

    private val timestampFormatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")

    fun exportBackup(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(backupBusy = BackupBusyAction.EXPORT_JSON, backupMessage = null, backupError = null) }
            try {
                val json = withContext(Dispatchers.IO) {
                    BackupFormat.serializeBackup(backupRepository.dumpAllTables())
                }
                val filename = "open-money-backup-${LocalDateTime.now().format(timestampFormatter)}.json"
                FileShareHelper.shareTextFile(
                    context = context,
                    filename = filename,
                    contents = json,
                    mimeType = "application/json",
                    dialogTitle = "Exportar copia de seguridad",
                )
                _uiState.update {
                    it.copy(backupMessage = "Copia de seguridad generada. Elige dónde guardarla.")
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(backupError = "No se pudo generar la copia de seguridad.") }
            } finally {
                _uiState.update { it.copy(backupBusy = null) }
            }
        }
    }

    fun importBackup(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(backupBusy = BackupBusyAction.IMPORT_JSON, backupMessage = null, backupError = null) }
            try {
                val rawJson = withContext(Dispatchers.IO) {
                    FileShareHelper.readTextFromUri(context, uri)
                }
                if (rawJson == null) {
                    _uiState.update { it.copy(backupError = "No se pudo importar la copia de seguridad.") }
                    return@launch
                }
                withContext(Dispatchers.IO) {
                    backupRepository.replaceAllTablesFromJson(rawJson)
                }
                _uiState.update { it.copy(backupMessage = "Copia de seguridad importada correctamente.") }
            } catch (error: BackupValidationError) {
                _uiState.update { it.copy(backupError = error.message) }
            } catch (_: Exception) {
                _uiState.update { it.copy(backupError = "No se pudo importar la copia de seguridad.") }
            } finally {
                _uiState.update { it.copy(backupBusy = null) }
            }
        }
    }

    fun exportCsv(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(backupBusy = BackupBusyAction.EXPORT_CSV, backupMessage = null, backupError = null) }
            try {
                val csv = withContext(Dispatchers.IO) {
                    buildTransactionsCsv(transactionsRepository.listFiltered())
                }
                val filename = "open-money-transactions-${LocalDateTime.now().format(timestampFormatter)}.csv"
                FileShareHelper.shareTextFile(
                    context = context,
                    filename = filename,
                    contents = csv,
                    mimeType = "text/csv",
                    dialogTitle = "Exportar movimientos",
                )
                _uiState.update {
                    it.copy(backupMessage = "CSV de movimientos generado. Elige dónde guardarlo.")
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(backupError = "No se pudo generar el CSV de movimientos.") }
            } finally {
                _uiState.update { it.copy(backupBusy = null) }
            }
        }
    }

    fun seedDevData() {
        viewModelScope.launch {
            _uiState.update { it.copy(devBusy = DevDataBusyAction.SEED, devMessage = null, devError = null) }
            try {
                val summary = withContext(Dispatchers.IO) { devSeedRepository.seedDevData() }
                _uiState.update {
                    it.copy(
                        devMessage = "Datos de prueba generados: ${summary.accounts} cuentas, " +
                            "${summary.transactions} movimientos, ${summary.recurringRules} reglas, " +
                            "${summary.budgets} presupuestos y ${summary.savingsGoals} metas.",
                    )
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(devError = "No se pudieron generar los datos de prueba.") }
            } finally {
                _uiState.update { it.copy(devBusy = null) }
            }
        }
    }

    fun clearAllDevData() {
        viewModelScope.launch {
            _uiState.update { it.copy(devBusy = DevDataBusyAction.CLEAR, devMessage = null, devError = null) }
            try {
                withContext(Dispatchers.IO) { devSeedRepository.clearAllDevData() }
                _uiState.update {
                    it.copy(devMessage = "Todos los datos han sido borrados. La app está como recién instalada.")
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(devError = "No se pudieron borrar los datos.") }
            } finally {
                _uiState.update { it.copy(devBusy = null) }
            }
        }
    }

    companion object {
        fun factory(
            backupRepository: BackupRepository,
            transactionsRepository: TransactionsRepository,
            devSeedRepository: DevSeedRepository,
            settingsRepository: SettingsRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SettingsViewModel(backupRepository, transactionsRepository, devSeedRepository, settingsRepository) as T
        }
    }
}
