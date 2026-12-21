package com.example.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

class FloatingOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                removeOverlayView()
                OverlayStateHolder.setRunning(false)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }

            ACTION_UPDATE -> {
                if (!canDrawOverlays()) {
                    removeOverlayView()
                    OverlayStateHolder.setRunning(false)
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                    return START_NOT_STICKY
                }
                val current = OverlayStateHolder.state.value
                ensureForeground(current.showPeekBorder)
                if (overlayView == null) {
                    attachOverlayView(current.windowMode, current.showPeekBorder)
                    OverlayStateHolder.setRunning(true, SystemClock.elapsedRealtime())
                } else {
                    updateOverlayView(current.windowMode, current.showPeekBorder)
                }
                return START_STICKY
            }

            else -> {
                // ACTION_START or sticky restart by Android system
                val current = OverlayStateHolder.state.value
                ensureForeground(current.showPeekBorder)

                if (!canDrawOverlays()) {
                    OverlayStateHolder.setRunning(false)
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                    return START_NOT_STICKY
                }

                if (overlayView == null) {
                    attachOverlayView(current.windowMode, current.showPeekBorder)
                    val startTime = if (current.startedAtElapsedMs > 0L) {
                        current.startedAtElapsedMs
                    } else {
                        SystemClock.elapsedRealtime()
                    }
                    OverlayStateHolder.setRunning(true, startTime)
                } else {
                    updateOverlayView(current.windowMode, current.showPeekBorder)
                }
                return START_STICKY
            }
        }
    }

    override fun onDestroy() {
        removeOverlayView()
        OverlayStateHolder.setRunning(false)
        super.onDestroy()
    }

    private fun canDrawOverlays(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this)
    }

    private fun ensureForeground(showPeekBorder: Boolean) {
        val notification = buildNotification(showPeekBorder)
        val foregroundType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, foregroundType)
    }

    private fun createLayoutParams(windowMode: WindowMode): WindowManager.LayoutParams {
        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val width: Int
        val height: Int
        val baseFlags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN

        val flags: Int
        when (windowMode) {
            WindowMode.FULL_SCREEN -> {
                width = WindowManager.LayoutParams.MATCH_PARENT
                height = WindowManager.LayoutParams.MATCH_PARENT
                flags = baseFlags or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            }

            WindowMode.FLOATING_BOX -> {
                width = dpToPx(240f)
                height = dpToPx(340f)
                flags = baseFlags
            }
        }

        return WindowManager.LayoutParams(
            width,
            height,
            windowType,
            flags,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.CENTER
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }

    private fun attachOverlayView(windowMode: WindowMode, showPeekBorder: Boolean) {
        val wm = windowManager ?: return
        val params = createLayoutParams(windowMode)
        val view = View(this).apply {
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            isClickable = false
            isFocusable = false
        }
        applyVisualStyle(view, windowMode, showPeekBorder)

        runCatching {
            wm.addView(view, params)
            overlayView = view
            layoutParams = params
        }.onFailure {
            overlayView = null
            layoutParams = null
            OverlayStateHolder.setRunning(false)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun updateOverlayView(windowMode: WindowMode, showPeekBorder: Boolean) {
        val wm = windowManager ?: return
        val view = overlayView ?: return
        val params = createLayoutParams(windowMode)
        applyVisualStyle(view, windowMode, showPeekBorder)
        runCatching {
            wm.updateViewLayout(view, params)
            layoutParams = params
        }
    }

    private fun applyVisualStyle(view: View, windowMode: WindowMode, showPeekBorder: Boolean) {
        if (!showPeekBorder) {
            // Truly 100% transparent — nothing rendered on screen.
            view.setBackgroundColor(Color.TRANSPARENT)
            view.alpha = 0f
        } else {
            val strokeWidth = dpToPx(2f)
            val cornerRadius = if (windowMode == WindowMode.FLOATING_BOX) dpToPx(20f).toFloat() else 0f
            val dashWidth = dpToPx(10f).toFloat()
            val dashGap = dpToPx(8f).toFloat()
            val outline = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(Color.TRANSPARENT)
                this.cornerRadius = cornerRadius
                setStroke(strokeWidth, Color.argb(170, 77, 208, 225), dashWidth, dashGap)
            }
            view.background = outline
            view.alpha = 1f
        }
    }

    private fun removeOverlayView() {
        val view = overlayView ?: return
        runCatching {
            windowManager?.removeViewImmediate(view)
        }
        overlayView = null
        layoutParams = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = getString(R.string.notif_channel_desc)
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(showPeekBorder: Boolean): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val stopIntent = Intent(this, FloatingOverlayService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val contentText = if (showPeekBorder) {
            getString(R.string.notif_text_border)
        } else {
            getString(R.string.notif_text_transparent)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notif_ghost_window)
            .setContentTitle(getString(R.string.notif_title))
            .setContentText(contentText)
            .setContentIntent(openPendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .addAction(
                0,
                getString(R.string.notif_action_stop),
                stopPendingIntent,
            )
            .build()
    }

    private fun dpToPx(dp: Float): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            resources.displayMetrics,
        ).toInt()
    }

    companion object {
        const val ACTION_START = "com.example.overlay.ACTION_START"
        const val ACTION_STOP = "com.example.overlay.ACTION_STOP"
        const val ACTION_UPDATE = "com.example.overlay.ACTION_UPDATE"

        private const val CHANNEL_ID = "ghost_window_overlay_channel"
        private const val NOTIFICATION_ID = 4107

        fun start(context: Context) {
            val intent = Intent(context, FloatingOverlayService::class.java).apply {
                action = ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun update(context: Context) {
            if (!OverlayStateHolder.state.value.isRunning) return
            val intent = Intent(context, FloatingOverlayService::class.java).apply {
                action = ACTION_UPDATE
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, FloatingOverlayService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
