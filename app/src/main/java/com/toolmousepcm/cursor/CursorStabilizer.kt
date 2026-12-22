package com.toolmousepcm.cursor

import kotlin.math.hypot

class CursorStabilizer {
    var smoothingFactor: Float = 0.35f
    var deadzoneRadius: Float = 3f
    var snapToCenter: Boolean = true
    var snapStrength: Float = 0.7f
    var straightLineMode: Boolean = true
    var centerX: Float = 0f
    var centerY: Float = 0f

    private var lastX = 0f
    private var lastY = 0f
    private var downX = 0f
    private var downY = 0f
    private var isDown = false
    private val kfX = Kalman1D(0.05f, 0.8f)
    private val kfY = Kalman1D(0.05f, 0.8f)

    fun setCenter(x: Float, y: Float) { centerX = x; centerY = y }

    fun onDown(x: Float, y: Float) {
        isDown = true
        downX = x; downY = y
        lastX = x; lastY = y
        kfX.update(x); kfY.update(y)
    }

    fun onUp() { isDown = false }

    fun onMove(rawX: Float, rawY: Float): Pair<Float, Float> {
        var x = kfX.update(rawX)
        var y = kfY.update(rawY)

        val dx = x - lastX
        val dy = y - lastY
        if (!isDown && hypot(dx, dy) < deadzoneRadius) {
            return lastX to lastY
        }

        if (isDown && snapToCenter) {
            // Kéo tâm: kéo mục tiêu, tâm cố định
            val sx = x * (1f - snapStrength) + centerX * snapStrength
            val sy = y * (1f - snapStrength) + centerY * snapStrength
            x = sx; y = sy
        }

        if (isDown && straightLineMode) {
            // Ép đi thẳng từ downX,downY đến x,y trên 1 đường
            val path = hypot(x - downX, y - downY)
            if (path > 1f) {
                val t = 1f
                x = downX + (x - downX) * t
                y = downY + (y - downY) * t
            }
        }

        lastX = x; lastY = y
        return x to y
    }
}
