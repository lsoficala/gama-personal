package com.gama.field.data.auth

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Settings
import com.gama.field.BuildConfig

class DeviceAuthRepository(
    private val context: Context,
    private val api: DeviceAuthApi = DeviceAuthApi()
) {
    private val prefs = context.getSharedPreferences("device_auth_prefs", Context.MODE_PRIVATE)
    private val IS_REGISTERED_KEY = "is_registered_device"

    private fun isRegistered(): Boolean {
        return prefs.getBoolean(IS_REGISTERED_KEY, false)
    }

    private fun setRegistered(registered: Boolean) {
        prefs.edit().putBoolean(IS_REGISTERED_KEY, registered).apply()
    }

    @SuppressLint("HardwareIds")
    private fun getDeviceInfo(): DeviceInfo {
        val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "UNKNOWN_ID"
        return DeviceInfo(
            deviceId = androidId,
            model = Build.MODEL,
            brand = Build.BRAND,
            androidVersion = Build.VERSION.RELEASE,
            appVersion = BuildConfig.VERSION_NAME
        )
    }

    /**
     * Executes the startup device authorization flow.
     * 1. Register if first time (or if previous register failed).
     * 2. Obtain token with device info.
     * 3. Validate token.
     * @return true if authorized and can start the app, false otherwise.
     */
    suspend fun runStartupAuthFlow(): Boolean {
        val deviceInfo = getDeviceInfo()

        // 1. Register device (only once per install)
        if (!isRegistered()) {
            val registered = api.registerDevice(deviceInfo)
            if (registered) {
                setRegistered(true)
            }
        }

        // 2. Get token
        val token = api.getToken(deviceInfo)
        if (token.isNullOrEmpty()) {
            return false
        }

        // 3. Validate token
        return api.validate(token, deviceInfo.deviceId)
    }
}
