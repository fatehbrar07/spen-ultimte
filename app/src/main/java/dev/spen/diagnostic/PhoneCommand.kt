package dev.spen.diagnostic

enum class PhoneCommand(val label: String, private val needsAccessibility: Boolean = false) {
    VOLUME_DOWN("Lower media volume"),
    VOLUME_UP("Raise media volume"),
    DIM("Dim this window"),
    BRIGHT("Brighten this window"),
    SYSTEM_BRIGHTNESS("Use system brightness"),
    RECENTS("Recent apps", true),
    QUICK_SETTINGS("Quick settings", true);

    fun available(armed: Boolean, focused: Boolean, accessibilityConnected: Boolean): Boolean =
        armed && focused && (!needsAccessibility || accessibilityConnected)
}
