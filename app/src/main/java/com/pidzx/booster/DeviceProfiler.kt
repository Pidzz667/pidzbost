package com.pidzx.booster

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager

data class SensiProfile(
    val deviceName: String,
    val totalRamGb: Int,
    val availRamMb: Long,
    val fireButtonSize: Int,
    val generalSensi: Int,
    val recommendedDpi: Int
)

object DeviceProfiler {

    fun analyzeDevice(context: Context): SensiProfile {
        val actManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        actManager.getMemoryInfo(memInfo)

        val totalRamGb = ((memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)) + 0.5).toInt()
        val availRamMb = memInfo.availMem / (1024 * 1024)

        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        wm.defaultDisplay.getRealMetrics(metrics)
        val currentSmallestWidth = (metrics.widthPixels / metrics.density).toInt()

        val fireBtn: Int
        val general: Int
        val dpi: Int

        when {
            totalRamGb <= 3 -> {
                fireBtn = 44
                general = 198
                dpi = currentSmallestWidth + 95
            }
            totalRamGb in 4..6 -> {
                fireBtn = 48
                general = 189
                dpi = currentSmallestWidth + 120
            }
            else -> {
                fireBtn = 52
                general = 178
                dpi = currentSmallestWidth + 140
            }
        }

        val name = "${Build.MANUFACTURER.uppercase()} ${Build.MODEL}"
        return SensiProfile(name, totalRamGb, availRamMb, fireBtn, general, dpi)
    }
}
