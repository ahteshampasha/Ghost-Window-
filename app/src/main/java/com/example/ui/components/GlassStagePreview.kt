package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.overlay.WindowMode
import com.example.ui.theme.LocalStatusPalette

@Composable
fun GlassStagePreview(
    hasOverlayPermission: Boolean,
    isRunning: Boolean,
    windowMode: WindowMode,
    showPeekBorder: Boolean,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val statusPalette = LocalStatusPalette.current
    val stageDescription = stringResource(R.string.cd_stage_preview)

    val infiniteTransition = rememberInfiniteTransition(label = "glass_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    val boxFraction by animateFloatAsState(
        targetValue = if (windowMode == WindowMode.FULL_SCREEN) 1f else 0.56f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "box_fraction",
    )

    val accentColor by animateColorAsState(
        targetValue = when {
            !hasOverlayPermission -> statusPalette.warn
            isRunning -> statusPalette.live
            else -> colorScheme.primary
        },
        animationSpec = tween(250),
        label = "accent_color",
    )

    val heroTitle = when {
        isRunning -> stringResource(R.string.hero_title_running)
        !hasOverlayPermission -> stringResource(R.string.hero_title_permission)
        else -> stringResource(R.string.hero_title_idle)
    }
    val heroSubtitle = when {
        isRunning -> stringResource(R.string.hero_subtitle_running)
        !hasOverlayPermission -> stringResource(R.string.hero_subtitle_permission)
        else -> stringResource(R.string.hero_subtitle_idle)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = stageDescription },
        shape = MaterialTheme.shapes.extraLarge,
        color = colorScheme.surface,
        tonalElevation = 2.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = if (isRunning) accentColor.copy(alpha = 0.4f) else colorScheme.outlineVariant,
                    shape = MaterialTheme.shapes.extraLarge,
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Visual stage canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(188.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = if (isRunning) 0.16f + (0.06f * pulse) else 0.10f),
                                    colorScheme.surfaceContainerLow,
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    val gridDotColor = colorScheme.onSurfaceVariant.copy(alpha = 0.14f)
                    val phoneBg = colorScheme.surfaceContainerHigh
                    val phoneBorder = colorScheme.outline
                    val mockCardColor = colorScheme.surface.copy(alpha = 0.85f)
                    val mockBarColor = colorScheme.onSurfaceVariant.copy(alpha = 0.24f)

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Subtle blueprint dot matrix
                        val spacing = 20.dp.toPx()
                        var x = spacing / 2f
                        while (x < size.width) {
                            var y = spacing / 2f
                            while (y < size.height) {
                                drawCircle(
                                    color = gridDotColor,
                                    radius = 1.2.dp.toPx(),
                                    center = Offset(x, y),
                                )
                                y += spacing
                            }
                            x += spacing
                        }

                        // Phone silhouette behind the floating window
                        val phoneH = size.height * 0.78f
                        val phoneW = phoneH * 0.56f
                        val phoneLeft = (size.width - phoneW) / 2f - 10.dp.toPx()
                        val phoneTop = (size.height - phoneH) / 2f + 4.dp.toPx()
                        val phoneCorner = 16.dp.toPx()

                        // Subtle ambient shadow under phone
                        drawRoundRect(
                            color = Color.Black.copy(alpha = if (statusPalette.isDark) 0.35f else 0.08f),
                            topLeft = Offset(phoneLeft + 2.dp.toPx(), phoneTop + 6.dp.toPx()),
                            size = Size(phoneW, phoneH),
                            cornerRadius = CornerRadius(phoneCorner, phoneCorner),
                        )

                        // Phone body
                        drawRoundRect(
                            color = phoneBg,
                            topLeft = Offset(phoneLeft, phoneTop),
                            size = Size(phoneW, phoneH),
                            cornerRadius = CornerRadius(phoneCorner, phoneCorner),
                        )
                        drawRoundRect(
                            color = phoneBorder,
                            topLeft = Offset(phoneLeft, phoneTop),
                            size = Size(phoneW, phoneH),
                            cornerRadius = CornerRadius(phoneCorner, phoneCorner),
                            style = Stroke(width = 1.5.dp.toPx()),
                        )

                        // Camera notch dot
                        drawCircle(
                            color = phoneBorder,
                            radius = 2.5.dp.toPx(),
                            center = Offset(phoneLeft + phoneW / 2f, phoneTop + 9.dp.toPx()),
                        )

                        // Tiny app cards inside phone to show transparency over other apps
                        val pad = 9.dp.toPx()
                        val cardW = phoneW - pad * 2
                        drawRoundRect(
                            color = mockCardColor,
                            topLeft = Offset(phoneLeft + pad, phoneTop + 20.dp.toPx()),
                            size = Size(cardW, 24.dp.toPx()),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        )
                        drawRoundRect(
                            color = mockBarColor,
                            topLeft = Offset(phoneLeft + pad + 6.dp.toPx(), phoneTop + 29.dp.toPx()),
                            size = Size(cardW * 0.6f, 6.dp.toPx()),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                        )

                        // Grid of mock app icons on home screen
                        val iconSize = (cardW - 12.dp.toPx()) / 3f
                        val gridTop = phoneTop + 52.dp.toPx()
                        for (row in 0..1) {
                            for (col in 0..2) {
                                val ix = phoneLeft + pad + col * (iconSize + 6.dp.toPx())
                                val iy = gridTop + row * (iconSize + 8.dp.toPx())
                                drawRoundRect(
                                    color = if ((row + col) % 2 == 0) {
                                        colorScheme.primary.copy(alpha = 0.28f)
                                    } else {
                                        mockCardColor
                                    },
                                    topLeft = Offset(ix, iy),
                                    size = Size(iconSize, iconSize),
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                )
                            }
                        }

                        // Floating transparent overlay window layer lifted forward
                        val targetW = phoneW * (if (windowMode == WindowMode.FULL_SCREEN) 1.0f else boxFraction)
                        val targetH = phoneH * (if (windowMode == WindowMode.FULL_SCREEN) 1.0f else boxFraction + 0.14f)
                        val floatLift = 20.dp.toPx() + (pulse * 3.dp.toPx())
                        val overlayLeft = phoneLeft + (phoneW - targetW) / 2f + floatLift
                        val overlayTop = phoneTop + (phoneH - targetH) / 2f - 8.dp.toPx() - (pulse * 2.dp.toPx())
                        val overlayCorner = if (windowMode == WindowMode.FULL_SCREEN) phoneCorner else 14.dp.toPx()

                        // Diagonal connecting depth guides
                        val guideColor = accentColor.copy(alpha = 0.22f)
                        drawLine(
                            color = guideColor,
                            start = Offset(phoneLeft + 8.dp.toPx(), phoneTop + 8.dp.toPx()),
                            end = Offset(overlayLeft + 8.dp.toPx(), overlayTop + 8.dp.toPx()),
                            strokeWidth = 1.dp.toPx(),
                        )
                        drawLine(
                            color = guideColor,
                            start = Offset(phoneLeft + phoneW - 8.dp.toPx(), phoneTop + phoneH - 8.dp.toPx()),
                            end = Offset(overlayLeft + targetW - 8.dp.toPx(), overlayTop + targetH - 8.dp.toPx()),
                            strokeWidth = 1.dp.toPx(),
                        )

                        // Glass tint inside floating pane (ultra-sheer to signify full transparency)
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = if (isRunning) 0.14f else 0.08f),
                                    Color.Transparent,
                                    Color.White.copy(alpha = if (statusPalette.isDark) 0.05f else 0.16f),
                                ),
                                start = Offset(overlayLeft, overlayTop),
                                end = Offset(overlayLeft + targetW, overlayTop + targetH),
                            ),
                            topLeft = Offset(overlayLeft, overlayTop),
                            size = Size(targetW, targetH),
                            cornerRadius = CornerRadius(overlayCorner, overlayCorner),
                        )

                        // Stroke outline: dashed when Border Peek ON, sleek crisp rim when OFF
                        val strokeStyle = if (showPeekBorder) {
                            Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                            )
                        } else {
                            Stroke(width = if (isRunning) 1.75.dp.toPx() else 1.25.dp.toPx())
                        }
                        drawRoundRect(
                            color = accentColor.copy(alpha = if (showPeekBorder) 0.9f else (if (isRunning) 0.7f + 0.25f * pulse else 0.55f)),
                            topLeft = Offset(overlayLeft, overlayTop),
                            size = Size(targetW, targetH),
                            cornerRadius = CornerRadius(overlayCorner, overlayCorner),
                            style = strokeStyle,
                        )
                    }

                    // Overlay corner metadata chips
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp, start = 12.dp, end = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PreviewBadge(
                            icon = if (windowMode == WindowMode.FULL_SCREEN) {
                                Icons.Rounded.Fullscreen
                            } else {
                                Icons.Rounded.Widgets
                            },
                            label = if (windowMode == WindowMode.FULL_SCREEN) {
                                stringResource(R.string.preview_badge_fullscreen)
                            } else {
                                stringResource(R.string.preview_badge_box)
                            },
                            accentColor = colorScheme.onSurfaceVariant,
                        )
                        PreviewBadge(
                            icon = if (showPeekBorder) {
                                Icons.Rounded.CropFree
                            } else {
                                Icons.Rounded.VisibilityOff
                            },
                            label = if (showPeekBorder) {
                                stringResource(R.string.preview_badge_peek)
                            } else {
                                stringResource(R.string.preview_badge_invisible)
                            },
                            accentColor = accentColor,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = heroTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = heroSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun PreviewBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accentColor: Color,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(colorScheme.surface.copy(alpha = 0.88f))
            .border(1.dp, colorScheme.outlineVariant, CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
