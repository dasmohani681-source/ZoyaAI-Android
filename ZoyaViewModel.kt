package com.example.zoyaassistant.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoyaassistant.live.LiveSessionManager
import com.example.zoyaassistant.service.BackgroundAudioService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AssistantState {
    IDLE, LISTENING, THINKING, SPEAKING
}

data class ZoyaUiState(
    val assistantState: AssistantState = AssistantState.IDLE,
    val micAmplitude: Float = 0f,
    val outputAmplitude: Float = 0f,
    val isWakeWordArmed: Boolean = true,
    val permissions: Map<String, Boolean> = emptyMap()
)

class ZoyaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ZoyaUiState())
    val uiState: StateFlow<ZoyaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            LiveSessionManager.sessionState.collect { state ->
                _uiState.update { it.copy(assistantState = state) }
            }
        }
        viewModelScope.launch {
            LiveSessionManager.inputLevel.collect { level ->
                _uiState.update { it.copy(micAmplitude = level) }
            }
        }
        viewModelScope.launch {
            LiveSessionManager.outputLevel.collect { level ->
                _uiState.update { it.copy(outputAmplitude = level) }
            }
        }
    }

    fun refreshPermissions(context: Context) {
        val granted = mapOf(
            Manifest.permission.RECORD_AUDIO to isGranted(context, Manifest.permission.RECORD_AUDIO),
            Manifest.permission.READ_CONTACTS to isGranted(context, Manifest.permission.READ_CONTACTS),
            Manifest.permission.CALL_PHONE to isGranted(context, Manifest.permission.CALL_PHONE),
            "POST_NOTIFICATIONS" to if (Build.VERSION.SDK_INT >= 33) {
                isGranted(context, Manifest.permission.POST_NOTIFICATIONS)
            } else true
        )
        _uiState.update { it.copy(permissions = granted) }
    }

    fun toggleLiveSession(context: Context) {
        val intent = Intent(context, BackgroundAudioService::class.java).apply {
            action = if (_uiState.value.assistantState == AssistantState.IDLE) {
                BackgroundAudioService.ACTION_WAKE_LIVE
            } else {
                BackgroundAudioService.ACTION_STOP_LIVE
            }
        }
        ContextCompat.startForegroundService(context, intent)
    }

    fun toggleWakeWordStandby(context: Context) {
        val next = !_uiState.value.isWakeWordArmed
        _uiState.update { it.copy(isWakeWordArmed = next) }
        val intent = Intent(context, BackgroundAudioService::class.java).apply {
            action = if (next) BackgroundAudioService.ACTION_START_STANDBY
            else BackgroundAudioService.ACTION_PAUSE_STANDBY
        }
        ContextCompat.startForegroundService(context, intent)
    }

    private fun isGranted(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}
