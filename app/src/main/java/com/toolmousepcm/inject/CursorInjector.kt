package com.toolmousepcm.inject

import android.accessibilityservice.AccessibilityService
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import dev.rikka.shizuku.Shizuku

/**
 * Inject sự kiện chuột vật lý / ảo
 * - Ưu tiên Shizuku (InputManager.injectInputEvent)
 * - Dự phòng: AccessibilityService.dispatchGesture
 */
object CursorInjector {

    fun injectMoveViaShizuku(x: Float, y: Float): Boolean {
        if (!ShizukuHelperBridge.isAlive) return false
        return runCatching {
            // Dùng hid input (cần system permission từ Shizuku)
            // Cách đơn giản: gọi shell input tap/motionevent qua Shizuku
            Shizuku.newProcess(
                arrayOf("input", "motionevent", "MOVE", x.toString(), y.toString()),
                null, null
            ).waitFor()
            true
        }.getOrDefault(false)
    }
}

private object ShizukuHelperBridge {
    val isAlive: Boolean get() = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
}
