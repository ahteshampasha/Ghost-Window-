package com.example.overlay

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class WindowMode {
    FULL_SCREEN,
    FLOATING_BOX,
}

data class OverlayState(
    val isRunning: Boolean = false,
    val startedAtElapsedMs: Long = 0L,
    val windowMode: WindowMode = WindowMode.FULL_SCREEN,
    val showPeekBorder: Boolean = false,
    val minimizeOnLaunch: Boolean = false,
)

object OverlayStateHolder {
    private val _state = MutableStateFlow(OverlayState())
    val state: StateFlow<OverlayState> = _state.asStateFlow()

    fun setRunning(running: Boolean, startedAtElapsedMs: Long = 0L) {
        _state.update {
            it.copy(
                isRunning = running,
                startedAtElapsedMs = if (running) startedAtElapsedMs else 0L,
            )
        }
    }

    fun setWindowMode(mode: WindowMode) {
        _state.update { it.copy(windowMode = mode) }
    }

    fun setShowPeekBorder(show: Boolean) {
        _state.update { it.copy(showPeekBorder = show) }
    }

    fun setMinimizeOnLaunch(minimize: Boolean) {
        _state.update { it.copy(minimizeOnLaunch = minimize) }
    }
}
