package com.example.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import java.io.File
import java.util.Locale

data class DeviceSpecs(
    val batteryPercentage: Int,
    val isCharging: Boolean,
    val batteryHealth: String,
    val deviceModel: String,
    val androidVersion: String,
    val processorName: String,
    val cpuCores: Int
)

object DeviceInfoProvider {

    fun getDeviceSpecs(context: Context): DeviceSpecs {
        // 1. Battery Info
        var batteryPct = 100
        var isCharging = false
        var healthStr = "ممتازة"

        try {
            val ifilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val batteryStatus = context.registerReceiver(null, ifilter)
            if (batteryStatus != null) {
                val level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                if (level >= 0 && scale > 0) {
                    batteryPct = (level * 100 / scale.toFloat()).toInt()
                }
                val status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL

                val health = batteryStatus.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)
                healthStr = when (health) {
                    BatteryManager.BATTERY_HEALTH_GOOD -> "ممتازة (Good)"
                    BatteryManager.BATTERY_HEALTH_OVERHEAT -> "حرارة مرتفعة"
                    BatteryManager.BATTERY_HEALTH_DEAD -> "تالفة"
                    BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "جهد زائد"
                    else -> "طبيعية"
                }
            }
        } catch (e: Exception) {
            // Fallback safe defaults
        }

        // 2. Device Model & Manufacturer
        val manufacturer = Build.MANUFACTURER.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
        val model = Build.MODEL
        val deviceModel = if (model.startsWith(manufacturer, ignoreCase = true)) {
            model
        } else {
            "$manufacturer $model"
        }

        // 3. Android System Version
        val androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"

        // 4. Processor / CPU Architecture
        val cores = Runtime.getRuntime().availableProcessors()
        var chipName = ""

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                val soc = Build.SOC_MODEL
                if (soc.isNotBlank() && !soc.equals("unknown", ignoreCase = true)) {
                    chipName = soc
                }
            } catch (e: Throwable) {
                // ignore
            }
        }

        if (chipName.isBlank()) {
            val hw = Build.HARDWARE
            val board = Build.BOARD
            chipName = when {
                hw.isNotBlank() && !hw.equals("unknown", ignoreCase = true) -> hw.uppercase(Locale.getDefault())
                board.isNotBlank() && !board.equals("unknown", ignoreCase = true) -> board.uppercase(Locale.getDefault())
                else -> Build.SUPPORTED_ABIS.firstOrNull() ?: "ARM64"
            }
        }

        val processorName = "$chipName ($cores Cores / ${Build.SUPPORTED_ABIS.firstOrNull() ?: "64-bit"})"

        return DeviceSpecs(
            batteryPercentage = batteryPct,
            isCharging = isCharging,
            batteryHealth = healthStr,
            deviceModel = deviceModel,
            androidVersion = androidVersion,
            processorName = processorName,
            cpuCores = cores
        )
    }
}
