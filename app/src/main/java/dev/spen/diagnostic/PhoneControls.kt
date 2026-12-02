package dev.spen.diagnostic

import android.accessibilityservice.AccessibilityService
import android.app.Activity
import android.media.AudioManager
import android.view.WindowManager

class PhoneControls(private val activity: Activity) {
    fun execute(command: PhoneCommand, armed: Boolean): Boolean {
        val service = GestureProbe.connected
        if (!command.available(armed, activity.hasWindowFocus(), service != null)) return false
        return when (command) {
            PhoneCommand.VOLUME_DOWN -> volume(AudioManager.ADJUST_LOWER)
            PhoneCommand.VOLUME_UP -> volume(AudioManager.ADJUST_RAISE)
            PhoneCommand.DIM -> brightness(.25f)
            PhoneCommand.BRIGHT -> brightness(.85f)
            PhoneCommand.SYSTEM_BRIGHTNESS -> brightness(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE)
            PhoneCommand.RECENTS ->
                service?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS) == true
            PhoneCommand.QUICK_SETTINGS ->
                service?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS) == true
        }
    }

    private fun volume(direction: Int): Boolean {
        val audio = activity.getSystemService(AudioManager::class.java) ?: return false
        if (audio.isVolumeFixed) return false
        audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI)
        return true
    }

    private fun brightness(value: Float): Boolean {
        val window = activity.window
        window.attributes = window.attributes.apply { screenBrightness = value }
        return true
    }
}
