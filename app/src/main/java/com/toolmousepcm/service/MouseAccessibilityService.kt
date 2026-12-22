package com.toolmousepcm.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.toolmousepcm.cursor.CursorStabilizer

class MouseAccessibilityService : AccessibilityService() {

    val stabilizer = CursorStabilizer()

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Nhận diện sự kiện để hỗ trợ kéo tâm
    }

    override fun onInterrupt() {}

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        val dm = resources.displayMetrics
        val cx = dm.widthPixels / 2f
        val cy = dm.heightPixels / 2f
        stabilizer.setCenter(cx, cy)
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    companion object {
        @Volatile
        var instance: MouseAccessibilityService? = null
            private set
    }
}
