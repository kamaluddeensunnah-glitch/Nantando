package com.nantando.switchoffline.device

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.view.InputDevice

data class DeviceCapabilities(
    val supportedAbis: List<String>,
    val vulkanLevel: Int?,
    val vulkanVersion: Int?,
    val openGlEsVersion: String,
    val totalMemoryBytes: Long,
    val availableMemoryBytes: Long,
    val gameControllers: List<String>,
) {
    val supportsArm64: Boolean
        get() = "arm64-v8a" in supportedAbis

    companion object {
        fun detect(context: Context): DeviceCapabilities {
            val packageManager = context.packageManager
            val features = packageManager.systemAvailableFeatures
            val activityManager =
                context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memory = ActivityManager.MemoryInfo().also {
                activityManager.getMemoryInfo(it)
            }

            return DeviceCapabilities(
                supportedAbis = Build.SUPPORTED_ABIS.toList(),
                vulkanLevel = features
                    .firstOrNull { it.name == PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL }
                    ?.version,
                vulkanVersion = features
                    .firstOrNull { it.name == PackageManager.FEATURE_VULKAN_HARDWARE_VERSION }
                    ?.version,
                openGlEsVersion = activityManager.deviceConfigurationInfo.reqGlEsVersion
                    .takeIf { it > 0 }
                    ?.let { version ->
                        "${version shr 16}.${version and 0xffff}"
                    } ?: "Unknown",
                totalMemoryBytes = memory.totalMem,
                availableMemoryBytes = memory.availMem,
                gameControllers = InputDevice.getDeviceIds()
                    .asSequence()
                    .mapNotNull { deviceId -> InputDevice.getDevice(deviceId) }
                    .filter { device ->
                        (device.sources and
                            (InputDevice.SOURCE_GAMEPAD or InputDevice.SOURCE_JOYSTICK)) != 0
                    }
                    .map(InputDevice::getName)
                    .distinct()
                    .toList(),
            )
        }
    }
}
