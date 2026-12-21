package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.overlay.WindowMode
import com.example.ui.components.ForceStopGuideCard
import com.example.ui.components.GlassStagePreview
import com.example.ui.components.PermissionCard
import com.example.ui.components.RunningMetricsStrip
import com.example.ui.components.TopStatusBar
import com.example.ui.components.WindowOptionsCard
import com.example.ui.theme.LocalStatusPalette
import kotlin.math.roundToInt

@Composable
fun GhostWindowScreen(
    uiState: GhostWindowUiState,
    onLaunchClick: () -> Unit,
    onStopClick: () -> Unit,
    onEnterTransparentMode: () -> Unit,
    onExitTransparentMode: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onSelectWindowMode: (WindowMode) -> Unit,
    onTogglePeekBorder: (Boolean) -> Unit,
    onToggleMinimizeOnLaunch: (Boolean) -> Unit,
    onOpenAppSettings: () -> Unit,
    onErrorShown: () -> Unit,
) {
    if (uiState.isInAppTransparent) {
        BackHandler { onExitTransparentMode() }
        InAppTransparentOverlay(onRestore = onExitTransparentMode)
        return
    }

    val colorScheme = MaterialTheme.colorScheme
    val statusPalette = LocalStatusPalette.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        val message = uiState.errorMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onErrorShown()
        }
    }

    val glowColor = when {
        uiState.isRunning -> statusPalette.live.copy(alpha = if (statusPalette.isDark) 0.14f else 0.10f)
        !uiState.hasOverlayPermission -> statusPalette.warn.copy(alpha = if (statusPalette.isDark) 0.10f else 0.08f)
        else -> colorScheme.primary.copy(alpha = if (statusPalette.isDark) 0.12f else 0.08f)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(color = colorScheme.background)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor, Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.12f),
                        radius = size.maxDimension * 0.65f,
                    ),
                )
            },
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val isExpanded = maxWidth >= 840.dp
            val scrollState = rememberScrollState()

            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 32.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        TopStatusBar(
                            hasOverlayPermission = uiState.hasOverlayPermission,
                            isRunning = uiState.isRunning,
                            uptimeSeconds = uiState.uptimeSeconds,
                        )
                        GlassStagePreview(
                            hasOverlayPermission = uiState.hasOverlayPermission,
                            isRunning = uiState.isRunning,
                            windowMode = uiState.windowMode,
                            showPeekBorder = uiState.showPeekBorder,
                        )
                        PrimaryLaunchButton(
                            hasOverlayPermission = uiState.hasOverlayPermission,
                            isRunning = uiState.isRunning,
                            onLaunchClick = onLaunchClick,
                            onStopClick = onStopClick,
                        )
                        TransparentModeButton(onClick = onEnterTransparentMode)
                        AnimatedVisibility(
                            visible = uiState.isRunning,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically(),
                        ) {
                            RunningMetricsStrip(
                                uptimeSeconds = uiState.uptimeSeconds,
                                showPeekBorder = uiState.showPeekBorder,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 56.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        PermissionCard(
                            hasOverlayPermission = uiState.hasOverlayPermission,
                            hasNotificationPermission = uiState.hasNotificationPermission,
                            onRequestOverlayPermission = onRequestOverlayPermission,
                            onRequestNotificationPermission = onRequestNotificationPermission,
                        )
                        WindowOptionsCard(
                            windowMode = uiState.windowMode,
                            showPeekBorder = uiState.showPeekBorder,
                            minimizeOnLaunch = uiState.minimizeOnLaunch,
                            onSelectWindowMode = onSelectWindowMode,
                            onTogglePeekBorder = onTogglePeekBorder,
                            onToggleMinimizeOnLaunch = onToggleMinimizeOnLaunch,
                        )
                        ForceStopGuideCard(onOpenAppSettings = onOpenAppSettings)
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .verticalScroll(scrollState)
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        TopStatusBar(
                            hasOverlayPermission = uiState.hasOverlayPermission,
                            isRunning = uiState.isRunning,
                            uptimeSeconds = uiState.uptimeSeconds,
                        )

                        GlassStagePreview(
                            hasOverlayPermission = uiState.hasOverlayPermission,
                            isRunning = uiState.isRunning,
                            windowMode = uiState.windowMode,
                            showPeekBorder = uiState.showPeekBorder,
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PrimaryLaunchButton(
                                hasOverlayPermission = uiState.hasOverlayPermission,
                                isRunning = uiState.isRunning,
                                onLaunchClick = onLaunchClick,
                                onStopClick = onStopClick,
                            )
                            TransparentModeButton(onClick = onEnterTransparentMode)
                        }

                        AnimatedVisibility(
                            visible = uiState.isRunning,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically(),
                        ) {
                            RunningMetricsStrip(
                                uptimeSeconds = uiState.uptimeSeconds,
                                showPeekBorder = uiState.showPeekBorder,
                            )
                        }

                        PermissionCard(
                            hasOverlayPermission = uiState.hasOverlayPermission,
                            hasNotificationPermission = uiState.hasNotificationPermission,
                            onRequestOverlayPermission = onRequestOverlayPermission,
                            onRequestNotificationPermission = onRequestNotificationPermission,
                        )

                        WindowOptionsCard(
                            windowMode = uiState.windowMode,
                            showPeekBorder = uiState.showPeekBorder,
                            minimizeOnLaunch = uiState.minimizeOnLaunch,
                            onSelectWindowMode = onSelectWindowMode,
                            onTogglePeekBorder = onTogglePeekBorder,
                            onToggleMinimizeOnLaunch = onToggleMinimizeOnLaunch,
                        )

                        ForceStopGuideCard(onOpenAppSettings = onOpenAppSettings)

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun InAppTransparentOverlay(
    onRestore: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val density = LocalDensity.current
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
    ) {
        val maxDragX = with(density) { (maxWidth / 2 - 48.dp).toPx().coerceAtLeast(0f) }
        val maxDragY = with(density) { (maxHeight - 80.dp).toPx().coerceAtLeast(0f) }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .pointerInput(maxDragX, maxDragY) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offsetX = (offsetX + dragAmount.x).coerceIn(-maxDragX, maxDragX)
                        offsetY = (offsetY + dragAmount.y).coerceIn(-maxDragY, 0f)
                    }
                },
        ) {
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .border(
                        width = 1.dp,
                        color = colorScheme.primary.copy(alpha = 0.65f),
                        shape = CircleShape,
                    )
                    .clickable(onClick = onRestore)
                    .testTag("restore_ui_button"),
                shape = CircleShape,
                color = colorScheme.surface.copy(alpha = 0.86f),
                shadowElevation = 6.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = stringResource(R.string.cd_restore_icon),
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.action_restore_ui),
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun TransparentModeButton(
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        FilledTonalButton(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("make_screen_transparent_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = colorScheme.surfaceContainerHigh,
                contentColor = colorScheme.onSurface,
            ),
        ) {
            Icon(
                imageVector = Icons.Rounded.VisibilityOff,
                contentDescription = stringResource(R.string.cd_transparent_icon),
                tint = colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.action_make_transparent),
                style = MaterialTheme.typography.titleSmall,
            )
        }
        Text(
            text = stringResource(R.string.action_make_transparent_hint),
            style = MaterialTheme.typography.bodySmall,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PrimaryLaunchButton(
    hasOverlayPermission: Boolean,
    isRunning: Boolean,
    onLaunchClick: () -> Unit,
    onStopClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val statusPalette = LocalStatusPalette.current

    if (isRunning) {
        Button(
            onClick = onStopClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .testTag("stop_floating_window_button"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = statusPalette.stopContainer,
                contentColor = statusPalette.stop,
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.StopCircle,
                contentDescription = stringResource(R.string.cd_stop_icon),
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.action_stop),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    } else {
        Button(
            onClick = onLaunchClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .testTag("launch_floating_window_button"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary,
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
        ) {
            Icon(
                imageVector = if (hasOverlayPermission) {
                    Icons.Rounded.Layers
                } else {
                    Icons.Rounded.LockOpen
                },
                contentDescription = stringResource(R.string.cd_launch_icon),
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (hasOverlayPermission) {
                    stringResource(R.string.action_launch)
                } else {
                    stringResource(R.string.action_grant_and_launch)
                },
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
