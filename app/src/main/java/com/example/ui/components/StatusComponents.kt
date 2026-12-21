package com.example.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.overlay.WindowMode
import com.example.ui.formatUptime
import com.example.ui.theme.LocalStatusPalette

@Composable
fun TopStatusBar(
    hasOverlayPermission: Boolean,
    isRunning: Boolean,
    uptimeSeconds: Long,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val statusPalette = LocalStatusPalette.current

    val dotAlpha by rememberInfiniteTransition(label = "live_dot").animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dot_alpha",
    )

    val pillColor by animateColorAsState(
        targetValue = when {
            isRunning -> statusPalette.liveContainer
            !hasOverlayPermission -> statusPalette.warnContainer
            else -> colorScheme.primaryContainer
        },
        label = "pill_color",
    )
    val pillContent by animateColorAsState(
        targetValue = when {
            isRunning -> statusPalette.live
            !hasOverlayPermission -> statusPalette.warn
            else -> colorScheme.primary
        },
        label = "pill_content",
    )

    val statusText = when {
        isRunning -> "${stringResource(R.string.status_running)} · ${formatUptime(uptimeSeconds)}"
        !hasOverlayPermission -> stringResource(R.string.status_permission_needed)
        else -> stringResource(R.string.status_ready)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_ghost_window_fg_1797831851176),
                contentDescription = stringResource(R.string.cd_app_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
            )
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(pillColor)
                .border(1.dp, pillContent.copy(alpha = 0.25f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 7.dp)
                .testTag("status_pill"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .alpha(if (isRunning) dotAlpha else 1f)
                    .clip(CircleShape)
                    .background(pillContent),
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                color = pillContent,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun RunningMetricsStrip(
    uptimeSeconds: Long,
    showPeekBorder: Boolean,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val statusPalette = LocalStatusPalette.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = statusPalette.liveContainer.copy(alpha = 0.55f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    statusPalette.live.copy(alpha = 0.3f),
                    MaterialTheme.shapes.large,
                )
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            MetricCell(
                label = stringResource(R.string.label_uptime),
                value = formatUptime(uptimeSeconds),
                valueColor = statusPalette.live,
                modifier = Modifier.weight(1f),
            )
            MetricCell(
                label = stringResource(R.string.label_visibility),
                value = if (showPeekBorder) {
                    stringResource(R.string.label_visibility_peek)
                } else {
                    stringResource(R.string.label_visibility_invisible)
                },
                valueColor = colorScheme.onSurface,
                modifier = Modifier.weight(1.2f),
            )
            MetricCell(
                label = stringResource(R.string.label_touch),
                value = stringResource(R.string.label_touch_passthrough),
                valueColor = colorScheme.onSurface,
                modifier = Modifier.weight(1.1f),
            )
        }
    }
}

