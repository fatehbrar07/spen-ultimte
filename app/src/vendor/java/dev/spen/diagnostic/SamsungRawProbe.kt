package dev.spen.diagnostic

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.samsung.android.sdk.penremote.AirMotionEvent
import com.samsung.android.sdk.penremote.ButtonEvent
import com.samsung.android.sdk.penremote.SpenRemote
import com.samsung.android.sdk.penremote.SpenUnit
import com.samsung.android.sdk.penremote.SpenUnitManager

class SamsungRawProbe(
    private val activity: Activity,
    private val report: (String) -> Unit
) : RawProbe {
    private val handler = Handler(Looper.getMainLooper())
    private val remote = SpenRemote.getInstance()
    private var session = 0
    private var active = false
    private var manager: SpenUnitManager? = null
    private val units = mutableListOf<SpenUnit>()
    private val timeout = Runnable { stop() }
    private var lastMotion = 0L

    override fun start() {
        if (active) return
        active = true
        val current = ++session
        handler.postDelayed(timeout, 30_000)
        report("Raw Samsung SDK probe started for 30 seconds")
        attempt("connect") {
            remote.connect(activity, object : SpenRemote.ConnectionResultCallback {
                override fun onSuccess(unitManager: SpenUnitManager) {
                    handler.post {
                        if (active && session == current) bind(unitManager, current)
                    }
                }

                override fun onFailure(errorCode: Int) {
                    handler.post {
                        if (session == current) {
                            report("Raw SDK connection failed code=$errorCode")
                            stop()
                        }
                    }
                }
            })
        }
    }

    private fun bind(unitManager: SpenUnitManager, current: Int) {
        manager = unitManager
        attempt("register button") {
            if (remote.isFeatureEnabled(SpenRemote.FEATURE_TYPE_BUTTON)) {
                val unit = unitManager.getUnit(SpenUnit.TYPE_BUTTON)
                unitManager.registerSpenEventListener({ event ->
                    val action = ButtonEvent(event).action
                    handler.post {
                        if (active && session == current) {
                            report("Raw SDK button action=$action focus=${activity.hasWindowFocus()}")
                        }
                    }
                }, unit)
                units.add(unit)
            } else {
                report("Raw SDK button unavailable")
            }
        }
        attempt("register air motion") {
            if (remote.isFeatureEnabled(SpenRemote.FEATURE_TYPE_AIR_MOTION)) {
                val unit = unitManager.getUnit(SpenUnit.TYPE_AIR_MOTION)
                unitManager.registerSpenEventListener({ event ->
                    val sample = AirMotionEvent(event)
                    val x = sample.deltaX
                    val y = sample.deltaY
                    handler.post {
                        val now = SystemClock.elapsedRealtime()
                        if (active && session == current && now - lastMotion >= 80) {
                            lastMotion = now
                            report("Raw SDK air motion dx=$x dy=$y focus=${activity.hasWindowFocus()}")
                        }
                    }
                }, unit)
                units.add(unit)
            } else {
                report("Raw SDK air motion unavailable")
            }
        }
    }

    override fun stop() {
        if (!active) return
        active = false
        session++
        handler.removeCallbacks(timeout)
        units.forEach { unit ->
            attempt("unregister") { manager?.unregisterSpenEventListener(unit) }
        }
        units.clear()
        manager = null
        attempt("disconnect") { remote.disconnect(activity) }
        report("Raw Samsung SDK probe stopped")
    }

    private inline fun attempt(operation: String, block: () -> Unit) {
        try {
            block()
        } catch (error: Exception) {
            report("Raw SDK $operation failed: ${error.javaClass.simpleName}")
        } catch (error: LinkageError) {
            report("Raw SDK $operation unavailable: ${error.javaClass.simpleName}")
        }
    }
}
