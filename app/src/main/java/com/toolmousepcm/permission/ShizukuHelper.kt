package com.toolmousepcm.permission

import android.content.pm.PackageManager
import dev.rikka.shizuku.Shizuku

object ShizukuHelper {
    const val REQ_CODE = 1001

    fun isAlive(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun hasPermission(): Boolean {
        if (!isAlive()) return false
        if (Shizuku.isPreV11()) return true
        return runCatching {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)
    }

    fun requestPermission() {
        if (!isAlive()) return
        if (Shizuku.isPreV11()) return
        runCatching { Shizuku.requestPermission(REQ_CODE) }
    }
}