@Composable
private fun MetricCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun PermissionCard(
    hasOverlayPermission: Boolean,
    hasNotificationPermission: Boolean,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val statusPalette = LocalStatusPalette.current
    val showNotificationRow = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, colorScheme.outlineVariant, MaterialTheme.shapes.large)
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (hasOverlayPermission) {
                                statusPalette.liveContainer
                            } else {
                                statusPalette.warnContainer
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (hasOverlayPermission) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.LockOpen
                        },
                        contentDescription = stringResource(R.string.cd_permission_icon),
                        tint = if (hasOverlayPermission) {
                            statusPalette.live
                        } else {
                            statusPalette.warn
                        },
                        modifier = Modifier.size(22.dp),
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.permission_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = if (hasOverlayPermission) {
                            stringResource(R.string.permission_granted)
                        } else {
                            stringResource(R.string.permission_denied)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (hasOverlayPermission) {
                            statusPalette.live
                        } else {
                            colorScheme.onSurfaceVariant
                        },
                    )
                }

                if (!hasOverlayPermission) {
                    TextButton(
                        onClick = onRequestOverlayPermission,
                        modifier = Modifier.testTag("allow_overlay_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.action_grant_permission),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            if (showNotificationRow) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = colorScheme.outlineVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (hasNotificationPermission) {
                                Icons.Rounded.NotificationsActive
                            } else {
                                Icons.Outlined.Notifications
                            },
                            contentDescription = null,
                            tint = if (hasNotificationPermission) {
                                colorScheme.primary
                            } else {
                                colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.notification_permission_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.notification_permission_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }

                    if (!hasNotificationPermission) {
                        TextButton(
                            onClick = onRequestNotificationPermission,
                            modifier = Modifier.testTag("allow_notification_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.action_grant_permission),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.notification_permission_granted),
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WindowOptionsCard(
    windowMode: WindowMode,
    showPeekBorder: Boolean,
    minimizeOnLaunch: Boolean,
    onSelectWindowMode: (WindowMode) -> Unit,
    onTogglePeekBorder: (Boolean) -> Unit,
    onToggleMinimizeOnLaunch: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, colorScheme.outlineVariant, MaterialTheme.shapes.large)
                .padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Layers,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.section_window_options),
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.option_window_mode),
                style = MaterialTheme.typography.labelLarge,
                color = colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Clean two-way segmented mode selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colorScheme.surfaceContainerLow)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ModeSegmentButton(
                    icon = Icons.Rounded.Fullscreen,
                    label = stringResource(R.string.mode_full_screen),
                    selected = windowMode == WindowMode.FULL_SCREEN,
                    onClick = { onSelectWindowMode(WindowMode.FULL_SCREEN) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_full_screen_button"),
                )
                ModeSegmentButton(
                    icon = Icons.Rounded.Widgets,
                    label = stringResource(R.string.mode_floating_box),
                    selected = windowMode == WindowMode.FLOATING_BOX,
                    onClick = { onSelectWindowMode(WindowMode.FLOATING_BOX) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_floating_box_button"),
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = colorScheme.outlineVariant,
            )

            OptionSwitchRow(
                icon = if (showPeekBorder) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                iconContentDescription = stringResource(R.string.cd_border_icon),
                title = stringResource(R.string.option_peek_border),
                subtitle = stringResource(R.string.option_peek_border_desc),
                checked = showPeekBorder,
                onCheckedChange = onTogglePeekBorder,
                modifier = Modifier.testTag("peek_border_switch"),
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = colorScheme.outlineVariant,
            )

            OptionSwitchRow(
                icon = Icons.Rounded.Home,
                iconContentDescription = stringResource(R.string.cd_minimize_icon),
                title = stringResource(R.string.option_minimize_on_launch),
                subtitle = stringResource(R.string.option_minimize_on_launch_desc),
                checked = minimizeOnLaunch,
                onCheckedChange = onToggleMinimizeOnLaunch,
                modifier = Modifier.testTag("minimize_on_launch_switch"),
            )
        }
    }
}

@Composable
private fun ModeSegmentButton(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val bgColor by animateColorAsState(
        targetValue = if (selected) colorScheme.surface else Color.Transparent,
        label = "segment_bg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
        label = "segment_content",
    )

    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .then(
                if (selected) {
                    Modifier.border(1.dp, colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) colorScheme.onSurface else colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun OptionSwitchRow(
    icon: ImageVector,
    iconContentDescription: String,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (checked) colorScheme.primaryContainer else colorScheme.surfaceContainerHigh,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = iconContentDescription,
                tint = if (checked) colorScheme.primary else colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colorScheme.onPrimary,
                checkedTrackColor = colorScheme.primary,
            ),
        )
    }
}

@Composable
fun ForceStopGuideCard(
    onOpenAppSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, colorScheme.outlineVariant, MaterialTheme.shapes.large)
                .padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.section_how_to_stop),
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            GuideStepRow(number = "1", text = stringResource(R.string.guide_step_1))
            Spacer(modifier = Modifier.height(10.dp))
            GuideStepRow(number = "2", text = stringResource(R.string.guide_step_2))
            Spacer(modifier = Modifier.height(10.dp))
            GuideStepRow(number = "3", text = stringResource(R.string.guide_step_3))

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onOpenAppSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("open_app_info_button"),
                shape = RoundedCornerShape(14.dp),
                border = ButtonDefaults.outlinedButtonBorder(enabled = true),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = stringResource(R.string.cd_settings_icon),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_open_settings),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun GuideStepRow(
    number: String,
    text: String,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.primary,
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}
