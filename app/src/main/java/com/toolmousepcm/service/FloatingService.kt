package com.toolmousepcm.service

import android.app.Notification
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.Button
import androidx.core.app.NotificationCompat
import com.toolmousepcm.otg.OtgMonitor

class FloatingService : Service() {

    private lateinit var wm: WindowManager
    private var button: Button? = null
    private lateinit var otg: OtgMonitor

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        otg = OtgMonitor(this)
        otg.register { has -> runOnUi { button?.text = if (has) "OTG ✔" else "OTG ✘" } }
        startForeground(1, buildNotification())
        addFloatingButton()
    }

    private fun runOnUi(block: () -> Unit) {
        android.os.Handler(mainLooper).post(block)
    }

    private fun addFloatingButton() {
        val btn = Button(this).apply {
            text = "DRAG"
            alpha = 0.85f
            setOnTouchListener(object : android.view.View.OnTouchListener {
                var lastX = 0; var lastY = 0
                var tx = 0; var ty = 0
                override fun onTouch(v: android.view.View, e: MotionEvent): Boolean {
                    when (e.action) {
                        MotionEvent.ACTION_DOWN -> { lastX = e.rawX.toInt(); lastY = e.rawY.toInt(); tx = v.x.toInt(); ty = v.y.toInt() }
                        MotionEvent.ACTION_MOVE -> {
                            val lp = v.layoutParams as WindowManager.LayoutParams
                            lp.x -= lastX - e.rawX.toInt()
                            lp.y -= lastY - e.rawY.toInt()
                            lastX = e.rawX.toInt(); lastY = e.rawY.toInt()
                            wm.updateViewLayout(v, lp)
                        }
                    }
                    return true
                }
            })
        }
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (android.os.Build.VERSION.SDK_INT >= 26)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100; y = 300
        }
        wm.addView(btn, lp)
        button = btn
    }

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, "tpc")
            .setContentTitle("Tool Mouse PCM")
            .setContentText("Đang chạy nền")
            .setSmallIcon(android.R.drawable.ic_menu_myplaces)
            .setOngoing(true)
            .build()

    override fun onDestroy() {
        super.onDestroy()
        button?.let { wm.removeView(it) }
    }
}
