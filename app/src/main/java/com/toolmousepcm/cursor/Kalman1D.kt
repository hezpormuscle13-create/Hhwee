package com.toolmousepcm.cursor

class Kalman1D(private val q: Float, private val r: Float) {
    private var x = 0f
    private var p = 1f
    private var initialized = false

    fun update(measurement: Float): Float {
        if (!initialized) {
            x = measurement
            initialized = true
            return x
        }
        // Predict
        p += q
        // Update
        val k = p / (p + r)
        x += k * (measurement - x)
        p *= (1f - k)
        return x
    }

    fun reset() {
        initialized = false
        p = 1f
    }
}
