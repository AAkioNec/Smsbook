package com.example.smsbook.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smsbook.update.ReleaseInfo
import com.example.smsbook.update.UpdateManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class UpdateState {
    object Idle : UpdateState()
    object Checking : UpdateState()
    data class Found(val info: ReleaseInfo) : UpdateState()
    data class Error(val message: String) : UpdateState()
}

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val updateManager = UpdateManager()

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState

    fun checkUpdate() {
        _updateState.value = UpdateState.Checking
        viewModelScope.launch {
            _updateState.value = updateManager.checkLatest().fold(
                onSuccess = { UpdateState.Found(it) },
                onFailure = { UpdateState.Error(it.message ?: "检查失败") }
            )
        }
    }
}
