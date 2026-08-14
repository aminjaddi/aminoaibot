package com.example.overlay

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.Outline
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewOutlineProvider
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.example.AminoApplication
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AminoOverlayService : Service() {

    companion object {
        const val ACTION_START = "com.example.overlay.ACTION_START"
        const val ACTION_STOP = "com.example.overlay.ACTION_STOP"
        private const val NOTIFICATION_ID = 9002
    }

    private var windowManager: WindowManager? = null
    private var floatingBubbleView: View? = null
    private var menuDialogView: View? = null
    private val scope = CoroutineScope(Dispatchers.Main + Job())

    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var isDragging = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_STOP) {
            stopFloatingOverlay()
            stopSelf()
            return START_NOT_STICKY
        }

        // Safe start foreground on supported versions
        try {
            val notification = buildNotification()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (e: Throwable) {
            // Ignore if foreground service restriction occurs; overlay view continues safely
        }

        showFloatingBubble()
        CheatMenuManager.setOverlayActive(true)
        return START_STICKY
    }

    private fun showFloatingBubble() {
        if (floatingBubbleView != null) return

        // Verify overlay permission before attempting to add window
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "يرجى منح إذن الظهور فوق التطبيقات", Toast.LENGTH_LONG).show()
            CheatMenuManager.setOverlayActive(false)
            stopSelf()
            return
        }

        try {
            windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            if (windowManager == null) return

            val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                x = 40
                y = 350
            }

            // Create custom glowing bubble
            val dpToPx = { dp: Int ->
                TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    dp.toFloat(),
                    resources.displayMetrics
                ).toInt()
            }

            val container = FrameLayout(this).apply {
                val totalSizePx = dpToPx(62)
                layoutParams = FrameLayout.LayoutParams(totalSizePx, totalSizePx)
                val bgDrawable = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.parseColor("#F20D111A"))
                    setStroke(dpToPx(2), Color.parseColor("#FF4500"))
                }
                background = bgDrawable
                val pad = dpToPx(5)
                setPadding(pad, pad, pad, pad)
                outlineProvider = object : ViewOutlineProvider() {
                    override fun getOutline(view: View, outline: Outline) {
                        outline.setOval(0, 0, view.width, view.height)
                    }
                }
                clipToOutline = true
            }

            val icon = ImageView(this).apply {
                val sizePx = dpToPx(52)
                layoutParams = FrameLayout.LayoutParams(sizePx, sizePx, Gravity.CENTER)
                try {
                    setImageResource(R.drawable.app_logo)
                } catch (e: Exception) {
                    setImageResource(android.R.drawable.ic_dialog_alert)
                }
                scaleType = ImageView.ScaleType.CENTER_CROP
                outlineProvider = object : ViewOutlineProvider() {
                    override fun getOutline(view: View, outline: Outline) {
                        outline.setOval(0, 0, view.width, view.height)
                    }
                }
                clipToOutline = true
            }
            container.addView(icon)

            container.setOnTouchListener { _, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        isDragging = false
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - initialTouchX).toInt()
                        val dy = (event.rawY - initialTouchY).toInt()
                        if (Math.abs(dx) > 12 || Math.abs(dy) > 12) {
                            isDragging = true
                        }
                        params.x = initialX + dx
                        params.y = initialY + dy
                        try {
                            windowManager?.updateViewLayout(floatingBubbleView, params)
                        } catch (e: Exception) {
                            // ignore
                        }
                        true
                    }
                    MotionEvent.ACTION_UP -> {
                        if (!isDragging) {
                            toggleFloatingMenu()
                        }
                        true
                    }
                    else -> false
                }
            }

            floatingBubbleView = container
            windowManager?.addView(floatingBubbleView, params)
        } catch (e: Throwable) {
            Toast.makeText(this, "تعذر عرض الزر العائم: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            CheatMenuManager.setOverlayActive(false)
        }
    }

    private fun toggleFloatingMenu() {
        if (menuDialogView != null) {
            closeFloatingMenu()
        } else {
            openFloatingMenu()
        }
    }

    private fun openFloatingMenu() {
        if (menuDialogView != null) return

        try {
            val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }

            val displayMetrics = resources.displayMetrics
            val dialogWidth = (displayMetrics.widthPixels * 0.90).toInt().coerceAtMost(850)

            val params = WindowManager.LayoutParams(
                dialogWidth,
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutType,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.CENTER
            }

            val menuView = createCheatMenuView()
            menuDialogView = menuView
            windowManager?.addView(menuDialogView, params)
        } catch (e: Throwable) {
            Toast.makeText(this, "تعذر فتح قائمة الغش", Toast.LENGTH_SHORT).show()
        }
    }

    private fun createCheatMenuView(): View {
        val dpToPx = { dp: Int ->
            TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp.toFloat(),
                resources.displayMetrics
            ).toInt()
        }

        val scroll = ScrollView(this).apply {
            val bg = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dpToPx(16).toFloat()
                setColor(Color.parseColor("#F50D111A"))
                setStroke(dpToPx(2), Color.parseColor("#FF4500"))
            }
            background = bg
            setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(16))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // Header Title Row
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dpToPx(12))
        }

        val closeBtn = TextView(this).apply {
            text = "✕ إغلاق"
            textSize = 13f
            setTextColor(Color.parseColor("#00F0FF"))
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dpToPx(10), dpToPx(6), dpToPx(10), dpToPx(6))
            val btnBg = GradientDrawable().apply {
                cornerRadius = dpToPx(8).toFloat()
                setColor(Color.parseColor("#1A00F0FF"))
                setStroke(dpToPx(1), Color.parseColor("#3300F0FF"))
            }
            background = btnBg
            setOnClickListener { closeFloatingMenu() }
        }

        val titleView = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            text = "قائمة الغش 🔥☠️"
            textSize = 18f
            setTextColor(Color.parseColor("#FF4500"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL
        }

        header.addView(closeBtn)
        header.addView(titleView)
        root.addView(header)

        // Subtitle Info
        val subtitle = TextView(this).apply {
            text = "AMINO AIMBOT • تحكم فوري ومباشر"
            textSize = 11f
            setTextColor(Color.parseColor("#8E99B0"))
            gravity = Gravity.RIGHT
            setPadding(0, 0, 0, dpToPx(12))
        }
        root.addView(subtitle)

        val state = CheatMenuManager.state.value

        // 1. ايم بوت
        root.addView(createToggleRow("ايم بوت (Aimbot)", state.aimbotEnabled) {
            CheatMenuManager.toggleAimbot()
        })

        // 2. هيد شوت في الرأس 100%
        root.addView(createToggleRow("هيد شوت في الرأس 100%", state.headshot100Enabled) {
            CheatMenuManager.toggleHeadshot()
        })

        // 3. قتل تلقائي
        root.addView(createToggleRow("قتل تلقائي (Auto Kill)", state.autoKillEnabled) {
            CheatMenuManager.toggleAutoKill()
        })

        // 4. كشف أماكن
        root.addView(createToggleRow("كشف أماكن (ESP Radar)", state.espLocationsEnabled) {
            CheatMenuManager.toggleEsp()
        })

        // 5. زيادة سرعة الجري 9x
        root.addView(createToggleRow("زيادة سرعة الجري 9x", state.speedBoost9Enabled) {
            CheatMenuManager.toggleSpeedBoost()
        })

        // Launch Game Button inside HUD
        val launchGameBtn = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dpToPx(10) }
            text = "🎮 تشغيل Free Fire الآن"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12))
            val bg = GradientDrawable().apply {
                cornerRadius = dpToPx(10).toFloat()
                colors = intArrayOf(Color.parseColor("#FF6A00"), Color.parseColor("#EE0979"))
                orientation = GradientDrawable.Orientation.LEFT_RIGHT
            }
            background = bg
            setOnClickListener {
                launchFreeFire()
            }
        }
        root.addView(launchGameBtn)

        // Reset all button
        val resetBtn = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dpToPx(8) }
            text = "إعادة تعيين الكل"
            textSize = 13f
            setTextColor(Color.parseColor("#FF0055"))
            gravity = Gravity.CENTER
            setPadding(dpToPx(10), dpToPx(8), dpToPx(10), dpToPx(8))
            setOnClickListener {
                CheatMenuManager.resetAll()
                closeFloatingMenu()
                openFloatingMenu()
            }
        }
        root.addView(resetBtn)

        scroll.addView(root)
        return scroll
    }

    private fun createToggleRow(title: String, initialChecked: Boolean, onToggle: () -> Unit): View {
        val dpToPx = { dp: Int ->
            TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp.toFloat(),
                resources.displayMetrics
            ).toInt()
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dpToPx(12), dpToPx(10), dpToPx(12), dpToPx(10))
            val bg = GradientDrawable().apply {
                cornerRadius = dpToPx(8).toFloat()
                setColor(Color.parseColor("#161A2B"))
                setStroke(dpToPx(1), Color.parseColor("#262D42"))
            }
            background = bg
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dpToPx(8) }
            layoutParams = params
        }

        val switchView = Switch(this).apply {
            isChecked = initialChecked
            setOnCheckedChangeListener { _, _ -> onToggle() }
        }

        val label = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            text = title
            textSize = 14f
            setTextColor(Color.parseColor("#F0F4FC"))
            gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL
            typeface = Typeface.DEFAULT_BOLD
        }

        row.addView(switchView)
        row.addView(label)
        return row
    }

    private fun launchFreeFire() {
        val packages = listOf("com.dts.freefireth", "com.dts.freefiremax", "com.dts.freefire")
        var launched = false
        for (pkg in packages) {
            val intent = packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                launched = true
                break
            }
        }
        if (!launched) {
            try {
                val storeIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=com.dts.freefireth")
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                startActivity(storeIntent)
            } catch (e: Exception) {
                Toast.makeText(this, "تعذر تشغيل اللعبة", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun closeFloatingMenu() {
        if (menuDialogView != null) {
            try {
                windowManager?.removeView(menuDialogView)
            } catch (e: Throwable) {
                // Ignore safely
            }
            menuDialogView = null
        }
    }

    private fun stopFloatingOverlay() {
        closeFloatingMenu()
        if (floatingBubbleView != null) {
            try {
                windowManager?.removeView(floatingBubbleView)
            } catch (e: Throwable) {
                // Ignore safely
            }
            floatingBubbleView = null
        }
        CheatMenuManager.setOverlayActive(false)
        try {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } catch (e: Throwable) {
            // Ignore
        }
    }

    override fun onDestroy() {
        stopFloatingOverlay()
        scope.cancel()
        super.onDestroy()
    }

    private fun buildNotification(): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, AminoApplication.OVERLAY_CHANNEL_ID)
            .setContentTitle("قائمة الغش AMINO نشطة 🔥")
            .setContentText("اضغط على الزر العائم للتحكم بالقائمة داخل اللعبة")
            .setSmallIcon(R.drawable.app_logo)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
}
