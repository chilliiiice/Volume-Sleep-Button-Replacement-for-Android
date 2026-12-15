package com.example.myapplication.service

import android.accessibilityservice.AccessibilityService
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.example.myapplication.data.PreferencesManager
import com.example.myapplication.data.TriggerMode
import com.example.myapplication.receiver.AdminReceiver

class VolumeSleepAccessibilityService : AccessibilityService() {

    private lateinit var preferencesManager: PreferencesManager
    private var lastPressTime: Long = 0L
    private var lastPressKeyCode: Int = -1
    private var isLongPressTriggered: Boolean = false

    override fun onCreate() {
        super.onCreate()
        preferencesManager = PreferencesManager(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // No event listening required, key interception handled via onKeyEvent
    }

    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent?): Boolean {
        if (event == null) return false

        if (!preferencesManager.isServiceEnabled) {
            return false
        }

        val keyCode = event.keyCode
        val isVolDown = keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
        val isVolUp = keyCode == KeyEvent.KEYCODE_VOLUME_UP

        if (!isVolDown && !isVolUp) {
            return false
        }

        val isTargetMapped = (isVolDown && preferencesManager.mapVolDown) ||
                (isVolUp && preferencesManager.mapVolUp)

        if (!isTargetMapped) {
            return false
        }

        val action = event.action
        val triggerMode = preferencesManager.triggerMode

        when (triggerMode) {
            TriggerMode.SINGLE_PRESS -> {
                if (action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                    performSleepAction()
                    return true
                }
                if (action == KeyEvent.ACTION_UP) {
                    return true
                }
            }

            TriggerMode.DOUBLE_PRESS -> {
                if (action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                    val currentTime = SystemClock.uptimeMillis()
                    if (keyCode == lastPressKeyCode && (currentTime - lastPressTime) < DOUBLE_PRESS_TIMEOUT_MS) {
                        performSleepAction()
                        lastPressTime = 0L
                        lastPressKeyCode = -1
                        return true
                    } else {
                        lastPressTime = currentTime
                        lastPressKeyCode = keyCode
                        return false // Let standard volume action pass on first press
                    }
                }
            }

            TriggerMode.LONG_PRESS -> {
                if (action == KeyEvent.ACTION_DOWN) {
                    if (event.repeatCount > 0 || event.isLongPress) {
                        if (!isLongPressTriggered) {
                            isLongPressTriggered = true
                            performSleepAction()
                        }
                        return true
                    }
                } else if (action == KeyEvent.ACTION_UP) {
                    val wasTriggered = isLongPressTriggered
                    isLongPressTriggered = false
                    if (wasTriggered) {
                        return true
                    }
                }
            }
        }

        return false
    }

    fun performSleepAction() {
        vibrateIfEnabled()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
        } else {
            val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            val adminComponent = ComponentName(this, AdminReceiver::class.java)
            if (dpm != null && dpm.isAdminActive(adminComponent)) {
                dpm.lockNow()
            }
        }
    }

    private fun vibrateIfEnabled() {
        if (!preferencesManager.vibrateOnSleep) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager =
                    getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(
                    VibrationEffect.createOneShot(50L, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(
                        VibrationEffect.createOneShot(50L, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(50L)
                }
            }
        } catch (_: Exception) {
        }
    }

    companion object {
        private const val DOUBLE_PRESS_TIMEOUT_MS = 400L
    }
}
