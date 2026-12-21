package com.example

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.GhostWindowScreen
import com.example.ui.GhostWindowViewModel
import com.example.ui.theme.GhostWindowTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GhostWindowViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        setContent {
            GhostWindowTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val lifecycleOwner = LocalLifecycleOwner.current

                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission(),
                ) {
                    viewModel.refreshPermissions()
                    val latest = viewModel.uiState.value
                    if (viewModel.pendingLaunchAfterPermission && latest.hasOverlayPermission) {
                        viewModel.markPendingLaunch(false)
                        launchOverlayAndOptionallyMinimize(latest.minimizeOnLaunch)
                    }
                }

                // Automatically refresh permission status and auto-launch after user returns
                // from Android's "Display over other apps" settings screen.
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            viewModel.refreshPermissions()
                            val current = viewModel.uiState.value
                            if (viewModel.pendingLaunchAfterPermission && current.hasOverlayPermission) {
                                viewModel.markPendingLaunch(false)
                                launchOverlayAndOptionallyMinimize(current.minimizeOnLaunch)
                            }
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                GhostWindowScreen(
                    uiState = uiState,
                    onLaunchClick = {
                        viewModel.refreshPermissions()
                        val latest = viewModel.uiState.value
                        if (!latest.hasOverlayPermission) {
                            // First ask for "Display over other apps" permission, then auto-launch
                            // as soon as the user returns with permission granted.
                            viewModel.markPendingLaunch(true)
                            openOverlayPermissionSettings()
                        } else if (
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !latest.hasNotificationPermission
                        ) {
                            viewModel.markPendingLaunch(true)
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            launchOverlayAndOptionallyMinimize(latest.minimizeOnLaunch)
                        }
                    },
                    onStopClick = {
                        viewModel.markPendingLaunch(false)
                        viewModel.stopOverlay()
                    },
                    onEnterTransparentMode = { viewModel.setInAppTransparent(true) },
                    onExitTransparentMode = { viewModel.setInAppTransparent(false) },
                    onRequestOverlayPermission = {
                        viewModel.markPendingLaunch(false)
                        openOverlayPermissionSettings()
                    },
                    onRequestNotificationPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            viewModel.markPendingLaunch(false)
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onSelectWindowMode = viewModel::setWindowMode,
                    onTogglePeekBorder = viewModel::setShowPeekBorder,
                    onToggleMinimizeOnLaunch = viewModel::setMinimizeOnLaunch,
                    onOpenAppSettings = { openAppInfoSettings() },
                    onErrorShown = viewModel::clearError,
                )
            }
        }
    }

    private fun launchOverlayAndOptionallyMinimize(minimize: Boolean) {
        val launched = viewModel.startOverlay()
        if (launched && minimize) {
            moveTaskToBack(true)
        }
    }

    private fun openOverlayPermissionSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName"),
            )
        } else {
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:$packageName"),
            )
        }
        runCatching {
            startActivity(intent)
        }.onFailure {
            openAppInfoSettings()
        }
    }

    private fun openAppInfoSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:$packageName"),
        )
        runCatching {
            startActivity(intent)
        }
    }
}
