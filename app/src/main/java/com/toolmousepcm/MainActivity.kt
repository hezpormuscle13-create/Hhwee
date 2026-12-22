package com.toolmousepcm

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.toolmousepcm.otg.OtgMonitor
import com.toolmousepcm.permission.ShizukuHelper
import com.toolmousepcm.service.FloatingService
import com.toolmousepcm.service.MouseAccessibilityService
import dev.rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private val listener = Shizuku.OnRequestPermissionResultListener { code, _ ->
        if (code == ShizukuHelper.REQ_CODE) refreshStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }
        val status = TextView(this).apply { text = "" }
        val btnOverlay = Button(this).apply {
            text = "Cấp quyền Overlay"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
            }
        }
        val btnAccess = Button(this).apply {
            text = "Bật Accessibility"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        val btnShizuku = Button(this).apply {
            text = "Xin quyền Shizuku"
            setOnClickListener {
                if (!ShizukuHelper.isAlive()) {
                    toast("Hãy mở app Shizuku và khởi động service trước")
                } else if (ShizukuHelper.hasPermission()) {
                    toast("Đã có quyền Shizuku ✔")
                } else {
                    ShizukuHelper.requestPermission()
                }
            }
        }
        val btnStart = Button(this).apply {
            text = "Bật Overlay"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    toast("Chưa có quyền Overlay")
                } else {
                    startForegroundService(Intent(this@MainActivity, FloatingService::class.java))
                    toast("Đã bật overlay")
                }
            }
        }

        layout.addView(status)
        layout.addView(btnOverlay)
        layout.addView(btnAccess)
        layout.addView(btnShizuku)
        layout.addView(btnStart)
        setContentView(layout)

        Shizuku.addRequestPermissionResultListener(listener)
        refreshStatus(status)
    }

    private fun refreshStatus(text: TextView? = null) {
        val otg = OtgMonitor(this)
        val sb = StringBuilder()
        sb.append("Overlay: ").append(if (Settings.canDrawOverlays(this)) "✔" else "✘").append("\n")
        sb.append("Accessibility: ").append(if (MouseAccessibilityService.instance != null) "✔" else "✘").append("\n")
        sb.append("Shizuku alive: ").append(ShizukuHelper.isAlive()).append("\n")
        sb.append("Shizuku perm: ").append(ShizukuHelper.hasPermission()).append("\n")
        sb.append("OTG mouse: ").append(if (otg.hasOtgMouse()) "✔" else "✘").append("\n")
        sb.append("Android: ").append(Build.VERSION.SDK_INT).append("\n")
        text?.text = sb
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(listener)
        super.onDestroy()
    }
}
