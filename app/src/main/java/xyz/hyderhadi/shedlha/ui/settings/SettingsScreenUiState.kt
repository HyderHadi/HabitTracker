package xyz.hyderhadi.shedlha.ui.settings

import xyz.hyderhadi.shedlha.domain.model.SettingsModel

sealed interface SettingsScreenUiState {
    data object Loading: SettingsScreenUiState
    data class Success(val data: SettingsModel): SettingsScreenUiState
    data class Error(val throwable: Throwable): SettingsScreenUiState
}