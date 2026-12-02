package dev.spen.diagnostic

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class GestureProbe : AccessibilityService() {
    override fun onServiceConnected() { connected = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit
    override fun onDestroy() {
        if (connected === this) connected = null
        super.onDestroy()
    }

    fun dispatch(x: Float, y: Float, endX: Float, report: (String) -> Unit) {
        val path = Path().apply {
            moveTo(x, y)
            if (x != endX) lineTo(endX, y)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, if (x == endX) 60 else 400))
            .build()
        val accepted = dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) = report("completed")
            override fun onCancelled(gestureDescription: GestureDescription?) = report("cancelled")
        }, null)
        report(if (accepted) "accepted" else "rejected")
    }

    companion object {
        var connected: GestureProbe? = null
            private set
    }
}
