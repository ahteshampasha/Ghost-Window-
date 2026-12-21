package com.example.ui

import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.overlay.FloatingOverlayService
import com.example.overlay.OverlayStateHolder
import com.example.overlay.WindowMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GhostWindowUiState(
    val hasOverlayPermission: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val isRunning: Boolean = false,
    val uptimeSeconds: Long = 0L,
    val windowMode: WindowMode = WindowMode.FULL_SCREEN,
    val showPeekBorder: Boolean = false,
    val minimizeOnLaunch: Boolean = false,
    val isInAppTransparent: Boolean = false,
    val errorMessage: String? = null,
)

class GhostWindowViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(GhostWindowUiState())
    val uiState: StateFlow<GhostWindowUiState> = _uiState.asStateFlow()

    var pendingLaunchAfterPermission: Boolean = false
        private set

    init {
        refreshPermissions()

        viewModelScope.launch {
            OverlayStateHolder.state.collectLatest { overlay ->
                _uiState.update {
                    it.copy(
                        isRunning = overlay.isRunning,
                        windowMode = overlay.windowMode,
                        showPeekBorder = overlay.showPeekBorder,
                        minimizeOnLaunch = overlay.minimizeOnLaunch,
                        uptimeSeconds = if (overlay.isRunning && overlay.startedAtElapsedMs > 0L) {
                            ((SystemClock.elapsedRealtime() - overlay.startedAtElapsedMs) / 1000L)
                                .coerceAtLeast(0L)
                        } else {
                            0L
                        },
                    )
                }

                if (overlay.isRunning) {
                    while (OverlayStateHolder.state.value.isRunning) {
                        delay(1000L)
                        val startedAt = OverlayStateHolder.state.value.startedAtElapsedMs
                        if (startedAt > 0L) {
                            val seconds =
                                ((SystemClock.elapsedRealtime() - startedAt) / 1000L).coerceAtLeast(0L)
                            _uiState.update { it.copy(uptimeSeconds = seconds) }
                        }
                    }
                }
            }
        }
    }

    fun refreshPermissions() {
        val context = getApplication<Application>()
        val overlayGranted =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)
        val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        _uiState.update {
            it.copy(
                hasOverlayPermission = overlayGranted,
                hasNotificationPermission = notifGranted,
            )
        }
    }

    fun markPendingLaunch(pending: Boolean) {
        pendingLaunchAfterPermission = pending
    }

    fun startOverlay(): Boolean {
        val context = getApplication<Application>()
        refreshPermissions()
        if (!_uiState.value.hasOverlayPermission) {
            return false
        }
        return runCatching {
            FloatingOverlayService.start(context)
            _uiState.update { it.copy(errorMessage = null) }
            true
        }.getOrElse {
            _uiState.update {
                it.copy(errorMessage = it.errorMessage ?: "Could not launch floating window.")
            }
            false
        }
    }

    fun stopOverlay() {
        val context = getApplication<Application>()
        runCatching {
            FloatingOverlayService.stop(context)
        }
    }

    fun setWindowMode(mode: WindowMode) {
        OverlayStateHolder.setWindowMode(mode)
        FloatingOverlayService.update(getApplication())
    }

    fun setShowPeekBorder(show: Boolean) {
        OverlayStateHolder.setShowPeekBorder(show)
        FloatingOverlayService.update(getApplication())
    }

    fun setMinimizeOnLaunch(minimize: Boolean) {
        OverlayStateHolder.setMinimizeOnLaunch(minimize)
    }

    fun setInAppTransparent(transparent: Boolean) {
        _uiState.update { it.copy(isInAppTransparent = transparent) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

fun formatUptime(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
