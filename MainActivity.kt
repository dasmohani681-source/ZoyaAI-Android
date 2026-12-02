package com.example.zoyaassistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import com.example.zoyaassistant.service.BackgroundAudioService
import com.example.zoyaassistant.ui.ZoyaViewModel
import com.example.zoyaassistant.ui.screens.PermissionsOnboardingScreen
import com.example.zoyaassistant.ui.screens.ZoyaOrbScreen

class MainActivity : ComponentActivity() {

    private val viewModel: ZoyaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            var onboardingDone by remember { mutableStateOf(hasCorePermissions()) }

            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) { results ->
                viewModel.refreshPermissions(this)
                if (results[Manifest.permission.RECORD_AUDIO] == true) {
                    startZoyaForegroundService()
                    onboardingDone = true
                }
            }

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF06070B)
            ) {
                if (!onboardingDone) {
                    PermissionsOnboardingScreen(
                        permissionMap = uiState.permissions,
                        onRequestPermissions = {
                            val list = buildList {
                                add(Manifest.permission.RECORD_AUDIO)
                                add(Manifest.permission.READ_CONTACTS)
                                add(Manifest.permission.CALL_PHONE)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    add(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }.toTypedArray()
                            permissionLauncher.launch(list)
                        },
                        onContinue = { onboardingDone = true }
                    )
                } else {
                    ZoyaOrbScreen(
                        state = uiState.assistantState,
                        micAmplitude = uiState.micAmplitude,
                        outputAmplitude = uiState.outputAmplitude,
                        isWakeWordArmed = uiState.isWakeWordArmed,
                        onOrbTap = { viewModel.toggleLiveSession(this) },
                        onToggleWakeWord = { viewModel.toggleWakeWordStandby(this) }
                    )
                }
            }
        }
    }

    private fun hasCorePermissions(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun startZoyaForegroundService() {
        val intent = Intent(this, BackgroundAudioService::class.java).apply {
            action = BackgroundAudioService.ACTION_START_STANDBY
        }
        ContextCompat.startForegroundService(this, intent)
    }
}
