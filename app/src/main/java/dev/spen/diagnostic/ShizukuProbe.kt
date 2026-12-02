package dev.spen.diagnostic

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

class ShizukuProbe(private val report: (String) -> Unit) {
    private val received = Shizuku.OnBinderReceivedListener { report("Shizuku binder received") }
    private val dead = Shizuku.OnBinderDeadListener { report("Shizuku binder lost") }
    private val permission = Shizuku.OnRequestPermissionResultListener { code, result ->
        if (code == REQUEST) {
            report("Shizuku permission result=$result")
            if (result == PackageManager.PERMISSION_GRANTED) inspect(false)
        }
    }

    fun start() {
        Shizuku.addBinderReceivedListenerSticky(received)
        Shizuku.addBinderDeadListener(dead)
        Shizuku.addRequestPermissionResultListener(permission)
    }

    fun stop() {
        Shizuku.removeBinderReceivedListener(received)
        Shizuku.removeBinderDeadListener(dead)
        Shizuku.removeRequestPermissionResultListener(permission)
    }

    fun inspect(request: Boolean) {
        try {
            when {
                !Shizuku.pingBinder() -> report("Shizuku unavailable")
                Shizuku.isPreV11() -> report("Shizuku server too old")
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED ->
                    report("Shizuku server version=${Shizuku.getVersion()} uid=${Shizuku.getUid()}")
                request -> Shizuku.requestPermission(REQUEST)
                else -> report("Shizuku permission absent")
            }
        } catch (error: RuntimeException) {
            report("Shizuku query failed: ${error.javaClass.simpleName}")
        }
    }

    private companion object { const val REQUEST = 41 }
}
